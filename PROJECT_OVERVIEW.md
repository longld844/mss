# LabVerse - Research Paper Management System

## Project Information
- **Project Name**: LabVerse
- **Start Date**: 18 September 2025
- **Type**: Web Application (Frontend + Microservices Backend)
- **Context**: Centralized platform for discovering, organizing, annotating, and collaborating on academic research papers

## Technology Stack

### Frontend
- **Framework**: React 18 + TypeScript
- **Build Tool**: Vite
- **UI Library**: Shadcn UI + Radix UI
- **Styling**: Tailwind CSS
- **Routing**: React Router v6
- **State Management**: TanStack Query + Context API
- **Authentication**: Google OAuth2
- **HTTP Client**: Fetch API / Axios

### Backend (Microservices)
- **Languages**: Java 17+ (Spring Boot), Kotlin
- **Service Discovery**: Eureka Server
- **API Gateway**: Spring Cloud Gateway
- **Databases**: 
  - PostgreSQL/MySQL (User, Collections, Reading Lists)
  - MongoDB (Papers, Annotations, Citations)
- **PDF Processing**: Grobid
- **File Storage**: Local/S3-compatible storage
- **Containerization**: Docker

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                       Frontend (React)                       │
│  Pages: Auth, Dashboard, Collections, Discover, Profile,   │
│         ReadingLists, PaperDetail, PaperReader             │
└─────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (8080)                        │
│          Routes requests to microservices                    │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        ↓                   ↓                   ↓
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│ AccountService│  │ PaperService  │  │ GroupService  │
│    (8096)     │  │    (8081)     │  │    (8085)     │
│               │  │               │  │               │
│ - Users       │  │ - Papers      │  │ - Collections │
│ - Roles       │  │ - Annotations │  │ - Teams       │
│ - Profiles    │  │ - Citations   │  │ - Members     │
│ - Auth (OAuth)│  │ - Tags        │  │ - Permissions │
└───────────────┘  └───────────────┘  └───────────────┘

┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│ Notification  │  │ReadingWorkflow│  │Recommendation │
│   Service     │  │   Service     │  │   Service     │
│   (8101)      │  │   (8090)      │  │   (8095)      │
│               │  │               │  │               │
│ - Email       │  │ - ReadingLists│  │ - Feed        │
│ - In-app      │  │ - Progress    │  │ - Discovery   │
│ - Alerts      │  │ - Journal Clubs│ │ - Suggestions │
└───────────────┘  └───────────────┘  └───────────────┘

┌─────────────────────────────────────────────────────────────┐
│           Service Discovery (Eureka Server 9001-9003)        │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│        External Services (Docker)                            │
│  - Grobid (PDF parsing)                                     │
│  - PostgreSQL/MySQL (Relational data)                       │
│  - MongoDB (Document data)                                  │
└─────────────────────────────────────────────────────────────┘
```

## User Roles

1. **Principal Investigator (PI) / Lab Head**
   - Administrative oversight
   - Create and manage team collections
   - Invite members
   - View team-wide reading progress and discussions

2. **Researcher (Postdoc / PhD)**
   - Primary user
   - Manage personal library
   - Contribute to team collections
   - Annotate papers
   - Engage in discussions

3. **Student / Intern**
   - Read-only or contributor access to specific collections
   - Read assigned papers
   - Add personal notes

## Core Features

### 1. User Authentication & Authorization
- **Service**: AccountService
- **Features**:
  - Google OAuth2 authentication
  - JWT token-based authorization
  - User profile management
  - Role-based access control (RBAC)

### 2. Personal Library Management
- **Service**: PaperService
- **Features**:
  - Import papers (manual entry, DOI lookup, BibTeX import, PDF upload)
  - Display papers in grid/list view
  - Recently added, recently read, favorites tabs
  - Full-text search and filtering
  - Paper status (To Read, Reading, Finished)
  - Priority levels (High, Medium, Low)
  - Reading progress tracking

### 3. PDF Viewer & Annotations
- **Service**: PaperService
- **Features**:
  - Web-based PDF viewer
  - Highlight text with colors
  - Add text annotations/notes
  - View/edit/delete annotations
  - Export/import annotations (JSON format)
  - Sync across devices

### 4. Citation & Reference Management
- **Service**: PaperService + Grobid
- **Features**:
  - Automatic metadata extraction from PDF
  - Parse references from papers
  - Display citation information
  - Export citations (APA, MLA, BibTeX)
  - Link to cited papers

### 5. Shared Collections (Team Collaboration)
- **Service**: GroupService
- **Features**:
  - Create project-based collections
  - Invite team members via email
  - Set member roles and permissions
  - Add papers to collections
  - Set paper status and priority within collection
  - View team progress dashboard

### 6. Reading Lists & Journal Clubs
- **Service**: ReadingWorkflowService
- **Features**:
  - Create personal/shared reading lists
  - Organize papers by themes/topics
  - Schedule reading sessions
  - Track reading progress
  - Discussion threads for papers

### 7. Personalized Discovery Feed
- **Service**: RecommendationService
- **Features**:
  - Analyze user's library and interests
  - Recommend relevant new papers
  - Save search queries for alerts
  - Filter by author, journal, keywords, year
  - Discover tab with trending papers

### 8. Notifications & Alerts
- **Service**: NotificationService
- **Features**:
  - Email notifications for new papers
  - In-app notifications
  - Team activity alerts
  - Reading reminders
  - Comment/discussion notifications

### 9. User Profile & Settings
- **Service**: AccountService
- **Features**:
  - Update personal information (name, affiliation, bio)
  - Manage notification preferences
  - View reading statistics
  - Export user data

### 10. Advanced Search & Filtering
- **Service**: PaperService
- **Features**:
  - Full-text search across library
  - Filter by author, journal, year, keywords, tags
  - Search within collections
  - Save search queries
  - Sort by relevance, date, title

## API Endpoints Structure

### AccountService (/api/users, /api/roles)
```
POST   /api/users/register
POST   /api/users/login
POST   /api/users/oauth/google
GET    /api/users/profile
PUT    /api/users/profile
GET    /api/users/{id}
GET    /api/roles
```

### PaperService (/api/papers, /api/annotations, /api/tags, /api/citations)
```
POST   /api/papers
GET    /api/papers
GET    /api/papers/{id}
PUT    /api/papers/{id}
DELETE /api/papers/{id}
POST   /api/papers/import/bibtex
POST   /api/papers/upload-pdf
GET    /api/papers/search

POST   /api/annotations
GET    /api/annotations/paper/{paperId}
PUT    /api/annotations/{id}
DELETE /api/annotations/{id}
POST   /api/annotations/export/{paperId}
POST   /api/annotations/import/{paperId}

POST   /api/tags
GET    /api/tags
GET    /api/citations/paper/{paperId}
POST   /api/citations/format
```

### GroupService (/api/collections, /api/teams)
```
POST   /api/collections
GET    /api/collections
GET    /api/collections/{id}
PUT    /api/collections/{id}
DELETE /api/collections/{id}
POST   /api/collections/{id}/papers
DELETE /api/collections/{id}/papers/{paperId}
PUT    /api/collections/{id}/papers/{paperId}/status

POST   /api/collections/{id}/members
DELETE /api/collections/{id}/members/{userId}
PUT    /api/collections/{id}/members/{userId}/role
```

### ReadingWorkflowService (/api/reading-lists, /api/reading-workflows)
```
POST   /api/reading-lists
GET    /api/reading-lists
GET    /api/reading-lists/{id}
PUT    /api/reading-lists/{id}
DELETE /api/reading-lists/{id}
POST   /api/reading-lists/{id}/papers
DELETE /api/reading-lists/{id}/papers/{paperId}

GET    /api/reading-workflows/progress
POST   /api/reading-workflows/update-progress
```

### RecommendationService (/api/recommendations)
```
GET    /api/recommendations/feed
GET    /api/recommendations/discover
POST   /api/recommendations/save-query
GET    /api/recommendations/trending
```

### NotificationService (/api/notifications)
```
GET    /api/notifications
PUT    /api/notifications/{id}/read
POST   /api/notifications/preferences
```

## Database Schema Overview

### PostgreSQL/MySQL (Relational Data)

**users** (AccountService)
- id (UUID, PK)
- email (VARCHAR, UNIQUE)
- google_id (VARCHAR, UNIQUE)
- full_name (VARCHAR)
- affiliation (VARCHAR)
- bio (TEXT)
- avatar_url (VARCHAR)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**collections** (GroupService)
- id (UUID, PK)
- name (VARCHAR)
- description (TEXT)
- owner_id (UUID, FK -> users)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**collection_members** (GroupService)
- id (UUID, PK)
- collection_id (UUID, FK)
- user_id (UUID, FK)
- role (ENUM: owner, editor, viewer)
- joined_at (TIMESTAMP)

**collection_papers** (GroupService)
- id (UUID, PK)
- collection_id (UUID, FK)
- paper_id (VARCHAR)
- status (ENUM: to_read, reading, finished)
- priority (ENUM: high, medium, low)
- added_by (UUID, FK -> users)
- added_at (TIMESTAMP)

**reading_lists** (ReadingWorkflowService)
- id (UUID, PK)
- name (VARCHAR)
- description (TEXT)
- owner_id (UUID, FK -> users)
- is_shared (BOOLEAN)
- created_at (TIMESTAMP)

**reading_list_papers** (ReadingWorkflowService)
- id (UUID, PK)
- reading_list_id (UUID, FK)
- paper_id (VARCHAR)
- order_index (INT)
- added_at (TIMESTAMP)

### MongoDB (Document Data)

**papers** (PaperService)
```json
{
  "_id": "ObjectId",
  "userId": "UUID",
  "title": "String",
  "authors": ["String"],
  "journal": "String",
  "year": "Number",
  "doi": "String",
  "abstract": "String",
  "keywords": ["String"],
  "pdfUrl": "String",
  "pdfPath": "String",
  "status": "to_read|reading|finished",
  "priority": "high|medium|low",
  "isFavorite": "Boolean",
  "lastReadPage": "Number",
  "totalPages": "Number",
  "tagIds": ["String"],
  "citationIds": ["String"],
  "metadata": {
    "extractedAt": "Date",
    "source": "manual|doi|bibtex|pdf"
  },
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

**annotations** (PaperService)
```json
{
  "_id": "ObjectId",
  "paperId": "String",
  "userId": "UUID",
  "type": "highlight|note",
  "pageNumber": "Number",
  "content": "String",
  "color": "String",
  "position": {
    "x": "Number",
    "y": "Number",
    "width": "Number",
    "height": "Number"
  },
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

**citations** (PaperService)
```json
{
  "_id": "ObjectId",
  "paperId": "String",
  "title": "String",
  "authors": ["String"],
  "year": "Number",
  "venue": "String",
  "doi": "String",
  "references": [
    {
      "title": "String",
      "authors": ["String"],
      "year": "Number"
    }
  ],
  "extractedAt": "Date"
}
```

**tags** (PaperService)
```json
{
  "_id": "ObjectId",
  "userId": "UUID",
  "name": "String",
  "color": "String",
  "createdAt": "Date"
}
```

## Security Considerations

1. **Authentication**: Google OAuth2 + JWT tokens
2. **Authorization**: Role-based access control (RBAC)
3. **Data Privacy**: Users can only access their own papers and shared collections
4. **API Security**: All endpoints require authentication except login/register
5. **File Upload**: Validate PDF files, scan for malware, limit file size
6. **Rate Limiting**: Prevent abuse of API endpoints
7. **CORS**: Configure allowed origins for frontend

## Development Setup

### Prerequisites
- Node.js 18+ (Frontend)
- Java 17+ (Backend)
- Docker & Docker Compose
- PostgreSQL/MySQL
- MongoDB

### Running the Project

**Backend Services:**
```bash
# Start Eureka Server
cd services/EurekaSever
./mvnw spring-boot:run

# Start Gateway Service
cd services/GatewayService
./mvnw spring-boot:run

# Start each microservice
cd services/AccountService
./mvnw spring-boot:run

# ... (other services)

# Start Docker services
cd services
docker-compose -f docker-stack.yml up -d
```

**Frontend:**
```bash
cd MSS_loveable/labverse-reader
npm install
npm run dev
```

## Deployment Strategy

1. **Containerization**: All services in Docker containers
2. **Orchestration**: Docker Compose (development) / Kubernetes (production)
3. **CI/CD**: GitHub Actions for automated testing and deployment
4. **Monitoring**: Spring Boot Actuator + Prometheus + Grafana
5. **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)

## Future Enhancements

1. **AI-powered Features**:
   - Paper summarization
   - Automatic tagging
   - Smart recommendations
   
2. **Collaboration Features**:
   - Real-time collaborative annotations
   - Video chat integration
   - Whiteboard for brainstorming

3. **Integration**:
   - Zotero/Mendeley import/export
   - Google Scholar integration
   - arXiv/PubMed direct import

4. **Analytics**:
   - Reading time analytics
   - Team productivity dashboard
   - Citation network visualization

## License
[Your License Here]

## Contributors
[Your Team]

