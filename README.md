# DevConnect – Lab 01 (Group C)

Spring Boot REST API with two modules: **Developer** and **Project**.
Layers: `controller` → `service` (+ `mapper`) → `repository` (Spring Data JPA / PostgreSQL).
Controllers only accept and return **DTOs**; entities never cross the API boundary.

- **Group:** C (starter: `DevConnectGroupC`)
- **Student:** <your name>

## Setup

1. Install Java 17+ and PostgreSQL.
2. Create the database and user (names match the defaults in `application.properties`):
   ```sql
   CREATE DATABASE devconnectc;
   CREATE USER devconnect_c WITH PASSWORD 'choose-a-password';
   GRANT ALL PRIVILEGES ON DATABASE devconnectc TO devconnect_c;
   -- PostgreSQL 15+: also run this while connected to devconnectc
   GRANT ALL ON SCHEMA public TO devconnect_c;
   ```
3. The password is **not** in the repo. Set it as an environment variable (optionally `DB_URL`, `DB_USERNAME` too):
   - Windows PowerShell: `$env:DB_PASSWORD="choose-a-password"`
   - macOS/Linux: `export DB_PASSWORD=choose-a-password`
4. Run: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Tables are created automatically (`ddl-auto=update`).
5. Check: `GET http://localhost:8080/health`

> If startup fails because of old tables from an earlier run of the starter (e.g. a wrong `project_members` table), drop and recreate the `devconnectc` database.

## Endpoints

Base path: `/api/v1`

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/developers` | Create developer | 201 |
| GET | `/developers` | List all | 200 |
| GET | `/developers/{id}` | Get by id | 200 / 404 |
| PUT | `/developers/{id}` | Full update | 200 / 404 / 409 |
| PATCH | `/developers/{id}` | Partial update | 200 / 404 / 409 |
| GET | `/developers/search?skill=` | Search by skill | 200 |
| POST | `/projects` | Create project | 201 |
| GET | `/projects` | List all | 200 |
| GET | `/projects/{projectId}` | Get by id | 200 / 404 |
| PUT | `/projects/{projectId}` | Full update | 200 / 404 / 409 |
| PATCH | `/projects/{projectId}` | Partial update | 200 / 404 / 409 |
| GET | `/projects/search?skill=` | Search by skill | 200 |
| GET | `/projects/developer/{developerId}` | Projects owned or joined by a developer | 200 / 404 |

Status rules: unknown id → **404**; duplicate (see below) → **409**; empty list/search result → **200 with `[]`**;
invalid body (Bean Validation, bonus) → **400**.

Duplicate rules: developer `email` (case-insensitive) and `phoneNumber` must be unique; one owner cannot have two projects with the same title; a developer cannot be listed twice as a member of the same project.

## Request / response fields

### Developer
- **Create (POST)** and **Replace (PUT)** – `name`*, `email`*, `phoneNumber`*, `bio`*, `yearsOfExperience`* (0–60), `city`, `githubUrl`, `linkedInUrl`, `skills` (list of skill names). `*` = required.
- **Patch (PATCH)** – same fields, all optional.
- **Response** – `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (names), `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

### Project
- **Create (POST)** – `projectTitle`*, `projectDescription`*, `ownerId`* (developer id), `skills` (list of strings), `techStack` (list of technology names), `gitHubUrl`, `members` (list of `{developerId, role}`, role = `ADMIN|MENTOR|MEMBER`, default `MEMBER`).
- **Replace (PUT)** – `projectTitle`*, `projectDescription`*, `ownerId`*, `skills`, `techStack`, `gitHubUrl`.
- **Patch (PATCH)** – same fields as PUT, all optional.
- **Response** – `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `gitHubUrl`, `owner {id, name}`, `members [{developerId, developerName, role, joinedAt}]`, `createdAt`.

`id`, `projectId`, `createdAt`, `updatedAt` and `joinedAt` are always set by the server and ignored if sent.

## PUT vs PATCH behaviour

- **PUT** replaces every permitted field. Optional fields that are omitted or `null` are **cleared**; `skills` omitted → no skills. `id`/`createdAt` are preserved.
- **PATCH** changes only the fields that are sent. **An omitted field and an explicit `null` are treated the same: the field stays unchanged** (so a value cannot be cleared through PATCH). For lists (`skills`, `techStack`): `[]` clears the list, a non-empty list replaces it, omitted/`null` leaves it unchanged.
- Project members are set only when the project is created; PUT/PATCH on a project do not change members.

## Design notes

- Skill names in DTOs are resolved to `Skill` rows through `SkillRepository` (existing skill reused case-insensitively, new one created).
- Developer skill search → JPQL `JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)` with `DISTINCT`.
- Project skill search → JPQL over `skills` and `techStack` with `DISTINCT`.
- Projects by developer → JPQL on owner OR member relationship with `DISTINCT`.
- Fixes made to the starter: `Developer.setSkills/addSkills` (inverted null check), `Skill` getters/setters, `Project.memberIds` collection table renamed to `project_member_ids` (it clashed with the `ProjectMember` table), DB password moved out of `application.properties`.

## Checks performed

Import `postman/DevConnect-GroupC.postman_collection.json` into Postman and run the requests in order
(it stores the created ids in collection variables). Tick each item after you have run it:

- [ ] Create developer, get it by id, list developers
- [ ] PUT developer; PATCH developer – untouched fields unchanged; PATCH with explicit `null` leaves the field unchanged
- [ ] Developer skill search – matching and non-matching
- [ ] Unknown developer id → 404; duplicate email/phone → 409
- [ ] Create project (with owner and a member), get, list, PUT, PATCH
- [ ] Project skill search – matching and non-matching
- [ ] Projects by developer id (as owner and as member); unknown developer → 404; duplicate title → 409
- [ ] Data is still present after restarting the application
- [ ] Responses contain only DTO fields (no recursive/nested entities)

## Incomplete work / known limitations

- (Write anything you did not finish here, or "None".)
