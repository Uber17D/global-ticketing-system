# Global Real-Time Event Ticketing System

Phase 1 contains the Maven multi-module project skeleton for the global event ticketing platform.

## Modules

| Module | Purpose |
| --- | --- |
| `shared-common` | Shared contracts and cross-service constants |
| `api-gateway` | Edge service for routing and security entry points |
| `event-service` | Event catalog and seat inventory ownership |
| `booking-service` | Seat locking, booking orchestration, and waitlist ownership |
| `payment-service` | Payment simulation and payment event ownership |
| `notification-service` | Booking confirmation notification handling |

## Build

```bash
./mvnw clean verify
```

On Windows:

```powershell
.\mvnw.cmd clean verify
```

The wrapper scripts download Maven 3.9.9 into `.mvn/` when Maven is not already installed.

## Local Infrastructure

Phase 2 adds Docker Compose infrastructure for PostgreSQL 16, Redis 7, Zookeeper, and Kafka.

```bash
cp .env.example .env
docker compose up -d
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
docker compose up -d
```

Kafka topics are created by the `kafka-init` container:

| Topic |
| --- |
| `booking-requested` |
| `booking-confirmed` |
| `booking-cancelled` |
| `payment-success` |
| `payment-failed` |

PostgreSQL initializes one database per service: `event_service`, `booking_service`, `payment_service`, and `notification_service`.

## Shared Common Library

Phase 3 adds reusable cross-service contracts in `shared-common`:

| Area | Contents |
| --- | --- |
| Messaging | Kafka topic names, event type names, event envelope, booking/payment event payloads |
| Redis | Canonical bitmap, seat lock, waitlist keys, and the 5-minute seat lock TTL |
| Errors | Common exception hierarchy, error codes, and API error response model |
| Observability | Servlet and reactive correlation ID filters with MDC/Reactor context support |
| Domain | Shared booking, payment, seat status, and money value object |

## Event Service

Phase 4 implements the Event Service:

| API | Description |
| --- | --- |
| `GET /events` | Paginated event catalog with optional `city`, `category`, `status`, `startsAfter`, `startsBefore`, `page`, `size`, and `sort` filters |
| `GET /events/{id}` | Event detail |
| `GET /events/{id}/availability` | Seat availability from PostgreSQL seats plus Redis bitmap and lock keys |

The service runs on port `8081`, exposes OpenAPI at `/swagger-ui.html`, metrics at `/actuator/prometheus`, and seeds two sample events through Flyway.

Run the Event Service locally after infrastructure is up:

```powershell
.\mvnw.cmd -pl shared-common install -DskipTests
.\mvnw.cmd -pl event-service spring-boot:run
```

Or use the Windows helper, which starts infrastructure, waits for ports, installs `shared-common`, and runs the service:

```powershell
.\scripts\run-event-service.ps1
```

Check it from another PowerShell window:

```powershell
curl.exe http://localhost:8081/actuator/health
curl.exe http://localhost:8081/events
curl.exe http://localhost:8081/events/11111111-1111-1111-1111-111111111111/availability
```

## Booking Service

Phase 5 implements the Booking Service:

| API | Description |
| --- | --- |
| `POST /lock-seat` | Atomically locks a seat in Redis with a Lua script and a 5-minute TTL |
| `POST /book` | Reserves the seat lock for a booking, simulates payment, and publishes `booking-requested` |
| `POST /cancel` | Cancels a requested or confirmed booking and releases the Redis seat state |
| `POST /waitlist` | Persists a waitlist entry and appends the user to `waitlist:{eventId}` in Redis |
| `GET /booking/{id}` | Returns persisted booking status |

The service runs on port `8082`, exposes OpenAPI at `/swagger-ui.html`, and metrics at `/actuator/prometheus`.

Run the Booking Service locally after Phase 2 infrastructure is up:

```powershell
.\mvnw.cmd -pl shared-common install -DskipTests
.\mvnw.cmd -pl booking-service spring-boot:run
```

Check it from another PowerShell window:

```powershell
curl.exe http://localhost:8082/actuator/health

$lockBody = @{
  eventId = "11111111-1111-1111-1111-111111111111"
  seatId = "A-2"
  userId = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
} | ConvertTo-Json

$lock = Invoke-RestMethod -Uri "http://localhost:8082/lock-seat" -Method Post -ContentType "application/json" -Body $lockBody

$bookBody = @{
  eventId = "11111111-1111-1111-1111-111111111111"
  seatId = "A-2"
  userId = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
  lockToken = $lock.lockToken
  simulatePaymentFailure = $false
} | ConvertTo-Json

$book = Invoke-RestMethod -Uri "http://localhost:8082/book" -Method Post -ContentType "application/json" -Body $bookBody
Start-Sleep -Seconds 5
Invoke-RestMethod "http://localhost:8082/booking/$($book.bookingId)"
curl.exe http://localhost:8082/actuator/prometheus
```

## Payment Service

Phase 6 implements the Payment Service:

| API | Description |
| --- | --- |
| `POST /payments` | Simulates a payment, persists the result, and publishes `payment-success` or `payment-failed` |
| `GET /payments/{id}` | Returns persisted payment ledger state |

The service consumes `payment-success` and `payment-failed` events, stores a payment ledger in PostgreSQL, runs on port `8083`, exposes OpenAPI at `/swagger-ui.html`, and exposes metrics at `/actuator/prometheus`.

Run the Payment Service locally after Phase 2 infrastructure is up:

```powershell
.\mvnw.cmd -pl shared-common install -DskipTests
.\mvnw.cmd -pl payment-service spring-boot:run
```

Check it from another PowerShell window:

```powershell
curl.exe http://localhost:8083/actuator/health

$paymentBody = @{
  bookingId = "33333333-3333-3333-3333-333333333333"
  eventId = "11111111-1111-1111-1111-111111111111"
  userId = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
  amount = 2500.00
  currency = "INR"
  simulateFailure = $false
} | ConvertTo-Json

$payment = Invoke-RestMethod -Uri "http://localhost:8083/payments" -Method Post -ContentType "application/json" -Body $paymentBody
$payment

Invoke-RestMethod "http://localhost:8083/payments/$($payment.paymentId)"
curl.exe http://localhost:8083/v3/api-docs
curl.exe http://localhost:8083/actuator/prometheus
```

## Frontend Console

The browser console runs on port `5173` and proxies browser calls to the local services on ports `8081`, `8082`, and `8083`.

Start these in separate PowerShell windows:

```powershell
cd "C:\Users\MAHESH\Documents\New project\global-ticketing-system"
.\scripts\run-event-service.ps1
.\scripts\run-booking-service.ps1 -SkipDockerStart
.\scripts\run-payment-service.ps1 -SkipDockerStart
```

Then start the frontend:

```powershell
cd "C:\Users\MAHESH\Documents\New project\global-ticketing-system"
.\scripts\run-frontend.ps1
```

Open:

```text
http://localhost:5173
```

The console shows service health, event availability, seat locking, booking, waitlist, and payment lookup in one screen.

Check frontend syntax:

```powershell
cd "C:\Users\MAHESH\Documents\New project\global-ticketing-system\frontend"
npm run check
```
