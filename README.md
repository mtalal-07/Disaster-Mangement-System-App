# Disaster Management System - Android Application

A complete Android mobile application for disaster management, built with Java and XML in Android Studio. This app connects to a PHP + MySQL backend via REST APIs and provides emergency functionality such as help requests, location sharing, disaster viewing, and helpline access.

## Features

- **User Authentication**: Login and registration with session management
- **Dashboard**: Central hub with quick access to all features
- **Help Request**: Send emergency help requests with GPS location
- **Disaster Map**: View disasters and helplines on Google Maps
- **Helplines**: Emergency contact numbers with call functionality
- **Disaster Reporting**: Report disasters with type, severity, and location
- **Profile Management**: View and manage user profile
- **Notifications**: View alerts and notifications (demo)

## Project Structure

```
app/src/main/java/com/dms/app/
├── activities/
│   ├── LoginActivity.java          # User authentication
│   ├── RegisterActivity.java       # User registration
│   ├── MainActivity.java           # Dashboard
│   ├── HelpRequestActivity.java    # Emergency help with GPS
│   ├── MapActivity.java            # Google Maps integration
│   ├── HelplineActivity.java       # Emergency contacts list
│   ├── ReportDisasterActivity.java # Disaster reporting form
│   ├── ProfileActivity.java        # User profile
│   └── NotificationsActivity.java  # Alerts display
├── adapters/
│   ├── HelplineAdapter.java        # RecyclerView adapter for helplines
│   └── NotificationAdapter.java    # RecyclerView adapter for notifications
├── api/
│   ├── ApiClient.java              # Retrofit client configuration
│   └── ApiService.java             # API endpoint interfaces
├── models/
│   ├── User.java                   # User model
│   ├── HelpRequest.java            # Help request model
│   ├── Disaster.java               # Disaster model
│   ├── Helpline.java               # Helpline model
│   ├── ApiResponse.java            # Generic API response
│   └── Notification.java           # Notification model
└── utils/
    ├── Constants.java              # API endpoints and constants
    ├── SessionManager.java         # SharedPreferences session handling
    ├── PermissionHelper.java       # Runtime permission utilities
    ├── LocationHelper.java         # GPS location utilities
    └── Validator.java              # Input validation utilities
```

## Prerequisites

1. **Android Studio**: Arctic Fox or later (version 2020.3.1+)
2. **JDK**: Version 8 or higher
3. **Android SDK**: 
   - Compile SDK: 34
   - Min SDK: 24 (Android 7.0)
   - Target SDK: 34
4. **Google Maps API Key**: Required for map functionality
5. **PHP Backend**: Running backend server with MySQL database

## Setup Instructions

### 1. Clone or Download the Project

```bash
# Navigate to the project directory
cd "d:\Disaster Mangement System\App"
```

### 2. Open in Android Studio

1. Open Android Studio
2. Click "Open an Existing Project"
3. Navigate to the project folder and select it
4. Wait for Gradle sync to complete

### 3. Configure Backend URL

Edit `Constants.java`:

```java
// File: app/src/main/java/com/dms/app/utils/Constants.java

// Change this to your PHP backend URL
public static final String BASE_URL = "http://YOUR_SERVER_IP/dms/api/";
```

**Important Notes:**
- Use `http://10.0.2.2/` for Android emulator connecting to localhost
- Use your computer's IP address (e.g., `http://192.168.1.100/`) for real devices on the same network
- Use HTTPS for production deployments

### 4. Configure Google Maps API Key

1. Get a Google Maps API key from [Google Cloud Console](https://console.cloud.google.com/)
2. Enable the following APIs:
   - Maps SDK for Android
   - Places API
3. Edit `AndroidManifest.xml`:

```xml
<!-- File: app/src/main/AndroidManifest.xml -->
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_ACTUAL_API_KEY_HERE" />
```

### 5. Configure Gradle Properties

The project uses the following Gradle configuration:

```properties
# File: gradle.properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.enableJetifier=true
```

### 6. Build the Project

```bash
# Clean and build
./gradlew clean build

# Or use Android Studio: Build > Make Project
```

### 7. Run the Application

1. Connect an Android device (USB debugging enabled) OR use an emulator
2. Click "Run" in Android Studio or press Shift+F10
3. The app will install and launch automatically

## Backend API Requirements

The app expects the following PHP API endpoints:

### Authentication
- **POST** `login_api.php` - User login
- **POST** `register_api.php` - User registration

### Help Requests
- **POST** `send_help.php` - Submit help request

### Disaster Management
- **POST** `report_disaster.php` - Report a disaster
- **GET** `get_disasters.php` - Get all disasters

### Helplines
- **GET** `get_helplines.php` - Get all helplines

### API Response Format

All APIs should return JSON in this format:

```json
{
    "success": true,
    "message": "Operation successful",
    "data": {},
    "user": {
        "id": "1",
        "name": "John Doe",
        "email": "john@example.com",
        "phone": "+1234567890"
    }
}
```

## Permissions

The app requests the following permissions:

- **INTERNET**: API communication
- **ACCESS_FINE_LOCATION**: GPS location for help requests and disaster reporting
- **ACCESS_COARSE_LOCATION**: Fallback location permission
- **CALL_PHONE**: Dial helpline numbers

## Key Dependencies

```gradle
// AndroidX
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'

// Retrofit for API calls
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'

// Google Play Services
implementation 'com.google.android.gms:play-services-location:21.1.0'
implementation 'com.google.android.gms:play-services-maps:18.2.0'
```

## Testing

### On Emulator
1. Create an AVD with Google Play Services
2. Set location using Extended Controls
3. Test all features

### On Physical Device
1. Enable Developer Options and USB Debugging
2. Connect via USB
3. Run from Android Studio

### API Testing
Use tools like Postman to test your PHP backend before connecting the app.

## Troubleshooting

### Common Issues

1. **"Network Error" on Login**
   - Verify BASE_URL in Constants.java
   - Ensure backend server is running
   - Check device/emulator internet connection
   - For emulator, use `10.0.2.2` instead of `localhost`

2. **Google Maps Not Loading**
   - Verify API key is correct
   - Enable Maps SDK for Android in Google Cloud Console
   - Check billing is enabled for the project

3. **Location Not Available**
   - Grant location permissions
   - Enable GPS on device
   - Check location services are running

4. **Build Errors**
   - Sync Gradle files
   - Invalidate caches: File > Invalidate Caches / Restart
   - Clean and rebuild: Build > Clean Project, then Build > Rebuild Project

## Security Best Practices

- Use HTTPS for production APIs
- Implement token-based authentication (JWT recommended)
- Never store passwords in plain text
- Validate all user inputs on backend
- Use ProGuard for release builds

## Future Enhancements

- Push notifications (Firebase Cloud Messaging)
- Real-time location tracking
- Offline mode with local database (Room)
- Photo upload for disaster reports
- Chat/messaging feature
- Admin panel integration
- SOS emergency button

## Project Demo Flow

1. **Register** a new account
2. **Login** with credentials
3. View **Dashboard** with all features
4. **Request Help** with GPS location
5. View **Disaster Map** with markers
6. Browse **Helplines** and make calls
7. **Report a Disaster** in your area
8. View **Profile** information
9. Check **Notifications**

## Support

For issues or questions:
- Check backend API documentation
- Verify Gradle sync completion
- Review Logcat for error messages
- Ensure all permissions are granted

## License

This project is created for educational purposes as a Final Year Project demonstration.

---

**Built with:** Android Studio, Java, XML, Retrofit, Google Maps SDK
**Backend:** PHP + MySQL (separate repository)
**Minimum SDK:** Android 7.0 (API 24)
**Target SDK:** Android 14 (API 34)
