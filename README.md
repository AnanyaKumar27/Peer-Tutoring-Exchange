# Peer Tutoring Exchange (Lab 02)

Spring Boot REST API for tutor profiles and tutoring listings. Entities are persisted with Spring Data JPA and H2; endpoints accept request DTOs and return response DTOs.

## Run

Requires Java 25 and Maven (or use the included wrapper):

```powershell
.\mvnw.cmd spring-boot:run
```

The file based H2 database is created at `./data/peer-tutoring-exchange` and survives restarts. The H2 console is at `http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:file:./data/peer-tutoring-exchange;WRITE_DELAY=0`, username `sa`, blank password.

## API examples

Create a tutor (`201 Created`):

```http
POST /api/profiles
Content-Type: application/json

{"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","tags":["java"]}
```

Create their listing, replacing `1` with the returned profile ID:

```http
POST /api/listings
Content-Type: application/json

{"title":"Java collections practice","description":"Beginner exercises on lists and maps","tags":["collections"],"ownerId":1}
```

| Purpose | Profile endpoint | Listing endpoint |
| --- | --- | --- |
| Create | `POST /api/profiles` | `POST /api/listings` |
| List | `GET /api/profiles` | `GET /api/listings` |
| Retrieve | `GET /api/profiles/{id}` | `GET /api/listings/{id}` |
| Replace all editable fields | `PUT /api/profiles/{id}` | `PUT /api/listings/{id}` |
| Patch supplied fields | `PATCH /api/profiles/{id}` | `PATCH /api/listings/{id}` |
| Search exact tag, case insensitive | `GET /api/profiles/search?tag=JAVA` | `GET /api/listings/search?tag=COLLECTIONS` |
| Owner lookup | N/A | `GET /api/listings/by-owner/{ownerId}` |

PUT bodies have the same fields as the corresponding create body. PATCH accepts any subset; omitted properties and explicit JSON `null` are ignored, preserving existing values. To clear a tag set, send an empty list (this is allowed by PATCH). Tags are matched as complete values, case insensitively. No-match list/search responses are empty arrays. Success status is 200 for reads and updates. Invalid input returns 400, missing profile/listing/owner returns 404, and duplicate contact email returns 409.

## DTO and persistence decisions

Profile DTOs contain `name`, `email`, `bio`, and `tags`. Listing DTOs contain `title`, `description`, `tags`, and `ownerId`; responses expose the owner ID without serializing JPA entities. Tags are persisted as element collections. A listing has a required many-to-one relationship to `TutorProfile`. Profile email is unique and normalized to lowercase on writes. PATCH null is treated as absent because ordinary Jackson records do not preserve whether a property was omitted or explicitly null.

## Verification checklist

Run the automated API checks with `.\mvnw.cmd verify`. They use an isolated in-memory H2 database and exercise both modules' create, list, retrieve, replace, patch, search, owner lookup, validation, and error responses. File database restart persistence is configured separately and should be checked with the manual restart step below.

- [ ] Create Asha Rao and a Java collections listing; record returned IDs.
- [ ] List and retrieve both records; check responses contain DTO fields only.
- [ ] Replace each resource with PUT, then patch one field and verify other fields remain intact.
- [ ] Search tags with mixed case and with a nonexistent tag; expect a match and `[]`.
- [ ] Try malformed/blank required input (400), an unknown record and owner (404), and a duplicate email (409).
- [ ] Restart the application and retrieve the created IDs to confirm persistence.
- [ ] Check the instructor's GitHub access, push the final commit, and submit the full name, SST email, roll number, repository URL, and commit hash using the course form.

The API verification checklist is provided; run it against your local app before submission. No credentials or personal submission details are included in this repository.
