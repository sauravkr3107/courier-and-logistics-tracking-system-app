# Courier & Logistics Tracking System

A beginner-friendly **Spring Boot REST API** project for managing courier shipments, customers, warehouses, delivery agents, packages, payments and tracking history.

Built with **Java 17 + Maven + Spring Boot + Spring Data JPA + PostgreSQL + Spring Security**.

> This project contains only the entities and APIs given in the project requirement. It has **no frontend**, and it is **not deployed or pushed to GitHub**.

---

## 1. Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Maven | Build tool |
| Spring Boot 3.5 | Application framework |
| Spring Web | REST APIs |
| Spring Data JPA | Database operations |
| Hibernate | JPA implementation |
| PostgreSQL | Database |
| Spring Security | Simple HTTP Basic authentication |
| Bean Validation | Input validation |

---

## 2. Entities

The project has exactly these 7 entities:

1. **Customer** – id, name, email, phone, address
2. **Warehouse** – id, name, location, capacity, contactNo
3. **DeliveryAgent** – id, name, phone, vehicleNo, availabilityStatus, rating
4. **Shipment** – id, trackingNumber, source, destination, weight, shipmentDateTime, deliveryDate, status
5. **PackageEntity** – id, packageType, fragile, dimensions
6. **Payment** – id, amount, paymentMethod, paymentStatus, paymentDateTime
7. **TrackingHistory** – id, location, remarks, status

### Relationships

```text
Customer       1 ───── * Shipment
Warehouse      1 ───── * Shipment
DeliveryAgent  1 ───── * Shipment
Shipment       1 ───── 1 PackageEntity
Shipment       1 ───── 1 Payment
Shipment       1 ───── * TrackingHistory
```

- Creating a shipment also saves its package, payment and first tracking-history entry (`CascadeType.ALL`).
- Deleting a shipment also deletes its package, payment and tracking history.

---

## 3. Business Rules Implemented

### Customer
- Email must be unique and valid.
- Phone must be unique and exactly **10 digits**.
- A customer with an **active shipment** cannot be deleted.
- Completed/cancelled shipment history is removed before a customer is deleted.

### Warehouse
- Contact number must be unique and exactly **10 digits**.
- A warehouse cannot be deleted if a shipment exists for it.

### Delivery Agent
- Phone must be unique and exactly **10 digits**.
- Vehicle number must be unique.
- An agent cannot be deleted if a shipment is assigned.
- An unavailable agent cannot be assigned to a shipment.
- When an agent is assigned, `availabilityStatus` becomes `false`.
- When the shipment is `DELIVERED` or `CANCELLED`, the agent becomes available again.

### Shipment
- Tracking number must be unique.
- If no tracking number is provided, one is generated automatically (`TRK-XXXXXXXXXX`).
- A shipment always has a customer, warehouse, delivery agent, package, payment and tracking history.
- **Weight-based pricing:**
  - Base price = `weight × 50`
  - Fragile item extra charge = `100`
  - Example: 5 kg fragile shipment = `(5 × 50) + 100 = 350`
- Payment is created with status `PENDING`.
- Updating the shipment status also adds a new tracking-history entry.
- Payment linked to a shipment cannot be deleted (shipment must always have a payment).

---

## 4. API Endpoints

All endpoints require **HTTP Basic authentication**.

### Customer – `/api/customers`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Create customer |
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer by id |
| GET | `/api/customers/email/{email}` | Get customer by email |
| GET | `/api/customers/contact/{phone}` | Get customer by contact |
| PUT | `/api/customers/{id}` | Update customer |
| DELETE | `/api/customers/{id}` | Delete customer |
| GET | `/api/customers/page?page=0&size=10&sortBy=id&direction=asc` | Pagination and sorting |

### Warehouse – `/api/warehouses`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/warehouses` | Create warehouse |
| GET | `/api/warehouses` | Get all warehouses |
| GET | `/api/warehouses/{id}` | Get warehouse by id |
| GET | `/api/warehouses/location/{location}` | Get by location |
| GET | `/api/warehouses/capacity/{capacity}` | Get by capacity |
| GET | `/api/warehouses/capacity/greater-than/{capacity}` | Get by capacity greater than value |
| PUT | `/api/warehouses/{id}` | Update warehouse |
| DELETE | `/api/warehouses/{id}` | Delete warehouse |

### Delivery Agent – `/api/agents`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/agents` | Create agent |
| GET | `/api/agents` | Get all agents |
| GET | `/api/agents/{id}` | Get agent by id |
| GET | `/api/agents/vehicle/{vehicleNo}` | Get by vehicle number |
| GET | `/api/agents/contact/{phone}` | Get by contact |
| GET | `/api/agents/rating/{rating}` | Get agents with rating greater than value |
| PUT | `/api/agents/{id}` | Update agent |
| DELETE | `/api/agents/{id}` | Delete agent |
| PUT | `/api/agents/{id}/availability?availabilityStatus=true` | Update availability |

### Shipment – `/api/shipments`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/shipments` | Create shipment |
| GET | `/api/shipments` | Get all shipments |
| GET | `/api/shipments/{id}` | Get shipment by id |
| GET | `/api/shipments/tracking/{trackingNumber}` | Get by tracking number |
| PUT | `/api/shipments/{id}/status?status=IN_TRANSIT` | Update status |
| PUT | `/api/shipments/{id}/assign-agent/{agentId}` | Assign delivery agent |
| PUT | `/api/shipments/{id}/assign-warehouse/{warehouseId}` | Assign warehouse |
| DELETE | `/api/shipments/{id}` | Delete shipment |
| GET | `/api/shipments/customer/{customerId}` | Get by customer |
| GET | `/api/shipments/warehouse/{warehouseId}` | Get by warehouse |
| GET | `/api/shipments/agent/{agentId}` | Get by delivery agent |
| GET | `/api/shipments/search?source=Hyderabad&destination=Bangalore` | Get by source and destination |
| GET | `/api/shipments/delivery-date?date=2026-12-20` | Get by delivery date |
| GET | `/api/shipments/page?page=0&size=10&sortBy=id&direction=asc` | Pagination and sorting |

### Package – `/api/packages`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/packages` | Get all packages |
| GET | `/api/packages/{id}` | Get package by id |
| GET | `/api/packages/type/{packageType}` | Get packages by type |

### Tracking History – `/api/tracking-history`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tracking-history` | Get all tracking history |
| GET | `/api/tracking-history/{id}` | Get by id |
| GET | `/api/tracking-history/tracking/{trackingNumber}` | Get by tracking number |
| GET | `/api/tracking-history/status/{status}` | Get by status |

### Payment – `/api/payments`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/payments` | Get all payments |
| GET | `/api/payments/{id}` | Get payment by id |
| PUT | `/api/payments/{id}/status?paymentStatus=PAID` | Update payment status |
| DELETE | `/api/payments/{id}` | Delete payment |

---

## 5. Enum Values

### PackageType
`DOCUMENT`, `PARCEL`, `ELECTRONICS`, `OTHER`

### ShipmentStatus / TrackingHistory status
`CREATED`, `ASSIGNED`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`

### PaymentMethod
`CASH`, `CARD`, `UPI`, `NET_BANKING`

### PaymentStatus
`PENDING`, `PAID`, `FAILED`, `REFUNDED`

---

## 6. Security

Simple Spring Security configuration is used:

- **HTTP Basic authentication**
- Single in-memory user (no extra User entity)
- All API endpoints are protected
- CSRF disabled for REST APIs

Default credentials:

```text
Username: admin
Password: admin123
```

Change them in `src/main/resources/application.properties`:

```properties
app.security.username=admin
app.security.password=admin123
```

---

## 7. Database Setup

1. Make sure PostgreSQL is running.
2. Create the database:

```sql
CREATE DATABASE courier_logistics;
```

3. Update database credentials in `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/courier_logistics
spring.datasource.username=postgres
spring.datasource.password=postgres
```

Tables are created automatically because of:

```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## 8. How to Run

### Using Maven Wrapper (recommended)

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

### Using installed Maven

```bash
mvn spring-boot:run
```

### Build JAR and run

```bash
mvn clean package
java -jar target/courier-logistics-0.0.1-SNAPSHOT.jar
```

The application starts at:

```text
http://localhost:8080
```

---

## 9. Sample Requests

### Create Customer

```http
POST /api/customers
Authorization: Basic YWRtaW46YWRtaW4xMjM=
Content-Type: application/json

{
  "name": "Rahul Sharma",
  "email": "rahul@example.com",
  "phone": "9876543210",
  "address": "Hyderabad"
}
```

### Create Warehouse

```http
POST /api/warehouses
Authorization: Basic YWRtaW46YWRtaW4xMjM=
Content-Type: application/json

{
  "name": "Main Warehouse",
  "location": "Hyderabad",
  "capacity": 1000,
  "contactNo": "9123456780"
}
```

### Create Delivery Agent

```http
POST /api/agents
Authorization: Basic YWRtaW46YWRtaW4xMjM=
Content-Type: application/json

{
  "name": "Ravi Kumar",
  "phone": "9000000001",
  "vehicleNo": "TS09AB1234",
  "availabilityStatus": true,
  "rating": 4.5
}
```

### Create Shipment

```http
POST /api/shipments
Authorization: Basic YWRtaW46YWRtaW4xMjM=
Content-Type: application/json

{
  "source": "Hyderabad",
  "destination": "Bangalore",
  "weight": 5.0,
  "deliveryDate": "2026-12-20",
  "customerId": 1,
  "warehouseId": 1,
  "deliveryAgentId": 1,
  "packageType": "PARCEL",
  "fragile": true,
  "dimensions": "10x20x30",
  "paymentMethod": "UPI",
  "initialLocation": "Hyderabad",
  "remarks": "Shipment booked"
}
```

`trackingNumber` is optional. The amount is calculated automatically and the payment status starts as `PENDING`.

### Update Shipment Status

```http
PUT /api/shipments/1/status?status=DELIVERED
Authorization: Basic YWRtaW46YWRtaW4xMjM=
```

### Update Payment Status

```http
PUT /api/payments/1/status?paymentStatus=PAID
Authorization: Basic YWRtaW46YWRtaW4xMjM=
```

### Plain curl example

```bash
curl -u admin:admin123 \
  -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Rahul Sharma\",\"email\":\"rahul@example.com\",\"phone\":\"9876543210\",\"address\":\"Hyderabad\"}"
```

---

## 10. Error Handling

The project has a global exception handler that returns clear JSON errors:

- `400 Bad Request` – validation errors, duplicate values, invalid business operation
- `404 Not Found` – entity not found
- `409 Conflict` – database constraint conflict
- `500 Internal Server Error` – unexpected server error

Example validation response:

```json
{
  "timestamp": "2026-12-09T15:30:00",
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "phone": "Phone number must be exactly 10 digits"
  }
}
```

---

## 11. Project Structure

```text
src/main/java/com/courier/logistics
├── config
│   └── SecurityConfig.java
├── controller
│   ├── CustomerController.java
│   ├── WarehouseController.java
│   ├── DeliveryAgentController.java
│   ├── ShipmentController.java
│   ├── PackageController.java
│   ├── PaymentController.java
│   └── TrackingHistoryController.java
├── dto
│   └── ShipmentRequest.java
├── entity
│   ├── Customer.java
│   ├── Warehouse.java
│   ├── DeliveryAgent.java
│   ├── Shipment.java
│   ├── PackageEntity.java
│   ├── Payment.java
│   └── TrackingHistory.java
├── enums
│   ├── PackageType.java
│   ├── ShipmentStatus.java
│   ├── PaymentMethod.java
│   └── PaymentStatus.java
├── exception
│   ├── BadRequestException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
├── repository
│   ├── CustomerRepository.java
│   ├── WarehouseRepository.java
│   ├── DeliveryAgentRepository.java
│   ├── ShipmentRepository.java
│   ├── PackageRepository.java
│   ├── PaymentRepository.java
│   └── TrackingHistoryRepository.java
├── service
│   ├── CustomerService.java
│   ├── WarehouseService.java
│   ├── DeliveryAgentService.java
│   ├── ShipmentService.java
│   ├── PackageService.java
│   ├── PaymentService.java
│   └── TrackingHistoryService.java
└── CourierLogisticsApplication.java
```

---

## 12. Quick Test Flow

1. Create a customer.
2. Create a warehouse.
3. Create a delivery agent.
4. Create a shipment using the ids of the above records.
5. Copy the `trackingNumber` from the shipment response.
6. Test:
   - `GET /api/shipments/tracking/{trackingNumber}`
   - `GET /api/tracking-history/tracking/{trackingNumber}`
   - `PUT /api/shipments/{id}/status?status=IN_TRANSIT`
   - `PUT /api/payments/{paymentId}/status?paymentStatus=PAID`
   - `DELETE /api/customers/{id}` (should fail while shipment is active)
7. Deliver the shipment and verify that the agent becomes available again.

---

## 13. Notes

- No frontend is included.
- No deployment configuration is included.
- No GitHub push is performed.
- Only the entities and APIs listed in the requirement are implemented.
