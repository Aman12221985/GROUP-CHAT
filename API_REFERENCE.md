# API Reference - GroupChat Repository Methods

Complete reference for all database operations in the GroupChat application.

---

## 📦 UserRepository

Location: `com.example.groupchat.repository.UserRepository`

### Methods

#### `getCurrentUserId()`
Get the currently authenticated user's ID.

```kotlin
fun getCurrentUserId(): String?
```

**Returns**: User ID string or null if not authenticated

**Example**:
```kotlin
val userRepo = UserRepository()
val userId = userRepo.getCurrentUserId()
if (userId != null) {
    // User is logged in
}
```

---

#### `getCurrentUser()`
Get the complete User object for current user.

```kotlin
suspend fun getCurrentUser(): User?
```

**Returns**: User object or null

**Example**:
```kotlin
lifecycleScope.launch {
    val user = userRepo.getCurrentUser()
    user?.let {
        println("Welcome, ${it.displayName}")
    }
}
```

---

#### `getUserById()`
Fetch any user by their ID.

```kotlin
suspend fun getUserById(userId: String): User?
```

**Parameters**:
- `userId`: User ID to fetch

**Returns**: User object or null

**Example**:
```kotlin
lifecycleScope.launch {
    val user = userRepo.getUserById("someUserId123")
    user?.let {
        println("User: ${it.displayName}")
    }
}
```

---

#### `createOrUpdateUser()`
Create a new user or update existing user profile.

```kotlin
suspend fun createOrUpdateUser(user: User): Result<Unit>
```

**Parameters**:
- `user`: User object to save

**Returns**: Result<Unit> (success or failure)

**Example**:
```kotlin
val user = User(
    userId = "user123",
    displayName = "John Doe",
    email = "john@example.com"
)

lifecycleScope.launch {
    userRepo.createOrUpdateUser(user)
        .onSuccess { /* Saved successfully */ }
        .onFailure { error -> /* Handle error */ }
}
```

---

#### `signInAnonymously()`
Sign in anonymously with a display name.

```kotlin
suspend fun signInAnonymously(displayName: String): Result<User>
```

**Parameters**:
- `displayName`: User's chosen display name

**Returns**: Result<User> containing the created user

**Example**:
```kotlin
lifecycleScope.launch {
    userRepo.signInAnonymously("Alice")
        .onSuccess { user ->
            println("Logged in as ${user.displayName}")
            // Navigate to main screen
        }
        .onFailure { error ->
            Toast.makeText(context, "Login failed: ${error.message}", LENGTH_LONG).show()
        }
}
```

---

#### `updateDisplayName()`
Update a user's display name.

```kotlin
suspend fun updateDisplayName(userId: String, displayName: String): Result<Unit>
```

**Parameters**:
- `userId`: User ID to update
- `displayName`: New display name

**Returns**: Result<Unit>

**Example**:
```kotlin
lifecycleScope.launch {
    userRepo.updateDisplayName(userId, "New Name")
        .onSuccess { /* Updated */ }
        .onFailure { /* Error */ }
}
```

---

#### `isUserAuthenticated()`
Check if a user is currently authenticated.

```kotlin
fun isUserAuthenticated(): Boolean
```

**Returns**: true if authenticated, false otherwise

**Example**:
```kotlin
if (userRepo.isUserAuthenticated()) {
    // User is logged in
    navigateToMainScreen()
} else {
    // Show login screen
    navigateToLogin()
}
```

---

## 📁 GroupRepository

Location: `com.example.groupchat.repository.GroupRepository`

### Methods

#### `createGroup()`
Create a new group with a unique Group ID.

```kotlin
suspend fun createGroup(groupName: String, creatorUserId: String): Result<Group>
```

**Equivalent REST**: `POST /groups/create`

**Parameters**:
- `groupName`: Name of the group (3-50 characters)
- `creatorUserId`: User ID of the creator

**Returns**: Result<Group> containing the created group with unique groupId

**Generated Group ID Format**: XXXX-XXXX (e.g., "A3K7-M9P2")

**Example**:
```kotlin
lifecycleScope.launch {
    groupRepo.createGroup("My Study Group", currentUserId)
        .onSuccess { group ->
            println("Group created with ID: ${group.groupId}")
            // Share groupId with others
        }
        .onFailure { error ->
            Toast.makeText(context, "Failed: ${error.message}", LENGTH_SHORT).show()
        }
}
```

**Database Changes**:
- Creates entry in `/groups/{groupId}/`
- Adds creator to `/groupMembers/{groupId}/{userId}`
- Adds group to `/userGroups/{userId}/{groupId}`

---

#### `joinGroup()`
Join an existing group using its Group ID.

```kotlin
suspend fun joinGroup(groupId: String, userId: String): Result<Group>
```

**Equivalent REST**: `POST /groups/join`

**Parameters**:
- `groupId`: The group ID to join (e.g., "A3K7-M9P2")
- `userId`: User ID of the person joining

**Returns**: Result<Group> containing the joined group

**Validation**:
- Group ID format validation
- Group existence check
- Duplicate membership prevention

**Example**:
```kotlin
lifecycleScope.launch {
    groupRepo.joinGroup("A3K7-M9P2", currentUserId)
        .onSuccess { group ->
            println("Joined: ${group.groupName}")
            // Navigate to chat
        }
        .onFailure { error ->
            when {
                error.message?.contains("not found") == true -> 
                    showError("Invalid Group ID")
                error.message?.contains("already a member") == true -> 
                    showError("Already in this group")
                else -> 
                    showError("Failed to join: ${error.message}")
            }
        }
}
```

**Database Changes**:
- Adds userId to `/groups/{groupId}/memberUserIds`
- Creates `/groupMembers/{groupId}/{userId}`
- Adds `/userGroups/{userId}/{groupId}`

---

#### `getUserGroups()`
Get all groups a user is part of (with real-time updates).

```kotlin
fun getUserGroups(userId: String): Flow<List<Group>>
```

**Equivalent REST**: `GET /users/{userId}/groups`

**Parameters**:
- `userId`: User ID to get groups for

**Returns**: Flow<List<Group>> that emits whenever groups change

**Sorting**: Groups sorted by lastMessageTime (descending)

**Example**:
```kotlin
lifecycleScope.launch {
    groupRepo.getUserGroups(currentUserId).collect { groups ->
        // Update UI with groups
        groupAdapter.submitList(groups)
        
        if (groups.isEmpty()) {
            showEmptyState()
        }
    }
}
```

**Real-time Updates**: Emits new list when:
- User joins a new group
- Group receives a new message
- Group details change

---

#### `getGroupById()`
Fetch a single group by ID.

```kotlin
suspend fun getGroupById(groupId: String): Group?
```

**Equivalent REST**: `GET /groups/{groupId}`

**Parameters**:
- `groupId`: Group ID to fetch

**Returns**: Group object or null

**Example**:
```kotlin
lifecycleScope.launch {
    val group = groupRepo.getGroupById("A3K7-M9P2")
    group?.let {
        println("Group: ${it.groupName}")
        println("Members: ${it.memberUserIds.size}")
    }
}
```

---

#### `getGroupMemberCount()`
Get number of members in a group.

```kotlin
suspend fun getGroupMemberCount(groupId: String): Int
```

**Parameters**:
- `groupId`: Group ID

**Returns**: Number of members

**Example**:
```kotlin
lifecycleScope.launch {
    val count = groupRepo.getGroupMemberCount("A3K7-M9P2")
    println("$count members")
}
```

---

#### `updateLastMessage()`
Update group's last message preview (internal use).

```kotlin
suspend fun updateLastMessage(groupId: String, lastMessage: String, timestamp: Long)
```

**Parameters**:
- `groupId`: Group ID
- `lastMessage`: Message preview text
- `timestamp`: Message timestamp

**Note**: Called automatically by MessageRepository when sending messages

---

## 💬 MessageRepository

Location: `com.example.groupchat.repository.MessageRepository`

### Methods

#### `sendMessage()`
Send a message to a group.

```kotlin
suspend fun sendMessage(
    groupId: String,
    senderId: String,
    senderName: String,
    content: String,
    type: MessageType = MessageType.TEXT
): Result<Message>
```

**Equivalent REST**: `POST /groups/{groupId}/messages`

**Parameters**:
- `groupId`: Target group ID
- `senderId`: Sender's user ID
- `senderName`: Sender's display name
- `content`: Message content
- `type`: MessageType (TEXT, IMAGE, or SYSTEM)

**Returns**: Result<Message> containing the sent message

**Example**:
```kotlin
lifecycleScope.launch {
    messageRepo.sendMessage(
        groupId = "A3K7-M9P2",
        senderId = currentUserId,
        senderName = currentUserName,
        content = "Hello, everyone!",
        type = MessageType.TEXT
    ).onSuccess { message ->
        println("Message sent at ${message.timestamp}")
        clearInputField()
    }.onFailure { error ->
        showRetryOption()
    }
}
```

**Side Effects**:
- Creates message in `/messages/{groupId}/{messageId}`
- Updates `/groups/{groupId}/lastMessage`
- Updates `/groups/{groupId}/lastMessageTime`

---

#### `getGroupMessages()`
Get messages for a group with real-time updates.

```kotlin
fun getGroupMessages(groupId: String, limit: Int = 100): Flow<List<Message>>
```

**Equivalent REST**: `GET /groups/{groupId}/messages`

**Parameters**:
- `groupId`: Group ID
- `limit`: Maximum messages to load (default: 100)

**Returns**: Flow<List<Message>> that emits on every new message

**Sorting**: Messages sorted by timestamp (ascending - oldest first)

**Example**:
```kotlin
lifecycleScope.launch {
    messageRepo.getGroupMessages(groupId).collect { messages ->
        messageAdapter.submitList(messages) {
            // Scroll to bottom after updating list
            recyclerView.scrollToPosition(messages.size - 1)
        }
    }
}
```

**Real-time Updates**: Emits new list when:
- New message is sent by anyone
- Message is deleted
- Message is edited (if feature added)

---

#### `loadPreviousMessages()`
Load older messages for pagination.

```kotlin
suspend fun loadPreviousMessages(
    groupId: String,
    beforeTimestamp: Long,
    limit: Int = 50
): List<Message>
```

**Equivalent REST**: `GET /groups/{groupId}/messages?before={timestamp}&limit={limit}`

**Parameters**:
- `groupId`: Group ID
- `beforeTimestamp`: Load messages before this timestamp
- `limit`: Max messages to load

**Returns**: List<Message>

**Sorting**: Messages sorted by timestamp (ascending)

**Example**:
```kotlin
// When user scrolls to top
lifecycleScope.launch {
    val oldestMessage = currentMessages.firstOrNull()
    if (oldestMessage != null) {
        val older = messageRepo.loadPreviousMessages(
            groupId = groupId,
            beforeTimestamp = oldestMessage.timestamp,
            limit = 50
        )
        
        // Prepend to current list
        val updated = older + currentMessages
        messageAdapter.submitList(updated)
    }
}
```

---

#### `deleteMessage()`
Delete a message from a group.

```kotlin
suspend fun deleteMessage(groupId: String, messageId: String): Result<Unit>
```

**Parameters**:
- `groupId`: Group ID
- `messageId`: Message ID to delete

**Returns**: Result<Unit>

**Example**:
```kotlin
lifecycleScope.launch {
    messageRepo.deleteMessage(groupId, message.messageId)
        .onSuccess {
            println("Message deleted")
        }
        .onFailure { error ->
            println("Delete failed: ${error.message}")
        }
}
```

---

#### `getMessageCount()`
Get total message count for a group.

```kotlin
suspend fun getMessageCount(groupId: String): Long
```

**Parameters**:
- `groupId`: Group ID

**Returns**: Number of messages

**Example**:
```kotlin
lifecycleScope.launch {
    val count = messageRepo.getMessageCount("A3K7-M9P2")
    println("$count messages in this group")
}
```

---

## 🔐 Data Models

### User
```kotlin
data class User(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
```

### Group
```kotlin
data class Group(
    val groupId: String = "",
    val groupName: String = "",
    val creatorUserId: String = "",
    val memberUserIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastMessageTime: Long = System.currentTimeMillis(),
    val lastMessage: String = ""
)
```

### Message
```kotlin
data class Message(
    val messageId: String = "",
    val groupId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: MessageType = MessageType.TEXT
)

enum class MessageType {
    TEXT, IMAGE, SYSTEM
}
```

### GroupMember
```kotlin
data class GroupMember(
    val userId: String = "",
    val groupId: String = "",
    val joinedAt: Long = System.currentTimeMillis(),
    val role: MemberRole = MemberRole.MEMBER
)

enum class MemberRole {
    CREATOR, ADMIN, MEMBER
}
```

---

## 🛠️ Utility Classes

### GroupIdGenerator
```kotlin
object GroupIdGenerator {
    fun generateGroupId(): String
    fun generateMessageId(): String
    fun isValidGroupIdFormat(groupId: String): Boolean
    fun normalizeGroupId(groupId: String): String
}
```

**Example**:
```kotlin
val groupId = GroupIdGenerator.generateGroupId()  // "A3K7-M9P2"
val isValid = GroupIdGenerator.isValidGroupIdFormat("ABCD-1234")  // true
val normalized = GroupIdGenerator.normalizeGroupId("abcd1234")  // "ABCD-1234"
```

### ValidationUtils
```kotlin
object ValidationUtils {
    fun isValidGroupName(name: String): Pair<Boolean, String>
    fun isValidMessage(content: String): Pair<Boolean, String>
    fun isValidDisplayName(name: String): Pair<Boolean, String>
}
```

**Example**:
```kotlin
val (isValid, errorMsg) = ValidationUtils.isValidGroupName("My Group")
if (!isValid) {
    showError(errorMsg)
}
```

### DateTimeUtils
```kotlin
object DateTimeUtils {
    fun formatMessageTime(timestamp: Long): String
    fun formatRelativeTime(timestamp: Long): String
}
```

**Example**:
```kotlin
val time = DateTimeUtils.formatMessageTime(System.currentTimeMillis())  // "14:30"
val relative = DateTimeUtils.formatRelativeTime(timestamp)  // "5 min ago"
```

---

## 🔄 Best Practices

### 1. Always use lifecycleScope for coroutines
```kotlin
lifecycleScope.launch {
    // Repository calls here
}
```

### 2. Handle both success and failure
```kotlin
result.onSuccess { data ->
    // Handle success
}.onFailure { error ->
    // Show error to user
}
```

### 3. Collect Flows in lifecycle-aware manner
```kotlin
viewLifecycleOwner.lifecycleScope.launch {
    messageRepo.getGroupMessages(groupId).collect { messages ->
        // Handle messages
    }
}
```

### 4. Validate inputs before repository calls
```kotlin
val (isValid, error) = ValidationUtils.isValidGroupName(name)
if (!isValid) {
    showError(error)
    return
}
groupRepo.createGroup(name, userId)
```

### 5. Show loading states
```kotlin
button.isEnabled = false
button.text = "Loading..."

lifecycleScope.launch {
    val result = groupRepo.createGroup(name, userId)
    
    button.isEnabled = true
    button.text = "Create"
}
```

---

## 📖 Examples

### Complete Login Flow
```kotlin
private fun performLogin(displayName: String) {
    val (isValid, error) = ValidationUtils.isValidDisplayName(displayName)
    if (!isValid) {
        showError(error)
        return
    }
    
    showLoading()
    
    lifecycleScope.launch {
        userRepo.signInAnonymously(displayName)
            .onSuccess { user ->
                hideLoading()
                navigateToMain()
            }
            .onFailure { error ->
                hideLoading()
                showError("Login failed: ${error.message}")
            }
    }
}
```

### Complete Create Group Flow
```kotlin
private fun createGroup(groupName: String) {
    val userId = userRepo.getCurrentUserId() ?: return
    
    val (isValid, error) = ValidationUtils.isValidGroupName(groupName)
    if (!isValid) {
        showError(error)
        return
    }
    
    showLoading()
    
    lifecycleScope.launch {
        groupRepo.createGroup(groupName, userId)
            .onSuccess { group ->
                hideLoading()
                showGroupId(group.groupId, group.groupName)
            }
            .onFailure { error ->
                hideLoading()
                showError("Failed to create group: ${error.message}")
            }
    }
}
```

### Complete Chat Flow
```kotlin
private fun setupChat() {
    // Load messages with real-time updates
    lifecycleScope.launch {
        messageRepo.getGroupMessages(groupId).collect { messages ->
            messageAdapter.submitList(messages) {
                if (shouldScrollToBottom()) {
                    recyclerView.scrollToPosition(messages.size - 1)
                }
            }
        }
    }
}

private fun sendMessage(content: String) {
    val (isValid, error) = ValidationUtils.isValidMessage(content)
    if (!isValid) {
        showError(error)
        return
    }
    
    disableInput()
    
    lifecycleScope.launch {
        messageRepo.sendMessage(
            groupId = groupId,
            senderId = currentUserId,
            senderName = currentUserName,
            content = content
        ).onSuccess {
            clearInput()
            enableInput()
        }.onFailure { error ->
            showError("Failed to send: ${error.message}")
            enableInput()
        }
    }
}
```

---

**This is the complete API reference for the GroupChat application.**
