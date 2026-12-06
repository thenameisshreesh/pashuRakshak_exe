# PashuRakshak Goshala Backend

Spring Boot 3 (Java 17, Maven) API for the PashuRakshak officer app: goshalas, cows with RFID tag IDs, and raid verification logs.

## Environment variables (Railway)
| Variable | Description |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://<supabase-pooler-host>:6543/postgres?sslmode=require&prepareThreshold=0` |
| `DATABASE_USERNAME` | `postgres.<project-ref>` |
| `DATABASE_PASSWORD` | Supabase DB password |
| `SUPABASE_URL` | `https://<project-ref>.supabase.co` |
| `SUPABASE_SERVICE_KEY` | service-role key (for photo upload) |
| `SUPABASE_BUCKET` | public bucket, default `goshala-photos` |
| `PORT` | provided by Railway |

Without `DATABASE_URL` it runs on in-memory H2 (local testing). Tables are auto-created (`ddl-auto=update`); `supabase_schema.sql` is optional.

## API (`/api`)
- `GET /health`
- `GET /goshalas`, `GET /goshalas/{code}`, `POST /goshalas` (multipart: `name`, `declaredCowCount`, `image`)
- `GET /goshalas/{code}/next-tag-id`, `POST /goshalas/{code}/cows`
- `GET /verify/tag/{tagId}?goshalaCode=` → `VALID | FOREIGN | UNKNOWN`
- `POST /verifications`, `GET /verifications?goshalaCode=`

## Run
```
mvn spring-boot:run
mvn test
```
