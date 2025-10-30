# Water Usage and Irrigation Monitoring System - REST API Documentation

## Overview
This document provides comprehensive documentation for the REST API endpoints of the Water Usage and Irrigation Monitoring System. All endpoints are prefixed with `/api/v1`.

## Base URL
\`\`\`
http://localhost:8080/api/v1
\`\`\`

## Authentication
Most endpoints require authentication. Use HTTP Basic Authentication with your username and password.

### Public Endpoints
- `POST /auth/register` - User registration (no authentication required)

### Protected Endpoints
All other endpoints require authentication.

---

## API Endpoints

### Authentication Endpoints

#### 1. Register User
- **URL:** `/auth/register`
- **Method:** `POST`
- **Auth Required:** No
- **Request Body:**
\`\`\`json
{
  "username": "farmer1",
  "email": "farmer1@example.com",
  "password": "password123",
  "fullName": "John Farmer",
  "phoneNumber": "1234567890",
  "address": "123 Farm Road"
}
\`\`\`
- **Success Response (201):**
\`\`\`json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "username": "farmer1",
    "email": "farmer1@example.com",
    "fullName": "John Farmer",
    "role": "FARMER",
    "createdAt": "2025-10-30T10:00:00"
  },
  "timestamp": 1730284800000
}
\`\`\`

#### 2. Get User Profile
- **URL:** `/auth/profile`
- **Method:** `GET`
- **Auth Required:** Yes
- **Success Response (200):**
\`\`\`json
{
  "success": true,
  "message": "Profile retrieved successfully",
  "data": {
    "id": 1,
    "username": "farmer1",
    "email": "farmer1@example.com",
    "fullName": "John Farmer",
    "phoneNumber": "1234567890",
    "address": "123 Farm Road",
    "role": "FARMER",
    "enabled": true,
    "createdAt": "2025-10-30T10:00:00"
  },
  "timestamp": 1730284800000
}
\`\`\`

#### 3. Update User Profile
- **URL:** `/auth/profile`
- **Method:** `PUT`
- **Auth Required:** Yes
- **Request Body:**
\`\`\`json
{
  "fullName": "John Updated Farmer",
  "phoneNumber": "9876543210",
  "address": "456 New Farm Road"
}
\`\`\`
- **Success Response (200):** Same as Get Profile

---

### Field Endpoints

#### 1. Get All Fields
- **URL:** `/fields`
- **Method:** `GET`
- **Auth Required:** Yes
- **Success Response (200):**
\`\`\`json
{
  "success": true,
  "message": "Fields retrieved successfully",
  "data": [
    {
      "id": 1,
      "fieldName": "North Field",
      "area": 5.5,
      "cropType": "Wheat",
      "soilType": "Loamy",
      "location": "North Section",
      "status": "ACTIVE",
      "userId": 1,
      "createdAt": "2025-10-30T10:00:00"
    }
  ],
  "timestamp": 1730284800000
}
\`\`\`

#### 2. Get Field by ID
- **URL:** `/fields/{id}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Field ID
- **Success Response (200):** Single field object

#### 3. Create Field
- **URL:** `/fields`
- **Method:** `POST`
- **Auth Required:** Yes
- **Request Body:**
\`\`\`json
{
  "fieldName": "North Field",
  "area": 5.5,
  "cropType": "Wheat",
  "soilType": "Loamy",
  "location": "North Section"
}
\`\`\`
- **Success Response (201):** Created field object

#### 4. Update Field
- **URL:** `/fields/{id}`
- **Method:** `PUT`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Field ID
- **Request Body:** Same as Create Field
- **Success Response (200):** Updated field object

#### 5. Delete Field
- **URL:** `/fields/{id}`
- **Method:** `DELETE`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Field ID
- **Success Response (200):**
\`\`\`json
{
  "success": true,
  "message": "Field deleted successfully",
  "data": null,
  "timestamp": 1730284800000
}
\`\`\`

---

### Irrigation Schedule Endpoints

#### 1. Get All Schedules
- **URL:** `/schedules`
- **Method:** `GET`
- **Auth Required:** Yes
- **Success Response (200):** Array of schedule objects

#### 2. Get Schedules by Field
- **URL:** `/schedules/field/{fieldId}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `fieldId` (Long) - Field ID
- **Success Response (200):** Array of schedules for the field

#### 3. Get Schedule by ID
- **URL:** `/schedules/{id}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Schedule ID
- **Success Response (200):** Single schedule object

#### 4. Create Schedule
- **URL:** `/schedules`
- **Method:** `POST`
- **Auth Required:** Yes
- **Request Body:**
\`\`\`json
{
  "fieldId": 1,
  "scheduledDate": "2025-11-15T10:00:00",
  "durationMinutes": 120,
  "waterQuantity": 5000.0,
  "notes": "Regular irrigation schedule"
}
\`\`\`
- **Success Response (201):** Created schedule object

#### 5. Update Schedule
- **URL:** `/schedules/{id}`
- **Method:** `PUT`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Schedule ID
- **Request Body:** Same as Create Schedule
- **Success Response (200):** Updated schedule object

#### 6. Complete Schedule
- **URL:** `/schedules/{id}/complete`
- **Method:** `POST`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Schedule ID
- **Success Response (200):** Updated schedule with COMPLETED status

#### 7. Delete Schedule
- **URL:** `/schedules/{id}`
- **Method:** `DELETE`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Schedule ID
- **Success Response (200):** Success message

---

### Water Log Endpoints

#### 1. Get All Water Logs
- **URL:** `/water-logs`
- **Method:** `GET`
- **Auth Required:** Yes
- **Success Response (200):** Array of water log objects

#### 2. Get Water Logs by Field
- **URL:** `/water-logs/field/{fieldId}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `fieldId` (Long) - Field ID
- **Success Response (200):** Array of water logs for the field

#### 3. Get Water Logs by Date Range
- **URL:** `/water-logs/field/{fieldId}/range`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `fieldId` (Long) - Field ID
- **Query Parameters:**
  - `startDate` (String, required) - Start date (YYYY-MM-DD)
  - `endDate` (String, required) - End date (YYYY-MM-DD)
- **Success Response (200):**
\`\`\`json
{
  "success": true,
  "message": "Water logs retrieved successfully",
  "data": {
    "logs": [...],
    "totalUsage": 15000.0,
    "startDate": "2025-10-01",
    "endDate": "2025-10-31"
  },
  "timestamp": 1730284800000
}
\`\`\`

#### 4. Get Water Log by ID
- **URL:** `/water-logs/{id}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Water Log ID
- **Success Response (200):** Single water log object

#### 5. Create Water Log
- **URL:** `/water-logs`
- **Method:** `POST`
- **Auth Required:** Yes
- **Request Body:**
\`\`\`json
{
  "fieldId": 1,
  "logDate": "2025-10-30",
  "waterUsed": 2500.0,
  "logType": "MANUAL",
  "notes": "Morning irrigation"
}
\`\`\`
- **Success Response (201):** Created water log object

#### 6. Update Water Log
- **URL:** `/water-logs/{id}`
- **Method:** `PUT`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Water Log ID
- **Request Body:** Same as Create Water Log
- **Success Response (200):** Updated water log object

#### 7. Delete Water Log
- **URL:** `/water-logs/{id}`
- **Method:** `DELETE`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Water Log ID
- **Success Response (200):** Success message

---

### Report Endpoints

#### 1. Get All Reports
- **URL:** `/reports`
- **Method:** `GET`
- **Auth Required:** Yes
- **Success Response (200):** Array of report objects

#### 2. Get Report by ID
- **URL:** `/reports/{id}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Report ID
- **Success Response (200):** Single report object

#### 3. Generate Report
- **URL:** `/reports/generate`
- **Method:** `POST`
- **Auth Required:** Yes
- **Query Parameters:**
  - `fieldId` (Long, required) - Field ID
  - `startDate` (String, required) - Start date (YYYY-MM-DD)
  - `endDate` (String, required) - End date (YYYY-MM-DD)
  - `reportType` (String, required) - Report type (DAILY, WEEKLY, MONTHLY, SEASONAL)
- **Success Response (201):** Created report object

#### 4. Get Reports by Type
- **URL:** `/reports/type/{reportType}`
- **Method:** `GET`
- **Auth Required:** Yes
- **URL Parameters:** `reportType` (String) - Report type (DAILY, WEEKLY, MONTHLY, SEASONAL)
- **Success Response (200):** Array of reports of specified type

#### 5. Delete Report
- **URL:** `/reports/{id}`
- **Method:** `DELETE`
- **Auth Required:** Yes
- **URL Parameters:** `id` (Long) - Report ID
- **Success Response (200):** Success message

---

## Error Responses

### 400 Bad Request
\`\`\`json
{
  "success": false,
  "message": "Failed to create field",
  "error": "Field name is required",
  "timestamp": 1730284800000
}
\`\`\`

### 401 Unauthorized
\`\`\`json
{
  "success": false,
  "message": "Failed to retrieve fields",
  "error": "User not found",
  "timestamp": 1730284800000
}
\`\`\`

### 404 Not Found
\`\`\`json
{
  "success": false,
  "message": "Field not found",
  "error": "Field not found",
  "timestamp": 1730284800000
}
\`\`\`

### 500 Internal Server Error
\`\`\`json
{
  "success": false,
  "message": "Failed to retrieve schedules",
  "error": "Internal server error",
  "timestamp": 1730284800000
}
\`\`\`

---

## Testing with Postman

1. Import the `POSTMAN_COLLECTION.json` file into Postman
2. Set up Basic Authentication with your username and password
3. Start testing the endpoints

### Steps to Import Collection:
1. Open Postman
2. Click "Import" button
3. Select "POSTMAN_COLLECTION.json"
4. Click "Import"

---

## Enum Values

### User Roles
- `FARMER`
- `ADMIN`

### Field Status
- `ACTIVE`
- `INACTIVE`
- `ARCHIVED`

### Schedule Status
- `PENDING`
- `IN_PROGRESS`
- `COMPLETED`
- `CANCELLED`

### Water Log Type
- `MANUAL`
- `AUTOMATED`
- `SCHEDULED`

### Report Type
- `DAILY`
- `WEEKLY`
- `MONTHLY`
- `SEASONAL`

---

## Notes
- All timestamps are in Unix milliseconds
- Date formats: `YYYY-MM-DD` for dates, `YYYY-MM-DDTHH:mm:ss` for datetime
- All monetary values are in liters for water quantities
- All areas are in hectares
