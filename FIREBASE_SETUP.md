# Firebase Setup Guide for GroupChat

## Step-by-Step Firebase Configuration

### 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Add project"** or **"Create a project"**
3. Enter project name: `GroupChat` (or your preferred name)
4. Disable Google Analytics (optional)
5. Click **"Create project"**

### 2. Add Android App to Firebase

1. In Firebase Console, click **Android icon** to add Android app
2. Enter package name: **`com.example.groupchat`** (must match exactly)
3. Enter app nickname: `GroupChat Android` (optional)
4. Leave SHA-1 blank (not needed for this app)
5. Click **"Register app"**

### 3. Download google-services.json

1. Download the `google-services.json` file
2. **Important**: Place it in your project at:
   ```
   GroupChat/
   └── app/
       └── google-services.json  ← Place it here
   ```
3. **DO NOT** place it in `app/src/` - it goes directly in `app/` folder

### 4. Enable Firebase Authentication

1. In Firebase Console, go to **Authentication**
2. Click **"Get started"**
3. Go to **"Sign-in method"** tab
4. Find **"Anonymous"** in the providers list
5. Click **"Anonymous"**
6. Toggle **"Enable"**
7. Click **"Save"**

### 5. Create Firebase Realtime Database

1. In Firebase Console, go to **Realtime Database**
2. Click **"Create Database"**
3. Choose Database location (select closest to your users)
   - United States: `us-central1`
   - Europe: `europe-west1`
   - Asia: `asia-southeast1`
4. Click **"Next"**
5. Security rules: Select **"Start in test mode"** (we'll update rules next)
6. Click **"Enable"**

### 6. Configure Database Security Rules

1. In Realtime Database, go to **"Rules"** tab
2. Replace the default rules with the content from `firebase-database-rules.json`:

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null",
        ".write": "$uid === auth.uid"
      }
    },
    "groups": {
      ".read": "auth != null",
      "$groupId": {
        ".write": "auth != null",
        ".validate": "newData.hasChildren(['groupId', 'groupName', 'creatorUserId', 'memberUserIds', 'createdAt'])"
      }
    },
    "messages": {
      "$groupId": {
        ".read": "auth != null",
        "$messageId": {
          ".write": "auth != null",
          ".validate": "newData.hasChildren(['messageId', 'groupId', 'senderId', 'senderName', 'content', 'timestamp'])"
        }
      }
    },
    "groupMembers": {
      "$groupId": {
        ".read": "auth != null",
        "$userId": {
          ".write": "auth != null"
        }
      }
    },
    "userGroups": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    }
  }
}
```

3. Click **"Publish"**

### 7. (Optional) Enable Firebase Storage

For future image/file sharing:

1. Go to **Storage** in Firebase Console
2. Click **"Get started"**
3. Choose security rules (test mode is fine)
4. Select same location as database
5. Click **"Done"**

### 8. (Optional) Enable Firebase Cloud Messaging

For future push notifications:

1. Go to **Cloud Messaging** in Firebase Console
2. No additional setup needed - already enabled when you added the Android app

## Verify Setup

### Check google-services.json Location
```
GroupChat/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json  ✓ Should be here
│   └── src/
```

### Verify in Build Output
When you build the app, you should see:
```
> Task :app:processDebugGoogleServices
Parsing json file: .../app/google-services.json
```

### Test Firebase Connection

1. Run the app on emulator or device
2. Open LoginActivity
3. Enter a display name and click "Continue"
4. If successful, you should be redirected to MainActivity
5. Check Firebase Console → Authentication → Users
   - You should see an anonymous user created
6. Create a test group
7. Check Firebase Console → Realtime Database → Data
   - You should see `groups`, `users`, `groupMembers`, and `userGroups` nodes

## Database Structure Verification

After creating a group and sending messages, your database should look like:

```
groupchat-[your-id]-default-rtdb/
├── users/
│   └── anonymous-user-id/
│       ├── userId
│       ├── displayName
│       ├── email
│       ├── photoUrl
│       └── createdAt
├── groups/
│   └── A3K7-M9P2/
│       ├── groupId: "A3K7-M9P2"
│       ├── groupName: "My Test Group"
│       ├── creatorUserId: "..."
│       ├── memberUserIds: [...]
│       ├── createdAt: 1730000000000
│       ├── lastMessage: "Hello!"
│       └── lastMessageTime: 1730000001000
├── messages/
│   └── A3K7-M9P2/
│       └── msg_1730000001000_123456/
│           ├── messageId
│           ├── groupId
│           ├── senderId
│           ├── senderName
│           ├── content
│           ├── timestamp
│           └── type
├── groupMembers/
│   └── A3K7-M9P2/
│       └── user-id/
│           ├── userId
│           ├── groupId
│           ├── joinedAt
│           └── role
└── userGroups/
    └── user-id/
        └── A3K7-M9P2: true
```

## Troubleshooting

### Issue: "Default FirebaseApp is not initialized"
**Solution**: Ensure `google-services.json` is in the correct location (`app/` folder, not `app/src/`)

### Issue: "Permission denied"
**Solution**: 
1. Check that Anonymous auth is enabled
2. Verify database rules are published
3. Make sure user is authenticated before accessing database

### Issue: "Failed to get FirebaseDatabase instance"
**Solution**: 
1. Check internet connection
2. Verify `google-services.json` has correct database URL
3. Ensure Firebase project has Realtime Database enabled

### Issue: Build error with google-services plugin
**Solution**: 
1. Check that `google-services.json` is valid JSON
2. Ensure package name in JSON matches `com.example.groupchat`
3. Clean and rebuild project

### Issue: Authentication fails silently
**Solution**:
1. Check Logcat for error messages
2. Verify Anonymous auth is enabled in Firebase Console
3. Check app has internet permission in AndroidManifest.xml

## Production Considerations

Before releasing to production:

1. **Tighten Database Rules**: Add more specific validation
2. **Enable App Check**: Prevent abuse from non-app clients
3. **Set up Billing**: Firebase free tier has limits
4. **Add Indexes**: For efficient queries on large datasets
5. **Monitor Usage**: Check Firebase Console regularly
6. **Backup Data**: Enable automated backups
7. **Rate Limiting**: Implement to prevent spam

## Database Indexes (For Large Scale)

If you have many messages, add these indexes in Firebase Console:

1. Go to Realtime Database → Rules
2. Add `.indexOn` rules:

```json
{
  "rules": {
    "messages": {
      "$groupId": {
        ".indexOn": ["timestamp"]
      }
    },
    "groups": {
      ".indexOn": ["lastMessageTime"]
    }
  }
}
```

## Support

For Firebase-specific issues:
- [Firebase Documentation](https://firebase.google.com/docs)
- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Realtime Database Guide](https://firebase.google.com/docs/database)

---

**Once you complete these steps, your app should be ready to run!**
