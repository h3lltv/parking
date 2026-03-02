# Parking Lot Management System

## Overview

This project implements a **Parking Lot Management System** using **Spring Boot**.  
The system allows administrators to configure parking infrastructure and users to check vehicles in and out of the parking lot.

### Key Features

**Admin API**
- Create and delete parking lots
- Add or remove parking levels
- Add or remove parking slots
- Update parking slot status

**Parking API**
- Vehicle **check-in** (automatically assigns an available slot)
- Vehicle **check-out** (frees slot and calculates parking fee)
- View **active parking sessions**

### Architecture

The project follows a layered architecture:
`controller -> service -> repository -> database`


Main components:

| Layer | Responsibility |
|-----|-----|
| Controller | REST API endpoints |
| Service | Business logic |
| Repository | Database access via Spring Data JPA |
| Domain | Entities and enums |
| Strategy | Fee calculation and slot allocation |

### Slot Allocation Logic

Vehicles are assigned slots based on priority:

| Vehicle Type | Preferred Slot Types |
|---|---|
| MOTORCYCLE | MOTORCYCLE |
| CAR | COMPACT → LARGE |
| TRUCK | LARGE |

The system searches for the **first available slot ordered by level and slot number**.

### Fee Calculation

Parking fees are calculated using a **strategy pattern** (`FeeStrategy`).  
Currently implemented assumption:

- Fee is calculated **per hour**
- Example: `200 units/hour`

---

# How to Build and Run

## Requirements

- Java **17+**
- Maven **3.8+**
- PostgreSQL (or configured database)

---

## 1. Clone the repository

```bash
git clone https://github.com/your-repo/parking-system.git
cd parking-system
```

```bash 
mvn clean install
```

```bash
gradle bootRun
```

Parking API

Base path:

/parking

**[POST]** /parking/check-in
----
response:

**[200 OK]**
```json
{
  "sessionId": "a5bed623-2956-42ab-aca6-7c76f71971c4",
  "licensePlate": "ABC-123",
  "vehicleType": "CAR",
  "slotNumber": "A12",
  "level": 2,
  "entryTime": "2026-03-01T16:42:22.7199637"
}
```

**[400 Bad Request]**
```json
{
	"message": "Vehicle with license plate ABC-123 is already parked",
	"timestamp": "2026-03-01T17:11:45.1146296",
	"error": "Bad Request",
	"path": "/parking/check-in",
	"status": 400
}
```

**[401 Unauthorized]**

**[POST]** /parking/check-out
-

**[200 Ok]**
```json
{
  "sessionId": "3598dfff-c8d3-4a1a-a232-4b8fb53c7732",
  "licensePlate": "ABC-1213",
  "entryTime": "2026-03-01T17:13:03.271487",
  "exitTime": "2026-03-01T17:17:52.9075405",
  "totalDuration": "PT4M49.6360535S",
  "totalFee": 2
}
```


**[404 Not Found]**
```json
{
  "message": "Active parking session not found",
  "timestamp": "2026-03-01T17:12:59.7696079",
  "error": "Not Found",
  "path": "/parking/check-out/ABC-123",
  "status": 404
}
```

**[401 Unauthorized]**

Known Limitations:
-
**Fee Strategy**

Currently only a simple hourly strategy is implemented.

Possible extensions:

- different pricing per vehicle type
- daily caps
- weekend pricing

**Slot Allocation**

Current algorithm finds the first available slot.
More advanced strategies could include:

- nearest slot
- level balancing
- reserved slots

**Validation**

Additional validation could be added:

- license plate format
- duplicate active sessions
- slot status consistency