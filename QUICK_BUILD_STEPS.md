# ⚡ Quick Build - 3 Steps to APK

## 🎯 The Fastest Way to Build APK

### Step 1️⃣: Open Android Studio Terminal

```
1. Open Android Studio
2. Bottom of window: Terminal tab
3. Click it
4. You see command prompt
```

### Step 2️⃣: Copy-Paste This Command

**For Windows PowerShell:**
```powershell
.\gradlew.bat clean assembleDebug
```

**For Windows CMD:**
```cmd
gradlew.bat clean assembleDebug
```

**Paste it in the terminal and press Enter**

### Step 3️⃣: Wait for Build Complete

```
You'll see:
:app:assembleDebug
BUILD SUCCESSFUL

This takes 2-5 minutes first time
```

---

## ✅ Your APK is Ready!

### Find It Here:
```
app/build/outputs/apk/debug/app-debug.apk
```

### In Android Studio:
1. Build completes
2. You see "BUILD SUCCESSFUL"
3. Click "Show in Explorer" button
4. APK folder opens
5. There's your APK file! 📦

---

## 📱 Next: Install on Device

### Option A: Using Android Studio
```
1. Connect phone via USB
2. Run → Run 'app'
3. Select device
4. App installs automatically
```

### Option B: Manual Install
```
1. Find: app-debug.apk
2. Copy to phone (USB/email/drive)
3. Open file manager
4. Tap APK
5. Tap Install
```

---

## 🆘 If Build Fails

### Most Common Fix:
```
1. Go to: Build menu
2. Click: Clean Project
3. Wait for completion
4. Click: Rebuild Project
5. Wait for completion
6. Try building APK again
```

### Full Clean Build:
```
In terminal:
.\gradlew.bat clean
Then wait...
Then:
.\gradlew.bat assembleDebug
```

---

## 📊 What's Happening

```
.\gradlew.bat clean assembleDebug

Breakdown:
├─ . = current folder
├─ gradlew.bat = gradle wrapper (has java built in)
├─ clean = remove old build files
└─ assembleDebug = build debug APK

Result:
└─ app/build/outputs/apk/debug/app-debug.apk ✅
```

---

## ✨ That's It!

3 steps to your APK:
1. ✅ Open terminal
2. ✅ Paste command
3. ✅ Wait for build

You're done! 🚀

