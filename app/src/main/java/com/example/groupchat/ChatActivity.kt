package com.example.groupchat

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.groupchat.adapters.MessageAdapter
import com.example.groupchat.databinding.ActivityChatBinding
import com.example.groupchat.models.MessageType
import com.example.groupchat.repository.GroupRepository
import com.example.groupchat.repository.MessageRepository
import com.example.groupchat.repository.UserRepository
import com.example.groupchat.utils.ValidationUtils
import kotlinx.coroutines.launch

/**
 * Chat Activity
 * Handles real-time group chat messaging
 */
class ChatActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityChatBinding
    private val userRepository = UserRepository()
    private val messageRepository = MessageRepository()
    private val groupRepository = GroupRepository()
    private lateinit var messageAdapter: MessageAdapter
    
    private var groupId: String = ""
    private var groupName: String = ""
    private var currentUserId: String = ""
    private var currentUserName: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityChatBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            // Get group info from intent
            groupId = intent.getStringExtra("GROUP_ID") ?: ""
            groupName = intent.getStringExtra("GROUP_NAME") ?: "Group Chat"
            
            if (groupId.isEmpty()) {
                Toast.makeText(this, "Invalid group", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            
            currentUserId = userRepository.getCurrentUserId() ?: ""
            if (currentUserId.isEmpty()) {
                Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            
            setupUI()
            loadCurrentUser()
            loadMessages()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupUI() {
        binding.toolbar.title = groupName
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        // Setup RecyclerView
        messageAdapter = MessageAdapter(currentUserId)
        
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true // Start from bottom
        
        binding.rvMessages.apply {
            this.layoutManager = layoutManager
            adapter = messageAdapter
        }
        
        // Send button
        binding.btnSend.setOnClickListener {
            val content = binding.etMessage.text.toString().trim()
            sendMessage(content)
        }
        
        // Enable/disable send button based on input
        binding.etMessage.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                binding.btnSend.isEnabled = !s.isNullOrBlank()
            }
        })
    }
    
    private fun loadCurrentUser() {
        lifecycleScope.launch {
            val user = userRepository.getCurrentUser()
            currentUserName = user?.displayName ?: "Anonymous"
            
            // Update subtitle with member count
            loadGroupInfo()
        }
    }
    
    private fun loadGroupInfo() {
        lifecycleScope.launch {
            val group = groupRepository.getGroupById(groupId)
            if (group != null) {
                val memberCount = group.memberUserIds.size
                binding.toolbar.subtitle = "$memberCount member${if (memberCount != 1) "s" else ""}"
            }
        }
    }
    
    private fun loadMessages() {
        lifecycleScope.launch {
            messageRepository.getGroupMessages(groupId).collect { messages ->
                if (messages.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.rvMessages.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.rvMessages.visibility = View.VISIBLE
                    
                    val shouldScrollToBottom = shouldScrollToBottom()
                    messageAdapter.submitList(messages) {
                        if (shouldScrollToBottom) {
                            binding.rvMessages.scrollToPosition(messages.size - 1)
                        }
                    }
                }
            }
        }
    }
    
    private fun shouldScrollToBottom(): Boolean {
        val layoutManager = binding.rvMessages.layoutManager as? LinearLayoutManager
        val lastVisiblePosition = layoutManager?.findLastVisibleItemPosition() ?: -1
        val itemCount = messageAdapter.itemCount
        
        // Scroll to bottom if user is already at the bottom or near it
        return itemCount == 0 || lastVisiblePosition >= itemCount - 3
    }
    
    private fun sendMessage(content: String) {
        val (isValid, errorMessage) = ValidationUtils.isValidMessage(content)
        
        if (!isValid) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
            return
        }
        
        binding.etMessage.isEnabled = false
        binding.btnSend.isEnabled = false
        
        lifecycleScope.launch {
            val result = messageRepository.sendMessage(
                groupId = groupId,
                senderId = currentUserId,
                senderName = currentUserName,
                content = content,
                type = MessageType.TEXT
            )
            
            result.onSuccess {
                // Clear input
                binding.etMessage.text?.clear()
                binding.etMessage.isEnabled = true
                
                // Scroll to bottom
                binding.rvMessages.scrollToPosition(messageAdapter.itemCount - 1)
            }.onFailure { error ->
                Toast.makeText(
                    this@ChatActivity,
                    "Failed to send message: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
                binding.etMessage.isEnabled = true
                binding.btnSend.isEnabled = true
            }
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_chat, menu)
        binding.toolbar.inflateMenu(R.menu.menu_chat)
        binding.toolbar.setOnMenuItemClickListener { item ->
            onOptionsItemSelected(item)
        }
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_group_info -> {
                showGroupInfo()
                true
            }
            R.id.action_share_group_id -> {
                shareGroupId()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun showGroupInfo() {
        lifecycleScope.launch {
            val group = groupRepository.getGroupById(groupId)
            if (group != null) {
                val message = """
                    Group Name: ${group.groupName}
                    Group ID: ${group.groupId}
                    Members: ${group.memberUserIds.size}
                    Created: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(group.createdAt))}
                """.trimIndent()
                
                AlertDialog.Builder(this@ChatActivity)
                    .setTitle("Group Information")
                    .setMessage(message)
                    .setPositiveButton("Copy Group ID") { _, _ ->
                        copyGroupId(group.groupId)
                    }
                    .setNegativeButton("Close", null)
                    .show()
            }
        }
    }
    
    private fun shareGroupId() {
        lifecycleScope.launch {
            val group = groupRepository.getGroupById(groupId)
            if (group != null) {
                val shareText = "Join my group \"${group.groupName}\" on GroupChat!\n\nGroup ID: ${group.groupId}\n\nEnter this code in the Join Group section."
                
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Join my GroupChat group")
                    putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                }
                
                startActivity(android.content.Intent.createChooser(shareIntent, "Share Group ID"))
            }
        }
    }
    
    private fun copyGroupId(id: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Group ID", id)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Group ID copied to clipboard", Toast.LENGTH_SHORT).show()
    }
}
