# 📦 Building APK with Android Studio Gradle

Since you don't have Java installed, we'll use **Android Studio's Gradle wrapper** (gradlew) which comes with the project.

---

## 🎯 Quick Build Instructions

### Option 1: Using Android Studio GUI (Easiest)

1. **Open Android Studio**
2. **File** → **Open** → Select your project folder
3. Wait for project to sync
4. **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
5. Wait for build to complete
6. See success message at bottom
7. Click "locate" to find the APK file

**Output location:** `app/build/outputs/apk/debug/app-debug.apk`

---

### Option 2: Using Gradle Wrapper Command (Terminal)

Open Terminal/PowerShell in project root and run:

#### **Windows (PowerShell):**
```powershell
# Debug APK (for testing)
.\gradlew.bat assembleDebug

# Or Release APK (for Play Store)
.\gradlew.bat assembleRelease
```

#### **Windows (CMD):**
```cmd
# Debug APK
gradlew.bat assembleDebug

# Or Release APK
gradlew.bat assembleRelease
```

#### **Mac/Linux:**
```bash
# Debug APK
./gradlew assembleDebug

# Or Release APK
./gradlew assembleRelease
```

**Output locations:**
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

---

## 📋 Step-by-Step Guide (Most Detailed)

### Step 1: Open Android Studio

```
1. Launch Android Studio
2. Click "Open"
3. Navigate to your project folder
4. Click "Open"
5. Wait for gradle sync (shown at bottom)
```

### Step 2: Wait for Gradle Sync

You'll see:
```
Gradle: build successful

[or]

Gradle: Configuration on demand is not supported by the current version...
(This is OK, continue)
```

### Step 3: Build the Debug APK (For Testing)

**Using GUI:**
```
1. Click: Build (top menu)
2. Click: Build Bundle(s) / APK(s)
3. Click: Build APK(s)
4. Wait for completion (2-5 minutes)
```

**Using Terminal:**
```
Terminal → New Terminal
.\gradlew.bat assembleDebug
```

### Step 4: Wait for Build

You'll see build progress in the bottom panel:
```
Executing tasks: [assembleDebug]
:app:compileDebugKotlin
:app:compileDebugJava
:app:processDebugResources
...
:app:assembleDebug
Build successful!
```

### Step 5: Find Your APK

After success message, click "locate" or navigate to:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🔧 Before Building - Checklist

### ✅ Required Checks

- [ ] Android Studio opened
- [ ] Project synced (no red errors)
- [ ] All code changes saved
- [ ] Database migration SQL ready (separate)
- [ ] No compilation errors (Build → Rebuild Project first)

### ✅ Pre-Build Steps

```
1. Build → Clean Project    (removes old build files)
2. Build → Rebuild Project  (recompile everything)
3. Wait for success message
4. Then: Build → Build APK(s)
```

---

## 🚀 Build Types Explained

### Debug APK (What You Want First)
```
Command: .\gradlew.bat assembleDebug
File: app-debug.apk
Size: Larger (~50-100 MB)
Use: Testing on device/emulator
Features: Debuggable, includes debugging info
Time: ~2-3 minutes
```

### Release APK (For Play Store)
```
Command: .\gradlew.bat assembleRelease
File: app-release.apk
Size: Smaller (~30-50 MB)
Use: Google Play Store
Features: Optimized, no debugging
Time: ~3-5 minutes
Notes: Requires signing key
```

---

## 📍 APK Output Locations

After build succeeds, find your APK here:

### Debug APK
```
Path: app/build/outputs/apk/debug/
File: app-debug.apk
```

### Release APK
```
Path: app/build/outputs/apk/release/
File: app-release.apk
```

### In Android Studio
1. Build completes
2. See notification: "Build APK successful"
3. Click "locate" button
4. File explorer opens showing APK

---

## 🐛 Troubleshooting Build Issues

### Issue 1: "No variants to build"
```
Solution:
1. Build → Clean Project
2. Build → Rebuild Project
3. Try again
```

### Issue 2: "Gradle build failed"
```
Solution:
1. Check: File → Project Structure
2. Verify: Android SDK is installed
3. Run: Build → Clean Project
4. Run: Build → Rebuild Project
```

### Issue 3: "Compilation failed"
```
Solution:
1. There are likely code errors
2. Check: Build → Rebuild Project output
3. Look for red X marks in code
4. Fix any compilation errors
5. Try building again
```

### Issue 4: "Gradle daemon not responding"
```
Solution:
1. Click: File → Invalidate Caches
2. Choose: "Invalidate and Restart"
3. Android Studio will restart
4. Try building again
```

### Issue 5: "Out of memory"
```
Solution:
1. Close other applications
2. Increase gradle memory:
   - Open: gradle.properties
   - Find: org.gradle.jvmargs
   - Change to: -Xmx4096m
3. Restart Android Studio
4. Try building again
```

---

## ✅ Success Checklist

After APK is built, verify:

- ✅ APK file exists in output folder
- ✅ File size is reasonable (30-100 MB for debug)
- ✅ No errors in build log
- ✅ Build message says "successful"
- ✅ Can locate APK file
- ✅ Ready to test on device

---

## 📱 Next Step: Install on Device

After APK is built:

### Option A: Using Android Studio
```
1. Click: Run → Run 'app'
2. Select: Target device/emulator
3. App installs and launches
```

### Option B: Using ADB (Command Line)
```
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Option C: Manual (File Transfer)
```
1. Find APK file
2. Transfer to phone via USB or email
3. Open file manager on phone
4. Tap APK to install
```

---

## 📊 Build Time Guide

| Step | Time |
|------|------|
| Clean Project | 30 sec |
| Rebuild Project | 1-2 min |
| Compile Classes | 30-60 sec |
| Build APK | 30-60 sec |
| **Total** | **2-5 min** |

---

## 🎯 Complete Command Reference

### Windows PowerShell (Recommended)

```powershell
# Navigate to project
cd "path\to\your\project"

# Clean and rebuild
.\gradlew.bat clean
.\gradlew.bat rebuild

# Build debug APK
.\gradlew.bat assembleDebug

# Build release APK
.\gradlew.bat assembleRelease

# Build and install on connected device
.\gradlew.bat installDebug

# View all tasks
.\gradlew.bat tasks
```

### Windows CMD

```cmd
# Build debug APK
gradlew.bat assembleDebug

# Build release APK
gradlew.bat assembleRelease
```

---

## 🔑 Key Points

✅ **Don't need Java installed separately** - Gradle wrapper has it  
✅ **Use gradlew.bat on Windows** - It's the wrapper script  
✅ **Use .\gradlew.bat in PowerShell** - Add .\ before command  
✅ **Build takes 2-5 minutes** - First build is slower  
✅ **APK goes to app/build/outputs/apk/** - Check this folder  
✅ **Debug APK for testing** - Use assembleDebug first  

---

## 🚀 Quick Commands

**Copy-paste ready commands:**

### PowerShell (Windows):
```powershell
.\gradlew.bat clean assembleDebug
```

### CMD (Windows):
```cmd
gradlew.bat clean assembleDebug
```

---

## 📞 Still Having Issues?

1. **Check Gradle output** - Read the error messages carefully
2. **Rebuild clean** - `./gradlew clean rebuild`
3. **Invalidate cache** - File → Invalidate Caches
4. **Restart Android Studio** - Close and reopen
5. **Check SDK** - File → Project Structure → SDK Location

---

## 🎉 Success!

When you see:
```
BUILD SUCCESSFUL

Build complete! APK ready at:
app/build/outputs/apk/debug/app-debug.apk
```

**You're done! 🎉 APK is ready to test!**

