# Agent Guidelines for Enterprise Online Banking System

## Build & Test Commands

### Core Commands
- **Build**: `mvn clean compile` - Compile the project
- **Package**: `mvn clean package` - Build JAR file (output: target/demo-1.0.0.jar)
- **Run**: `mvn spring-boot:run` - Start the application (runs on port 8080)
- **Test**: `mvn test` - Run all tests
- **Run single test**: `mvn test -Dtest=ClassName` or `mvn test -Dtest=ClassName#methodName`
- **Clean**: `mvn clean` - Remove target directory

### Database Setup
- PostgreSQL required on localhost:5432
- Database name: springdemo
- Initialize schema: `psql -d springdemo -f src/main/resources/db/schema.sql`
- Update credentials in src/main/resources/application.yml if needed

## Tech Stack
- Java 21
- Spring Boot 3.2.0
- MyBatis Plus 3.5.5
- PostgreSQL Driver
- Lombok

## Project Structure

```
src/main/java/com/example/demo/
├── common/           # Common utilities and exceptions
│   ├── Result.java           # Unified API response wrapper
│   ├── PageResult.java       # Paginated response wrapper
│   ├── ErrorCode.java        # Error code constants
│   ├── BusinessException.java
│   └── GlobalExceptionHandler.java
├── config/           # Configuration classes
│   └── MybatisPlusConfig.java
├── controller/       # REST controllers
│   ├── AuthController.java
│   ├── AccountController.java
│   ├── TransactionController.java
│   ├── TransferController.java
│   └── LogController.java
├── dto/              # Data Transfer Objects
│   ├── LoginRequest.java
│   ├── ChangePasswordRequest.java
│   ├── TransferRequest.java
│   ├── ApproveRequest.java
│   ├── UserInfoResponse.java
│   ├── AccountOverviewResponse.java
│   └── TransactionStatisticsResponse.java
├── entity/           # Database entities
│   ├── User.java
│   ├── Account.java
│   ├── Transaction.java
│   ├── TransferOrder.java
│   └── OperationLog.java
├── mapper/           # MyBatis mappers
│   ├── UserMapper.java
│   ├── AccountMapper.java
│   ├── TransactionMapper.java
│   ├── TransferOrderMapper.java
│   └── OperationLogMapper.java
└── service/          # Business logic
    ├── UserService.java
    ├── AccountService.java
    ├── TransactionService.java
    ├── TransferOrderService.java
    ├── OperationLogService.java
    └── impl/         # Service implementations
```

## API Endpoints

### Authentication
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/auth/login | User login |
| POST | /api/auth/logout | User logout |
| GET | /api/auth/info | Get current user info |
| POST | /api/auth/password | Change password |

### Accounts
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/accounts | List all accounts |
| GET | /api/accounts/{id} | Get account details |
| GET | /api/accounts/{id}/balance | Get account balance |
| GET | /api/accounts/{id}/overview | Get account overview |

### Transactions
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/transactions | List transactions (paginated) |
| GET | /api/transactions/{id} | Get transaction details |
| GET | /api/transactions/statistics | Get transaction statistics |

### Transfers
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/transfers | Create transfer order |
| GET | /api/transfers | List transfer orders |
| GET | /api/transfers/{id} | Get transfer details |
| POST | /api/transfers/{id}/approve | Approve transfer |
| POST | /api/transfers/{id}/reject | Reject transfer |
| POST | /api/transfers/{id}/cancel | Cancel transfer |

### Logs
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/logs | List operation logs |

## Code Style Guidelines

### Package Structure
- Base package: `com.example.demo`
- Sub-packages: controller, service, service.impl, entity, mapper, dto, common, config
- All package names must be lowercase

### Imports
- Group imports alphabetically within sections
- Order: Java stdlib, third-party, project imports
- Use `import com.*` patterns, avoid wildcards

### Naming Conventions
- **Classes**: PascalCase (e.g., UserController, UserServiceImpl)
- **Interfaces**: PascalCase (e.g., UserService, not IUserService)
- **Methods**: camelCase (e.g., getById, save)
- **Variables**: camelCase
- **Constants**: UPPER_SNAKE_CASE
- **Packages**: all lowercase

### Controller Guidelines
- Use `@RestController` for REST endpoints
- Add `@RequestMapping` at class level for base path
- Use specific mapping annotations: `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- Keep logic minimal, delegate to service layer
- Path variables: `@PathVariable Long id`
- Request bodies: `@RequestBody RequestDto request`
- Return `Result<T>` wrapper for unified response

### Service Layer
- Interface in `service` package
- Implementation in `service.impl` package
- Extend MyBatis Plus `IService<Entity>` for interface
- Extend `ServiceImpl<Mapper, Entity>` for implementation
- Annotate impl classes with `@Service`
- Use `@Transactional` for methods that modify data

### Entity Guidelines
- Use Lombok `@Data` annotation
- Annotate with `@TableName("table_name")` for MyBatis Plus
- Use `@TableId(type = IdType.AUTO)` for auto-increment primary keys
- Use proper types: Long for IDs, BigDecimal for money, LocalDateTime for timestamps
- Match field names to DB columns (camelCase mapped to snake_case automatically)

### Mapper Guidelines
- Annotate with `@Mapper`
- Extend MyBatis Plus `BaseMapper<Entity>`
- Place in `mapper` package
- Custom queries using `@Select`, `@Update` annotations

### DTO Guidelines
- Use for request/response objects
- Place in `dto` package
- Use Lombok `@Data` annotation
- Name with Request/Response suffix

### Error Handling
- Use `BusinessException` for business logic errors
- Use `ErrorCode` constants for error codes
- Global exception handler returns `Result<Void>` with error code and message

### General
- Keep classes focused and single-responsibility
- Avoid comments unless explaining complex logic
- Follow Spring Boot and MyBatis Plus conventions over custom patterns

## Test Accounts
All accounts have password: `admin123` (MD5 hashed in database)
- admin - Administrator (ADMIN role)
- manager - Financial Manager (MANAGER role)
- operator - Operator (OPERATOR role)