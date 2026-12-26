# Library API (Spring Boot + H2)

Backend for managing **Authors**, **Books** and **Categories**.

- Author 1 — N Book (`@OneToMany` / `@ManyToOne`)
- Book N — N Category (`@ManyToMany`)

## Run
Requires JDK 21+ and Maven.
```
mvn spring-boot:run
```

## Endpoints
| Method | URL | Description |
|---|---|---|
| GET | /api/books?page=0&size=10&sortBy=title&direction=asc&title=&category= | Paginated, sorted, filtered list |
| GET | /api/books/{id} | Get book |
| GET | /api/books/author/{authorId}?since=1950 | Books by author since year |
| GET | /api/books/price-range?min=10&max=30&since=1900 | Custom @Query |
| POST | /api/books | Create (JSON, validated) |
| PUT | /api/books/{id} | Update |
| DELETE | /api/books/{id} | Delete (returns a localized status message) |
| POST | /api/books/{id}/cover | Upload cover (multipart/form-data, field `file`) |
| GET/POST/PUT/DELETE | /api/authors, /api/authors/{id} | Author CRUD (GET list is paginated) |
| GET | /api/authors/by-email?email= · /api/authors/search?country=&name= | Query methods |
| GET | /api/authors/stats/book-counts | Custom @Query (books per author) |
| GET/POST/PUT/DELETE | /api/categories, /api/categories/{id} | Category CRUD |
| GET | /api/profile | Current user's profile (authenticated) |

## Security (Spring Security, HTTP Basic)
- `config/SecurityConfig.java`: CSRF disabled, HTTP Basic auth (`Customizer.withDefaults()`), logout (`Customizer.withDefaults()`, `POST /logout`).
- Public: all `GET /api/**`, Swagger UI, static pages. Protected: `GET /api/profile` and every `POST`, `PUT`, `DELETE`.
- Users are stored in the `users` table and loaded by `service/CustomUserDetailsService.java` (`UserDetailsService`); passwords are hashed with `BCryptPasswordEncoder`.
- Seeded users: `admin` / `admin123` (ADMIN), `user` / `user123` (USER).

## Error handling
`exception/GlobalExceptionHandler.java` (`@RestControllerAdvice`) returns JSON for every error:
```
{"timestamp":"...","status":404,"error":"ვერ მოიძებნა","message":"წიგნი ID-ით 999 ვერ მოიძებნა","path":"/api/books/999"}
```
Covers non-existent id (404), validation errors (400 + `validationErrors`), invalid id type, malformed JSON, unknown sort field, unknown URL, missing parameter, unsupported method (405) / media type (415), too large file (413), conflicting data (409) and any other error (500, details only in the log).
401, 403 and logout responses are produced by `security/SecurityResponseHandler.java` in the same format.

## Localization (i18n)
Languages: **Georgian (`ka`, primary)** and **English (`en`)**. The language is chosen in this order (`i18n/RequestLocaleResolver.java`):
1. `?lang=en` query parameter (also available for every endpoint in Swagger UI)
2. `Accept-Language` header (browsers send it automatically)
3. Georgian, if neither names a supported language

Localized: validation messages, error responses (including 401/403) and status messages (delete, logout).
Texts are in `messages.properties` (Georgian, also the fallback for keys missing elsewhere) and `messages_en.properties`.
To add a language, create e.g. `messages_de.properties` and add `de` to `app.i18n.supported-locales`.
```
curl localhost:8080/api/books/999                               # ქართული
curl "localhost:8080/api/books/999?lang=en"                     # English
curl -H "Accept-Language: en" localhost:8080/api/books/999      # English
```

## Logging
Spring Boot's default SLF4J + Logback, configured in `logback-spring.xml`.

| Output | Content | Rolling policy |
|---|---|---|
| Console | everything (coloured in dev) | - |
| `logs/library-api.log` | everything | daily or 10 MB, 30 days, 500 MB total |
| `logs/library-api-error.log` | `ERROR` only, with stack traces | daily or 10 MB, 90 days, 200 MB total |

Old files are compressed into `logs/archive/`. The folder is set with `logging.file.path`.

| Profile | Application level | Framework level |
|---|---|---|
| `dev` (default) | DEBUG (includes reads) | INFO |
| `prod` | INFO | WARN |

Start with prod: `SPRING_PROFILES_ACTIVE=prod mvn spring-boot:run`

- **CRUD**: created / updated / deleted records (services). **Security**: login success / failure, 401, 403, logout (`security/`). **Exceptions**: client errors as WARN, unexpected errors as ERROR (`GlobalExceptionHandler`).
- Every request has an id (`[e678529b]`), so its security, CRUD and error entries can be connected.
- Application log entries contain ids, usernames and field names, but no passwords, `Authorization` headers, request bodies, query strings or e-mails; client-supplied text is cleaned of line breaks (`LogSanitizer`).

## Swagger
Swagger UI (test all endpoints): http://localhost:8080/swagger-ui.html · OpenAPI JSON: `/v3/api-docs` 
Click **Authorize**, enter `admin` / `admin123`, then protected endpoints can be tested too. Endpoints are described with `@Operation`.


Example data (8 authors, 7 categories, 16 books) is inserted on startup by `config/DataSeeder.java`.

Upload form (enctype="multipart/form-data"): http://localhost:8080/upload.html 
Uploaded files are saved to `./uploads/` and served at `/uploads/{fileName}`; the file name is stored in `books.cover_file_name`.

## Example
```
curl -u admin:admin123 -H "Content-Type: application/json" -d '{"name":"Fantasy"}' localhost:8080/api/categories
curl -u admin:admin123 -H "Content-Type: application/json" -d '{"name":"J. R. R. Tolkien","email":"jrr@example.com","country":"UK"}' localhost:8080/api/authors
curl -u admin:admin123 -H "Content-Type: application/json" -d '{"title":"The Hobbit","isbn":"9780261102217","publishedYear":1937,"price":12.5,"authorId":1,"categoryIds":[1]}' localhost:8080/api/books
curl -u admin:admin123 -F file=@cover.png localhost:8080/api/books/1/cover
```

