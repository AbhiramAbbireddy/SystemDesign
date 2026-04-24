# URL Shortener Workspace

This project is now split into two clean parts:

- `backend/` - Spring Boot API, redirect handling, Redis cache, Kafka click tracking, PostgreSQL persistence
- `frontend/` - React + Vite UI for creating short links, browsing recent links, and viewing click analytics

## Run the backend

```bash
cd backend
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend expects PostgreSQL, Redis, and Kafka to be running locally with the values in [backend/src/main/resources/application.properties](/C:/Users/balaj/OneDrive/Desktop/MCCP/com.abhiram/src/SystemDesign/URL-SHORTNER/backend/src/main/resources/application.properties).

## Run the frontend

```bash
cd frontend
npm install
npm run dev
```

If your backend runs on a different host or port, create `frontend/.env` from `frontend/.env.example` and update `VITE_API_BASE_URL`.

## Available backend routes

- `POST /api/urls` with JSON body `{ "longUrl": "https://example.com" }`
- `GET /api/urls`
- `GET /api/urls/{shortCode}/analytics`
- `GET /{shortCode}` for redirect
