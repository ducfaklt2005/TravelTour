# TravelTour2 - API Documentation

Base URL: `http://localhost:8080`

---

## 1. Authentication & User Management

### 1.1. Register
**POST** `/api/auth/register`

**Request:**
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phone": "0123456789"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "user": {
    "id": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "fullName": "John Doe",
    "phone": "0123456789",
    "role": "USER",
    "isActive": true
  }
}
```

### 1.2. Login
**POST** `/api/auth/login`

**Request:**
```json
{
  "username": "johndoe",
  "password": "password123"
}
```

**Response:** Same as Register

### 1.3. Refresh Token
**POST** `/api/auth/refresh`

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

### 1.4. Logout
**POST** `/api/auth/logout`
- Headers: `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "message": "Logged out successfully"
}
```

### 1.5. Get All Users
**GET** `/api/users`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
[
  {
    "id": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "fullName": "John Doe",
    "phone": "0123456789",
    "role": "USER",
    "isActive": true
  }
]
```

### 1.6. Get User by ID
**GET** `/api/users/{id}`
- Headers: `Authorization: Bearer <token>`

**Response:** Single user object

### 1.7. Get Users by Role
**GET** `/api/users/role/{role}`
- Headers: `Authorization: Bearer <admin_token>`
- Roles: `USER`, `ADMIN`, `EMPLOYEE`, `TOUR_GUIDE`

**Response:** Array of users

### 1.8. Get Users with Pagination
**GET** `/api/users/paginated?page=0&size=10`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "content": [...users...],
  "pageable": {...},
  "totalPages": 5,
  "totalElements": 50,
  "size": 10,
  "number": 0
}
```

### 1.9. Search Users
**GET** `/api/users/search?keyword=john&page=0&size=10`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Paginated user list

### 1.10. Update Profile
**PUT** `/api/users/profile`
- Headers: `Authorization: Bearer <token>`

**Request:**
```json
{
  "fullName": "John Doe Updated",
  "phone": "0987654321"
}
```

**Response:** Updated user object

### 1.11. Change Password
**PUT** `/api/users/change-password`
- Headers: `Authorization: Bearer <token>`

**Request:**
```json
{
  "currentPassword": "oldpass123",
  "newPassword": "newpass123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Password changed successfully"
}
```

### 1.12. Change Role (Admin)
**PUT** `/api/users/{id}/role?role=EMPLOYEE`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Updated user object

### 1.13. Toggle User Status (Admin)
**PUT** `/api/users/{id}/toggle-status`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Updated user object

### 1.14. Delete User (Admin)
**DELETE** `/api/users/{id}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "success": true,
  "message": "User deleted successfully"
}
```

### 1.15. Get User Statistics (Admin)
**GET** `/api/users/stats`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "totalUsers": 100,
  "activeUsers": 85,
  "inactiveUsers": 15,
  "usersByRole": 4,
  "adminCount": 2,
  "employeeCount": 10,
  "tourGuideCount": 15,
  "userCount": 73
}
```

---

## 2. Category Management

### 2.1. Get All Categories
**GET** `/api/categories`

**Response:**
```json
[
  {
    "id": 1,
    "categoryName": "Du lịch biển",
    "description": "Các tour du lịch biển đảo",
    "icon": "🌊",
    "isActive": true
  }
]
```

### 2.2. Get Active Categories
**GET** `/api/categories/active`

**Response:** Array of active categories

### 2.3. Get Category by ID
**GET** `/api/categories/{id}`

**Response:** Single category object

### 2.4. Create Category
**POST** `/api/categories`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "categoryName": "Du lịch biển",
  "description": "Các tour du lịch biển đảo, nghỉ dưỡng",
  "icon": "🌊",
  "isActive": true
}
```

**Response:** Created category object

### 2.5. Update Category
**PUT** `/api/categories/{id}`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "categoryName": "Du lịch biển updated",
  "description": "Updated description",
  "isActive": false
}
```

**Response:** Updated category object

### 2.6. Delete Category
**DELETE** `/api/categories/{id}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "success": true,
  "message": "Category deleted successfully"
}
```

---

## 3. Location Management

### 3.1. Get All Locations
**GET** `/api/locations`

**Response:**
```json
[
  {
    "id": 1,
    "locationName": "Điểm tập trung Hà Nội",
    "country": "Vietnam",
    "city": "Hà Nội",
    "address": "Số 1 Bà Triệu, Quận Hoàn Kiếm",
    "latitude": 21.0285,
    "longitude": 105.8542,
    "description": "Điểm tập trung chính tại trung tâm Hà Nội",
    "imageURL": "https://example.com/hanoi.jpg"
  }
]
```

### 3.2. Get Location by ID
**GET** `/api/locations/{id}`

**Response:** Single location object

### 3.3. Get Locations by Country
**GET** `/api/locations/country/{country}`

**Response:** Array of locations

### 3.4. Get Locations by City
**GET** `/api/locations/city/{city}`

**Response:** Array of locations

### 3.5. Search Locations
**GET** `/api/locations/search?keyword=hanoi`

**Response:** Array of matching locations

### 3.6. Create Location
**POST** `/api/locations`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "locationName": "Điểm tập trung Hà Nội",
  "country": "Vietnam",
  "city": "Hà Nội",
  "address": "Số 1 Bà Triệu, Quận Hoàn Kiếm",
  "latitude": 21.0285,
  "longitude": 105.8542,
  "description": "Điểm tập trung chính",
  "imageURL": "https://example.com/hanoi.jpg"
}
```

**Response:** Created location object

### 3.7. Update Location
**PUT** `/api/locations/{id}`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "locationName": "Updated name",
  "description": "Updated description"
}
```

**Response:** Updated location object

### 3.8. Delete Location
**DELETE** `/api/locations/{id}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "success": true,
  "message": "Location deleted successfully"
}
```

---

## 4. Destination Management

### 4.1. Get All Destinations
**GET** `/api/destinations`

**Response:**
```json
[
  {
    "id": 1,
    "destinationName": "Vịnh Hạ Long",
    "location": {
      "id": 2,
      "locationName": "Quảng Ninh",
      "country": "Vietnam",
      "city": "Hạ Long",
      "address": "Thành phố Hạ Long",
      "latitude": 20.9537,
      "longitude": 107.0430,
      "description": "Tỉnh Quảng Ninh",
      "imageURL": "https://example.com/quangninh.jpg"
    },
    "description": "Di sản thiên nhiên thế giới",
    "imageGallery": "[\"url1\", \"url2\"]",
    "popularityScore": 95.5,
    "attractions": "[\"Hang Sửng Sốt\", \"Đảo Titop\"]"
  }
]
```

### 4.2. Get Destination by ID
**GET** `/api/destinations/{id}`

**Response:** Single destination object

### 4.3. Get Destinations by Location
**GET** `/api/destinations/location/{locationId}`

**Response:** Array of destinations

### 4.4. Search Destinations
**GET** `/api/destinations/search?keyword=halong`

**Response:** Array of matching destinations

### 4.5. Get Popular Destinations
**GET** `/api/destinations/popular?limit=10`

**Response:** Array of top popular destinations

### 4.6. Create Destination
**POST** `/api/destinations`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "destinationName": "Vịnh Hạ Long",
  "locationId": 2,
  "description": "Di sản thiên nhiên thế giới",
  "imageGallery": "[\"https://example.com/img1.jpg\"]",
  "popularityScore": 95.5,
  "attractions": "[\"Hang Sửng Sốt\", \"Đảo Titop\"]"
}
```

**Response:** Created destination object

### 4.7. Update Destination
**PUT** `/api/destinations/{id}`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "destinationName": "Updated name",
  "popularityScore": 98.0
}
```

**Response:** Updated destination object

### 4.8. Delete Destination
**DELETE** `/api/destinations/{id}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "success": true,
  "message": "Destination deleted successfully"
}
```

---

## 5. Tour Management

### 5.1. Get All Tours
**GET** `/api/tours`

**Response:**
```json
[
  {
    "id": 1,
    "tourName": "Vịnh Hạ Long 2N1Đ",
    "category": {
      "id": 1,
      "categoryName": "Du lịch biển",
      "description": "Tour biển",
      "icon": "🌊",
      "isActive": true
    },
    "destination": {
      "id": 1,
      "destinationName": "Vịnh Hạ Long",
      "location": {...},
      "description": "Di sản thiên nhiên",
      "imageGallery": "[...]",
      "popularityScore": 95.5,
      "attractions": "[...]"
    },
    "departureLocation": {
      "id": 1,
      "locationName": "Hà Nội",
      "country": "Vietnam",
      "city": "Hà Nội",
      "address": "Số 1 Bà Triệu",
      "latitude": 21.0285,
      "longitude": 105.8542,
      "description": "Điểm xuất phát",
      "imageURL": "https://example.com/hanoi.jpg"
    },
    "managedByStaffId": 5,
    "managedByStaffName": "Nguyễn Văn Staff",
    "description": "Tour du lịch Vịnh Hạ Long 2N1Đ trên du thuyền 5 sao",
    "price": 2500000,
    "duration": 2,
    "maxParticipant": 30,
    "startDate": "2025-12-01",
    "endDate": "2025-12-02",
    "status": "AVAILABLE",
    "images": "[\"url1\", \"url2\"]",
    "itinerary": "Ngày 1: ...\nNgày 2: ..."
  }
]
```

### 5.2. Get Tour by ID
**GET** `/api/tours/{id}`

**Response:** Single tour object

### 5.3. Get Tours by Category
**GET** `/api/tours/category/{categoryId}`

**Response:** Array of tours

### 5.4. Get Tours by Destination
**GET** `/api/tours/destination/{destinationId}`

**Response:** Array of tours

### 5.5. Get Tours by Status
**GET** `/api/tours/status/{status}`
- Status: `AVAILABLE`, `FULL`, `CANCELLED`, `COMPLETED`

**Response:** Array of tours

### 5.6. Get Tours by Staff
**GET** `/api/tours/staff/{staffId}`

**Response:** Array of tours

### 5.7. Get Tours by Price Range
**GET** `/api/tours/price-range?minPrice=1000000&maxPrice=3000000`

**Response:** Array of tours

### 5.8. Get Tours by Date Range
**GET** `/api/tours/date-range?startDate=2025-12-01&endDate=2025-12-31`

**Response:** Array of tours

### 5.9. Search Tours
**GET** `/api/tours/search?keyword=halong`

**Response:** Array of matching tours

### 5.10. Create Tour
**POST** `/api/tours`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "tourName": "Vịnh Hạ Long 2N1Đ - Du thuyền 5 sao",
  "categoryId": 1,
  "destinationId": 1,
  "departureLocationId": 1,
  "managedByStaffId": 5,
  "description": "Tour du lịch Vịnh Hạ Long 2 ngày 1 đêm trên du thuyền 5 sao với đầy đủ tiện nghi cao cấp",
  "price": 2500000,
  "duration": 2,
  "maxParticipant": 30,
  "startDate": "2025-12-01",
  "endDate": "2025-12-02",
  "status": "AVAILABLE",
  "images": "[\"https://example.com/tour1.jpg\", \"https://example.com/tour2.jpg\"]",
  "itinerary": "**Ngày 1:**\n- 7:00 AM: Tập trung tại Hà Nội\n- 8:00 AM: Khởi hành\n- 12:00 PM: Lên du thuyền\n\n**Ngày 2:**\n- 6:00 AM: Đón bình minh\n- 1:00 PM: Về Hà Nội"
}
```

**Response:** Created tour object

### 5.11. Update Tour
**PUT** `/api/tours/{id}`
- Headers: `Authorization: Bearer <admin_or_employee_token>`

**Request:**
```json
{
  "tourName": "Updated tour name",
  "description": "Updated description",
  "price": 2800000,
  "status": "FULL"
}
```

**Response:** Updated tour object

### 5.12. Delete Tour
**DELETE** `/api/tours/{id}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
{
  "success": true,
  "message": "Tour deleted successfully"
}
```

---

## 6. Audit Log Management

### 6.1. Get All Audit Logs
**GET** `/api/audit-logs`
- Headers: `Authorization: Bearer <admin_token>`

**Response:**
```json
[
  {
    "id": 1,
    "entityType": "User",
    "entityRef": "5",
    "action": "CHANGE_ROLE",
    "userId": 1,
    "userName": "admin",
    "timestamp": "2025-11-30T10:30:00",
    "oldValue": "USER",
    "newValue": "EMPLOYEE",
    "changes": "{\"role\": {\"old\": \"USER\", \"new\": \"EMPLOYEE\"}}",
    "ipAddress": "192.168.1.1",
    "userAgent": "Mozilla/5.0...",
    "description": "User role changed from USER to EMPLOYEE"
  }
]
```

### 6.2. Get Recent Audit Logs
**GET** `/api/audit-logs/recent`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Array of 10 recent logs

### 6.3. Get Audit Logs by Entity Type
**GET** `/api/audit-logs/entity-type/{entityType}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Array of logs

### 6.4. Get Audit Logs by Entity
**GET** `/api/audit-logs/entity/{entityType}/{entityRef}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Array of logs

### 6.5. Get Audit Logs by User
**GET** `/api/audit-logs/user/{userId}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Array of logs

### 6.6. Get Audit Logs by Action
**GET** `/api/audit-logs/action/{action}`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Array of logs

### 6.7. Get Audit Logs by Date Range
**GET** `/api/audit-logs/date-range?startDate=2025-11-01T00:00:00&endDate=2025-11-30T23:59:59`
- Headers: `Authorization: Bearer <admin_token>`

**Response:** Array of logs

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2025-11-30T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/users"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2025-11-30T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required",
  "path": "/api/users"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2025-11-30T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/users"
}
```

### 404 Not Found
```json
{
  "timestamp": "2025-11-30T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 999",
  "path": "/api/users/999"
}
```

### 409 Conflict
```json
{
  "timestamp": "2025-11-30T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "User already exists with username: johndoe",
  "path": "/api/auth/register"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2025-11-30T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/users"
}
```

---

## Notes

- All timestamps use ISO 8601 format: `YYYY-MM-DDTHH:mm:ss`
- Date-only fields use format: `YYYY-MM-DD`
- JSON fields (images, imageGallery, attractions) are stored as JSON strings
- Authorization header format: `Authorization: Bearer <token>`
- Default pagination: page=0, size=10
- Price is in VND (Vietnamese Dong)
- Duration is in days
