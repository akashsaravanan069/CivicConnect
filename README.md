# CivicConnect — Smart Citizen Services & Grievance Management Platform

A full-stack civic-tech platform where citizens register public-service
complaints (roads, water, street lights, waste, drainage), track their
status with a tracking ID, and municipal staff manage and resolve them
from an admin dashboard.

## Modules
1. **Citizen module** — register, login, raise complaint with category,
   location and description, track status by tracking ID, view history.
2. **Admin module** — view all complaints, filter by category/status/area,
   assign priority, update status (Open → In Progress → Resolved),
   add resolution remarks.
3. **Notification module** — status-change updates recorded per complaint
   so citizens can see the full progress timeline.
4. **Reports module** — category-wise and status-wise complaint counts
   for municipal review.

## Tech stack
- Backend: Java (OOP, layered architecture: Model → DAO → Service → API)
- API: Java HttpServer REST endpoints returning JSON
- Database: SQL with JDBC (PreparedStatement, transactions)
- Frontend: HTML, CSS, JavaScript (fetch API)

## Database design
- `users` (citizens and admins, role-based)
- `complaints` (category, description, location, priority, status,
  tracking_id, created_at, resolved_at)
- `complaint_updates` (status timeline with remarks)
- `categories` (Road, Water Supply, Street Light, Waste Management, Drainage)

## How to run
1. Create the database with `schema.sql` in MySQL.
2. Update DB credentials in `src/DbConnection.java`.
3. Compile: `javac -d out src/*.java`
4. Run: `java -cp out CivicConnectServer`
5. Open `frontend/index.html` in a browser.
