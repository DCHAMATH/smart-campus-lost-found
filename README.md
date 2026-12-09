# Smart Campus Lost & Found Management System

A web platform where students and staff report lost or found items, search and filter reports, get
**automatic match suggestions**, track the status (**Lost / Found → Matched → Returned**), and where
administrators verify reports and manage users.

**Team:** Canistan Raj Kumar (Frontend & UI) · Michelle Noel Perera (Backend & REST API) ·
Sahan Sepala (Database & Authentication) · Chamath Maleesha (Testing, Admin Panel & Deployment)

---

## 1. Architecture

```
 Browser (React SPA)
      │  HTTPS + JSON, header "Authorization: Bearer <JWT>"
      ▼
 nginx (serves React build, forwards /api → backend)
      │
      ▼
 Spring Boot REST API  ──── Cloudinary (item photos)
 Controller → Service → Repository (Spring Data JPA / Hibernate)
      │
      ▼
 MySQL 8 (tables: users, items)
```

| Layer | Technology |
|---|---|
| Frontend | React 19, React Router, Vite, HTML5, CSS3, JavaScript (fetch API) |
| Backend | Java 17+, Spring Boot 3.5, Spring Web, Spring Security, Spring Data JPA, Bean Validation |
| Auth | JWT (jjwt library), BCrypt password hashing, roles USER / ADMIN |
| Database | MySQL 8 (H2 optional for quick tests) |
| Images | Cloudinary (falls back to local `uploads/` folder in development) |
| DevOps | GitHub, Docker, Docker Compose, nginx, cloud VM |

## 2. Project structure (and who owns what)

```
smart-campus-lost-found/
├── frontend/                         ← Canistan (UI) + Chamath (admin page)
│   ├── src/api/client.js             all REST calls + JWT header
│   ├── src/context/AuthContext.jsx   logged-in user, login/logout
│   ├── src/pages/                    Home, Browse, ItemDetail, ReportItem, MyReports, Login, Register, Admin
│   ├── src/components/               Navbar, ItemCard, Badges, ProtectedRoute, Spinner
│   ├── src/index.css                 all styles (CSS3)
│   ├── nginx.conf, Dockerfile        production web server
├── backend/                          ← Michelle (API) + Sahan (DB/auth) + Chamath (admin/tests)
│   ├── controller/                   AuthController, ItemController, UploadController, AdminController, HealthController
│   ├── service/                      ItemService, MatchingService, AuthService, AdminService, ImageStorageService
│   ├── repository/                   ItemRepository (search query), UserRepository
│   ├── model/                        User, Item (JPA entities) + enums
│   ├── dto/                          request/response records
│   ├── security/                     JwtService, JwtAuthFilter
│   ├── config/                       SecurityConfig, WebConfig, DataSeeder
│   ├── exception/                    ApiException, GlobalExceptionHandler
│   ├── src/test/                     MatchingServiceTest, JwtServiceTest
│   └── api-tests.http                ready-made API requests for the demo
├── database/                         ← Sahan
│   ├── schema.sql                    tables, keys, indexes
│   └── demo-queries.sql              JOIN / GROUP BY queries for the demo
├── docker-compose.yml                ← Chamath: whole system in one command
└── .env.example                      secrets template (copy to .env)
```

## 3. Run it on your laptop

### Option A — everything with Docker (simplest)
Requirements: [Docker Desktop](https://www.docker.com/products/docker-desktop/).
```bash
cp .env.example .env          # Windows: copy .env.example .env
docker compose up -d --build  # first build takes a few minutes
```
Open **http://localhost**. Stop with `docker compose down` (add `-v` to also delete the database).

### Option B — run each part separately (best for coding and live changes)
Requirements: JDK 17 or newer, Maven (or IntelliJ IDEA, which includes it), Node.js 22 LTS (or 20.19+), MySQL 8.

1. **Database:** start MySQL. The backend expects user `root` / password `root` on `localhost:3306` and creates
   the `lostfound` database itself. Different password? Set the environment variable `DB_PASSWORD`.
   *No MySQL installed?* Use the H2 profile in step 2 instead.
2. **Backend** (port 8080):
   ```bash
   cd backend
   mvn spring-boot:run
   # without MySQL:  mvn spring-boot:run -Dspring-boot.run.profiles=h2
   ```
   In IntelliJ: open the `backend` folder → run `LostFoundApplication`.
   Check: http://localhost:8080/api/health
3. **Frontend** (port 5173):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Open **http://localhost:5173**. Vite forwards `/api` calls to port 8080 (see `vite.config.js`).

### Demo accounts (created automatically on first start)
| Role | Email | Password |
|---|---|---|
| Admin | admin@campus.lv | Admin@123 |
| Student | anna@campus.lv | Student@123 |
| Student | janis@campus.lv | Student@123 |

Change the admin password with `ADMIN_PASSWORD` before deploying, and set `SEED_DEMO_DATA=false` if you do not want demo data.

## 4. REST API

| Method | URL | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | public | create account → `{token, user}` |
| POST | `/api/auth/login` | public | log in → `{token, user}` |
| GET | `/api/auth/me` | login | current user |
| GET | `/api/items?type=&category=&status=&q=&location=&from=&to=` | public | search & filter verified items |
| GET | `/api/items/{id}` | public* | item details (*unverified: owner/admin only) |
| GET | `/api/items/{id}/matches` | public* | suggested matches with score & reasons |
| GET | `/api/items/mine` | login | my reports |
| POST | `/api/items` | login | create report (waits for admin verification) |
| PUT | `/api/items/{id}` | owner/admin | edit report |
| DELETE | `/api/items/{id}` | owner/admin | delete report |
| PATCH | `/api/items/{id}/status` | owner/admin | `{"status":"RETURNED"}` or reopen |
| POST | `/api/items/{id}/match/{otherId}` | owner/admin | confirm a lost↔found match |
| POST | `/api/uploads/image` | login | multipart photo upload → `{url}` |
| GET | `/api/admin/stats` | admin | dashboard numbers |
| GET | `/api/admin/items?verified=false` | admin | reports waiting for review |
| PATCH | `/api/admin/items/{id}/verify` | admin | approve report |
| PATCH | `/api/admin/items/{id}/status` | admin | change status |
| DELETE | `/api/admin/items/{id}` | admin | remove inappropriate report |
| GET | `/api/admin/users` | admin | list users |
| PATCH | `/api/admin/users/{id}/enabled` | admin | `{"enabled":false}` blocks a user |
| GET | `/api/health` | public | deployment check |

Errors always look like `{"error": "message"}` with the right HTTP status (400, 401, 403, 404, 409, 413).

## 5. Deploy to the cloud

### Option 1 (recommended): one cloud VM + Docker Compose
Works on Azure (free $100 credit with *Azure for Students*), AWS, Google Cloud, DigitalOcean, Hetzner…

1. Create an **Ubuntu 24.04** VM with **at least 2 GB RAM** (Azure: size B2s or B1ms). Allow inbound **port 80** (HTTP) and 22 (SSH).
2. Connect and install Docker:
   ```bash
   ssh azureuser@<PUBLIC-IP>
   curl -fsSL https://get.docker.com | sudo sh
   sudo usermod -aG docker $USER && exit      # log in again after this
   ```
3. Get the code and configure secrets:
   ```bash
   git clone https://github.com/<your-team>/smart-campus-lost-found.git
   cd smart-campus-lost-found
   cp .env.example .env && nano .env          # set passwords, JWT_SECRET, CLOUDINARY_URL
   docker compose up -d --build
   ```
4. Open `http://<PUBLIC-IP>`. Check `http://<PUBLIC-IP>/api/health`.
5. Update after a `git push`: `git pull && docker compose up -d --build`. Logs: `docker compose logs -f backend`.

Tip: stop (deallocate) the VM when you do not need it, so the student credit lasts longer.

### Option 2 ($0): Render + TiDB Cloud (MySQL-compatible) + Cloudinary
1. **Database:** create a free *TiDB Cloud Starter* cluster → "Connect" → choose Java/JDBC. Create the database
   `lostfound` in its SQL editor. You get a host (port 4000), user and password.
2. **Backend:** Render → New → *Web Service* → connect the GitHub repo → Root directory `backend`, runtime **Docker**.
   Environment variables:
   `DB_URL=jdbc:mysql://<host>:4000/lostfound?sslMode=VERIFY_IDENTITY`, `DB_USERNAME`, `DB_PASSWORD`,
   `JWT_SECRET`, `CLOUDINARY_URL`, `ADMIN_PASSWORD`, `CORS_ORIGINS=https://<your-frontend>.onrender.com`.
3. **Frontend:** Render → New → *Static Site* → root directory `frontend`, build command `npm install && npm run build`,
   publish directory `dist`, environment variable `VITE_API_URL=https://<your-backend>.onrender.com`.
   Add a rewrite rule `/*` → `/index.html`.
4. Free Render services sleep after 15 minutes without traffic and need about a minute to wake up —
   **open the site 2–3 minutes before the presentation.**

### Cloudinary (image hosting)
Sign up at cloudinary.com (free plan) → Dashboard → copy the **API environment variable**
(`cloudinary://<key>:<secret>@<cloud-name>`) into `CLOUDINARY_URL`. `/api/health` then shows `"imageStorage": "cloudinary"`.

## 6. Tests
```bash
cd backend
mvn test
```
`MatchingServiceTest` checks the matching score rules; `JwtServiceTest` checks that forged or broken tokens are rejected.
`backend/api-tests.http` contains ready-to-run API requests (IntelliJ HTTP Client / VS Code REST Client).

## 7. Troubleshooting
| Problem | Fix |
|---|---|
| `Communications link failure` at backend start | MySQL is not running, or wrong `DB_URL`/`DB_PASSWORD` |
| `Access denied for user 'root'` | set `DB_PASSWORD` to your MySQL password |
| Frontend shows "Request failed (500)" / network error | backend not running on 8080 |
| CORS error in the browser console | add the frontend URL to `CORS_ORIGINS` |
| `WeakKeyException` | `JWT_SECRET` must be at least 32 characters |
| Port 80 already in use (Docker) | change `"80:80"` to `"8081:80"` in docker-compose.yml |
