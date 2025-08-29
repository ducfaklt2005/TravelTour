# API Quick Reference

Base URL: `http://localhost:8080`

---

## 🎫 Tour APIs - `/api/tours`

### Public (No Auth)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tours` | Get all tours |
| GET | `/api/tours/{id}` | Get tour by ID |
| GET | `/api/tours/category/{categoryId}` | Get tours by category |
| GET | `/api/tours/destination/{destinationId}` | Get tours by destination |
| GET | `/api/tours/status/{status}` | Get tours by status (AVAILABLE/FULL/CANCELLED/COMPLETED) |
| GET | `/api/tours/staff/{staffId}` | Get tours by staff |
| GET | `/api/tours/price-range?minPrice=100&maxPrice=500` | Get tours by price range |
| GET | `/api/tours/date-range?startDate=2025-01-01&endDate=2025-12-31` | Get tours by date range |
| GET | `/api/tours/search?keyword=beach` | Search tours |

### Protected (Admin/Staff)
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/tours` | Create tour | ADMIN, EMPLOYEE |
| PUT | `/api/tours/{id}` | Update tour | ADMIN, EMPLOYEE |
| DELETE | `/api/tours/{id}` | Delete tour | ADMIN |

---

## 📅 Tour Slot APIs - `/api/tour-slots` ⚠️

**Status:** ⚠️ **NOT IMPLEMENTED YET** - Entity exists, Controller needed

### Suggested Endpoints:
```
GET    /api/tour-slots                          # Get all slots
GET    /api/tour-slots/{id}                     # Get slot by ID
GET    /api/tour-slots/tour/{tourId}            # Get slots by tour
GET    /api/tour-slots/available                # Get available slots
GET    /api/tour-slots/tour/{tourId}/available  # Get available slots for tour
GET    /api/tour-slots/date-range               # Get slots by date range
GET    /api/tour-slots/guide/{guideId}          # Get slots by guide

POST   /api/tour-slots                          # Create slot (Admin/Staff)
PUT    /api/tour-slots/{id}                     # Update slot (Admin/Staff)
DELETE /api/tour-slots/{id}                     # Delete slot (Admin)
PATCH  /api/tour-slots/{id}/status              # Update status (Admin/Staff)
```

**TourSlot Status:** `AVAILABLE`, `FULL`, `CANCELLED`

---

## 📍 Location APIs - `/api/locations`

### Public (No Auth)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/locations` | Get all locations |
| GET | `/api/locations/{id}` | Get location by ID |
| GET | `/api/locations/country/{country}` | Get locations by country |
| GET | `/api/locations/city/{city}` | Get locations by city |
| GET | `/api/locations/search?keyword=hanoi` | Search locations |

### Protected (Admin/Staff)
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/locations` | Create location | ADMIN, EMPLOYEE |
| PUT | `/api/locations/{id}` | Update location | ADMIN, EMPLOYEE |
| DELETE | `/api/locations/{id}` | Delete location | ADMIN |

---

## 🏝️ Destination APIs - `/api/destinations`

### Public (No Auth)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/destinations` | Get all destinations |
| GET | `/api/destinations/{id}` | Get destination by ID |
| GET | `/api/destinations/location/{locationId}` | Get destinations by location |
| GET | `/api/destinations/search?keyword=bay` | Search destinations |
| GET | `/api/destinations/popular?limit=10` | Get popular destinations |

### Protected (Admin/Staff)
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/destinations` | Create destination | ADMIN, EMPLOYEE |
| PUT | `/api/destinations/{id}` | Update destination | ADMIN, EMPLOYEE |
| DELETE | `/api/destinations/{id}` | Delete destination | ADMIN |

---

## 📊 Entity Relationships

```
Location (Địa Điểm)
  ├── city: "Hanoi"
  ├── country: "Vietnam"
  └── destinations []
       │
       └── Destination (Điểm Đến)
            ├── name: "Hoan Kiem Lake"
            ├── locationId: 1
            └── tours []
                 │
                 └── Tour (Tour)
                      ├── name: "Hanoi City Tour"
                      ├── destinationId: 5
                      ├── categoryId: 2
                      └── tourSlots []
                           │
                           └── TourSlot (Lịch Khởi Hành) ⚠️ No API
                                ├── startDateTime
                                ├── endDateTime
                                ├── availableSeats
                                ├── bookedSeats
                                ├── status
                                └── assignedGuide
```

---

## 🔐 Authentication

### Required Header for Protected Endpoints:
```
Authorization: Bearer {your_jwt_token}
```

### Roles:
- `USER` - Normal customer
- `EMPLOYEE` - Staff (can create/update tours, locations, destinations)
- `ADMIN` - Full access (can delete)
- `TOUR_GUIDE` - Assigned to tour slots

---

## 📦 Quick Test Commands

### cURL Examples:

```bash
# Get all tours
curl http://localhost:8080/api/tours

# Search tours
curl "http://localhost:8080/api/tours/search?keyword=beach"

# Get tours by price range
curl "http://localhost:8080/api/tours/price-range?minPrice=100&maxPrice=500"

# Get popular destinations
curl "http://localhost:8080/api/destinations/popular?limit=5"

# Create tour (with auth)
curl -X POST http://localhost:8080/api/tours \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Beach Tour",
    "description": "Amazing beach",
    "price": 299.99,
    "duration": 3,
    "categoryId": 1,
    "destinationId": 5
  }'
```

---

## 🚨 Common Response Codes

| Code | Meaning | Example |
|------|---------|---------|
| 200 | OK | Request successful |
| 201 | Created | Resource created successfully |
| 400 | Bad Request | Validation error |
| 401 | Unauthorized | Missing or invalid token |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate resource |
| 500 | Server Error | Internal error |

---

## 📝 Response Format

### Success Response:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

### Error Response:
```json
{
  "success": false,
  "message": "Error message",
  "errors": { ... }
}
```

---

## 🔗 Related Documentation

- **Full API Docs:** [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)
- **Authentication:** [AUTHENTICATION_API_DOCS.md](./AUTHENTICATION_API_DOCS.md)
- **CORS Setup:** [CORS_CONFIGURATION.md](./CORS_CONFIGURATION.md)
- **Email Config:** [EMAIL_CONFIGURATION_GUIDE.md](./EMAIL_CONFIGURATION_GUIDE.md)

---

## ⚠️ TODO

1. **Implement TourSlot Controller** - Create REST APIs for tour schedules
2. **Add pagination** - For list endpoints (tours, locations, destinations)
3. **Add filtering** - Advanced filtering options
4. **Add sorting** - Sort by price, date, popularity
5. **Add images upload** - File upload endpoints for tour/location/destination images

---

**Swagger UI:** http://localhost:8080/swagger-ui.html
