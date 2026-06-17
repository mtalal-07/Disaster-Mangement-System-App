# 🔧 TROUBLESHOOTING GUIDE - Disaster Management System

Common issues and their solutions.

---

## 🚨 BUILD ISSUES

### Issue: Gradle Sync Failed
**Error:** "Gradle sync failed" or "Sync project failed"

**Solutions:**
1. Click "Sync Now" button
2. If still failing: `File` > `Invalidate Caches / Restart`
3. Delete `.gradle` folder and sync again
4. Check internet connection (Gradle downloads dependencies)
5. Update Android Studio to latest version

---

### Issue: SDK Not Found
**Error:** "SDK not found" or "platforms/android-34 not found"

**Solutions:**
1. Open `Tools` > `SDK Manager`
2. Install Android SDK Platform 34
3. Check `local.properties` has correct path:
   ```
   sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
   ```
4. Update SDK path manually if needed

---

### Issue: Build Tools Version Error
**Error:** "Failed to find Build Tools"

**Solutions:**
1. Open `Tools` > `SDK Manager` > `SDK Tools` tab
2. Install "Android SDK Build-Tools"
3. Clean and rebuild project

---

### Issue: Java Version Mismatch
**Error:** "CompileSdk version requires Java 11"

**Solutions:**
1. Install JDK 11 or higher
2. Set Java version in `build.gradle`:
   ```gradle
   compileOptions {
       sourceCompatibility JavaVersion.VERSION_1_8
       targetCompatibility JavaVersion.VERSION_1_8
   }
   ```
3. Sync Gradle

---

## 🌐 NETWORK/API ISSUES

### Issue: "Network Error" on Login/Register
**Error:** Toast shows "Network error: ..."

**Solutions:**
1. **Check BASE_URL in Constants.java:**
   ```java
   // For Emulator:
   public static final String BASE_URL = "http://10.0.2.2/dms/api/";
   
   // For Real Device (same network):
   public static final String BASE_URL = "http://192.168.1.X/dms/api/";
   ```

2. **Verify backend is running:**
   - Open browser on computer
   - Navigate to: `http://localhost/dms/api/login_api.php`
   - Should show response (not error)

3. **Check emulator internet:**
   - Open browser on emulator
   - Try loading any website
   - If no internet, check emulator settings

4. **Use correct IP for emulator:**
   - ❌ DON'T use: `localhost` or `127.0.0.1`
   - ✅ USE: `10.0.2.2` (emulator's localhost)

5. **Firewall issues:**
   - Allow Apache/PHP through firewall
   - Or temporarily disable firewall for testing

---

### Issue: "Connection Refused" or "Connection Timeout"
**Error:** API calls timeout or refuse connection

**Solutions:**
1. Backend server not running - start XAMPP/WAMP/MAMP
2. Wrong IP address in BASE_URL
3. Port number incorrect (default is 80)
4. Check if Apache is running in XAMPP control panel
5. Ping the server IP from command line

---

### Issue: HTTP 404 Error
**Error:** Response code 404

**Solutions:**
1. API file doesn't exist at that path
2. Check file name spelling in Constants.java
3. Verify PHP files are in correct folder
4. Test URL in browser first
5. Check for case sensitivity (Linux servers)

---

### Issue: HTTP 500 Error
**Error:** Response code 500 (Internal Server Error)

**Solutions:**
1. PHP syntax error in backend
2. Database connection failed
3. Check PHP error logs
4. Enable error display in PHP (development only):
   ```php
   ini_set('display_errors', 1);
   error_reporting(E_ALL);
   ```
5. Test API with Postman first

---

### Issue: JSON Parsing Error
**Error:** "Expected BEGIN_OBJECT but was STRING"

**Solutions:**
1. Backend returning invalid JSON
2. Check for extra whitespace or newlines in PHP output
3. Ensure PHP file starts with `<?php` (no spaces before)
4. No echo/print statements before JSON output
5. Use `json_encode()` properly in PHP
6. Test API response in browser/Postman

---

## 📍 LOCATION/GPS ISSUES

### Issue: "Location not available"
**Error:** Location shows "Location not available"

**Solutions:**
1. **Grant location permission:**
   - Accept permission dialog when prompted
   - Or manually: Settings > Apps > [App Name] > Permissions > Location > Allow

2. **Enable GPS on device:**
   - Pull down quick settings
   - Turn on "Location" or "GPS"
   - Set mode to "High accuracy"

3. **For Emulator:**
   - Click three dots (Extended Controls)
   - Go to "Location" tab
   - Set latitude and longitude
   - Click "Send"

4. **Check location services:**
   - Settings > Location > Location services
   - Ensure Google Location Accuracy is on

5. **Wait for GPS fix:**
   - Can take 10-30 seconds outdoors
   - Move near window if indoors

---

### Issue: Permission Denied for Location
**Error:** App can't access location

**Solutions:**
1. Go to Settings > Apps > [App Name] > Permissions
2. Grant Location permission
3. Reopen app
4. Accept permission dialog when it appears
5. If "Don't ask again" was selected, manually enable in settings

---

## 🗺️ GOOGLE MAPS ISSUES

### Issue: Map Not Loading / Blank Map
**Error:** Map shows gray/blank screen

**Solutions:**
1. **API Key not set:**
   - Get API key from Google Cloud Console
   - Enable "Maps SDK for Android"
   - Update AndroidManifest.xml:
     ```xml
     <meta-data
         android:name="com.google.android.geo.API_KEY"
         android:value="YOUR_ACTUAL_KEY_HERE" />
     ```

2. **API Key restricted:**
   - Check API key restrictions
   - Add your app's package name
   - Package: `com.dms.app`
   - SHA-1 fingerprint: Get from Gradle signingReport

3. **Billing not enabled:**
   - Enable billing on Google Cloud project
   - Maps require billing even for free tier

4. **Maps SDK not enabled:**
   - Go to Google Cloud Console
   - APIs & Services > Library
   - Search "Maps SDK for Android"
   - Click "Enable"

5. **Internet not available:**
   - Check device/emulator internet
   - Maps require internet connection

---

### Issue: "Authorization failure" in Logcat
**Error:** Logcat shows Google Maps authorization failure

**Solutions:**
1. Invalid API key - regenerate and update
2. SHA-1 fingerprint mismatch
3. Get SHA-1:
   ```bash
   ./gradlew signingReport
   ```
4. Update API key restrictions with correct SHA-1
5. Wait 5 minutes for changes to propagate

---

## 📱 EMULATOR ISSUES

### Issue: Emulator Not Starting
**Error:** Emulator doesn't start or crashes

**Solutions:**
1. Check virtualization is enabled in BIOS
2. Increase RAM/CPU allocation
3. Update HAXM or use Hyper-V
4. Create new AVD with different settings
5. Delete and recreate AVD

---

### Issue: Emulator Too Slow
**Problem:** Emulator lagging or freezing

**Solutions:**
1. Use x86_64 system image (not ARM)
2. Enable hardware acceleration
3. Increase RAM to 2GB+
4. Use SSD instead of HDD
5. Close other applications
6. Use "Cold boot" instead of "Quick boot"

---

### Issue: No Internet on Emulator
**Problem:** Emulator can't access internet

**Solutions:**
1. Check computer internet connection
2. Restart emulator
3. Try DNS settings:
   - Edit AVD
   - Advanced Settings
   - Set DNS to 8.8.8.8
4. Disable firewall temporarily
5. Check proxy settings

---

## 📲 DEVICE ISSUES

### Issue: Device Not Detected
**Error:** Android Studio doesn't show device

**Solutions:**
1. Enable USB Debugging:
   - Settings > About Phone
   - Tap "Build Number" 7 times
   - Go to Developer Options
   - Enable "USB Debugging"
2. Install USB drivers for device
3. Try different USB cable
4. Try different USB port
5. Accept "Allow USB debugging" dialog on phone
6. Check Device Manager (Windows) for driver issues

---

### Issue: App Crashes on Launch
**Error:** App closes immediately after opening

**Solutions:**
1. Check Logcat for error messages
2. Common causes:
   - Network error (backend not configured)
   - Missing permissions
   - null pointer exception
   - API response format mismatch
3. Run in debug mode to see exact crash point
4. Check if min SDK is compatible with device

---

## 🔐 AUTHENTICATION ISSUES

### Issue: Login Always Fails
**Problem:** Can't login even with correct credentials

**Solutions:**
1. Check if backend is returning correct JSON
2. Verify email and password in database
3. Check if password is hashed in database
4. API might be returning wrong response format
5. Use Postman to test login API
6. Check Logcat for detailed errors

---

### Issue: Session Not Persisting
**Problem:** Have to login every time

**Solutions:**
1. Check SessionManager.saveLoginSession() is called
2. Verify SharedPreferences working
3. Don't call logout() accidentally
4. Check app data not being cleared
5. Test isLoggedIn() returns true after login

---

## 🎨 UI ISSUES

### Issue: App Looks Different on Different Devices
**Problem:** UI broken on some screen sizes

**Solutions:**
1. Already using responsive layouts (ScrollView)
2. Test on multiple screen sizes
3. Use constraint layouts where needed
4. Avoid hardcoded dimensions
5. Use dp instead of px

---

### Issue: Images/Icons Not Showing
**Error:** Drawable resources not visible

**Solutions:**
1. Check file names (case sensitive)
2. Verify XML drawable syntax
3. Check vector compatibility (min SDK 21+)
4. Clean and rebuild project
5. Invalidate caches

---

## 📊 PERFORMANCE ISSUES

### Issue: App Running Slow
**Problem:** Laggy or slow performance

**Solutions:**
1. Use RecyclerView (already implemented)
2. Don't block main thread
3. Use background threads for API calls (Retrofit does this)
4. Reduce overdraw in layouts
5. Optimize images (use vectors)
6. Profile with Android Profiler

---

### Issue: High Memory Usage
**Problem:** App using too much RAM

**Solutions:**
1. Check for memory leaks
2. Use weak references where needed
3. Clear lists when not needed
4. Optimize bitmaps
5. Use Android Profiler to find leaks

---

## 🐛 DEBUGGING TIPS

### How to View Logs
1. In Android Studio: `View` > `Tool Windows` > `Logcat`
2. Filter by app name: "com.dms.app"
3. Look for "E" (Error) or "W" (Warning) messages
4. Click on errors to see stack trace

### How to Debug
1. Set breakpoints by clicking left gutter
2. Click Debug button (bug icon) instead of Run
3. Step through code with F7/F8
4. Inspect variables in Debug window
5. Use "Evaluate Expression" to test code

### Common Logcat Filters
```
package:com.dms.app
level:error
tag:MainActivity
```

---

## 🧪 TESTING APIS WITH POSTMAN

### Test Login API
1. Open Postman
2. Create new POST request
3. URL: `http://localhost/dms/api/login_api.php`
4. Body > form-data:
   - email: test@test.com
   - password: password123
5. Click Send
6. Check response format

### Test GET APIs
1. Create new GET request
2. URL: `http://localhost/dms/api/get_disasters.php`
3. Click Send
4. Verify JSON array response

---

## 📞 STILL HAVING ISSUES?

### Checklist Before Asking for Help:
- [ ] Android Studio version noted
- [ ] Error message copied exactly
- [ ] Logcat screenshot attached
- [ ] BASE_URL verified
- [ ] Backend tested with Postman
- [ ] Permissions granted
- [ ] Gradle sync successful
- [ ] Clean & rebuild attempted

### Where to Look for Errors:
1. **Build tab** - Build errors
2. **Logcat** - Runtime errors
3. **Run tab** - App output
4. **Event Log** - IDE issues
5. **Android Monitor** - Performance issues

---

## ⚡ QUICK FIXES

### "Nuclear Option" (Last Resort)
If nothing works:
1. Close Android Studio
2. Delete these folders:
   - `.gradle/`
   - `.idea/`
   - `build/`
   - `app/build/`
3. Reopen Android Studio
4. `File` > `Sync Project with Gradle Files`
5. `Build` > `Clean Project`
6. `Build` > `Rebuild Project`

---

## 📚 USEFUL COMMANDS

### Get SHA-1 Fingerprint
```bash
./gradlew signingReport
```

### Clean Build
```bash
./gradlew clean build
```

### List Connected Devices
```bash
adb devices
```

### Install APK via ADB
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### View Logs via ADB
```bash
adb logcat | findstr "com.dms.app"
```

---

## ✅ PRE-DEMO CHECKLIST

Before your demonstration:
- [ ] Backend server running
- [ ] Database populated with test data
- [ ] Test accounts created
- [ ] App installed on demo device
- [ ] Internet connection stable
- [ ] GPS enabled and working
- [ ] All permissions granted
- [ ] Google Maps API key configured (if using map)
- [ ] Demo flow rehearsed
- [ ] Backup screenshots/video ready
- [ ] Logcat cleared

---

**Most issues can be resolved by:**
1. Clean & rebuild project
2. Verify BASE_URL
3. Check backend is running
4. Grant all permissions
5. Restart Android Studio
6. Invalidate caches

**Good luck with your project! 🚀**
