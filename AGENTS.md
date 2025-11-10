# Repository Guidelines

## Project Structure & Module Organization
- Source: `src/main/java/com/storeworks/mpos/licenseserver` (packages: `controller`, `service`, `repository`, `entity`, `dto`, `config`, `exception`, `initializer`).
- Config: `src/main/resources` (`application.yml`, `application-*.yml`).
- Tests: `src/test/java/com/storeworks/mpos/licenseserver`.
- Runtime artifacts (ignored): `keys/`, `data/`, `logs/`.
- Typical class naming: `CustomerController`, `LicenseGeneratorService`, `CustomerRepository`, `Customer` (entity), `LicenseRequest` (DTO).

## Build, Test, and Development Commands
- Run (dev): `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`
- Build JAR: `./mvnw clean package` → `target/license-server-0.0.1-SNAPSHOT.jar`
- Run JAR (prod): `java -jar target/license-server-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`
- Tests: `./mvnw test` (JUnit 5). Single test: `./mvnw -Dtest=LicenseServerApplicationTests test`
- Env: set `LICENSE_KEY_PASSWORD` before running.

## Coding Style & Naming Conventions
- Java 17, Spring Boot 3. Use Lombok for boilerplate (`@Getter`, `@Builder`, etc.).
- Indentation: 4 spaces; UTF-8; Unix line endings.
- Packages lower_snakecase; classes `PascalCase`; methods/fields `camelCase`; constants `UPPER_SNAKE_CASE`.
- Suffixes: `*Controller`, `*Service`, `*Repository`, `*Response`/`*Request` (DTOs).
- Place HTTP endpoints under `/api/...`; use DTOs at boundaries; annotate service transactions as needed with `@Transactional`.

## Testing Guidelines
- Framework: Spring Boot Starter Test (JUnit 5, AssertJ), H2 for persistence.
- Location: mirror package under `src/test/java`; filenames end with `*Tests.java` (e.g., `CustomerServiceTests.java`).
- Prefer unit tests for services; `@WebMvcTest` for controller slices; `@SpringBootTest` for integration.
- Run locally: `./mvnw test`; aim for meaningful coverage of service and controller logic.

## Commit & Pull Request Guidelines
- History shows no strict convention; prefer Conventional Commits (`feat:`, `fix:`, `docs:`). Example: `feat(license): add RSA key rotation`.
- PRs must include: clear description, rationale, linked issue, test coverage notes, and any config changes (e.g., profiles, env vars). Include example curl for API changes.
- Do not commit secrets or generated artifacts (`keys/`, `data/`, `logs/`). Keep changes focused and small; ensure `./mvnw clean package && ./mvnw test` passes.

## Security & Configuration Tips
- Keep `LICENSE_KEY_PASSWORD` in env, not in code. Rotate keys safely; never commit `keys/private_key.*`.
- Use `application-prod.yml` for production paths and stricter logging; verify H2 usage only for local/dev.
