# Parish SaaS Platform

> Multi-tenant SaaS platform built with Java 21 + Spring Boot 3.x — Modular Monolith architecture designed to scale to millions of users.

---

## 🏗️ Architecture Overview

### Design Principles

| Principle          | Implementation                                                     |
| ------------------ | ------------------------------------------------------------------ |
| **Architecture**   | Modular Monolith (microservice-ready)                              |
| **Domain Design**  | Clean Architecture + DDD-lite                                      |
| **Multi-tenancy**  | Shared database, `tenant_id` strategy                              |
| **Authentication** | Stateless JWT                                                      |
| **Authorization**  | Role-based (RBAC) + Tenant-scoped                                  |
| **Data Isolation** | Hibernate `@Filter` + TenantEntityListener + TenantAwareRepository |

### Technology Stack

- **Runtime**: Java 21 (LTS)
- **Framework**: Spring Boot 3.4.3
- **Build**: Maven
- **Database**: PostgreSQL 16
- **Cache**: Redis 7
- **Migrations**: Flyway
- **API Docs**: SpringDoc OpenAPI (Swagger UI)
- **Mapping**: MapStruct + Lombok
- **Containerization**: Docker + Docker Compose

---

## 📁 Project Structure

```
src/main/java/com/platform/
├── PlatformApplication.java          # Entry point
│
├── shared/                           # Cross-cutting concerns
│   ├── config/                       # Spring configurations
│   │   ├── SecurityConfig.java       # JWT + RBAC
│   │   ├── RedisConfig.java          # Cache manager
│   │   ├── WebMvcConfig.java         # Interceptors
│   │   ├── JpaConfig.java            # TenantAwareRepository base
│   │   └── OpenApiConfig.java        # Swagger
│   ├── security/                     # Auth infrastructure
│   │   ├── JwtTokenProvider.java     # Token generation/parsing
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── JwtAuthenticationEntryPoint.java
│   │   ├── TenantPermissionEvaluator.java
│   │   ├── UserPrincipal.java
│   │   └── Roles.java
│   ├── tenant/                       # Multi-tenant infrastructure
│   │   ├── TenantContext.java        # ThreadLocal holder
│   │   ├── TenantInterceptor.java    # Subdomain/domain resolver
│   │   ├── TenantEntityListener.java # Auto-inject tenant_id
│   │   ├── TenantAware.java          # Interface for entities
│   │   ├── TenantAwareRepository.java# Auto-filter base repo
│   │   └── TenantHibernateFilter.java
│   ├── base/                         # Base classes
│   │   ├── BaseEntity.java           # UUID + timestamps + soft delete
│   │   ├── BaseTenantEntity.java     # BaseEntity + tenant_id + @Filter
│   │   └── ApiResponse.java          # Standard response wrapper
│   ├── exception/                    # Exception handling
│   │   ├── PlatformException.java    # Base exception
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── BusinessException.java
│   │   ├── UnauthorizedException.java
│   │   ├── ForbiddenException.java
│   │   └── TenantResolutionException.java
│   └── util/                         # Utilities
│       ├── SecurityUtils.java
│       ├── RequestLoggingFilter.java
│       └── RateLimiter.java
│
└── modules/                          # Business modules
    ├── auth/                         # Authentication
    ├── tenant/                       # Tenant management
    ├── user/                         # User management
    ├── website/                      # Storefront config
    ├── content/                      # Product catalog
    ├── order/                        # Order management
    ├── billing/                      # Subscriptions & payments
    └── analytics/                    # Dashboard & reporting
```

### Module Internal Structure (DDD-lite)

Each module follows this structure:

```
module-name/
├── controller/           # HTTP layer only (thin)
├── application/          # Use-case orchestration
├── domain/
│   ├── model/           # Business domain models (no JPA)
│   ├── repository/      # Domain repository interfaces
│   └── service/         # Business logic
├── infrastructure/
│   ├── entity/          # JPA entities
│   ├── repository/      # JPA implementations
│   └── mapper/          # Entity ↔ Domain mappers
└── dto/                 # Request/Response DTOs
```

**Dependency Rules:**

- `controller` → `application` → `domain`
- `infrastructure` implements `domain` interfaces
- `domain` **NEVER** depends on `infrastructure`
- `controller` **NEVER** contains business logic

---

## 🔐 Multi-Tenant Design

### How It Works

Tenant isolation is enforced at **4 layers**:

1. **HTTP Layer**: `TenantInterceptor` resolves tenant from subdomain/custom domain and sets `TenantContext`
2. **JPA Persist**: `TenantEntityListener` auto-injects `tenant_id` on every `@PrePersist`
3. **JPA Query**: `TenantAwareRepository` enables Hibernate `@Filter` on every query
4. **JPA Update**: `TenantEntityListener` validates `tenant_id` on every `@PreUpdate` to prevent cross-tenant writes

### Tenant Resolution Strategy

```
Request: https://tenant1.platform.com/api/v1/products
    ↓
TenantInterceptor:
    1. Check X-Tenant-ID header (testing/internal)
    2. Extract subdomain: "tenant1" → Redis lookup → tenant UUID
    3. Check custom domain mapping → Redis lookup → tenant UUID
    ↓
TenantContext.setTenantId(uuid)
    ↓
All queries auto-filtered by tenant_id
```

### Safety Guarantees

- **You cannot persist** a tenant-scoped entity without a TenantContext → throws `IllegalStateException`
- **You cannot query** across tenants → Hibernate `@Filter` is auto-enabled
- **You cannot modify** another tenant's entity → `@PreUpdate` validation throws `SecurityException`

---

## 👥 Roles & Permissions

| Role             | Scope         | Capabilities                            |
| ---------------- | ------------- | --------------------------------------- |
| `PLATFORM_ADMIN` | Platform-wide | Manage tenants, plans, platform config  |
| `TENANT_OWNER`   | Single tenant | Full tenant management, staff, settings |
| `TENANT_STAFF`   | Single tenant | Products, orders, customers             |
| `CUSTOMER`       | Single tenant | Browse, purchase, view own orders       |

JWT token contains: `userId`, `tenantId`, `email`, `role`

---

## 🚀 Quick Start

### Prerequisites

- Java 21+
- Docker & Docker Compose
- Maven 3.9+ (or use included wrapper)

### Run with Docker

```bash
# Start all services
docker-compose up -d

# The app will start at http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### Run for Development

```bash
# Start only infrastructure
docker-compose up -d postgres redis

# Run the application
./mvnw spring-boot:run
```

### Default Credentials

| User           | Email              | Password     |
| -------------- | ------------------ | ------------ |
| Platform Admin | admin@platform.com | Admin@123456 |

---

## 📊 API Endpoints

| Module           | Base Path              | Auth Required      |
| ---------------- | ---------------------- | ------------------ |
| Auth             | `/api/v1/auth/**`      | No                 |
| Platform (Admin) | `/api/v1/platform/**`  | PLATFORM_ADMIN     |
| Users            | `/api/v1/users/**`     | TENANT_OWNER/STAFF |
| Website          | `/api/v1/website/**`   | Authenticated      |
| Products         | `/api/v1/products/**`  | TENANT_STAFF       |
| Orders           | `/api/v1/orders/**`    | TENANT_STAFF       |
| Billing          | `/api/v1/billing/**`   | TENANT_OWNER       |
| Analytics        | `/api/v1/analytics/**` | TENANT_STAFF       |
| Health           | `/actuator/health`     | No                 |

---

## 🔧 How to Add a New Module

1. **Create the module package** under `com.platform.modules.mymodule`

2. **Follow the DDD-lite structure:**

   ```
   mymodule/
   ├── controller/MyController.java
   ├── application/MyApplicationService.java
   ├── domain/
   │   ├── model/MyDomainModel.java
   │   ├── repository/MyDomainRepository.java
   │   └── service/MyDomainService.java
   ├── infrastructure/
   │   ├── entity/MyEntity.java (extends BaseTenantEntity)
   │   ├── repository/MyJpaRepository.java
   │   └── mapper/MyEntityMapper.java
   └── dto/
       ├── MyRequest.java
       └── MyResponse.java
   ```

3. **Entity must extend `BaseTenantEntity`** for tenant-scoped data (or `BaseEntity` for platform-level)

4. **Add Flyway migration** in `src/main/resources/db/migration/V{N}__description.sql`

5. **Use `@PreAuthorize`** with role constants from `Roles.java`

6. That's it! Tenant isolation, auditing, and soft delete are automatic.

---

## 📈 Scaling Strategy

### Phase 1: Vertical Scaling (Current)

- Optimize PostgreSQL (connection pooling, read replicas)
- Redis for hot data caching
- Add database read replicas

### Phase 2: Horizontal Scaling

- Deploy multiple app instances behind a load balancer
- Sticky sessions not needed (stateless JWT)
- Redis cluster for shared cache/sessions

### Phase 3: Module Extraction

Because each module follows Clean Architecture:

- Modules have NO cyclic dependencies
- Domain logic is isolated from infrastructure
- Each module can be extracted into a separate service by:
  1. Creating a new Spring Boot project
  2. Moving the module package
  3. Replacing direct calls with REST/gRPC/messaging
  4. Pointing to a separate database

### Phase 4: Database Partitioning

- Partition tables by `tenant_id` (PostgreSQL table partitioning)
- Or migrate high-traffic tenants to dedicated databases
- The `TenantContext` + `TenantAwareRepository` pattern makes this transparent

---

## 🐳 Infrastructure

### Docker Services

| Service  | Image              | Port | Purpose                 |
| -------- | ------------------ | ---- | ----------------------- |
| app      | Custom build       | 8080 | Application             |
| postgres | postgres:16-alpine | 5432 | Primary database        |
| redis    | redis:7-alpine     | 6379 | Caching + rate limiting |

### Environment Variables

| Variable          | Default        | Description          |
| ----------------- | -------------- | -------------------- |
| `DB_HOST`         | localhost      | PostgreSQL host      |
| `DB_PORT`         | 5432           | PostgreSQL port      |
| `DB_NAME`         | parish_saas    | Database name        |
| `DB_USERNAME`     | postgres       | DB username          |
| `DB_PASSWORD`     | postgres       | DB password          |
| `REDIS_HOST`      | localhost      | Redis host           |
| `REDIS_PORT`      | 6379           | Redis port           |
| `JWT_SECRET`      | (default)      | JWT signing secret   |
| `PLATFORM_DOMAIN` | platform.local | Platform base domain |

---

## 📋 Architecture Decision Records

### Why Shared Database with tenant_id?

- Simpler ops: one database to manage, backup, and monitor
- Better resource utilization at scale
- PostgreSQL handles billions of rows with proper indexing
- Row-level security can be added later as defense-in-depth
- Matches Shopify's proven approach

### Why Modular Monolith?

- Faster development: no network overhead, transactions are simple
- Easier debugging: single process, single log stream
- Can extract modules into microservices later when needed
- The Clean Architecture boundaries enable this extraction

### Why Hibernate @Filter for Tenant Isolation?

- Transparent: developers don't write `WHERE tenant_id = ?`
- Enforced: impossible to bypass accidentally
- Performance: PostgreSQL optimizes the condition with indexes
- Combined with `TenantEntityListener` for write protection

---

## License

Proprietary - All rights reserved.
