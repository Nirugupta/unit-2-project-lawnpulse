# LawnPulse

LawnPulse is a full-stack lawn and garden management web application built to help homeowners and gardeners organize their plants and yard zones, track recurring maintenance tasks, and view weather-informed care guidance in one place. Designed with a React frontend and a Java Spring Boot backend backed by MySQL, it combines persistent CRUD workflows, user authentication, and responsive layouts so users can check upcoming care reminders and manage their property from desktop or mobile devices.

## Key Features

- **User Authentication & Session Management:** Register, log in, and securely manage user-specific garden and care data.
- **Garden & Zone Inventory (Full CRUD):** Add, view, update, and remove plants and yard zones with custom details.
- **Care Planner & Task Tracking:** Schedule, track, and complete recurring maintenance tasks (watering, mowing, fertilizing) with due-task alerts on the dashboard.
- **Live Weather Guidance:** Displays current local weather conditions to help guide daily lawn and garden care decisions.
- **Responsive Design:** Adapts cleanly across desktop and mobile screen sizes.

## Technologies Used

- **Frontend:** React, Vite, React Router, HTML5, CSS3 (Flexbox, Grid, CSS custom properties, media queries), Jest
- **Backend:** Java, Spring Boot, Spring Web, Spring Data JPA / Hibernate, Spring Security
- **Database:** MySQL
- **Tools & Version Control:** Git, GitHub, Maven, Node.js / npm

## Installation & Running Locally

### Prerequisites

- **Java** (JDK 17 or compatible version used by your Spring Boot project) and **Maven** (or the included `./mvnw` / `mvnw.cmd` wrapper)
- **Node.js** and **npm**
- **MySQL Server** running locally with a database created for LawnPulse

### 1. Clone the Repository

```bash
git clone https://github.com/Nirugupta/unit-2-project-lawnpulse.git
cd unit-2-project-lawnpulse

```

### 2. Configure & Start the Backend (`java-spring-boot-back-end-app`)

1. Open `java-spring-boot-back-end-app` and configure your MySQL connection properties (database name, username, and password) in `src/main/resources/application.properties` or via environment variables.
2. Start the Spring Boot application:

```bash
cd java-spring-boot-back-end-app
./mvnw spring-boot:run

```

_(On Windows Command Prompt/Git Bash, you can run `./mvnw.cmd spring-boot:run` or `mvn spring-boot:run`.)_

### 3. Configure & Start the Frontend (`react-front-end-app`)

1. Open a new terminal in the `react-front-end-app` directory and install dependencies:

```bash
cd react-front-end-app
npm install

```

2. Start the development server:

```bash
npm run dev

```

3. Open the local URL shown in the terminal (typically `http://localhost:5173`) in your browser.

## Wireframes

- [LawnPulse Wireframes](https://drive.google.com/drive/folders/1CADWWulcz5_WXYb8acZiOyaC_Pdq0WKD?usp=sharing) — Covers the navigation bar, dashboard overview, garden inventory management, care planner, and authentication views.

## ER Diagram

- [LawnPulse ER Diagram](https://drive.google.com/file/d/1KpwLIIa9ro3qHs3IIZ84cYOgtU5VNdco/view?usp=sharing) — Maps entities, primary/foreign keys, and relationships in the MySQL database.

## Unsolved Problems & Future Features

- **Automated Reminders & Notifications:** Adding scheduled alerts or email/in-app notifications for upcoming or overdue watering, mowing, and fertilizing tasks.

- **Rich Plant & Lawn Profiles:** Supporting seasonal care logs, photo uploads per plant or lawn zone, and customizable recurring task intervals.
