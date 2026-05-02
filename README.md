# DeskMate

DeskMate is a modern, Trello-inspired productivity and task management application. It features a robust Spring Boot backend with a sleek, glassmorphic, dark-themed frontend, providing users with an intuitive environment for managing their tasks, notes, files, and more.

## Features & Functionalities

- **User Authentication & Authorization**: Secure user registration and login using JWT (JSON Web Tokens) and BCrypt password hashing.
- **Kanban Boards**:
  - Create and manage custom boards.
  - Trello-style drag-and-drop functionality for cards.
  - Reorder cards within lists and move them seamlessly between different lists.
- **Todo Lists**: Keep track of personal tasks and checklists.
- **Notes Management**: Create, edit, and organize personal notes.
- **File Management**: Securely upload and manage files associated with your workspace.
- **Interactive Dashboard**: A centralized view of all your boards, recent activity, and tasks.
- **Modern UI/UX**:
  - Dark-themed aesthetic with glassmorphic design elements.
  - Smooth micro-animations and glowing radial gradients.
  - Performant skeleton loaders for seamless data fetching experiences.

## Technologies Used

### Backend
- **Java 17**: Core programming language.
- **Spring Boot**: Application framework.
- **Spring Security**: For securing API endpoints.
- **Spring Data JPA**: For database interactions and ORM.
- **JWT (JSON Web Tokens)**: Stateless API authentication.
- **BCrypt**: Password encryption.
- **MySQL**: Relational database for storing user data, boards, tasks, etc.
- **Maven**: Build and dependency management tool.
- **Lombok**: Boilerplate code reduction.

### Frontend
- **HTML5 & Vanilla CSS3**: For structuring and styling the application.
- **Vanilla JavaScript**: For implementing drag-and-drop API, DOM manipulation, and asynchronous Fetch API calls.
- **Thymeleaf**: Server-side Java template engine used for rendering views.

## Getting Started

1. Clone the repository.
2. Configure your MySQL database settings in `src/main/resources/application.properties`.
3. Run the application using Maven: `./mvnw spring-boot:run`.
4. Access the application in your browser at `http://localhost:8080`.
