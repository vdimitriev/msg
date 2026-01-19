# Message Post Application

A secure REST API for managing posts with Google OAuth authentication and JWT token-based authorization.

## Features

- ✅ Full CRUD operations for posts
- ✅ Google OAuth2 authentication
- ✅ JWT token-based authorization
- ✅ Users can only update/delete their own posts
- ✅ Each post includes: title (subject), content (body), author, created date, updated date
- ✅ Spring Security for authentication and authorization
- ✅ H2 in-memory database
- ✅ Flyway database migrations
- ✅ Input validation
- ✅ Global exception handling

## Technology Stack

- Java 17
- Spring Boot 4.0.1
- Spring Security with OAuth2
- Spring Data JPA
- H2 Database
- Flyway
- JWT (JSON Web Tokens)
- Maven

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Google OAuth2 credentials (optional for full OAuth flow)

### Installation

1. Clone the repository
2. Update `src/main/resources/application.properties` with your Google OAuth credentials (optional)
3. Build the project:
   ```bash
   ./mvnw clean install
   ```
4. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

The application will start on `http://localhost:8080`

## API Documentation

### Authentication

#### Simulate Google Login (For Testing)
```http
POST /api/auth/google
Content-Type: application/json

{
  "googleId": "google-user-id-123",
  "email": "user@example.com",
  "name": "John Doe",
  "pictureUrl": "https://example.com/picture.jpg"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "name": "John Doe"
}
```

Use the returned token in the `Authorization` header for all subsequent requests:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Posts API

All endpoints require authentication (JWT token in Authorization header).

#### Get All Posts
```http
GET /api/posts
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "My First Post",
    "content": "This is the content of my post",
    "author": {
      "id": 1,
      "name": "John Doe",
      "email": "user@example.com",
      "pictureUrl": "https://example.com/picture.jpg"
    },
    "createdAt": "2026-01-19T10:00:00Z",
    "updatedAt": "2026-01-19T10:00:00Z"
  }
]
```

#### Get Post by ID
```http
GET /api/posts/{id}
Authorization: Bearer {token}
```

#### Get My Posts
```http
GET /api/posts/my-posts
Authorization: Bearer {token}
```

#### Get Posts by Author
```http
GET /api/posts/author/{authorId}
Authorization: Bearer {token}
```

#### Create Post
```http
POST /api/posts
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "My Post Title",
  "content": "This is the content of my post"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "title": "My Post Title",
  "content": "This is the content of my post",
  "author": {
    "id": 1,
    "name": "John Doe",
    "email": "user@example.com",
    "pictureUrl": "https://example.com/picture.jpg"
  },
  "createdAt": "2026-01-19T10:00:00Z",
  "updatedAt": "2026-01-19T10:00:00Z"
}
```

#### Update Post
```http
PUT /api/posts/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Updated Title",
  "content": "Updated content"
}
```

**Note:** Only the post author can update their post. Returns `403 Forbidden` otherwise.

#### Delete Post
```http
DELETE /api/posts/{id}
Authorization: Bearer {token}
```

**Response:** `204 No Content`

**Note:** Only the post author can delete their post. Returns `403 Forbidden` otherwise.

## Testing the API

### Using cURL

1. **Authenticate:**
```bash
curl -X POST http://localhost:8080/api/auth/google \
  -H "Content-Type: application/json" \
  -d '{
    "googleId": "google-123",
    "email": "test@example.com",
    "name": "Test User",
    "pictureUrl": "https://example.com/pic.jpg"
  }'
```

2. **Create a Post:**
```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "title": "My First Post",
    "content": "Hello World!"
  }'
```

3. **Get All Posts:**
```bash
curl -X GET http://localhost:8080/api/posts \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

4. **Update a Post:**
```bash
curl -X PUT http://localhost:8080/api/posts/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "title": "Updated Title",
    "content": "Updated content"
  }'
```

5. **Delete a Post:**
```bash
curl -X DELETE http://localhost:8080/api/posts/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Security Features

1. **Authentication:** All endpoints (except `/api/auth/**`) require valid JWT token
2. **Authorization:** Users can only update/delete their own posts
3. **Google OAuth2:** Integration ready for production Google OAuth flow
4. **JWT Tokens:** Secure token-based authentication with 24-hour expiration
5. **CORS:** Configured for cross-origin requests
6. **Input Validation:** Request DTOs validated with Jakarta Validation

## Error Responses

The API returns consistent error responses:

```json
{
  "error": "NOT_FOUND",
  "message": "Post not found with id: 123",
  "status": 404,
  "timestamp": 1705660800000
}
```

Error codes:
- `400` - Bad Request (validation errors)
- `401` - Unauthorized (missing or invalid token)
- `403` - Forbidden (not authorized to perform action)
- `404` - Not Found (resource not found)
- `500` - Internal Server Error

## Database

The application uses H2 in-memory database. You can access the H2 console at:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:msgdb`
- Username: `msg`
- Password: `msg`

## Production Considerations

For production deployment:

1. **Replace H2 with PostgreSQL:**
   - Update `pom.xml` with PostgreSQL driver
   - Update `application.properties` with PostgreSQL connection details

2. **Configure Google OAuth:**
   - Create OAuth2 credentials in Google Cloud Console
   - Update `spring.security.oauth2.client.registration.google.client-id` and `client-secret`
   - Configure authorized redirect URIs

3. **Secure JWT Secret:**
   - Use a strong, randomly generated secret key
   - Store in environment variables or secure vault

4. **Enable HTTPS:**
   - Configure SSL certificates
   - Update CORS configuration

5. **Add Rate Limiting:**
   - Implement API rate limiting
   - Add request throttling

## Architecture

```
┌─────────────────┐
│   Controllers   │ - REST API endpoints
├─────────────────┤
│    Services     │ - Business logic
├─────────────────┤
│  Repositories   │ - Data access layer
├─────────────────┤
│    Entities     │ - JPA entities
└─────────────────┘

Security Layer:
- JwtAuthenticationFilter
- SecurityConfig
- UserPrincipal
```

## License

This project is created for demonstration purposes.
