import json
import sys
from pathlib import Path

VALID_METHODS = {"get", "post", "put", "patch", "delete", "options", "head"}


def resolve_ref(root: dict, ref: str) -> bool:
    if not ref.startswith("#/"):
        return False
    node = root
    for part in ref[2:].split("/"):
        if not isinstance(node, dict) or part not in node:
            return False
        node = node[part]
    return True


def collect_refs(obj, refs: list[str]) -> None:
    if isinstance(obj, dict):
        if "$ref" in obj and isinstance(obj["$ref"], str):
            refs.append(obj["$ref"])
        for value in obj.values():
            collect_refs(value, refs)
    elif isinstance(obj, list):
        for item in obj:
            collect_refs(item, refs)


def validate_spec(spec_path: Path) -> int:
    spec = json.loads(spec_path.read_text(encoding="utf-8"))
    errors: list[str] = []

    openapi_ver = spec.get("openapi", "")
    if not str(openapi_ver).startswith("3.0."):
        errors.append(f"Expected OpenAPI 3.0.x, got: {openapi_ver!r}")

    info = spec.get("info", {})
    if not info.get("title") or not info.get("version"):
        errors.append("Missing required info.title or info.version")

    paths = spec.get("paths", {})
    if not paths:
        errors.append("Spec has no paths")

    operation_count = 0
    for path_key, path_item in paths.items():
        if not path_key.startswith("/"):
            errors.append(f"Path must start with '/': {path_key}")
        for method, op in path_item.items():
            if method.lower() not in VALID_METHODS:
                continue
            operation_count += 1
            if not op.get("summary"):
                errors.append(f"{method.upper()} {path_key}: missing summary")
            if not op.get("tags"):
                errors.append(f"{method.upper()} {path_key}: missing tags")
            responses = op.get("responses", {})
            if not responses:
                errors.append(f"{method.upper()} {path_key}: missing responses")
            has_success = any(code.startswith("2") for code in responses)
            has_error = any(code.startswith("4") for code in responses)
            if not has_success or not has_error:
                errors.append(
                    f"{method.upper()} {path_key}: expected both 2xx and 4xx responses, got {list(responses.keys())}"
                )

    refs: list[str] = []
    collect_refs(spec, refs)
    broken_refs = [r for r in sorted(set(refs)) if not resolve_ref(spec, r)]
    for br in broken_refs:
        errors.append(f"Broken $ref: {br}")

    if errors:
        print("VALIDATION FAILED:")
        for err in errors:
            print(f" - {err}")
        return 1

    print(
        f"VALID OpenAPI {openapi_ver} spec: {len(paths)} paths, {operation_count} operations, "
        f"{len(spec.get('components', {}).get('schemas', {}))} schemas, {len(set(refs))} resolved $refs (0 broken)."
    )
    return 0


if __name__ == "__main__":
    target = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("deliverables/openapi.json")
    raise SystemExit(validate_spec(target))
