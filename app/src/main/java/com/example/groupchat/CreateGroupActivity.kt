package com.example.groupchat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.groupchat.databinding.ActivityCreateGroupBinding
import com.example.groupchat.repository.GroupRepository
import com.example.groupchat.repository.UserRepository
import com.example.groupchat.utils.ValidationUtils
import kotlinx.coroutines.launch

/**
 * Create Group Activity
 * Handles group creation and displays shareable group ID
 */
class CreateGroupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCreateGroupBinding
    private val userRepository = UserRepository()
    private val groupRepository = GroupRepository()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
    }
    
    private fun setupUI() {
        // Setup toolbar
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnCreateGroup.setOnClickListener {
            val groupName = binding.etGroupName.text.toString().trim()
            validateAndCreateGroup(groupName)
        }
    }
    
    private fun validateAndCreateGroup(groupName: String) {
        val (isValid, errorMessage) = ValidationUtils.isValidGroupName(groupName)
        
        if (!isValid) {
            binding.etGroupName.error = errorMessage
            return
        }
        
        binding.etGroupName.error = null
        createGroup(groupName)
    }
    
    private fun createGroup(groupName: String) {
        binding.btnCreateGroup.isEnabled = false
        binding.btnCreateGroup.text = "Creating..."
        
        val userId = userRepository.getCurrentUserId()
        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        lifecycleScope.launch {
            val result = groupRepository.createGroup(groupName, userId)
            
            result.onSuccess { group ->
                // Show success UI with group ID
                binding.etGroupName.isEnabled = false
                binding.btnCreateGroup.text = "Created!"
                
                showGroupId(group.groupId, group.groupName)
            }.onFailure { error ->
                Toast.makeText(
                    this@CreateGroupActivity,
                    "Failed to create group: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
                binding.btnCreateGroup.isEnabled = true
                binding.btnCreateGroup.text = "Create Group"
            }
        }
    }
    
    private fun showGroupId(groupId: String, groupName: String) {
        // Hide input, show success card
        binding.inputCard.visibility = android.view.View.GONE
        binding.successCard.visibility = android.view.View.VISIBLE
        
        binding.tvGroupId.text = groupId
        binding.tvSuccessMessage.text = "Group \"$groupName\" created successfully!"
        
        // Copy button
        binding.btnCopyGroupId.setOnClickListener {
            copyToClipboard(groupId)
        }
        
        // Share button
        binding.btnShareGroupId.setOnClickListener {
            shareGroupId(groupId, groupName)
        }
        
        // Open chat button
        binding.btnOpenChat.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("GROUP_ID", groupId)
                putExtra("GROUP_NAME", groupName)
            }
            startActivity(intent)
            finish()
        }
        
        // Done button
        binding.btnDone.setOnClickListener {
            finish()
        }
    }
    
    private fun copyToClipboard(groupId: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Group ID", groupId)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Group ID copied to clipboard", Toast.LENGTH_SHORT).show()
    }
    
    private fun shareGroupId(groupId: String, groupName: String) {
        val shareText = "Join my group \"$groupName\" on GroupChat!\n\nGroup ID: $groupId\n\nEnter this code in the Join Group section."
        
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join my GroupChat group")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share Group ID"))
    }
}

private fun Any.setNavigationIcon(abcIcAbBackMaterial: Int) {}
