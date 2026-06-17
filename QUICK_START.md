# QUICK SETUP GUIDE - Disaster Management System Android App

## Step 1: Open in Android Studio
1. Open Android Studio
2. Click "Open an Existing Project"
3. Navigate to: `d:\Disaster Mangement System\App`
4. Click "OK"
5. Wait for Gradle sync to complete (may take 2-5 minutes)

## Step 2: Configure Backend URL
1. Open: `app/src/main/java/com/dms/app/utils/Constants.java`
2. Change `BASE_URL` to your PHP backend:
   ```java
   public static final String BASE_URL = "http://YOUR_SERVER_IP/dms/api/";
   ```
   
   **For Emulator (localhost):**
   ```java
   public static final String BASE_URL = "http://10.0.2.2/dms/api/";
   ```
   
   **For Real Device (same network):**
   ```java
   public static final String BASE_URL = "http://192.168.1.X/dms/api/";
   ```
   (Replace X with your computer's IP address)

## Step 3: Configure Google Maps API Key (Optional)
If you want to use the map feature:

1. Go to: https://console.cloud.google.com/
2. Create a new project or select existing
3. Enable "Maps SDK for Android"
4. Create credentials (API Key)
5. Open: `app/src/main/AndroidManifest.xml`
6. Find this line:
   ```xml
   android:value="YOUR_GOOGLE_MAPS_API_KEY_HERE" />
   ```
7. Replace with your actual API key

## Step 4: Build the Project
1. In Android Studio: `Build` > `Clean Project`
2. Then: `Build` > `Rebuild Project`
3. Wait for build to complete

## Step 5: Run the App

### Option A: Using Emulator
1. Click `Tools` > `Device Manager`
2. Click "Create Device"
3. Select a phone (e.g., Pixel 5)
4. Download and select a system image (API 30+)
5. Click "Finish"
6. Click the Run button (green play icon) or press Shift+F10

### Option B: Using Real Android Device
1. Enable Developer Options on your phone:
   - Go to Settings > About Phone
   - Tap "Build Number" 7 times
2. Enable USB Debugging:
   - Settings > Developer Options > USB Debugging (enable it)
3. Connect phone via USB
4. Accept the debugging permission on phone
5. Click the Run button in Android Studio

## Step 6: Test the App

1. **Register**: Create a new account
2. **Login**: Sign in with your credentials
3. **Dashboard**: Explore all features
4. **Request Help**: Send a help request (grant location permission)
5. **View Map**: See disaster locations
6. **Helplines**: View and call emergency numbers
7. **Report Disaster**: Submit a disaster report
8. **Profile**: View your profile info
9. **Notifications**: See demo alerts

## Common Issues & Solutions

### Issue: "Network Error" on Login
**Solution**: 
- Check if your PHP backend is running
- Verify the BASE_URL in Constants.java is correct
- For emulator, use `10.0.2.2` NOT `localhost` or `127.0.0.1`
- Check internet connection

### Issue: Gradle Sync Failed
**Solution**:
- Click "Try Again" or "Sync Now"
- If still failing: `File` > `Invalidate Caches / Restart`
- Then: `Build` > `Clean Project` and `Rebuild Project`

### Issue: SDK Not Found
**Solution**:
- Make sure Android SDK is installed
- Check `local.properties` file has correct SDK path
- Update SDK path if needed

### Issue: Location Not Available
**Solution**:
- Grant location permission when prompted
- Enable GPS/Location services on device
- For emulator: Set location via Extended Controls (three dots)

### Issue: Maps Not Loading
**Solution**:
- Verify API key is correct in AndroidManifest.xml
- Enable Maps SDK in Google Cloud Console
- Enable billing on Google Cloud project

## Required Backend API Files

Make sure your PHP backend has these files:
- `login_api.php` - User login
- `register_api.php` - User registration  
- `send_help.php` - Send help request
- `report_disaster.php` - Report disaster
- `get_disasters.php` - Get all disasters
- `get_helplines.php` - Get all helplines
- `get_alerts.php` - Get alerts (optional)

## API Response Format

Your PHP backend should return JSON like this:

```json
{
    "success": true,
    "message": "Login successful",
    "user": {
        "id": "1",
        "name": "John Doe",
        "email": "john@example.com",
        "phone": "+1234567890"
    }
}
```

## Need Help?

1. Check the full README.md file
2. View Logcat in Android Studio for error messages
3. Verify backend APIs work using Postman
4. Check all permissions are granted on the device

---

**You're all set! The app is ready for demonstration as a Final Year Project.**
