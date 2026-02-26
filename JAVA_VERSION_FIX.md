# Java Version Fix Guide

## Problem
```
Android Gradle plugin requires Java 17 to run. You are currently using Java 11.
Your current JDK is located in C:\Program Files\Eclipse Adoptium\jdk-11.0.28.6-hotspot
```

## Solutions (Choose ONE)

### ⭐ Solution 1: Set Java Home in gradle.properties (Recommended)

1. Download and install Java 17:
   - **Windows**: https://adoptium.net/temurin/releases/?version=17
   - **macOS**: Use Homebrew: `brew install openjdk@17`
   - **Linux**: `sudo apt install openjdk-17-jdk`

2. Find Java 17 installation path:
   - **Windows**: Usually `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`
   - **macOS**: `/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home`
   - **Linux**: `/usr/lib/jvm/java-17-openjdk-amd64`

3. Open `gradle.properties` file in project root

4. Add this line (replace with your actual Java 17 path):
   ```properties
   org.gradle.java.home=C:/Program Files/Eclipse Adoptium/jdk-17.0.10.7-hotspot
   ```

   **Note**: Use forward slashes `/` even on Windows, or escape backslashes `\\`

5. Sync Gradle and build

---

### Solution 2: Set JAVA_HOME Environment Variable

#### Windows:
1. Press `Win + X` → System
2. Click "Advanced system settings"
3. Click "Environment Variables"
4. Under "System variables", find or create `JAVA_HOME`
5. Set value to: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`
6. **Restart Android Studio**

#### macOS/Linux:
Add to `~/.bashrc` or `~/.zshrc`:
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
```
Then: `source ~/.bashrc` and restart Android Studio

---

### Solution 3: Configure in Android Studio

1. Open Android Studio
2. Go to: **File** → **Settings** (Windows/Linux) or **Android Studio** → **Preferences** (macOS)
3. Navigate to: **Build, Execution, Deployment** → **Build Tools** → **Gradle**
4. Under "Gradle JDK", select or add Java 17:
   - If Java 17 appears in dropdown, select it
   - If not, click "Download JDK" → Choose version 17 → Download
   - Or click "Add JDK" → Browse to your Java 17 installation
5. Click "OK"
6. Sync Gradle

---

### Solution 4: Downgrade Android Gradle Plugin (Not Recommended)

If you cannot install Java 17, downgrade AGP to a version compatible with Java 11:

1. Open `gradle/libs.versions.toml`

2. Change AGP version:
   ```toml
   [versions]
   agp = "7.4.2"  # Changed from 8.12.3
   ```

3. **Note**: This may require downgrading other dependencies and you'll miss newer features.

---

## Verify Java Installation

### Check Java Version
```bash
# Windows (PowerShell)
java -version

# Should show: openjdk version "17.x.x"
```

### Check Gradle is using Java 17
```bash
./gradlew --version

# Should show:
# JVM: 17.x.x
```

---

## Common Issues

### Issue: "JAVA_HOME is set to an invalid directory"
**Solution**: 
- Ensure path does not have trailing slashes
- Path should point to JDK root, not bin folder
- Use forward slashes in gradle.properties

### Issue: Android Studio still uses Java 11
**Solution**:
1. Restart Android Studio completely
2. Invalidate caches: File → Invalidate Caches → Invalidate and Restart
3. Re-sync Gradle

### Issue: Multiple Java versions installed
**Solution**:
- Set specific path in gradle.properties (Solution 1)
- Or ensure JAVA_HOME points to Java 17 before starting Android Studio

### Issue: "Could not find or load main class org.gradle.wrapper.GradleWrapperMain"
**Solution**:
1. Check that `gradle-wrapper.jar` exists in `gradle/wrapper/`
2. Re-run: `./gradlew wrapper`

---

## Recommended: gradle.properties Configuration

Add all these to your `gradle.properties` for optimal build performance:

```properties
# Java 17 location (adjust to your path)
org.gradle.java.home=C:/Program Files/Eclipse Adoptium/jdk-17.0.10.7-hotspot

# Build performance optimizations
org.gradle.jvmargs=-Xmx4096m -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true

# Kotlin
kotlin.code.style=official

# AndroidX
android.useAndroidX=true
android.nonTransitiveRClass=true

# Newer Gradle features
android.defaults.buildfeatures.buildconfig=true
android.nonFinalResIds=false
```

---

## After Fixing

1. **Clean project**: Build → Clean Project
2. **Rebuild**: Build → Rebuild Project
3. **Sync Gradle**: File → Sync Project with Gradle Files
4. **Run app**: Should build successfully now

---

## Still Having Issues?

1. Check Android Studio's Event Log (bottom-right bell icon)
2. Check Gradle Console output
3. Try: `./gradlew clean build --stacktrace`
4. Verify paths have no spaces or special characters
5. Use absolute paths in gradle.properties

---

**After applying any solution, restart Android Studio and sync Gradle!**
