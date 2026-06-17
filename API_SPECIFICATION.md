# BACKEND API SPECIFICATION - Disaster Management System

This document specifies the API endpoints required for the Android app.

## Base URL
```
http://YOUR_SERVER/dms/api/
```

## Common Response Format
All APIs return JSON in this format:

```json
{
    "success": true/false,
    "message": "Descriptive message",
    "data": {},
    "user": {},
    "help_request": {},
    "disaster": {}
}
```

---

## 1. AUTHENTICATION APIs

### 1.1 User Login
**Endpoint:** `POST login_api.php`

**Request Parameters:**
```
email: string (required)
password: string (required)
```

**Success Response (200):**
```json
{
    "success": true,
    "message": "Login successful",
    "user": {
        "id": "1",
        "name": "John Doe",
        "email": "john@example.com",
        "phone": "+1234567890",
        "address": "123 Main St",
        "created_at": "2024-01-01 10:00:00"
    }
}
```

**Error Response (401):**
```json
{
    "success": false,
    "message": "Invalid email or password"
}
```

---

### 1.2 User Registration
**Endpoint:** `POST register_api.php`

**Request Parameters:**
```
name: string (required)
email: string (required, unique)
phone: string (required)
password: string (required, min 6 chars)
```

**Success Response (200):**
```json
{
    "success": true,
    "message": "Registration successful",
    "user": {
        "id": "2",
        "name": "Jane Doe",
        "email": "jane@example.com",
        "phone": "+0987654321"
    }
}
```

**Error Response (400):**
```json
{
    "success": false,
    "message": "Email already registered"
}
```

---

## 2. HELP REQUEST APIs

### 2.1 Send Help Request
**Endpoint:** `POST send_help.php`

**Request Parameters:**
```
user_id: string (required)
message: string (required)
latitude: double (required)
longitude: double (required)
```

**Success Response (200):**
```json
{
    "success": true,
    "message": "Help request sent successfully",
    "help_request": {
        "id": "1",
        "user_id": "1",
        "user_name": "John Doe",
        "message": "Need urgent rescue",
        "latitude": 28.6139,
        "longitude": 77.2090,
        "status": "pending",
        "created_at": "2024-01-15 14:30:00"
    }
}
```

---

## 3. DISASTER MANAGEMENT APIs

### 3.1 Report Disaster
**Endpoint:** `POST report_disaster.php`

**Request Parameters:**
```
user_id: string (required)
disaster_type: string (required) - Flood, Fire, Earthquake, Storm, Other
description: string (required)
latitude: double (required)
longitude: double (required)
severity: string (optional) - Low, Medium, High, Critical
```

**Success Response (200):**
```json
{
    "success": true,
    "message": "Disaster reported successfully",
    "disaster": {
        "id": "1",
        "user_id": "1",
        "user_name": "John Doe",
        "disaster_type": "Flood",
        "description": "Water level rising rapidly",
        "latitude": 28.6139,
        "longitude": 77.2090,
        "severity": "High",
        "status": "active",
        "created_at": "2024-01-15 14:30:00"
    }
}
```

---

### 3.2 Get All Disasters
**Endpoint:** `GET get_disasters.php`

**Success Response (200):**
```json
[
    {
        "id": "1",
        "user_id": "1",
        "user_name": "John Doe",
        "disaster_type": "Flood",
        "description": "Severe flooding in downtown area",
        "latitude": 28.6139,
        "longitude": 77.2090,
        "severity": "High",
        "status": "active",
        "address": "Downtown, City Center",
        "created_at": "2024-01-15 14:30:00"
    },
    {
        "id": "2",
        "user_id": "2",
        "user_name": "Jane Smith",
        "disaster_type": "Fire",
        "description": "Building fire on 5th floor",
        "latitude": 28.6200,
        "longitude": 77.2150,
        "severity": "Critical",
        "status": "active",
        "address": "Business District",
        "created_at": "2024-01-15 15:00:00"
    }
]
```

---

## 4. HELPLINE APIs

### 4.1 Get All Helplines
**Endpoint:** `GET get_helplines.php`

**Success Response (200):**
```json
[
    {
        "id": "1",
        "name": "City General Hospital",
        "phone_number": "+1234567890",
        "type": "Hospital",
        "description": "24/7 emergency services",
        "latitude": 28.6139,
        "longitude": 77.2090,
        "address": "123 Health Street",
        "is_active": "1"
    },
    {
        "id": "2",
        "name": "Central Police Station",
        "phone_number": "+0987654321",
        "type": "Police",
        "description": "Emergency response unit",
        "latitude": 28.6200,
        "longitude": 77.2150,
        "address": "456 Safety Avenue",
        "is_active": "1"
    }
]
```

---

## 5. ALERT APIs (Optional - for notifications)

### 5.1 Get All Alerts
**Endpoint:** `GET get_alerts.php`

**Success Response (200):**
```json
[
    {
        "id": "1",
        "user_id": "1",
        "user_name": "John Doe",
        "message": "Flood warning issued for Zone A",
        "latitude": 28.6139,
        "longitude": 77.2090,
        "status": "active",
        "created_at": "2024-01-15 14:30:00"
    }
]
```

---

## 6. PROFILE APIs (Optional)

### 6.1 Get User Profile
**Endpoint:** `POST get_profile.php`

**Request Parameters:**
```
user_id: string (required)
```

**Success Response (200):**
```json
{
    "success": true,
    "message": "Profile retrieved successfully",
    "user": {
        "id": "1",
        "name": "John Doe",
        "email": "john@example.com",
        "phone": "+1234567890",
        "address": "123 Main St",
        "created_at": "2024-01-01 10:00:00"
    }
}
```

---

### 6.2 Update User Profile
**Endpoint:** `POST update_profile.php`

**Request Parameters:**
```
user_id: string (required)
name: string (optional)
phone: string (optional)
address: string (optional)
```

**Success Response (200):**
```json
{
    "success": true,
    "message": "Profile updated successfully",
    "user": {
        "id": "1",
        "name": "John Updated",
        "email": "john@example.com",
        "phone": "+9999999999",
        "address": "456 New Street",
        "created_at": "2024-01-01 10:00:00"
    }
}
```

---

## DATABASE SCHEMA (MySQL)

### Users Table
```sql
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Help Requests Table
```sql
CREATE TABLE help_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    status ENUM('pending', 'processing', 'completed') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

### Disasters Table
```sql
CREATE TABLE disasters (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    disaster_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    severity ENUM('low', 'medium', 'high', 'critical') DEFAULT 'medium',
    status ENUM('active', 'resolved', 'archived') DEFAULT 'active',
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

### Helplines Table
```sql
CREATE TABLE helplines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    type VARCHAR(50) NOT NULL,
    description TEXT,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    address TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Alerts Table
```sql
CREATE TABLE alerts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    status ENUM('active', 'expired') DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);
```

---

## SECURITY RECOMMENDATIONS

1. **Use HTTPS** in production
2. **Validate all inputs** server-side
3. **Use prepared statements** to prevent SQL injection
4. **Hash passwords** with bcrypt or password_hash()
5. **Implement rate limiting** to prevent abuse
6. **Add CORS headers** if needed
7. **Log all requests** for debugging
8. **Use JWT tokens** for authentication (optional enhancement)
9. **Sanitize outputs** to prevent XSS
10. **Set proper HTTP headers** for security

---

## ERROR HANDLING

All APIs should handle errors gracefully:

```json
{
    "success": false,
    "message": "Specific error message",
    "error_code": "ERROR_TYPE"
}
```

Common error codes:
- `INVALID_INPUT` - Missing or invalid parameters
- `USER_NOT_FOUND` - User doesn't exist
- `EMAIL_EXISTS` - Email already registered
- `UNAUTHORIZED` - Invalid credentials
- `DATABASE_ERROR` - Database connection/operation failed
- `SERVER_ERROR` - Internal server error

---

## TESTING

Test your APIs using:
- **Postman**: Create collection with all endpoints
- **cURL**: Command-line testing
- **Browser**: For GET requests
- **PHP Unit**: For automated testing

Example cURL for login:
```bash
curl -X POST http://localhost/dms/api/login_api.php \
  -d "email=john@example.com&password=password123"
```

---

**This API specification is ready for backend development team implementation.**
