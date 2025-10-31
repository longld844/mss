# LabVerse Setup Guide

This guide will help you set up the LabVerse Research Paper Management System from scratch.

## Table of Contents

1. [System Requirements](#system-requirements)
2. [Installation Steps](#installation-steps)
3. [Configuration](#configuration)
4. [Running the Application](#running-the-application)
5. [Verification](#verification)
6. [Troubleshooting](#troubleshooting)

## System Requirements

### Minimum Requirements
- **CPU**: 4 cores
- **RAM**: 8GB (16GB recommended)
- **Disk Space**: 10GB free space
- **OS**: Windows 10/11, macOS 10.15+, or Linux (Ubuntu 20.04+)

### Software Requirements
- Java JDK 17 or higher ([Download](https://adoptium.net/))
- Node.js 18+ and npm ([Download](https://nodejs.org/))
- Maven 3.8+ ([Download](https://maven.apache.org/download.cgi))
- Docker Desktop ([Download](https://www.docker.com/products/docker-desktop/))
- Git ([Download](https://git-scm.com/downloads))

## Installation Steps

### Step 1: Verify Prerequisites

Open a terminal/command prompt and verify installations:

```bash
# Check Java version (should be 17+)
java -version

# Check Maven version (should be 3.8+)
mvn -version

# Check Node.js version (should be 18+)
node --version

# Check npm version
npm --version

# Check Docker
docker --version
docker-compose --version
```

### Step 2: Clone the Repository

```bash
git clone <your-repository-url>
cd src
```

### Step 3: Start External Services

```bash
cd services
docker-compose -f docker-stack.yml up -d
```

**Wait 1-2 minutes** for all services to fully start.

Verify services are running:

```bash
docker ps
```

You should see:
- labverse-mongodb
- labverse-mysql
- labverse-grobid
- labverse-mongo-express
- labverse-phpmyadmin

#### Access Database GUIs:
- **MongoDB Express**: http://localhost:8081
- **phpMyAdmin**: http://localhost:8082
  - Username: `root`
  - Password: `root`

### Step 4: Build All Backend Services

From the `services` directory:

```bash
# Build Eureka Server
cd EurekaSever
mvn clean install
cd ..

# Build Gateway Service
cd GatewayService
mvn clean install
cd ..

# Build Account Service
cd AccountService
mvn clean install
cd ..

# Build Paper Service
cd paper-service
mvn clean install
cd ..

# Build Group Service
cd "Group Service"
mvn clean install
cd ..

# Build Reading Workflow Service
cd ReadingWorkflowService
mvn clean install
cd ..

# Build Notification Service
cd NotificationService
mvn clean install
cd ..
```

### Step 5: Configure Services

#### Check Database Configuration

**MySQL Databases**:
The application will auto-create databases on first run, but you can manually create them:

```sql
CREATE DATABASE IF NOT EXISTS labverse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS labverse_workflow CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**MongoDB Databases**:
- `labverse_papers` - Created automatically

#### Create Upload Directories

The Paper Service needs a directory for PDF storage:

```bash
# From project root (src/)
mkdir -p uploads/pdfs
chmod 755 uploads/pdfs
```

## Configuration

### Environment-Specific Configuration

For development, the default configurations in `application.properties`/`application.yml` should work.

For production, update the following:

#### 1. Database Passwords

Update in each service's configuration file:

**MySQL** (AccountService, GroupService, ReadingWorkflowService):
```properties
spring.datasource.username=your_username
spring.datasource.password=your_secure_password
```

**MongoDB** (PaperService):
```yaml
spring.data.mongodb.uri=mongodb://username:password@host:27017/labverse_papers
```

#### 2. Eureka Server URLs

If running Eureka on different hosts, update:

```properties
eureka.client.service-url.defaultZone=http://eureka-host:9001/eureka/
```

#### 3. File Storage Location

Update in Paper Service configuration:

```yaml
file.storage.location=./uploads/pdfs  # Or absolute path
```

## Running the Application

### Method 1: Manual Start (Development)

**Start services in this order:**

#### 1. Start Eureka Server (Terminal 1)

```bash
cd services/EurekaSever
mvn spring-boot:run
```

Wait for: `Started EurekaServerApplication in X seconds`

**Eureka Dashboard**: http://localhost:9001

#### 2. Start API Gateway (Terminal 2)

```bash
cd services/GatewayService
mvn spring-boot:run
```

Wait for: `Started GatewayServiceApplication`

#### 3. Start Microservices (Terminals 3-7)

You can start these in parallel:

**Terminal 3 - Account Service**:
```bash
cd services/AccountService
mvn spring-boot:run
```

**Terminal 4 - Paper Service**:
```bash
cd services/paper-service
mvn spring-boot:run
```

**Terminal 5 - Group Service**:
```bash
cd services/"Group Service"
mvn spring-boot:run
```

**Terminal 6 - Reading Workflow Service**:
```bash
cd services/ReadingWorkflowService
mvn spring-boot:run
```

**Terminal 7 - Notification Service**:
```bash
cd services/NotificationService
mvn spring-boot:run
```

#### 4. Start Frontend (Terminal 8)

```bash
cd MSS_loveable/labverse-reader
npm install  # Only first time
npm run dev
```

Wait for: `Local: http://localhost:5173/`

### Method 2: Using Start Script (Coming Soon)

We'll provide startup scripts for easier management:
- `start-all.sh` (Linux/Mac)
- `start-all.bat` (Windows)

## Verification

### 1. Check Eureka Dashboard

Visit: http://localhost:9001

You should see all services registered:
- GATEWAY-SERVICE
- ACCOUNT-SERVICE
- PAPER-SERVICE
- GROUP-SERVICE
- READING-WORKFLOW-SERVICE
- NOTIFICATION-SERVICE

### 2. Test API Gateway

```bash
curl http://localhost:8080/actuator/health
```

Should return: `{"status":"UP"}`

### 3. Test Individual Services

**Account Service**:
```bash
curl http://localhost:8096/v1/api/actuator/health
```

**Paper Service**:
```bash
curl http://localhost:8081/v1/api/actuator/health
```

### 4. Test Frontend

Visit: http://localhost:5173

You should see the LabVerse landing page.

### 5. Test Complete Flow

1. **Register a user**:
   - Go to http://localhost:5173
   - Click "Register"
   - Fill in details and submit

2. **Login**:
   - Use the credentials you just created

3. **Import a paper**:
   - Click "Import Paper"
   - Manually enter paper details or upload a PDF

4. **Create a reading list**:
   - Navigate to "Reading Lists"
   - Create a new list
   - Add papers to it

## Troubleshooting

### Common Issues

#### 1. Port Already in Use

**Error**: `Port 8080 is already in use`

**Solution**: 
```bash
# Find process using the port (Mac/Linux)
lsof -i :8080
kill -9 <PID>

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

#### 2. Docker Services Not Starting

**Error**: `Cannot connect to MongoDB/MySQL`

**Solution**:
```bash
# Check Docker logs
docker logs labverse-mongodb
docker logs labverse-mysql

# Restart Docker services
docker-compose -f docker-stack.yml down
docker-compose -f docker-stack.yml up -d
```

#### 3. Service Not Registering with Eureka

**Error**: Service doesn't appear in Eureka dashboard

**Solution**:
- Check if Eureka Server is running
- Verify `eureka.client.service-url.defaultZone` in service configuration
- Check service logs for connection errors
- Restart the service

#### 4. Database Connection Failed

**Error**: `Communications link failure` or `Connection refused`

**Solution**:
```bash
# Check if database is running
docker ps | grep mysql
docker ps | grep mongodb

# Test MySQL connection
mysql -h 127.0.0.1 -P 3306 -u root -p

# Test MongoDB connection
mongo mongodb://root:root@localhost:27017
```

#### 5. Frontend Can't Connect to Backend

**Error**: `Network Error` or `Failed to fetch`

**Solution**:
- Verify API Gateway is running (http://localhost:8080)
- Check browser console for CORS errors
- Verify the API URL in frontend configuration
- Check if all microservices are registered in Eureka

#### 6. Grobid PDF Parsing Failed

**Error**: `Failed to parse PDF`

**Solution**:
```bash
# Check Grobid is running
curl http://localhost:8070/api/isalive

# Restart Grobid
docker restart labverse-grobid
```

#### 7. Out of Memory

**Error**: `Java heap space` or `OutOfMemoryError`

**Solution**:
Increase JVM memory:
```bash
# Linux/Mac
export MAVEN_OPTS="-Xmx2048m"
mvn spring-boot:run

# Windows
set MAVEN_OPTS=-Xmx2048m
mvn spring-boot:run
```

### Logs Location

Service logs are printed to console. To save logs:

```bash
# Redirect to file
mvn spring-boot:run > service.log 2>&1
```

### Getting Help

If you encounter issues not covered here:

1. Check the main README.md
2. Review PROJECT_OVERVIEW.md for architecture details
3. Check service-specific logs
4. Search existing GitHub issues
5. Create a new issue with:
   - Error message
   - Steps to reproduce
   - Service logs
   - Environment details (OS, Java version, etc.)

## Production Deployment

For production deployment:

1. **Build JAR files**:
```bash
mvn clean package -DskipTests
```

2. **Use production configurations**:
- Set `spring.profiles.active=prod`
- Use environment variables for sensitive data
- Enable HTTPS
- Set up reverse proxy (Nginx)

3. **Use Docker**:
```bash
# Build images
mvn spring-boot:build-image

# Run with Docker Compose
docker-compose up -d
```

4. **Set up monitoring**:
- Spring Boot Actuator
- Prometheus + Grafana
- ELK Stack for logs

---

**Next Steps**: Check out the [API Documentation](README.md#api-documentation) to start building features!

