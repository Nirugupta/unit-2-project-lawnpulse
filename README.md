<div align="center">

<img src="./docs/banner.png" alt="LawnPulse Banner" width="100%" />

# LawnPulse: Full-Stack Lawn & Garden Management Application

![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![React Router](https://img.shields.io/badge/React_Router-CA4245?style=for-the-badge&logo=react-router&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![Jest](https://img.shields.io/badge/Jest-C21325?style=for-the-badge&logo=jest&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)

[About](#-about-the-project) • [Features](#-features) • [Key Visuals](#-key-visuals) • [Tech Stack](#️-tech-stack) • [Installation](#-installation--running-locally) • [Database](#️-database-structure-erd) • [API](#️-api-endpoints) • [Future Features](#-unsolved-problems--future-features)

</div>

---

## 💡 About the Project

**LawnPulse** is a full-stack lawn and garden management web application built to help homeowners and gardeners organize their plants and yard zones, track recurring maintenance tasks, and view weather-informed care guidance in one place. Designed with a **React** frontend and a **Java Spring Boot** backend backed by **MySQL**, it combines persistent CRUD workflows, user authentication, and responsive layouts so users can check upcoming care reminders and manage their property from desktop or mobile devices.

---

## 🌱 Features

### Authentication & Account Access

- **User Registration & Login:** Secure account creation and authentication managed through Spring Security.
- **Session Management:** User-scoped data isolation so each user views and manages only their own plants, yard zones, and care tasks.

### Garden & Yard Inventory Management

- **Full CRUD Operations:** Add, view, edit, and remove garden plants and lawn zones with custom care details.
- **Structured Organization:** Categorize and inspect yard areas and plant records from a clean, dedicated inventory view.

### Care Planner & Weather Guidance

- **Recurring Care Schedules:** Create, update, complete, and delete maintenance tasks (watering, mowing, fertilizing, pruning) linked to garden items.
- **Dashboard & Due-Task Alerts:** At-a-glance home dashboard highlighting upcoming and overdue care reminders.
- **Live Weather Integration:** Displays current local weather conditions and forecast details to help guide daily lawn and garden care decisions.
- **Responsive Design:** Adapts cleanly across desktop, tablet, and mobile breakpoints using Flexbox, CSS Grid, and custom properties.

---

## 📸 Key Visuals

### Wireframes

- [View LawnPulse Wireframes on Google Drive](https://drive.google.com/drive/folders/1CADWWulcz5_WXYb8acZiOyaC_Pdq0WKD?usp=sharing) — Covers the navigation bar, dashboard overview, garden inventory management, care planner, and authentication views.

---

## 🛠️ Tech Stack

This full-stack application uses a decoupled client-server architecture with a React single-page frontend and a RESTful Java Spring Boot backend.

### Front End (`react-front-end-app`)

| Technology            | Description                                                                                           |
| :-------------------- | :---------------------------------------------------------------------------------------------------- |
| **React**             | Component-based UI architecture with hooks and state management                                       |
| **JavaScript (ES6+)** | Core client-side application logic and asynchronous API calls                                         |
| **React Router**      | Declarative client-side routing across Dashboard, Garden Manager, Care Planner, About, and Auth views |
| **Vite**              | Fast development server and production bundler                                                        |
| **HTML5 & CSS3**      | Semantic markup and responsive styling with Flexbox, Grid, CSS custom properties, and media queries   |
| **Jest**              | Unit testing for schedule calculation utilities                                                       |

### Back End & Database (`java-spring-boot-back-end-app`)

| Technology                      | Description                                                                       |
| :------------------------------ | :-------------------------------------------------------------------------------- |
| **Java**                        | Core object-oriented backend language                                             |
| **Spring Boot & Spring Web**    | RESTful API controllers, DTO mapping, and centralized exception handling          |
| **Spring Data JPA / Hibernate** | Object-Relational Mapping (ORM) and repository persistence                        |
| **Spring Security**             | Password hashing and endpoint authentication/authorization                        |
| **MySQL**                       | Relational database for persistent storage of users, garden items, and care tasks |
| **Maven**                       | Dependency management and build automation                                        |

---

## 🚀 Installation & Running Locally

### Prerequisites

- **Java** (JDK 17 or compatible version) and **Maven** (or the included `./mvnw` / `mvnw.cmd` wrapper)
- **Node.js** and **npm**
- **MySQL Server** running locally with a database created for LawnPulse

### 1. Clone the Repository

```bash
git clone [https://github.com/Nirugupta/unit-2-project-lawnpulse.git](https://github.com/Nirugupta/unit-2-project-lawnpulse.git)
cd unit-2-project-lawnpulse
```

````

### 2. Back End Setup (`java-spring-boot-back-end-app`)

1. Open `java-spring-boot-back-end-app` and configure your MySQL connection properties (database URL, username, and password) in `src/main/resources/application.properties` or via environment variables.
2. Start the Spring Boot application (Hibernate will automatically create/update the database schema):

```bash
cd java-spring-boot-back-end-app
./mvnw spring-boot:run

```

_(On Windows Command Prompt/Git Bash, you can run `./mvnw.cmd spring-boot:run` or `mvn spring-boot:run`.)_

The backend API will run on `http://localhost:8080`.

### 3. Front End Setup (`react-front-end-app`)

1. Open a new terminal in the `react-front-end-app` directory and install dependencies:

```bash
cd react-front-end-app
npm install

```

2. Start the Vite development server:

```bash
npm run dev

```

3. Open the local URL shown in the terminal (typically `http://localhost:5173`) in your browser.

---

## 🗄️ Database Structure (ERD)

LawnPulse uses a **MySQL** relational database managed by Spring Data JPA / Hibernate across three core entities:

1. **User** ↔️ **Item** (_One-to-Many_): Each user manages multiple garden plants and lawn zones.
2. **User** ↔️ **Task** (_One-to-Many_): Each user owns their scheduled care tasks.
3. **Item** ↔️ **Task** (_One-to-Many_): Garden items can have multiple recurring maintenance tasks associated with them.

### Entity Relationship Diagram (ERD)
[![LawnPulse Entity Relationship Diagram](./docs/erd.png)](https://drive.google.com/file/d/1KpwLIIa9ro3qHs3IIZ84cYOgtU5VNdco/view?usp=sharing)
<details open>
  <summary><strong>Click here to toggle view of ERD</strong></summary>
  <br />
  <a href="https://drive.google.com/file/d/1KpwLIIa9ro3qHs3IIZ84cYOgtU5VNdco/view?usp=sharing">
    <img src="./docs/erd.png" alt="LawnPulse Entity Relationship Diagram" width="100%" />
  </a>
</details>

## ⚙️ API Endpoints

The Spring Boot backend exposes RESTful JSON endpoints organized by resource (`AuthController`, `ItemController`, `TaskController`, and `WeatherController`):

### Authentication (`/api/auth`)

| HTTP Method | Endpoint             | Description                                     | Access           |
| ----------- | -------------------- | ----------------------------------------------- | ---------------- |
| 🟡 `POST`   | `/api/auth/register` | Register a new user account                     | 🌎 Public        |
| 🟡 `POST`   | `/api/auth/login`    | Authenticate user credentials and start session | 🌎 Public        |
| 🟡 `POST`   | `/api/auth/logout`   | End the active user session                     | 🔒 Authenticated |

### Garden Items (`/api/items`)

| HTTP Method | Endpoint          | Description                                            | Access           |
| ----------- | ----------------- | ------------------------------------------------------ | ---------------- |
| 🟢 `GET`    | `/api/items`      | Retrieve all garden items/zones for the logged-in user | 🔒 Authenticated |
| 🟢 `GET`    | `/api/items/{id}` | Retrieve a single garden item by ID                    | 🔒 Authenticated |
| 🟡 `POST`   | `/api/items`      | Create a new garden item or yard zone                  | 🔒 Authenticated |
| 🔵 `PUT`    | `/api/items/{id}` | Update an existing garden item                         | 🔒 Authenticated |
| 🔴 `DELETE` | `/api/items/{id}` | Delete a garden item                                   | 🔒 Authenticated |

### Care Tasks (`/api/tasks`)

| HTTP Method | Endpoint          | Description                                    | Access           |
| ----------- | ----------------- | ---------------------------------------------- | ---------------- |
| 🟢 `GET`    | `/api/tasks`      | Retrieve all care tasks for the logged-in user | 🔒 Authenticated |
| 🟡 `POST`   | `/api/tasks`      | Create a new care task                         | 🔒 Authenticated |
| 🔵 `PUT`    | `/api/tasks/{id}` | Update a care task or mark it completed        | 🔒 Authenticated |
| 🔴 `DELETE` | `/api/tasks/{id}` | Delete a care task                             | 🔒 Authenticated |

### Weather (`/api/weather`)

| HTTP Method | Endpoint       | Description                                          | Access    |
| ----------- | -------------- | ---------------------------------------------------- | --------- |
| 🟢 `GET`    | `/api/weather` | Retrieve current weather and multi-day forecast data | 🌎 Public |

---

## 🔮 Unsolved Problems & Future Features

- **Automated Reminders & Notifications:** Adding scheduled alerts or email/in-app notifications for upcoming or overdue watering, mowing, and fertilizing tasks.
- **Rich Plant & Lawn Profiles:** Supporting seasonal care logs, photo uploads per plant or lawn zone, and customizable recurring task intervals.
- **Weather-Triggered Schedule Adjustments:** Automatically suggesting schedule delays when significant rainfall or extreme heat is forecasted.

````
