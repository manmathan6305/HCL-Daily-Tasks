# Spring MVC Controllers, Request Mapping & `ResponseEntity`

## 1. Annotations Covered
- **`@RestController`**: Combines `@Controller` + `@ResponseBody`, serializing returned DTO records directly to JSON via Jackson.
- **`@RequestMapping("/api/v1/books")`**: Defines the base resource URI at the class level.
- **Method-specific mappings**: `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`.

---

## 2. Parameter Binding
| Annotation | Source | Example |
| :--- | :--- | :--- |
| `@PathVariable` | URI template segment | `@GetMapping("/{id}") public ResponseEntity<BookResponse> getBook(@PathVariable Long id)` |
| `@RequestParam` | URL query string (`?author=Joshua&available=true`) | `@RequestParam(required = false) String author` |
| `@RequestBody` | Deserialized JSON request body | `@RequestBody CreateBookRequest request` |

---

## 3. `ResponseEntity` with `Location` Header & `204 No Content`
- **On `POST` resource creation (`201 Created`)**:
  ```java
  URI location = ServletUriComponentsBuilder.fromCurrentRequest()
          .path("/{id}")
          .buildAndExpand(created.id())
          .toUri();
  return ResponseEntity.created(location).body(created);
  ```
- **On `DELETE` (`204 No Content`)**:
  ```java
  bookService.delete(id);
  return ResponseEntity.noContent().build();
  ```
