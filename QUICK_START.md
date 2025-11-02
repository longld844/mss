# LabVerse Quick Start Guide

**Get LabVerse up and running in 5 minutes!**

## Prerequisites Checklist

- [ ] Java 17+ installed
- [ ] Node.js 18+ installed
- [ ] Maven 3.8+ installed
- [ ] Docker Desktop running
- [ ] 8GB+ RAM available

## 1️⃣ Start Docker Services (1 minute)

```bash
cd services
docker-compose -f docker-stack.yml up -d
```

Wait for services to be healthy. Check status:
```bash
docker ps
```

## 2️⃣ Start Eureka Server (30 seconds)

```bash
cd services/EurekaSever
./mvnw spring-boot:run
```

✅ When you see: `Started EurekaServerApplication`
🌐 Open: http://localhost:9001

## 3️⃣ Start API Gateway (30 seconds)

**New Terminal**:
```bash
cd services/GatewayService
./mvnw spring-boot:run
```

✅ When you see: `Started GatewayServiceApplication`

## 4️⃣ Start Microservices (2 minutes)

**Quick Start (All at once)**:

Open 5 new terminals and run:

**Terminal 1**:
```bash
cd services/AccountService && ./mvnw spring-boot:run
```

**Terminal 2**:
```bash
cd services/paper-service && ./mvnw spring-boot:run
```

**Terminal 3**:
```bash
cd services/"Group Service" && ./mvnw spring-boot:run
```

**Terminal 4**:
```bash
cd services/ReadingWorkflowService && ./mvnw spring-boot:run
```

**Terminal 5**:
```bash
cd services/NotificationService && ./mvnw spring-boot:run
```

✅ Check Eureka Dashboard - all services should be registered!

## 5️⃣ Start Frontend (1 minute)

**New Terminal**:
```bash
cd MSS_loveable/labverse-reader
npm install    # Only first time
npm run dev
```

✅ When you see: `Local: http://localhost:5173/`

## 🎉 You're Ready!

### Access Points

| Service | URL | Purpose |
|---------|-----|---------|
| **Frontend** | http://localhost:5173 | Main application |
| **API Gateway** | http://localhost:8080 | API access |
| **Eureka Dashboard** | http://localhost:9001 | Service registry |
| **MongoDB GUI** | http://localhost:8081 | Database admin |
| **MySQL GUI** | http://localhost:8082 | Database admin |

### First Steps

1. **Open Frontend**: http://localhost:5173
2. **Register** a new account
3. **Import** a paper (try BibTeX or PDF upload)
4. **Create** a reading list
5. **Start reading** and track progress!

## 🆘 Quick Troubleshooting

### Service won't start?
```bash
# Check if port is in use
lsof -i :8080  # Mac/Linux
netstat -ano | findstr :8080  # Windows

# Kill the process if needed
kill -9 <PID>  # Mac/Linux
taskkill /PID <PID> /F  # Windows
```

### Database connection failed?
```bash
# Restart Docker services
docker-compose -f services/docker-stack.yml restart
```

### Eureka shows no services?
- Wait 30-60 seconds for registration
- Check service logs for errors
- Verify Eureka URL in service configs

### Frontend can't connect?
- Ensure Gateway is running (port 8080)
- Check browser console for errors
- Verify all services are in Eureka

## 📖 Next Steps

- **Full Setup Guide**: See `SETUP_GUIDE.md`
- **API Documentation**: See `README.md#api-documentation`
- **Architecture**: See `PROJECT_OVERVIEW.md`
- **Implementation Details**: See `IMPLEMENTATION_SUMMARY.md`

## 🔑 Default Credentials

### Databases
- **MongoDB**: `root` / `root`
- **MySQL**: `root` / `root`

### Application
- No default users - create via registration

## ⚡ Pro Tips

1. **Save time**: Keep Docker running between sessions
2. **Hot reload**: Backend has DevTools, Frontend has Vite HMR
3. **Multiple Eureka**: Run 3 instances for high availability
4. **Swagger UI**: Each service has Swagger at `/v1/api/swagger-ui.html`
5. **Database GUIs**: Use MongoDB Express and phpMyAdmin for easy data viewing

## 🛑 Shutdown

**Stop all services gracefully**:

1. Press `Ctrl+C` in each terminal window
2. Stop Docker:
   ```bash
   cd services
   docker-compose -f docker-stack.yml down
   ```

**Full cleanup** (removes data):
```bash
docker-compose -f docker-stack.yml down -v
```

---

**Happy Researching! 📚✨**

For detailed information, see the main README.md

