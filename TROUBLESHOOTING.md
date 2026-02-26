# Troubleshooting Guide - GroupChat App

## 🔴 CRITICAL: Java 17 Requirement

**Your app WILL NOT BUILD without Java 17!**

### Current Issue
```
Android Gradle plugin requires Java 17 to run. You are currently using Java 11.
```

### Quick Fix

**Option 1: Use the automated script** (Recommended)
```powershell
# PowerShell
.\fix-java.ps1

# Or Command Prompt
fix-java.bat
```

**Option 2: Manual Fix**

1. **Download Java 17:**
   - Visit: https://adoptium.net/temurin/releases/?version=17
   - Download: OpenJDK 17 (LTS) for Windows x64
   - Install to default location

2. **Configure Gradle:**
   Add this line to `gradle.properties`:
   ```properties
   org.gradle.java.home=C:/Program Files/Eclipse Adoptium/jdk-17.0.10.7-hotspot
   ```
   *(Adjust path based on your actual installation)*

3. **Verify:**
   ```powershell
   # Check Java version
   java -version
   
   # Should show version 17
   ```

4. **Clean and rebuild:**
   ```powershell
   ./gradlew --stop
   Remove-Item -Recurse -Force app\build
   ./gradlew clean
   ./gradlew assembleDebug
   ```

---

## 🛠️ Common Build Issues

### Issue: "Resource compilation failed" or "File in use"

**Cause:** Gradle daemon has locked files

**Solution:**
```powershell
# Stop all Gradle daemons
./gradlew --stop

# Delete build folder
Remove-Item -Recurse -Force app\build
Remove-Item -Recurse -Force .gradle

# Clean build
./gradlew clean assembleDebug
```

### Issue: "Multiple task action failures"

**Cause:** Corrupted build cache or locked files

**Solution 1 - Nuclear option:**
```powershell
# Stop daemons
./gradlew --stop

# Kill Java processes
taskkill /F /IM java.exe

# Delete all build artifacts
Remove-Item -Recurse -Force app\build
Remove-Item -Recurse -Force build
Remove-Item -Recurse -Force .gradle

# Rebuild
./gradlew clean assembleDebug
```

**Solution 2 - In Android Studio:**
1. File → Invalidate Caches / Restart
2. Choose "Invalidate and Restart"
3. After restart: Build → Clean Project
4. Build → Rebuild Project

### Issue: "Default FirebaseApp is not initialized"

**Cause:** Missing or incorrect `google-services.json`

**Solution:**
1. Verify `google-services.json` exists at: `GroupChat/app/google-services.json`
2. Check package name in JSON matches: `com.example.groupchat`
3. Rebuild project

**File should be here:**
```
GroupChat/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json  ← HERE!
│   └── src/
```

**NOT here:**
```
✗ app/src/google-services.json  (WRONG!)
✗ app/src/main/google-services.json  (WRONG!)
```

---

## 🔥 Firebase Setup Issues

### Issue: "Permission denied" when accessing database

**Cause:** Database rules not configured or user not authenticated

**Solution:**
1. Go to Firebase Console → Realtime Database → Rules
2. Copy rules from `firebase-database-rules.json`
3. Publish the rules
4. Ensure anonymous auth is enabled in Firebase Console → Authentication

### Issue: Authentication fails silently

**Solution:**
1. Firebase Console → Authentication → Sign-in method
2. Enable "Anonymous" provider
3. Save
4. Rebuild app

---

## 📱 Runtime Issues

### Issue: App crashes immediately on launch

**Solution:**
1. Check logcat for errors:
   ```powershell
   adb logcat | Select-String -Pattern "AndroidRuntime|FATAL"
   ```

2. Look for these common issues:
   - `FirebaseApp` not initialized → Check google-services.json
   - `ClassNotFoundException` → Clean and rebuild
   - `NullPointerException` → Check Firebase setup

### Issue: "User not authenticated" message

**Solution:**
This is expected on first run!
1. Enter your display name
2. Tap "Continue"
3. App will authenticate anonymously

### Issue: Messages not sending/receiving

**Checklist:**
- [ ] Internet connection active?
- [ ] Firebase Realtime Database created?
- [ ] Database rules published?
- [ ] Anonymous auth enabled?
- [ ] Logged in to app?

**Verify in Firebase Console:**
1. Realtime Database → Data
2. Should see: `users`, `groups`, `messages` nodes after use

---

## 🚀 Build and Run Steps (Complete)

### First Time Setup

1. **Install Java 17**
   ```powershell
   # Use script
   .\fix-java.ps1
   
   # Or download from
   # https://adoptium.net/temurin/releases/?version=17
   ```

2. **Setup Firebase**
   - Follow: `FIREBASE_SETUP.md`
   - Place `google-services.json` in `app/` folder

3. **Clean Build**
   ```powershell
   # Stop daemons
   ./gradlew --stop
   
   # Clean
   ./gradlew clean
   
   # Build
   ./gradlew assembleDebug
   
   # Install on device/emulator
   ./gradlew installDebug
   ```

4. **Run**
   - Launch app on device
   - Enter display name
   - Start chatting!

### Every Time You Build

```powershell
# If you get errors, always try this first:
./gradlew --stop
./gradlew clean assembleDebug
```

---

## 🔍 Debugging Tips

### Check Build Configuration

```powershell
# View Gradle status
./gradlew --status

# View dependencies
./gradlew app:dependencies

# View tasks
./gradlew tasks
```

### Check App Logs

```powershell
# All logs
adb logcat

# Filter by app
adb logcat | Select-String "groupchat"

# Filter errors only
adb logcat | Select-String "ERROR|FATAL|Exception"

# Clear log and watch
adb logcat -c; adb logcat
```

### Common Log Patterns

**Look for these in logcat:**

- `Late-enabling -Xcheck:jni` ✓ (Normal)
- `FirebaseApp initialization successful` ✓ (Good!)
- `FirebaseApp is not initialized` ✗ (Fix Firebase setup)
- `Permission denied` ✗ (Fix database rules)
- `AndroidRuntime: FATAL EXCEPTION` ✗ (Check stack trace)

---

## 📊 Verification Checklist

Before asking for help, verify:

### Files Exist
- [ ] `app/google-services.json` 
- [ ] `gradle.properties` has Java 17 path
- [ ] All layout files in `app/src/main/res/layout/`

### Firebase Console
- [ ] Project created
- [ ] Android app added
- [ ] Package name: `com.example.groupchat`
- [ ] Realtime Database created
- [ ] Database rules published
- [ ] Anonymous auth enabled

### Build
- [ ] Java 17 installed
- [ ] Gradle builds without errors
- [ ] APK installs on device

### Runtime
- [ ] App launches (doesn't crash)
- [ ] Can enter display name
- [ ] Can login
- [ ] Can create/join groups
- [ ] Can send/receive messages

---

## 🆘 Still Having Issues?

### Collect Information

1. **Java Version:**
   ```powershell
   java -version
   ```

2. **Gradle Version:**
   ```powershell
   ./gradlew --version
   ```

3. **Build Error:**
   ```powershell
   ./gradlew assembleDebug --stacktrace > build-error.txt
   ```

4. **Runtime Error:**
   ```powershell
   adb logcat > runtime-error.txt
   # Reproduce crash, then Ctrl+C
   ```

5. **Check these files:**
   - `gradle.properties`
   - `app/build.gradle.kts`
   - `app/google-services.json` (verify it exists)

### Quick Diagnosis

```powershell
# Run this to check your setup
Write-Host "Java Version:" -ForegroundColor Yellow
java -version
Write-Host "`nGradle Properties:" -ForegroundColor Yellow
Get-Content gradle.properties
Write-Host "`nFirebase Config Exists:" -ForegroundColor Yellow
Test-Path app/google-services.json
Write-Host "`nBuild Status:" -ForegroundColor Yellow
./gradlew --status
```

---

## 💡 Pro Tips

1. **Always stop Gradle daemons before major changes:**
   ```powershell
   ./gradlew --stop
   ```

2. **Use Android Studio's built-in tools:**
   - Build → Clean Project (before rebuilding)
   - File → Invalidate Caches (if really stuck)
   - Build → Rebuild Project (full rebuild)

3. **Check Firebase Console regularly:**
   - Database → Data (see real-time updates)
   - Authentication → Users (see anonymous users)

4. **Keep logcat running while testing:**
   ```powershell
   adb logcat | Select-String "groupchat|Firebase|Error"
   ```

5. **If really stuck, nuclear option:**
   ```powershell
   ./gradlew --stop
   taskkill /F /IM java.exe
   Remove-Item -Recurse -Force .gradle, app\build, build
   ./gradlew clean assembleDebug
   ```

---

## 📞 Quick Reference Commands

```powershell
# Fix Java version
.\fix-java.ps1

# Clean build
./gradlew clean assembleDebug

# Install on device
./gradlew installDebug

# View logs
adb logcat | Select-String "groupchat"

# Stop Gradle
./gradlew --stop

# Full reset
./gradlew --stop; Remove-Item -Recurse -Force app\build; ./gradlew clean
```

---

**Remember:** Most issues are caused by:
1. ❌ Wrong Java version (use Java 17!)
2. ❌ Missing `google-services.json`
3. ❌ Locked build files (stop Gradle daemons)
4. ❌ Firebase not configured properly

Fix these first before debugging further! 🚀
