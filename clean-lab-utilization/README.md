# 🖥️ Lab Utilization System

A full-stack Java Spring Boot + HTML/JS application for managing lab computer usage, tracking login/logout times, and enforcing user registration.

---

## 📁 Project Structure

```
lab-utilization/
├── backend/                          ← Spring Boot (Java 17)
│   ├── pom.xml
│   └── src/main/java/com/lab/
│       ├── LabUtilizationApplication.java
│       ├── model/
│       │   ├── LabSystem.java        ← PC entity (systemNumber, IP, status)
│       │   └── LabRecord.java        ← Session log (user, times, duration)
│       ├── repository/
│       │   ├── LabSystemRepository.java
│       │   └── LabRecordRepository.java
│       ├── service/
│       │   ├── LabSystemService.java
│       │   └── LabRecordService.java
│       └── controller/
│           ├── LabSystemController.java   ← /api/systems
│           └── LabRecordController.java   ← /api/records
│
└── frontend/
    ├── dashboard.html                ← Admin dashboard (3 modules)
    └── user-form.html                ← User login form (sent to each PC)
```

---

## ⚙️ Backend Setup
### Prerequisites
- Java 17+
- Maven 3.8+
### Run (Development with H2 in-memory DB)
```bash
cd backend
mvn spring-boot:run
```
Server starts at: `http://localhost:8080`
H2 Console: `http://localhost:8080/h2-console` (url: `jdbc:h2:mem:labdb`)
### Switch to MySQL (Production)
In `src/main/resources/application.properties`, comment out H2 lines and uncomment MySQL lines:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/lab_utilization
spring.datasource.username=root
spring.datasource.password=yourpassword
```
Create the database:
```sql
CREATE DATABASE lab_utilization;
```
---
## 🎨 Frontend Setup
### Admin Dashboard
Open `frontend/dashboard.html` in a browser.
**Modules:**
1. **Overview** — Stats (total systems, active, sessions, records), live active sessions
2. **Add Lab System** — Register PCs by system number + IP address (single or bulk CSV)
3. **Registered Systems** — View/edit/delete all lab PCs with status toggle
4. **Lab Records** — Full session history with login time, logout time, duration
5. **Calendar View** — Browse past lab records by clicking a date
### User Form (Sent to each PC)
Open `frontend/user-form.html` on each lab computer.
Pass system info via URL parameters:
```
user-form.html?systemId=1&systemNumber=SYS-001&ip=192.168.1.101
```
**User Form Features:**
- Name, Roll Number, Department, Purpose fields (all mandatory)
- If form is closed/minimized WITHOUT submitting → shutdown countdown (10 seconds)
- On submit → session starts, login time recorded in backend
- Live session timer shows elapsed time
- "End Session" button records logout time and calculates duration
- Data appears in admin dashboard → Lab Records module
---
## 🔌 REST API Reference
### Systems
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/systems` | Register new system |
| GET    | `/api/systems` | Get all systems |
| GET    | `/api/systems/{id}` | Get system by ID |
| GET    | `/api/systems/ip/{ip}` | Get system by IP |
| GET    | `/api/systems/active` | Get active systems |
| PUT    | `/api/systems/{id}/status?status=ACTIVE` | Update status |
| DELETE | `/api/systems/{id}` | Delete system |
| GET    | `/api/systems/stats` | Stats count |
### Records
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/records/start` | Start session (user form submit) |
| POST   | `/api/records/end/{systemId}` | End session (logout) |
| POST   | `/api/records/end/{systemId}?forceClose=true` | Force close (shutdown) |
| GET    | `/api/records` | All records |
| GET    | `/api/records/active` | Active sessions only |
| GET    | `/api/records/date?date=2025-01-15T00:00:00` | Records by date |
| GET    | `/api/records/range?start=...&end=...` | Records by date range |
| GET    | `/api/records/system/{systemId}` | Records by system |
| GET    | `/api/records/stats` | Session stats |
### Start Session Request Body
```json
{
  "systemId": 1,
  "userName": "Raj Kumar",
  "rollNumber": "21CS101",
  "department": "Computer Science and Engineering",
  "purpose": "Lab Practical"
}
```
---
## 🚀 Deployment Flow
1. **Admin**: Registers lab PCs in dashboard (Add Lab System)
2. **Each PC startup**: Opens `user-form.html?systemId=X&systemNumber=SYS-00X&ip=192.168.1.10X`
   - This can be set as a startup script or browser homepage
3. **User**: Fills the form → session starts → can use the system
4. **If user closes form without filling** → 10-second countdown → system shutdown command
5. **Admin**: Views all records in Lab Records / Calendar modules
---
## 🔧 Real Shutdown Integration (Linux)
To trigger actual system shutdown, create a small local agent on each PC:
```bash
# local-agent.sh (runs as root)
curl http://localhost:8080/api/records/end/${SYSTEM_ID}?forceClose=true
shutdown -h now
```
Call this from the frontend using a local REST endpoint on the PC.
---
## 🏗️ Tech Stack
- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA, H2/MySQL
- **Frontend**: Pure HTML5, CSS3, Vanilla JavaScript
- **Fonts**: Syne + Space Mono (Google Fonts)
- **Database**: H2 (dev) / MySQL (prod)
