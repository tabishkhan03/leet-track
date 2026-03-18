# 📊 LeetTrack

> **A self-hosted Java backend that automatically tracks and syncs your LeetCode accepted submissions — so you never lose track of what you've solved.**

---

## 🚩 The Problem It Solves

### The Core Problem
When you grind LeetCode, **you have no personal list of problems to revise.** You solve a problem, you move on — and a week later you can't even remember what it was called. There's no built-in tool that tells you *"here's everything you solved in the past two weeks, go revise it."*

LeetTrack exists to be that tool: it **builds your own private submission history** so you always have a list of problems to go back to.

---

### ⚠️ The Major Drawback (and How We Work Around It)

**The LeetCode GraphQL API only returns your last 20 accepted submissions.** That's it. There is no endpoint to fetch your full history.

This means:
- If you register with LeetTrack **today**, your history will only be captured **from today onwards**.
- Any problems you solved before registering are **not retrievable** through the API — they are lost.

**This is a fundamental API limitation of LeetCode, not a bug in LeetTrack.**

### ✅ How the Scheduler Solves This Going Forward

Since the API only ever returns the last 20 submissions at any moment, the trick is to **poll frequently enough** that you never let new submissions fall off that 20-item window.

LeetTrack runs a **background scheduler that fires every hour** for every registered active user:
1. Fetches their latest 20 accepted submissions from the LeetCode API.
2. Compares each one against the last recorded sync timestamp.
3. Saves only the **new ones** (those submitted after the last sync).
4. Updates the `lastSyncedAt` marker.

As long as you don't solve more than 20 problems in a single hour (very unlikely!), **no submission will ever be missed** after registration.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔐 User Registration | Register any valid LeetCode username — validates it against the LeetCode API |
| 🔄 Auto-Sync | Hourly background scheduler syncs all registered users' new accepted submissions |
| 🖐️ Manual Sync | Trigger an on-demand sync for any user at any time |
| 📋 Dashboard | Paginated view of all your stored submissions, newest first |
| 🗓️ Revision Mode | Filter problems solved between two dates — perfect for spaced repetition |
| 🏥 Health Check | Simple `/health` endpoint to confirm the server is alive |
| 🛡️ Duplicate Guard | Unique index prevents the same solve event from being stored twice |

---

## 🏗️ Architecture Overview

```
                   ┌──────────────────────────────────────────────────┐
                   │                LeetTrack Server                  │
                   │                                                  │
  Client/Postman   │  AppRoutes                                       │
  ────────────►    │  ├─ GET  /health          → HealthController     │
                   │  ├─ POST /users/register  → UserController       │
                   │  ├─ POST /users/sync      → SyncController       │
                   │  ├─ POST /dashboard       → DashboardController  │
                   │  └─ POST /revision        → RevisionController   │
                   │                                                  │
                   │  BaseController (shared response handling)       │
                   │                                                  │
                   │  Controllers → Services → Repositories → MongoDB │
                   │                    ↘                              │
                   │               LeetCodeApiClient                  │
                   │                    ↘                              │
                   │            LeetCode GraphQL API                  │
                   │                                                  │
                   │  Scheduler (every 1 hour)                        │
                   │  └─ Syncs all active users automatically         │
                   └──────────────────────────────────────────────────┘
```

### Dependency Graph

```
UserController       → UserService       → UserRepository
SyncController       → SubmissionService  → SubmissionRepository
DashboardController  → DashboardService   → SubmissionService  → SubmissionRepository
RevisionController   → RevisionService    → SubmissionService  → SubmissionRepository

UserService uses LeetCodeApiClient for username validation
SubmissionService uses LeetCodeApiClient for fetching submissions
Scheduler → UserService + SubmissionService
```

> **Design Principle**: Services depend on other **services**, never on another service's repository directly. All LeetCode API calls go through the shared `LeetCodeApiClient`.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| **Java 21** | Core language |
| **Maven** | Build tool & dependency management |
| **`com.sun.net.httpserver`** | Lightweight built-in HTTP server (no Spring needed!) |
| **MongoDB** (via `mongodb-driver-sync`) | Persistent storage for users and submissions |
| **Jackson** (`jackson-databind`) | JSON serialization/deserialization |
| **dotenv-java** | Load config from `.env` file |
| **LeetCode GraphQL API** | Fetch accepted submissions and validate usernames |

---

## 📁 Project Structure

```
leettrack/
├── .env                          # Your local config (not committed)
├── sample.env                    # Template for environment variables
├── pom.xml                       # Maven build file
└── src/
    └── main/
        └── java/
            └── com/tabish/leettrack/
                ├── Main.java                        # Entry point — DI wiring + server startup
                ├── config/
                │   └── MongoConfig.java             # MongoDB connection setup
                ├── client/
                │   └── LeetCodeApiClient.java       # Shared HTTP client for all LeetCode API calls
                ├── routes/
                │   └── AppRoutes.java               # Maps URL paths to controllers
                ├── controllers/
                │   ├── BaseController.java          # Abstract base with shared response helpers
                │   ├── HealthController.java        # GET /health
                │   ├── UserController.java          # POST /users/register
                │   ├── SyncController.java          # POST /users/sync
                │   ├── DashboardController.java     # POST /dashboard
                │   └── RevisionController.java      # POST /revision
                ├── service/
                │   ├── UserService.java             # User registration + LeetCode validation
                │   ├── SubmissionService.java       # Syncs, stores & queries submissions
                │   ├── DashboardService.java        # Paginated submission retrieval
                │   └── RevisionService.java         # Date-range problem filtering
                ├── repository/
                │   ├── UserRepository.java          # MongoDB CRUD for users
                │   └── SubmissionRepository.java    # MongoDB CRUD + aggregations for submissions
                ├── model/
                │   ├── ApiResponse.java             # Generic response wrapper (status, message, data)
                │   ├── User.java                    # User entity
                │   ├── Submission.java              # Submission entity
                │   └── RegisterStatus.java          # Enum: CREATED | ALREADY_EXISTS | INVALID_USERNAME
                └── scheduler/
                    └── Scheduler.java               # Hourly background sync for all active users
```

---

## ⚙️ Prerequisites

Before running LeetTrack, make sure you have the following installed:

| Tool | Required Version | Check |
|---|---|---|
| **Java JDK** | 21 or higher | `java -version` |
| **Maven** | 3.6 or higher | `mvn -version` |
| **MongoDB** | Any recent version | `mongod --version` |

> **No cloud accounts or API keys needed.** LeetTrack uses the public LeetCode GraphQL endpoint.

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/tabishkhan03/leet-track.git
cd leet-track
```

---

### 2. Configure Environment Variables

Copy the sample environment file and edit it:

```bash
# On Windows (Command Prompt)
copy sample.env .env

# On Windows (PowerShell)
Copy-Item sample.env .env

# On Linux/macOS
cp sample.env .env
```

Now open `.env` and set your values:

```env
MONGO_URI=mongodb://localhost:27017
DB_NAME=leettrack
PORT=8080
```

| Variable | Description | Default |
|---|---|---|
| `MONGO_URI` | MongoDB connection string | `mongodb://localhost:27017` |
| `DB_NAME` | Name of the MongoDB database to use | `leettrack` |
| `PORT` | Port the HTTP server will listen on | `8080` |

> **MongoDB Atlas**: If you want to use a cloud database, replace `MONGO_URI` with your Atlas connection string, e.g.:
> `MONGO_URI=mongodb+srv://user:password@cluster.mongodb.net`

---

### 3. Start MongoDB

Make sure your MongoDB server is running:

```bash
# On Windows (if installed as a service)
net start MongoDB

# On Linux/macOS
sudo systemctl start mongod
# or
mongod --dbpath /your/data/path
```

---

### 4. Build the Project

```bash
mvn clean package -DskipTests
```

This will create a JAR file in the `target/` directory.

---

### 5. Run the Server

```bash
# Using Maven directly
mvn exec:java -Dexec.mainClass="com.tabish.leettrack.Main"

# OR run the built JAR
java -jar target/leettrack-1.0-SNAPSHOT.jar
```

You should see:

```
LeetTrack backend starting...
Scheduler running...
Server running on port: 8080
```

✅ **The server is live at `http://localhost:8080`**

---

## 📡 API Reference

All endpoints accept and return **JSON** using a standardized response format:

```json
{
  "status": "success" | "error",
  "message": "Human-readable message",
  "data": <optional payload>
}
```

---

### 🏥 Health Check

Verify the server is running.

```
GET /health
```

**Response** `200`:
```json
{ "status": "success", "message": "UP" }
```

---

### 👤 Register a User

Register a LeetCode username. This will:
1. Validate the username against the LeetCode API.
2. Save the user to the database.
3. Perform an initial sync of their accepted submissions.

```
POST /users/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "userName": "your_leetcode_username"
}
```

**Responses:**

| Status Code | Response |
|---|---|
| `201` | `{ "status": "success", "message": "User registered" }` |
| `409` | `{ "status": "error", "message": "User already registered" }` |
| `400` | `{ "status": "error", "message": "Invalid LeetCode username" }` |

---

### 🔄 Manual Sync

Manually trigger a sync for a specific user outside of the hourly schedule.

```
POST /users/sync
Content-Type: application/json
```

**Request Body:**
```json
{
  "userName": "your_leetcode_username"
}
```

**Response** `200`:
```json
{ "status": "success", "message": "Manual sync completed" }
```

---

### 📋 Dashboard

Get a paginated list of **all stored submissions** for a user, sorted newest first.

```
POST /dashboard
Content-Type: application/json
```

**Request Body:**
```json
{
  "userName": "your_leetcode_username",
  "page": 1,
  "size": 20
}
```

> `page` defaults to `1` and `size` defaults to `20` if omitted.

**Response** `200`:
```json
{
  "status": "success",
  "message": "Submissions retrieved",
  "data": [
    {
      "id": "...",
      "userName": "your_leetcode_username",
      "title": "Two Sum",
      "titleSlug": "two-sum",
      "timestamp": "2024-01-15T10:30:00.000+00:00",
      "language": "java"
    }
  ]
}
```

---

### 🗓️ Revision

Get **unique problems** solved within a specific date range — ideal for revision and spaced repetition. If you solved the same problem multiple times, it appears only once.

```
POST /revision
Content-Type: application/json
```

**Request Body:**
```json
{
  "userName": "your_leetcode_username",
  "startDate": "2024-01-01",
  "endDate": "2024-01-31",
  "page": 1,
  "size": 20
}
```

> **Date format:** `yyyy-MM-dd`. `page` defaults to `1` and `size` defaults to `20` if omitted.

**Response** `200`: Same structure as `/dashboard` — an `ApiResponse` with a `data` array of unique submissions.

---

## 🔄 How Auto-Sync Works

> **Why is this needed?** The LeetCode GraphQL API (`recentAcSubmissionList`) only returns your **last 20 accepted submissions** at any given time. There is no full-history endpoint. LeetTrack's scheduler is designed to poll frequently enough that new submissions are always captured before they fall off that 20-item window.

When the server starts, a background `ScheduledExecutorService` kicks in and runs **every hour**:

1. Fetches all **active users** via `UserService`.
2. For each user, the `LeetCodeApiClient` sends a GraphQL request to fetch their recent accepted submissions.
3. `SubmissionService` compares each submission's **timestamp** against the user's stored `lastSyncedAt` field.
4. Saves only **new** submissions (those submitted *after* the last sync time) into the `submissions` collection.
5. Updates `lastSyncedAt` to the newest submission's timestamp.
6. Waits **1.5 seconds** between users to respect LeetCode's rate limits.

> ⚡ **On registration**, an immediate sync is also triggered so you capture up to the last 20 accepted submissions right away.

> ⚠️ **Important**: Submissions solved *before* you registered cannot be retrieved — the API doesn't expose them. Register early and keep the server running to build your history over time.

---

## 🗃️ Database Schema

### Collection: `users`

| Field | Type | Description |
|---|---|---|
| `_id` | `String` | LeetCode username (primary key) |
| `isActive` | `Boolean` | Whether auto-sync is enabled for this user |
| `createdAt` | `Date` | When the user was registered |
| `lastSyncedAt` | `Date` | Timestamp of the most recently synced submission |

### Collection: `submissions`

| Field | Type | Description |
|---|---|---|
| `_id` | `ObjectId` | Auto-generated MongoDB ID |
| `userName` | `String` | LeetCode username |
| `title` | `String` | Problem display title (e.g., "Two Sum") |
| `titleSlug` | `String` | URL-safe problem identifier (e.g., "two-sum") |
| `timestamp` | `Date` | When the problem was accepted |
| `language` | `String` | Programming language used (e.g., "java", "python3") |

**Indexes:**
- **Unique index** on `(userName, titleSlug, timestamp)` — prevents duplicate solve events.
- **Compound index** on `(userName, timestamp)` — speeds up revision date-range queries.

---

## 🧪 Testing the API with Postman / curl

### Register a user:
```bash
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{"userName": "neal_wu"}'
```

### Trigger a manual sync:
```bash
curl -X POST http://localhost:8080/users/sync \
  -H "Content-Type: application/json" \
  -d '{"userName": "neal_wu"}'
```

### View dashboard (page 1, 10 items):
```bash
curl -X POST http://localhost:8080/dashboard \
  -H "Content-Type: application/json" \
  -d '{"userName": "neal_wu", "page": 1, "size": 10}'
```

### Revision for January 2024:
```bash
curl -X POST http://localhost:8080/revision \
  -H "Content-Type: application/json" \
  -d '{"userName": "neal_wu", "startDate": "2024-01-01", "endDate": "2024-01-31", "page": 1, "size": 50}'
```

---

## 🐛 Troubleshooting

| Problem | Solution |
|---|---|
| `PORT is not configured` | Make sure `.env` file exists in the project root with `PORT=8080` |
| `MONGO_URI is not configured` | Check `.env` has a valid `MONGO_URI` |
| `User not registered` | You must call `/users/register` before using `/dashboard` or `/revision` |
| `Invalid LeetCode username` | Double-check the username exists on leetcode.com |
| Server won't start | Make sure MongoDB is running and Java 21+ is installed |
| No submissions appearing | LeetCode only stores recent accepted submissions; sync right after solving |

---

## 🤝 Contributing

Contributions are welcome! Feel free to open an issue or submit a pull request for:
- Bug fixes
- New features (e.g., statistics endpoint, difficulty tracking)
- Tests
- Documentation improvements

---

## 📄 License

This project is open-source. Feel free to use, modify, and distribute it.

---

<div align="center">
  <strong>Built with ❤️ for LeetCode grinders who want to take control of their practice data.</strong>
</div>
