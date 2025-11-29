# Multi-Tenant Resource Management System

A comprehensive backend system for managing multiple organizations (tenants) with isolated data using a schema-per-tenant approach, JWT authentication, and role-based access control.

## Features

### Core Features
- ✅ **Multi-Tenancy**: Schema-per-tenant isolation for complete data segregation
- ✅ **Authentication**: JWT-based authentication with tenant-aware claims
- ✅ **Authorization**: Role-based access control (SUPER_ADMIN, ADMIN, MANAGER, EMPLOYEE)
- ✅ **Audit Logging**: Comprehensive logging of all create, update, and delete actions
- ✅ **Soft Deletes**: Soft delete support for users and resources
- ✅ **Quota Management**: 
  - Maximum 50 users per tenant
  - Maximum 500 resources per tenant
  - Maximum 10 resources per user

### Advanced Features
- ✅ **Search & Filtering**: Advanced search with filters for name, owner, and pagination
- ✅ **Redis Caching**: Caching for frequently accessed resources
- ✅ **Rate Limiting**: 100 requests per minute per tenant using Bucket4j
- ✅ **API Documentation**: Interactive Swagger UI documentation
- ✅ **Performance Optimization**: Database indexes and connection pooling

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: MySQL 8.x
- **ORM**: Hibernate with multi-tenancy support
- **Security**: Spring Security + JWT (jjwt 0.12.3)
- **Caching**: Redis with Spring Cache
- **Rate Limiting**: Bucket4j
- **API Documentation**: SpringDoc OpenAPI 2.3.0
- **Build Tool**: Maven

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Application                       │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   │ HTTP + JWT Token + X-Tenant-ID Header
                   │
┌──────────────────▼──────────────────────────────────────────┐
│              Spring Boot Application                         │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  TenantInterceptor → TenantContext (Thread Local)     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  JWT Filter → Spring Security → Controllers           │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Service Layer → Quota Validation → Audit Logging     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Hibernate Multi-Tenancy → Schema Resolver            │  │
│  └──────────────────────────────────────────────────────┘  │
└──────────────────┬──────────────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────────────┐
│                    MySQL Database                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ master_tenant│  │ tenant_acme  │  │ tenant_xyz   │      │
│  │  - tenants   │  │  - users     │  │  - users     │      │
│  │  - super_    │  │  - resources │  │  - resources │      │
│  │    admins    │  │  - audit_logs│  │  - audit_logs│      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

## Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: 3.8 or higher
- **MySQL**: 8.0 or higher
- **Redis**: 6.x or higher (optional, for caching)

## Installation & Setup

### 1. Clone the Repository

```bash
cd "c:\Users\ajdes\Downloads\Edstruments HR\edstruments"
```

### 2. Configure Database

Create the master database:

```sql
CREATE DATABASE master_tenant;
```

Create a MySQL user with schema creation privileges:

```sql
CREATE USER 'multitenant_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON *.* TO 'multitenant_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Update Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/master_tenant?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_db_password

# JWT Secret (Change this to a secure random string)
jwt.secret=your-256-bit-secret-key-here

# Super Admin Credentials (Change these!)
super.admin.username=superadmin
super.admin.password=YourStrongPassword@123

# Redis (optional - comment out if not using caching)
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api`

### 6. Access API Documentation

Open Swagger UI in your browser:
```
http://localhost:8080/swagger-ui.html
```

## API Endpoints

### Authentication

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| POST | `/api/auth/login` | Login and get JWT token | Public |

### Tenant Management (Super Admin Only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/tenants` | Create new tenant |
| GET | `/api/tenants` | Get all tenants |
| GET | `/api/tenants/{id}` | Get tenant by ID |
| PUT | `/api/tenants/{id}` | Update tenant configuration |
| DELETE | `/api/tenants/{id}` | Delete tenant and all data |

### User Management (Admin Only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create user |
| GET | `/api/users` | Get all users in tenant |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user (soft delete) |

### Resource Management

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/resources` | Create resource | ADMIN, MANAGER |
| GET | `/api/resources` | List resources (paginated) | ADMIN, MANAGER, EMPLOYEE |
| GET | `/api/resources/{id}` | Get resource by ID | ADMIN, MANAGER, EMPLOYEE |
| GET | `/api/resources/search` | Search resources | ADMIN, MANAGER, EMPLOYEE |
| PUT | `/api/resources/{id}` | Update resource | ADMIN, MANAGER |
| DELETE | `/api/resources/{id}` | Delete resource (soft delete) | ADMIN, MANAGER |

### Audit Logs (Admin Only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/audit-logs` | Get all audit logs |
| GET | `/api/audit-logs/by-user/{userId}` | Get logs by user |
| GET | `/api/audit-logs/by-action/{action}` | Get logs by action |
| GET | `/api/audit-logs/by-date-range` | Get logs by date range |

## Usage Examples

### 1. Super Admin Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "superadmin",
    "password": "SuperAdmin@123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "username": "superadmin",
  "role": "SUPER_ADMIN"
}
```

### 2. Create Tenant

```bash
curl -X POST http://localhost:8080/api/tenants \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation",
    "maxUsers": 50,
    "maxResources": 500
  }'
```

### 3. Create User (Admin)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-Tenant-ID: tenant_acme_corporation" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "password": "SecurePass@123",
    "role": "MANAGER",
    "email": "john@acme.com",
    "fullName": "John Doe"
  }'
```

### 4. Create Resource (Manager)

```bash
curl -X POST http://localhost:8080/api/resources \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-Tenant-ID: tenant_acme_corporation" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Project Alpha",
    "description": "Main project resource"
  }'
```

### 5. Search Resources

```bash
curl -X GET "http://localhost:8080/api/resources/search?name=project&page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-Tenant-ID: tenant_acme_corporation"
```

## Design Decisions

### Why Schema-Per-Tenant?

- **Strong Data Isolation**: Each tenant has a completely separate database schema
- **Security**: Prevents data leakage between tenants even in case of application bugs
- **Compliance**: Meets strict data isolation requirements for certain industries
- **Customization**: Easy to have tenant-specific schema modifications
- **Backup/Restore**: Can backup/restore individual tenant data

**Trade-offs**: Requires more database resources compared to shared schema approach.

### Why JWT over Session-Based Auth?

- **Stateless**: No server-side session storage needed
- **Scalability**: Easy to scale horizontally
- **Cross-Domain**: Works across different domains
- **Mobile-Friendly**: Ideal for mobile applications
- **Tenant Information**: Can embed tenant ID in token to avoid additional lookups

### Why Soft Deletes?

- **Data Recovery**: Deleted data can be recovered
- **Audit Trail**: Maintains complete history
- **Compliance**: Required for many regulatory frameworks
- **Analytics**: Allows analysis of deleted data

## Business Rules

1. **User Quota**: Maximum 50 users per tenant
2. **Resource Quota**: Maximum 500 resources per tenant
3. **Per-User Resource Quota**: Maximum 10 resources per user
4. **Tenant Isolation**: Users can only access data within their tenant
5. **Audit Logging**: All create, update, delete operations are logged
6. **Rate Limiting**: 100 API requests per minute per tenant

## Testing

### Run All Tests

```bash
mvn test
```

### Run Integration Tests

```bash
mvn verify
```

## Troubleshooting

### Issue: "Failed to load ApplicationContext"

**Solution**: Ensure MySQL is running and credentials in `application.properties` are correct.

### Issue: "Tenant not found"

**Solution**: Ensure `X-Tenant-ID` header contains the correct schema name (e.g., "tenant_acme_corporation")

### Issue: Redis connection failed

**Solution**: If not using Redis caching, comment out Redis properties in `application.properties`:
```properties
# spring.data.redis.host=localhost
# spring.data.redis.port=6379
```

### Issue: Rate limit errors

**Solution**: Rate limiting allows 100 requests/minute per tenant. Wait or adjust limits in `RateLimitingFilter.java`.

## Performance Optimization

- **Database Indexes**: All foreign keys and frequently queried columns are indexed
- **Connection Pooling**: HikariCP with optimized pool size (min: 5, max: 20)
- **Caching**: Redis caching for GET /resources endpoint (10-minute TTL)
- **Lazy Loading**: Entity relationships use lazy loading to reduce query overhead
- **Batch Processing**: Hibernate batch size set to 20 for bulk operations

## Security Best Practices

1. **Change default super admin password** immediately after first login
2. **Use strong JWT secret** - minimum 256 bits
3. **Enable HTTPS** in production
4. **Regular security audits** via audit logs
5. **Monitor rate limiting** to detect potential attacks
6. **Regular backups** of master schema and tenant schemas

## Future Enhancements

- [ ] Dynamic quota configuration per tenant
- [ ] Tenant-specific customizations via feature flags
- [ ] Event-driven audit logging using message queues
- [ ] Export audit logs to external systems
- [ ] Advanced RBAC with custom permissions
- [ ] Multi-region support for global tenants

## License

This project is developed for Edstruments as part of the Senior Backend Developer assignment.

## Contact

For questions or support, contact: [Your Contact Information]

---

**Note**: This is a production-ready implementation with all required features plus bonus features (caching, rate limiting, comprehensive tests, dynamic quotas support).
