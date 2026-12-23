# 🛒 CampusMarket — Campus Secondhand Book & Item Marketplace

A full-stack web application designed for university students to buy and sell secondhand textbooks, electronics, and dorm essentials safely within their campus community. Built with a layered **Spring Boot** REST API backend, a **Vue 3 + Element Plus** frontend, and a **MySQL** relational database.

---

## ✨ Key Features

- **User Authentication & Roles:** Registration and login supporting two roles: `USER` (students) and `ADMIN` (moderators).
- **Marketplace Feed & Search:** Browse approved listings (`ON_SALE`), filter by category (`Textbooks & Books`, `Electronics`, `Sports & Leisure`, `Dorm Essentials`, `Other`), and search by title or description in real time.
- **Listing Management & Image Upload:** Students can publish new items with condition tags (`NEW`, `LIKE_NEW`, `GOOD`, `FAIR`) and upload product images directly to the server.
- **Admin Moderation Dashboard:** All newly submitted listings start in `PENDING_REVIEW` status. Admins can approve items to go live or reject them with a custom reason.
- **Transactional Order System & Item Locking:** Simulated checkout flow using Spring `@Transactional` logic. Placing an order automatically locks the item (`ON_SALE` → `LOCKED`) to prevent double-booking. Cancelling restores availability, and completing marks the item as `SOLD`.
- **Favorites (Bookmarks):** Users can save or remove favorite items with a single click and manage them from their personal hub.
- **Q&A Comment System:** Interactive product detail modal allowing students to ask questions and leave comments on any listing.
- **My Hub (Personal Dashboard):** Unified view for tracking Purchases, Sales, My Listings (with `Unpublish` action), and Favorites.

---

## 🏗️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java, Spring Boot, Spring Data JPA, RESTful API, Maven |
| **Frontend** | Vue 3 (Composition API), Vite, Element Plus, Axios |
| **Database** | MySQL 8 |
| **Version Control** | Git & GitHub |

---

## 📂 Project Structure

```text
campus-marketplace/
├── backend/                  # Spring Boot REST API
│   └── src/main/java/com/campus/marketplace/
│       ├── config/           # CORS & static resource configuration
│       ├── controller/       # REST Controllers (Auth, Items, Orders, Admin, Favorites, Comments, Files)
│       ├── entity/           # JPA Entities mapped to MySQL tables
│       ├── exception/        # Global Exception Handler
│       └── repository/       # Spring Data JPA Repositories
├── frontend/                 # Vue 3 + Element Plus SPA
│   └── src/
│       ├── api.js            # Centralized Axios API client
│       └── App.vue           # Main marketplace interface & modals
├── sql/
│   └── schema.sql            # Full database schema & English seed data
└── README.md
```

---

## 🗄️ Database Schema

The MySQL database (`campus_marketplace`) consists of 6 normalized relational tables:
- `users` — Accounts, roles (`USER`, `ADMIN`), contact info, and status.
- `categories` — Product categories with display order.
- `items` — Listings with seller reference, category, price, condition, image URLs (JSON), moderation status, and rejection reason.
- `favorites` — Unique user-to-item bookmark pairs.
- `comments` — Item-level Q&A comments linked to users and items.
- `orders` — Order numbers, price snapshots, buyer/seller references, meetup notes, and order lifecycle statuses.

---

## 🚀 How to Run Locally

### 1. Database Setup
1. Open **MySQL Workbench**.
2. Execute the script located at `sql/schema.sql`. This creates the `campus_marketplace` database, all tables, and sample data.

### 2. Backend Setup (Port `8080`)
1. Open `backend/src/main/resources/application.properties` and verify your MySQL username and password.
2. Run `MarketplaceApplication.java` from your IDE (or execute `mvn spring-boot:run` inside `backend/`).
3. Verify the API is running by visiting `http://localhost:8080/api/items`.

### 3. Frontend Setup (Port `5173`)
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

---

## 🔑 Demo Accounts

| Role | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `123456` |
| **Seller** | `alice` | `123456` |
| **Buyer** | `bob` | `123456` |