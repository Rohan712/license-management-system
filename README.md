# License Management Service

A comprehensive Spring Boot application for managing licenses, subscriptions, and customers based on the OpenAPI 3.0 specification.

## Features

- **User Management**: Admin and Customer authentication with JWT tokens
- **Customer Management**: Full CRUD operations for customer profiles[openapi.yaml](../../Downloads/assignment/openapi.yaml)
- **Subscription Pack Management**: Create and manage subscription plans
- **Subscription Lifecycle**: Request, approve, activate, and manage subscriptions
- **SDK Integration**: API key-based authentication for mobile/desktop SDKs
- **Dashboard**: Admin dashboard with system statistics

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security (JWT + API Key authentication)
- Spring Data JPA
- MySQL Database (configurable to H2/PostgreSQL)
- Lombok
- Maven

## Project Structure

```
src/main/java/com/license/management/
├── config/          # Security configuration
├── controller/      # REST controllers
├── dto/            # Data Transfer Objects
│   ├── request/    # Request DTOs
│   └── response/   # Response DTOs
├── entity/          # JPA entities
├── exception/      # Exception handlers
├── filter/         # Security filters (JWT, API Key)
├── repository/     # JPA repositories
├── service/        # Business logic services
└── util/           # Utility classes
```

## API Endpoints

### Authentication (Public)
- `POST /api/admin/login` - Admin login
- `POST /api/customer/login` - Customer login
- `POST /api/customer/signup` - Customer registration
- `POST /sdk/auth/login` - SDK authentication (generates API key)
- `POST /sdk/auth/signup` - SDK registration (creates account and returns API key)

### Admin APIs (JWT Required)
- `GET /api/v1/admin/dashboard` - Dashboard statistics
- `GET /api/v1/admin/customers` - List customers
- `POST /api/v1/admin/customers` - Create customer
- `GET /api/v1/admin/customers/{id}` - Get customer
- `PUT /api/v1/admin/customers/{id}` - Update customer
- `DELETE /api/v1/admin/customers/{id}` - Delete customer
- `GET /api/v1/admin/subscription-packs` - List packs
- `POST /api/v1/admin/subscription-packs` - Create pack
- `PUT /api/v1/admin/subscription-packs/{id}` - Update pack
- `DELETE /api/v1/admin/subscription-packs/{id}` - Delete pack
- `GET /api/v1/admin/subscriptions` - List subscriptions
- `POST /api/v1/admin/subscriptions/{id}/approve` - Approve subscription
- `POST /api/v1/admin/customers/{id}/assign-subscription` - Assign subscription
- `DELETE /api/v1/admin/customers/{id}/subscription/{subId}` - Unassign subscription

### Customer APIs (JWT Required)
- `GET /api/v1/customer/subscription` - Get current subscription
- `POST /api/v1/customer/subscription` - Request subscription
- `DELETE /api/v1/customer/subscription` - Deactivate subscription
- `GET /api/v1/customer/subscription-history` - Get subscription history

### SDK APIs (API Key Required)
- `GET /sdk/v1/subscription` - Get current subscription
- `POST /sdk/v1/subscription` - Request subscription
- `DELETE /sdk/v1/subscription` - Deactivate subscription
- `GET /sdk/v1/subscription-history` - Get subscription history

## Configuration

Update `application.yml` with your database settings:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/licensemgmt
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update

jwt:
  secret: your-secret-key-at-least-32-characters-long
  expiration: 3600
```

## Running the Application

1. Clone the repository
2. Update `application.yml` with your database configuration
3. Run: `mvn spring-boot:run`
4. The application will automatically create a default admin account on first startup

## Default Admin Account

On first startup, the application automatically creates an admin account with the following credentials:

- **Email**: `admin@license.com`
- **Password**: `Admin@123`

**Important**: Change the admin password after first login for security purposes. The admin account is only created if it doesn't already exist.

## Authentication

### JWT Authentication (Frontend)
1. Login via `/api/admin/login` or `/api/customer/login`
2. Receive JWT token in response
3. Include token in `Authorization: Bearer <token>` header for protected endpoints

### API Key Authentication (SDK)
1. Login via `/sdk/auth/login` with customer credentials
2. Receive API key in response
3. Include API key in `X-API-Key: <api_key>` header for SDK endpoints

## Database Schema

The application uses JPA entities that automatically create the following tables:
- `users` - User accounts (admin/customer)
- `customers` - Customer profiles
- `subscription_packs` - Subscription plans
- `subscriptions` - Subscription assignments
- `api_keys` - SDK API keys

## Testing

Use the provided endpoints with tools like Postman or curl. Example:

```bash
# Admin login (using default credentials)
curl -X POST http://localhost:8080/api/admin/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@license.com","password":"Admin@123"}'

# Customer signup
curl -X POST http://localhost:8080/api/customer/signup \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com","password":"password123","phone":"+1234567890"}'
```

## License

This project is created for educational purposes.

