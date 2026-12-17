import re
from pathlib import Path

FORBIDDEN_VERBS = (
    "get", "create", "add", "update", "delete", "remove",
    "fetch", "list", "return", "search", "find", "do",
)

def parse_endpoints(md_path: Path):
    rows = []
    for line in md_path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line.startswith("|") or line.startswith("| Resource") or line.startswith("| :---"):
            continue
        parts = [p.strip() for p in line.strip("|").split("|")]
        if len(parts) < 6:
            continue
        resource, method, url = parts[0], parts[1].strip("`"), parts[2].strip("`")
        success_status = parts[5].strip("`")
        if url.startswith("/api/"):
            rows.append((resource, method, url, success_status))
    return rows

def validate_endpoint(file_name: str, resource: str, method: str, url: str, status: str):
    errors = []
    if not url.startswith("/api/v1/"):
        errors.append(f"{url}: must start with /api/v1/")
    segments = [s for s in url.removeprefix("/api/v1/").split("/") if s]
    static_segments = [s for s in segments if not (s.startswith("{") and s.endswith("}"))]
    if len(static_segments) > 2:
        errors.append(f"{url}: excessive nesting (>2 resource levels)")
    for seg in static_segments:
        lower = seg.lower()
        for verb in FORBIDDEN_VERBS:
            if lower.startswith(verb) and lower != "returns":
                errors.append(f"{url}: RPC verb '{verb}' detected in segment '{seg}'")
        if not re.fullmatch(r"[a-z0-9-]+", seg):
            errors.append(f"{url}: segment '{seg}' must be lowercase kebab-case")

    if method == "POST" and not status.startswith("201"):
        errors.append(f"{method} {url}: POST creation must return 201 Created (got {status})")
    if method == "DELETE" and not status.startswith("204"):
        errors.append(f"{method} {url}: DELETE must return 204 No Content (got {status})")
    if method in ("GET", "PUT", "PATCH") and not (status.startswith("200") or status.startswith("204")):
        errors.append(f"{method} {url}: expected 200 or 204 (got {status})")
    return [f"[{file_name}] {e}" for e in errors]

def main():
    base = Path(__file__).parent / "deliverables"
    files = [
        base / "school-library-api-design.md",
        base / "project-api-design-table.md",
    ]
    all_errors = []
    total = 0
    for f in files:
        endpoints = parse_endpoints(f)
        total += len(endpoints)
        for ep in endpoints:
            all_errors.extend(validate_endpoint(f.name, *ep))
        print(f"Checked {len(endpoints)} endpoints in {f.name}")

    if all_errors:
        for err in all_errors:
            print("ERROR:", err)
        raise SystemExit(1)
    print(f"ALL {total} ENDPOINTS PASSED REST NAMING & STATUS-CODE RULES.")

if __name__ == "__main__":
    main()
