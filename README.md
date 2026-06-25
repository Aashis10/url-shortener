# URL Shortener API

![Java](https://img.shields.io/badge/Java-21-orange?style=flat&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen?style=flat&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14-blue?style=flat&logo=postgresql)

A production-ready REST API built with Spring Boot that converts long URLs into short 6-character codes. Users can register, log in with JWT tokens, create short URLs, and track how many times each link has been clicked. Supports optional URL expiry — expired links automatically return a `410 Gone` response. All data is persisted in PostgreSQL with a clean layered architecture (Controller → Service → Repository). 

---

## Features

- User registration and login with JWT
- Shorten any valid URL with auto-generated 6-character alphanumeric code
- Redirect to original URL via short code
- Click count tracking per URL
- Optional URL expiry — returns `410 Gone` after expiry
- Users can only manage their own URLs
- Global exception handling with proper HTTP status codes

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3.4.1 |
| Security | Spring Security, JWT (jjwt 0.12.6) |
| Database | PostgreSQL 14 |
| ORM | Spring Data JPA / Hibernate |
| Build | Maven |

---

## Project Structure

```
src/main/java/com/aashish/urlshortener/
├── config/
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthFilter.java
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   └── UrlController.java
├── dto/
│   ├── ApiResponse.java
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── UrlRequest.java
│   └── UrlResponse.java
├── entity/
│   ├── User.java
│   └── Url.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── UrlNotFoundException.java
├── repository/
│   ├── UserRepository.java
│   └── UrlRepository.java
├── service/
│   ├── AuthService.java
│   ├── JwtService.java
│   └── UrlService.java
└── util/
    └── ShortCodeGenerator.java
```

---

## Getting Started

### Prerequisites
- Java 21
- Maven
- PostgreSQL 14

### Setup

```bash
# Clone the repo
git clone https://github.com/Aashis10/url-shortener.git
cd url-shortener
```

Create the database in PostgreSQL:
```sql
CREATE DATABASE urlshortener;
```

Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/urlshortener
spring.datasource.username=your_username
spring.datasource.password=your_password
jwt.secret=your-256-bit-secret-key
jwt.expiration=86400000
```

Run the app:
```bash
./mvnw spring-boot:run
```

---

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | No | Register new user |
| POST | `/api/auth/login` | No | Login and get JWT token |
| POST | `/api/urls` | Yes | Create a short URL |
| GET | `/{shortCode}` | No | Redirect to original URL |
| GET | `/api/urls/my` | Yes | Get all URLs of logged in user |
| DELETE | `/api/urls/{id}` | Yes | Delete a URL |

---

## Example Requests

**Register**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@gmail.com","password":"123456"}'
```
```json
{"success": true, "message": "User registered successfully"}
```

**Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@gmail.com","password":"123456"}'
```
```json
{"success": true, "message": "Login successful", "data": {"token": "eyJhbGci..."}}
```

**Create Short URL**
```bash
curl -X POST http://localhost:8080/api/urls \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"originalUrl":"https://google.com"}'
```
```json
{
  "success": true,
  "message": "Short URL created",
  "data": {
    "id": 1,
    "shortCode": "7tlUWH",
    "shortUrl": "http://localhost:8080/7tlUWH",
    "originalUrl": "https://google.com",
    "clickCount": 0,
    "expiresAt": null,
    "createdAt": "2026-06-25T09:25:50"
  }
}
```

**Get My URLs**
```bash
curl http://localhost:8080/api/urls/my \
  -H "Authorization: Bearer <token>"
```

---

## Error Responses

| Status | Meaning | When |
|--------|---------|------|
| 400 | Bad Request | Validation failed |
| 401 | Unauthorized | Missing or invalid token |
| 403 | Forbidden | Accessing another user's resource |
| 404 | Not Found | Short code doesn't exist |
| 410 | Gone | URL has expired |
| 500 | Internal Server Error | Unexpected server error |

---

## Future Improvements

- Custom short code alias
- Redis caching for faster redirects
- Rate limiting per user
- Analytics dashboard
- Swagger/OpenAPI documentation
- Docker support
