# TravelTour API Documentation

Base URL: `http://localhost:8080`

---

## 📋 Table of Contents
1. [Tour Management APIs](#tour-management-apis)
2. [Tour Slot APIs (Lịch Khởi Hành)](#tour-slot-apis-lịch-khởi-hành)
3. [Location APIs (Địa Điểm)](#location-apis-địa-điểm)
4. [Destination APIs (Điểm Đến)](#destination-apis-điểm-đến)
5. [Authentication & Error Handling](#authentication--error-handling)

---

## 🎫 Tour Management APIs

**Base URL:** `/api/tours`

### Public Endpoints (No Auth Required)

#### 1. Get All Tours
```http
GET /api/tours
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Ha Long Bay 3 Days Tour",
    "description": "Explore the beautiful Ha Long Bay...",
    "price": 299.99,
    "discount": 20.00,
    "finalPrice": 279.99,
    "startDate": "2025-01-15",
    "endDate": "2025-01-17",
    "duration": 3,
    "maxParticipants": 30,
    "availableSeats": 15,
    "status": "AVAILABLE",
    "categoryId": 1,
    "categoryName": "Beach & Island",
    "destinationId": 5,
    "destinationName": "Ha Long Bay",
    "createdById": 2,
    "createdByName": "John Staff",
    "createdAt": "2025-01-01T10:00:00",
    "images": ["url1", "url2"]
  }
]
```

#### 2. Get Tour by ID
```http
GET /api/tours/{id}
```

**Parameters:**
- `id` (path) - Tour ID

**Response:** Single TourResponse object

#### 3. Get Tours by Category
```http
GET /api/tours/category/{categoryId}
```

**Parameters:**
- `categoryId` (path) - Category ID

**Response:** Array of TourResponse

#### 4. Get Tours by Destination
```http
GET /api/tours/destination/{destinationId}
```

**Parameters:**
- `destinationId` (path) - Destination ID

**Response:** Array of TourResponse

#### 5. Get Tours by Status
```http
GET /api/tours/status/{status}
```

**Parameters:**
- `status` (path) - Status value: `AVAILABLE`, `FULL`, `CANCELLED`, `COMPLETED`

**Response:** Array of TourResponse

#### 6. Get Tours by Staff
```http
GET /api/tours/staff/{staffId}
```

**Parameters:**
- `staffId` (path) - Staff/Employee ID

**Response:** Array of TourResponse

#### 7. Get Tours by Price Range
```http
GET /api/tours/price-range?minPrice=100&maxPrice=500
```

**Query Parameters:**
- `minPrice` (required) - Minimum price
- `maxPrice` (required) - Maximum price

**Response:** Array of TourResponse

#### 8. Get Tours by Date Range
```http
GET /api/tours/date-range?startDate=2025-01-01&endDate=2025-12-31
```

**Query Parameters:**
- `startDate` (required) - Start date (ISO format: YYYY-MM-DD)
- `endDate` (required) - End date (ISO format: YYYY-MM-DD)

**Response:** Array of TourResponse

#### 9. Search Tours
```http
GET /api/tours/search?keyword=beach
```

**Query Parameters:**
- `keyword` (required) - Search keyword

**Response:** Array of TourResponse

### Protected Endpoints (Admin/Staff Only)

#### 10. Create Tour
```http
POST /api/tours
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`, `EMPLOYEE`

**Request Body:**
```json
{
  "name": "Ha Long Bay 3 Days Tour",
  "description": "Explore the beautiful Ha Long Bay with crystal clear waters",
  "price": 299.99,
  "discount": 20.00,
  "startDate": "2025-01-15",
  "endDate": "2025-01-17",
  "duration": 3,
  "maxParticipants": 30,
  "categoryId": 1,
  "destinationId": 5,
  "images": ["https://example.com/image1.jpg", "https://example.com/image2.jpg"]
}
```

**Response:** TourResponse object (201 Created)

#### 11. Update Tour
```http
PUT /api/tours/{id}
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`, `EMPLOYEE`

**Request Body:** Same as Create Tour (all fields optional)

**Response:** TourResponse object (200 OK)

#### 12. Delete Tour
```http
DELETE /api/tours/{id}
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`

**Response:**
```json
{
  "success": true,
  "message": "Tour deleted successfully",
  "data": null
}
```

---

## 📅 Tour Slot APIs (Lịch Khởi Hành)

**Base URL:** `/api/tour-slots`

**Note:** ⚠️ TourSlot entity exists but **Controller not implemented yet**.

### Suggested Endpoints (Need Implementation):

#### Public Endpoints

```http
GET /api/tour-slots                          # Get all tour slots
GET /api/tour-slots/{id}                     # Get slot by ID
GET /api/tour-slots/tour/{tourId}            # Get slots by tour
GET /api/tour-slots/available                # Get available slots
GET /api/tour-slots/tour/{tourId}/available  # Get available slots for tour
GET /api/tour-slots/date-range               # Get slots by date range
GET /api/tour-slots/guide/{guideId}          # Get slots by guide
```

#### Protected Endpoints (Admin/Staff)

```http
POST /api/tour-slots                         # Create tour slot
PUT /api/tour-slots/{id}                     # Update tour slot
DELETE /api/tour-slots/{id}                  # Delete tour slot
PATCH /api/tour-slots/{id}/status            # Update slot status
```

### TourSlot Data Structure:
```json
{
  "id": 1,
  "tourId": 5,
  "tourName": "Ha Long Bay 3 Days Tour",
  "assignedGuideId": 10,
  "assignedGuideName": "Guide Mike",
  "startDateTime": "2025-02-15T08:00:00",
  "endDateTime": "2025-02-17T18:00:00",
  "availableSeats": 30,
  "bookedSeats": 15,
  "status": "AVAILABLE",
  "createdAt": "2025-01-01T10:00:00"
}
```

**Status Values:**
- `AVAILABLE` - Còn chỗ
- `FULL` - Đã đầy
- `CANCELLED` - Đã hủy

---

## 📍 Location APIs (Địa Điểm)

**Base URL:** `/api/locations`

### Public Endpoints

#### 1. Get All Locations
```http
GET /api/locations
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Hanoi Old Quarter",
    "city": "Hanoi",
    "country": "Vietnam",
    "description": "Historic area in central Hanoi",
    "latitude": 21.0285,
    "longitude": 105.8542,
    "address": "Old Quarter, Hoan Kiem, Hanoi",
    "imageUrl": "https://example.com/hanoi.jpg"
  }
]
```

#### 2. Get Location by ID
```http
GET /api/locations/{id}
```

**Parameters:**
- `id` (path) - Location ID

**Response:** Single LocationResponse object

#### 3. Get Locations by Country
```http
GET /api/locations/country/{country}
```

**Parameters:**
- `country` (path) - Country name (e.g., "Vietnam")

**Response:** Array of LocationResponse

#### 4. Get Locations by City
```http
GET /api/locations/city/{city}
```

**Parameters:**
- `city` (path) - City name (e.g., "Hanoi")

**Response:** Array of LocationResponse

#### 5. Search Locations
```http
GET /api/locations/search?keyword=hanoi
```

**Query Parameters:**
- `keyword` (required) - Search keyword

**Response:** Array of LocationResponse

### Protected Endpoints (Admin/Staff Only)

#### 6. Create Location
```http
POST /api/locations
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`, `EMPLOYEE`

**Request Body:**
```json
{
  "name": "Hanoi Old Quarter",
  "city": "Hanoi",
  "country": "Vietnam",
  "description": "Historic area in central Hanoi with 36 ancient streets",
  "latitude": 21.0285,
  "longitude": 105.8542,
  "address": "Old Quarter, Hoan Kiem District, Hanoi",
  "imageUrl": "https://example.com/hanoi.jpg"
}
```

**Response:** LocationResponse object (201 Created)

#### 7. Update Location
```http
PUT /api/locations/{id}
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`, `EMPLOYEE`

**Request Body:** Same as Create Location (all fields optional)

**Response:** LocationResponse object (200 OK)

#### 8. Delete Location
```http
DELETE /api/locations/{id}
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`

**Response:**
```json
{
  "success": true,
  "message": "Location deleted successfully",
  "data": null
}
```

---

## 🏝️ Destination APIs (Điểm Đến)

**Base URL:** `/api/destinations`

### Public Endpoints

#### 1. Get All Destinations
```http
GET /api/destinations
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Ha Long Bay",
    "description": "UNESCO World Heritage Site with limestone karsts",
    "locationId": 3,
    "locationName": "Quang Ninh",
    "city": "Ha Long",
    "country": "Vietnam",
    "imageUrl": "https://example.com/halong.jpg",
    "rating": 4.8,
    "visitCount": 15000,
    "bestTimeToVisit": "October to April"
  }
]
```

#### 2. Get Destination by ID
```http
GET /api/destinations/{id}
```

**Parameters:**
- `id` (path) - Destination ID

**Response:** Single DestinationResponse object

#### 3. Get Destinations by Location
```http
GET /api/destinations/location/{locationId}
```

**Parameters:**
- `locationId` (path) - Location ID

**Response:** Array of DestinationResponse

#### 4. Search Destinations
```http
GET /api/destinations/search?keyword=bay
```

**Query Parameters:**
- `keyword` (required) - Search keyword

**Response:** Array of DestinationResponse

#### 5. Get Popular Destinations
```http
GET /api/destinations/popular?limit=10
```

**Query Parameters:**
- `limit` (optional, default=10) - Number of results

**Response:** Array of DestinationResponse (sorted by visitCount desc)

### Protected Endpoints (Admin/Staff Only)

#### 6. Create Destination
```http
POST /api/destinations
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`, `EMPLOYEE`

**Request Body:**
```json
{
  "name": "Ha Long Bay",
  "description": "UNESCO World Heritage Site featuring thousands of limestone karsts",
  "locationId": 3,
  "imageUrl": "https://example.com/halong.jpg",
  "rating": 4.8,
  "bestTimeToVisit": "October to April"
}
```

**Response:** DestinationResponse object (201 Created)

#### 7. Update Destination
```http
PUT /api/destinations/{id}
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`, `EMPLOYEE`

**Request Body:** Same as Create Destination (all fields optional)

**Response:** DestinationResponse object (200 OK)

#### 8. Delete Destination
```http
DELETE /api/destinations/{id}
Authorization: Bearer {token}
```

**Required Roles:** `ADMIN`

**Response:**
```json
{
  "success": true,
  "message": "Destination deleted successfully",
  "data": null
}
```

---

## 🔐 Authentication & Error Handling

### Authentication Header

All protected endpoints require JWT token:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Common Error Responses

#### 400 Bad Request
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "name": "Name is required",
    "price": "Price must be greater than 0"
  }
}
```

#### 401 Unauthorized
```json
{
  "success": false,
  "message": "Unauthorized. Please login first.",
  "data": null
}
```

#### 403 Forbidden
```json
{
  "success": false,
  "message": "Access denied. Insufficient permissions.",
  "data": null
}
```

#### 404 Not Found
```json
{
  "success": false,
  "message": "Tour not found with id: 999",
  "data": null
}
```

#### 409 Conflict
```json
{
  "success": false,
  "message": "Duplicate resource found",
  "data": null
}
```

#### 500 Internal Server Error
```json
{
  "success": false,
  "message": "An unexpected error occurred",
  "data": null
}
```

---

## 📊 Summary Table

| Module | Endpoint | Public | Auth Required | Roles |
|--------|----------|--------|---------------|-------|
| **Tour** | GET /api/tours | ✅ | ❌ | - |
| | GET /api/tours/{id} | ✅ | ❌ | - |
| | GET /api/tours/category/{categoryId} | ✅ | ❌ | - |
| | GET /api/tours/destination/{destinationId} | ✅ | ❌ | - |
| | GET /api/tours/status/{status} | ✅ | ❌ | - |
| | GET /api/tours/staff/{staffId} | ✅ | ❌ | - |
| | GET /api/tours/price-range | ✅ | ❌ | - |
| | GET /api/tours/date-range | ✅ | ❌ | - |
| | GET /api/tours/search | ✅ | ❌ | - |
| | POST /api/tours | ❌ | ✅ | ADMIN, EMPLOYEE |
| | PUT /api/tours/{id} | ❌ | ✅ | ADMIN, EMPLOYEE |
| | DELETE /api/tours/{id} | ❌ | ✅ | ADMIN |
| **Tour Slot** | ⚠️ Not Implemented | - | - | - |
| **Location** | GET /api/locations | ✅ | ❌ | - |
| | GET /api/locations/{id} | ✅ | ❌ | - |
| | GET /api/locations/country/{country} | ✅ | ❌ | - |
| | GET /api/locations/city/{city} | ✅ | ❌ | - |
| | GET /api/locations/search | ✅ | ❌ | - |
| | POST /api/locations | ❌ | ✅ | ADMIN, EMPLOYEE |
| | PUT /api/locations/{id} | ❌ | ✅ | ADMIN, EMPLOYEE |
| | DELETE /api/locations/{id} | ❌ | ✅ | ADMIN |
| **Destination** | GET /api/destinations | ✅ | ❌ | - |
| | GET /api/destinations/{id} | ✅ | ❌ | - |
| | GET /api/destinations/location/{locationId} | ✅ | ❌ | - |
| | GET /api/destinations/search | ✅ | ❌ | - |
| | GET /api/destinations/popular | ✅ | ❌ | - |
| | POST /api/destinations | ❌ | ✅ | ADMIN, EMPLOYEE |
| | PUT /api/destinations/{id} | ❌ | ✅ | ADMIN, EMPLOYEE |
| | DELETE /api/destinations/{id} | ❌ | ✅ | ADMIN |

---

## 🚀 Quick Start Examples

### JavaScript/Fetch

```javascript
// Get all tours
fetch('http://localhost:8080/api/tours')
  .then(res => res.json())
  .then(tours => console.log(tours));

// Search tours
fetch('http://localhost:8080/api/tours/search?keyword=beach')
  .then(res => res.json())
  .then(tours => console.log(tours));

// Create tour (with auth)
fetch('http://localhost:8080/api/tours', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer ' + token
  },
  body: JSON.stringify({
    name: "Beach Tour",
    description: "Amazing beach experience",
    price: 299.99,
    duration: 3,
    categoryId: 1,
    destinationId: 5
  })
})
.then(res => res.json())
.then(tour => console.log(tour));
```

### Axios

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

// Get tours by category
api.get('/api/tours/category/1')
  .then(res => console.log(res.data));

// Create location
api.post('/api/locations', {
  name: "Hanoi",
  city: "Hanoi",
  country: "Vietnam",
  description: "Capital of Vietnam"
})
.then(res => console.log(res.data));
```

---

## ⚠️ TODO - Missing Implementation

### TourSlot Controller & APIs
The `TourSlot` entity exists but controller is **not implemented**. Need to create:

1. **TourSlotController.java**
2. **TourSlotService.java** updates
3. **TourSlotRequest DTOs** (CreateTourSlotRequest, UpdateTourSlotRequest)
4. **TourSlotResponse DTO**

Suggested endpoints listed in [Tour Slot APIs section](#tour-slot-apis-lịch-khởi-hành).

---

**Last Updated:** 2025-12-09
**API Version:** v1
**Base URL:** http://localhost:8080
**Swagger UI:** http://localhost:8080/swagger-ui.html
