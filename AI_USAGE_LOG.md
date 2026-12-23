# AI Usage Log — CampusMarket

**Project:** CampusMarket — Campus Secondhand Book & Item Marketplace  
**Student:** Komil Ibadullayev  
**Tech Stack:** Spring Boot, Vue 3 (Element Plus), MySQL 8  
**Date:** December 2026

## Purpose
This document transparently records how AI tools (Gemini) were used during the design, development, debugging, and documentation of the **CampusMarket** full-stack web application. All generated code, SQL scripts, and documentation were reviewed, tested locally, and adapted by the student.

---

## Summary of AI Assistance

| Stage | Task / Prompt Focus | How AI Was Used | Student Verification & Modifications |
| :--- | :--- | :--- | :--- |
| **1. Architecture & DB Design** | Normalized MySQL schema (`schema.sql`) | Helped structure 6 relational tables (`users`, `categories`, `items`, `favorites`, `comments`, `orders`) with foreign keys and constraints. | Executed in MySQL Workbench; localized all categories and seed item descriptions into English. |
| **2. Backend API (Spring Boot)** | REST Controllers, JPA Entities & Repositories | Generated boilerplate for `AuthController`, `ItemController`, `OrderController`, `AdminController`, `FavoriteController`, `CommentController`, and `FileUploadController`. | Configured `application.properties`, verified API endpoints via browser/Postman, and implemented `@Transactional` order locking logic. |
| **3. Frontend UI (Vue 3 + Element Plus)** | Marketplace interface, modals & Axios client | Assisted in building `App.vue` (hero search, category filters, item cards, Item Detail & Comments modal, My Hub tabs, Admin panel) and `api.js`. | Connected frontend to backend port `8080`, tested all user flows (`bob`, `alice`, `admin`), and refined UI layouts. |
| **4. Debugging & Troubleshooting** | Fixing runtime and compile errors | Diagnosed `SyntaxError` (missing exports in `api.js`), generic return type error in `CommentController.java` (`List>`), `500 No static resource`, and port `8080` conflicts. | Fixed code in VS Code, cleared blocking Java process with `netstat` & `taskkill`, restarted Spring Boot, and verified live functionality. |
| **5. Documentation & Defense** | `README.md`, Presentation & Demo Script | Structured professional project documentation, 8-slide PowerPoint outline (`CampusMarket_Presentation.pptx`), and live demo scenario. | Reviewed accuracy against actual codebase, added local screenshots to slides, and committed final updates to GitHub. |

---

## Key Takeaway
AI served as a pair-programming and documentation assistant to accelerate boilerplate generation and troubleshooting, while all final architectural decisions, database setup, end-to-end testing, bug verification, and project defense preparation were completed by the student.