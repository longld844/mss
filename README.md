# LabVerse - Research Paper Management System

> A web-based platform for discovering, organizing, annotating, and collaborating on academic research papers.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Services](#services)
- [API Documentation](#api-documentation)
- [Development](#development)
- [Deployment](#deployment)
- [Contributing](#contributing)

## 🔍 Overview

LabVerse is a comprehensive research paper management system designed for laboratories and research teams. It provides:

- **Personal Library Management**: Import, organize, and track research papers
- **PDF Annotation**: Highlight and annotate papers with collaborative features
- **Team Collaboration**: Share collections and collaborate with team members
- **Reading Progress**: Track reading progress and manage reading lists
- **Citation Management**: Extract and export citations in multiple formats
- **Discovery Feed**: Get personalized paper recommendations (coming soon)

## 🏗️ Architecture

LabVerse follows a **microservices architecture** with the following components:

```
┌─────────────────┐
│  React Frontend │
│  (Port: 5173)   │
└────────┬────────┘
         │
┌────────▼────────────────────────────────────┐
│  API Gateway (Spring Cloud Gateway)         │
│  Port: 8080                                 │
└────────┬────────────────────────────────────┘
         │
    ┌────┴────┬──────────┬──────────────┬─────────────┐
    │         │          │              │             │
┌───▼──┐  ┌──▼────┐  ┌──▼─────┐  ┌────▼────┐  ┌─────▼──────┐
│Account│  │Paper  │  │Group   │  │Reading  │  │Notification│
│Service│  │Service│  │Service │  │Workflow │  │Service     │
│:8096  │  │:8081  │  │:8085   │  │Service  │  │:8101       │
└───┬───┘  └──┬────┘  └──┬─────┘  │:8090    │  └─────┬──────┘
    │         │          │         └────┬────┘        │
┌───▼─────────▼──────────▼──────────────▼─────────────▼───┐
│          Service Discovery (Eureka Server)              │
│          Ports: 9001, 9002, 9003                        │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│  External Services (Docker)                              │
│  - MongoDB (Papers, Annotations)                        │
│  - MySQL (Users, Collections, Lists)                    │
│  - Grobid (PDF Parsing)                                 │
└─────────────────────────────────────────────────────────┘
```

## 🛠️ Technology Stack

### Backend
- **Language**: Java 17, Kotlin
- **Framework**: Spring Boot 3.5.4
- **Service Discovery**: Eureka Server
- **API Gateway**: Spring Cloud Gateway
- **Databases**: 
  - MongoDB (Document storage for papers)
  - MySQL (Relational data for users, collections)
- **PDF Processing**: Grobid
- **Build Tool**: Maven

### Frontend
- **Framework**: React 18 + TypeScript
- **Build Tool**: Vite
- **UI Library**: Shadcn UI + Radix UI
- **Styling**: Tailwind CSS
- **Routing**: React Router v6
- **State Management**: TanStack Query + Context API
- **HTTP Client**: Fetch API

## 📦 Prerequisites

Before you begin, ensure you have the following installed:

- **Java JDK 17+**
- **Node.js 18+** and npm
- **Maven 3.8+**
- **Docker** and Docker Compose
- **Git**

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd src
```

### 2. Start External Services (Docker)

```bash
cd services
docker-compose -f docker-stack.yml up -d
```

This will start:
- MongoDB (Port: 27017)
- MySQL (Port: 3306)
- Grobid (Port: 8070)
- MongoDB Express (Port: 8081) - MongoDB GUI
- phpMyAdmin (Port: 8082) - MySQL GUI

### 3. Start Eureka Server

```bash
cd services/EurekaSever
./mvnw spring-boot:run -Dspring-boot.run.profiles=instance-1
```

For high availability, start multiple instances in separate terminals:

```bash
# Terminal 2
./mvnw spring-boot:run -Dspring-boot.run.profiles=instance-2

# Terminal 3
./mvnw spring-boot:run -Dspring-boot.run.profiles=instance-3
```

Eureka Dashboard: http://localhost:9001

### 4. Start Microservices

Open separate terminal windows for each service:

**Account Service** (Port 8096):
```bash
cd services/AccountService
./mvnw spring-boot:run
```

**Paper Service** (Port 8081):
```bash
cd services/paper-service
./mvnw spring-boot:run
```

**Group Service** (Port 8085):
```bash
cd services/Group Service
./mvnw spring-boot:run
```

**Reading Workflow Service** (Port 8090):
```bash
cd services/ReadingWorkflowService
./mvnw spring-boot:run
```

**Notification Service** (Port 8101):
```bash
cd services/NotificationService
./mvnw spring-boot:run
```

### 5. Start API Gateway

```bash
cd services/GatewayService
./mvnw spring-boot:run
```

Gateway: http://localhost:8080

### 6. Start Frontend

```bash
cd MSS_loveable/labverse-reader
npm install
npm run dev
```

Frontend: http://localhost:5173

## 📚 Services

### 1. Account Service (Port 8096)
**Purpose**: User authentication and profile management

**Endpoints**:
- `POST /api/users/register` - Register new user
- `POST /api/users/login` - User login
- `GET /api/users/profile` - Get user profile
- `PUT /api/users/profile` - Update profile

### 2. Paper Service (Port 8081)
**Purpose**: Paper management, annotations, and citations

**Endpoints**:
- `POST /api/papers` - Create paper
- `GET /api/papers` - List papers
- `POST /api/papers/upload-pdf` - Upload PDF
- `POST /api/papers/import/bibtex` - Import from BibTeX
- `POST /api/annotations` - Create annotation
- `GET /api/annotations/paper/{id}` - Get paper annotations
- `GET /api/citations/paper/{id}` - Get paper citations

### 3. Group Service (Port 8085)
**Purpose**: Team collections and collaboration

**Endpoints**:
- `POST /api/collections` - Create collection
- `GET /api/collections` - List collections
- `POST /api/collections/papers` - Add paper to collection
- `POST /api/collections/{id}/members` - Add member

### 4. Reading Workflow Service (Port 8090)
**Purpose**: Reading lists and progress tracking

**Endpoints**:
- `POST /api/reading-lists` - Create reading list
- `GET /api/reading-lists` - List reading lists
- `POST /api/reading-workflows/progress` - Update progress
- `GET /api/reading-workflows/progress` - Get progress

### 5. Notification Service (Port 8101)
**Purpose**: Email and in-app notifications

**Endpoints**:
- `GET /api/notifications` - List notifications
- `PUT /api/notifications/{id}/read` - Mark as read

## 📖 API Documentation

Each service exposes Swagger UI documentation:

- **Account Service**: http://localhost:8096/v1/api/swagger-ui.html
- **Paper Service**: http://localhost:8081/v1/api/swagger-ui.html
- **Group Service**: http://localhost:8085/v1/api/swagger-ui.html
- **Reading Workflow Service**: http://localhost:8090/v1/api/swagger-ui.html
- **Notification Service**: http://localhost:8101/v1/api/swagger-ui.html

**Via Gateway**:
- Gateway Swagger: http://localhost:8080/swagger-ui.html

## 💻 Development

### Database Access

**MongoDB**:
- Connection String: `mongodb://root:root@localhost:27017/labverse_papers`
- GUI: http://localhost:8081 (MongoDB Express)

**MySQL**:
- Host: `localhost:3306`
- User: `root` / Password: `root`
- Database: `labverse`
- GUI: http://localhost:8082 (phpMyAdmin)

### Hot Reload

**Backend**: Spring Boot DevTools is configured for hot reload
**Frontend**: Vite provides instant HMR (Hot Module Replacement)

### Testing

Run tests for each service:

```bash
cd services/<service-name>
./mvnw test
```

### Building for Production

**Backend Services**:
```bash
cd services/<service-name>
./mvnw clean package
java -jar target/<service-name>.jar
```

**Frontend**:
```bash
cd MSS_loveable/labverse-reader
npm run build
# Output in dist/ folder
```

## 🌐 Deployment

### Docker Deployment

Create Docker images for each service:

```bash
cd services/<service-name>
./mvnw spring-boot:build-image
```

### Environment Variables

Configure these environment variables for production:

**Backend**:
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE`

**Frontend**:
- `VITE_API_URL` - API Gateway URL

## 📝 Key Features

### ✅ Implemented
- User authentication and authorization
- Paper library management
- PDF upload and parsing with Grobid
- BibTeX import
- Paper annotations (highlight, notes)
- Export/import annotations
- Team collections
- Reading lists
- Progress tracking
- Citation extraction and export
- Full-text search

### 🚧 In Progress / Future Enhancements
- Google OAuth2 authentication
- Personalized recommendation feed
- Real-time collaboration
- AI-powered paper summarization
- Advanced analytics dashboard
- Mobile app
- Integration with Zotero/Mendeley
- Video chat for journal clubs

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Team

- Project Start Date: 18 September 2025
- Maintainers: [Your Team]

## 📧 Support

For questions or issues, please:
1. Check the documentation in PROJECT_OVERVIEW.md
2. Search existing issues
3. Create a new issue with detailed information

## 🙏 Acknowledgments

- [Grobid](https://github.com/kermitt2/grobid) for PDF parsing
- [Spring Cloud](https://spring.io/projects/spring-cloud) for microservices infrastructure
- [React](https://react.dev/) and [Vite](https://vitejs.dev/) for the frontend
- [Shadcn UI](https://ui.shadcn.com/) for beautiful components

---

**Happy Researching! 📚🔬**

