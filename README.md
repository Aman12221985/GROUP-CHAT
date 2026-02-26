# GroupChat - Real-time Group Messaging Application

A feature-rich Android group chat application built with Kotlin and Firebase Realtime Database. Users can create groups with unique shareable codes, join existing groups, and exchange real-time messages.

## 📱 Features

### Core Features
- ✅ **Create Groups**: Generate groups with unique, human-readable 8-character codes (e.g., `A3K7-M9P2`)
- ✅ **Join Groups**: Join any group using its unique Group ID
- ✅ **Real-time Messaging**: Send and receive messages instantly using Firebase Realtime Database
- ✅ **Previous Messages**: View complete message history when joining a group
- ✅ **Anonymous Authentication**: Quick login with just a display name

### User Experience
- 📱 Clean, modern Material Design 3 UI
- 🔄 Real-time updates across all devices
- 📋 Easy group ID sharing via clipboard or share sheet
- 👥 Member count display for each group
- ⏰ Smart timestamp formatting (relative and absolute)
- 🔍 Input validation and error handling
- 💬 Distinct message bubbles for sent/received messages

## 🏗️ Architecture

### Project Structure
```
com.example.groupchat/
├── models/              # Data models
│   ├── User.kt
│   ├── Group.kt
│   ├── Message.kt
│   └── GroupMember.kt
├── repository/          # Data layer (Firebase operations)
│   ├── UserRepository.kt
│   ├── GroupRepository.kt
│   └── MessageRepository.kt
├── utils/               # Utility classes
│   ├── GroupIdGenerator.kt
│   ├── ValidationUtils.kt
│   └── DateTimeUtils.kt
├── adapters/            # RecyclerView adapters
│   ├── GroupListAdapter.kt
│   └── MessageAdapter.kt
└── activities/          # UI layer
    ├── LoginActivity.kt
    ├── MainActivity.kt
    ├── CreateGroupActivity.kt
    ├── JoinGroupActivity.kt
    └── ChatActivity.kt
```

## 🗄️ Database Schema

### Firebase Realtime Database Structure
```
groupchat-db/
├── users/
│   └── {userId}/
│       ├── userId: String
│       ├── email: String
│       ├── displayName: String
│       ├── photoUrl: String
│       └── createdAt: Long
│
├── groups/
│   └── {groupId}/
│       ├── groupId: String (e.g., "A3K7-M9P2")
│       ├── groupName: String
│       ├── creatorUserId: String
│       ├── memberUserIds: List<String>
│       ├── createdAt: Long
│       ├── lastMessageTime: Long
│       └── lastMessage: String
│
├── messages/
│   └── {groupId}/
│       └── {messageId}/
│           ├── messageId: String
│           ├── groupId: String
│           ├── senderId: String
│           ├── senderName: String
│           ├── content: String
│           ├── timestamp: Long
│           └── type: String (TEXT, IMAGE, SYSTEM)
│
├── groupMembers/
│   └── {groupId}/
│       └── {userId}/
│           ├── userId: String
│           ├── groupId: String
│           ├── joinedAt: Long
│           └── role: String (CREATOR, ADMIN, MEMBER)
│
└── userGroups/
    └── {userId}/
        └── {groupId}: true
```

## 🔐 Security Features

### Group ID Generation
- **Secure Random**: Uses `SecureRandom` for cryptographically secure ID generation
- **Collision-Free**: Extremely low probability of duplicates (32^8 = ~1 trillion combinations)
- **Human-Readable**: Uses alphanumeric characters excluding ambiguous ones (I, O, 0, 1)
- **Format**: XXXX-XXXX (e.g., A3K7-M9P2)

### Validation
- Group name: 3-50 characters
- Display name: 2-30 characters
- Messages: 1-5000 characters
- Group ID format validation
- Duplicate membership prevention

## 🚀 API Endpoints (Firebase Operations)

### Group Operations
```kotlin
// POST /groups/create
suspend fun createGroup(groupName: String, creatorUserId: String): Result<Group>

// POST /groups/join
suspend fun joinGroup(groupId: String, userId: String): Result<Group>

// GET /groups/{groupId}
suspend fun getGroupById(groupId: String): Group?

// GET /users/{userId}/groups
fun getUserGroups(userId: String): Flow<List<Group>>
```

### Message Operations
```kotlin
// POST /groups/{groupId}/messages
suspend fun sendMessage(
    groupId: String,
    senderId: String,
    senderName: String,
    content: String,
    type: MessageType = MessageType.TEXT
): Result<Message>

// GET /groups/{groupId}/messages
fun getGroupMessages(groupId: String, limit: Int = 100): Flow<List<Message>>

// GET /groups/{groupId}/messages (pagination)
suspend fun loadPreviousMessages(
    groupId: String,
    beforeTimestamp: Long,
    limit: Int = 50
): List<Message>
```

### User Operations
```kotlin
// POST /auth/anonymous
suspend fun signInAnonymously(displayName: String): Result<User>

// GET /users/{userId}
suspend fun getUserById(userId: String): User?

// PUT /users/{userId}
suspend fun createOrUpdateUser(user: User): Result<Unit>
```

## 📦 Dependencies

### Core
- Kotlin 2.0.21
- Android Gradle Plugin 8.12.3
- compileSdk: 36, minSdk: 28, targetSdk: 36

### Firebase
- Firebase Realtime Database 22.0.1
- Firebase Authentication 24.0.1
- Firebase Storage 21.0.2 (for future file uploads)
- Firebase Cloud Messaging 24.1.0 (for future push notifications)

### AndroidX
- Core KTX 1.17.0
- AppCompat 1.7.1
- Material Components 1.13.0
- ConstraintLayout 2.2.0
- RecyclerView 1.4.0
- SwipeRefreshLayout 1.1.0
- Activity KTX 1.9.3
- Fragment KTX 1.8.5
- Lifecycle (ViewModel, LiveData) 2.8.7

### Kotlin Coroutines
- Coroutines Core 1.9.0
- Coroutines Android 1.9.0

### Image Loading
- Glide 4.16.0

## ⚙️ Setup Instructions

### Prerequisites
- **Java 17 or higher** (required for Android Gradle Plugin 8.12.3)
- Android Studio Hedgehog or later
- Android SDK with API 36
- Firebase project with Realtime Database enabled

### Java Version Fix
If you encounter "Android Gradle plugin requires Java 17" error:

**Option 1: Update Java Home in gradle.properties**
```properties
org.gradle.java.home=C:/Program Files/Java/jdk-17
```

**Option 2: Set JAVA_HOME environment variable**
```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17

# macOS/Linux
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17/Contents/Home
```

**Option 3: Change in Android Studio**
1. File → Settings → Build, Execution, Deployment → Build Tools → Gradle
2. Set Gradle JDK to Java 17

### Firebase Setup
1. Create a new Firebase project at https://console.firebase.google.com/
2. Add an Android app to your Firebase project
   - Package name: `com.example.groupchat`
3. Download `google-services.json` and place it in `app/` directory
4. Enable Firebase Authentication (Anonymous sign-in)
5. Enable Firebase Realtime Database
6. Set database rules:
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
        ".write": "auth != null"
      }
    },
    "messages": {
      "$groupId": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    },
    "groupMembers": {
      "$groupId": {
        ".read": "auth != null",
        ".write": "auth != null"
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

### Build & Run
```bash
# Clone the repository (if applicable)
git clone <repository-url>

# Open in Android Studio
# Let Gradle sync complete

# Run the app
./gradlew installDebug

# Or use Android Studio's Run button
```

## 🎯 Usage Flow

### 1. Login
- Open app → Enter display name → Continue
- Anonymous authentication with Firebase

### 2. Create a Group
- Tap + FAB → Enter group name → Create Group
- Receive unique Group ID (e.g., A3K7-M9P2)
- Copy or share the Group ID
- Open chat to start messaging

### 3. Join a Group
- Tap search FAB → Enter Group ID → Join Group
- Auto-redirects to group chat
- View previous messages

### 4. Chat
- Type message → Send
- Real-time updates for all members
- View sender names and timestamps
- Scroll to see message history

## 🛡️ Error Handling

### Edge Cases Handled
- ✅ Invalid group ID format
- ✅ Non-existent group ID
- ✅ Duplicate group membership
- ✅ Empty messages
- ✅ Network errors
- ✅ Authentication failures
- ✅ Message sending failures
- ✅ Group creation failures

### User Feedback
- Toast messages for errors/success
- Input validation with error text
- Loading states on buttons
- Empty state UI

## 🔄 Real-time Updates

### Firebase Realtime Database Listeners
- **Group List**: Auto-updates when new groups are joined or messages arrive
- **Chat Messages**: Instant message delivery to all group members
- **Member Count**: Updates when users join
- **Last Message**: Updates group preview in real-time

### Flow-based Architecture
Uses Kotlin Flows for reactive data streams:
```kotlin
fun getUserGroups(userId: String): Flow<List<Group>>
fun getGroupMessages(groupId: String): Flow<List<Message>>
```

## 📊 Performance Optimization

- Message pagination (100 messages initially, load more on scroll)
- Efficient RecyclerView with DiffUtil
- ViewBinding for fast view access
- Coroutines for async operations
- Smart scroll-to-bottom logic

## 🎨 UI/UX Features

- Material Design 3 components
- Swipe-to-refresh on groups list
- Auto-scroll to latest message
- MonospaceAMP font for Group IDs
- Distinct colors for sent/received messages
- Relative timestamps (e.g., "5 min ago")
- Group info dialog
- Share functionality

## 🔮 Future Enhancements

- [ ] Image/file sharing (Firebase Storage integration ready)
- [ ] Push notifications (FCM integration ready)
- [ ] User profiles with photos
- [ ] Group avatars
- [ ] Message reactions
- [ ] Reply to messages
- [ ] Delete messages
- [ ] Admin controls
- [ ] Group expiry/archiving
- [ ] Search messages
- [ ] Dark theme
- [ ] Message encryption

## 📝 Code Quality

- Clean Architecture principles
- Repository pattern for data layer
- SOLID principles
- Comprehensive documentation
- Error handling throughout
- Input validation
- No hardcoded strings (where applicable)

## 🐛 Known Issues

- Requires Java 17 (see Setup Instructions)
- No message persistence when offline (Firebase handles sync)
- No message notifications yet

## 📄 License

This project is created for educational purposes.

## 👥 Contributing

This is a demonstration project. Feel free to fork and enhance!

---

**Built with ❤️ using Kotlin, Firebase, and Material Design**
