package com.example.groupchat

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.groupchat.databinding.ActivityJoinGroupBinding
import com.example.groupchat.repository.GroupRepository
import com.example.groupchat.repository.UserRepository
import com.example.groupchat.utils.GroupIdGenerator
import kotlinx.coroutines.launch

/**
 * Join Group Activity
 * Handles joining existing groups using group ID
 */
class JoinGroupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityJoinGroupBinding
    private val userRepository = UserRepository()
    private val groupRepository = GroupRepository()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJoinGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
    }
    
    private fun setupUI() {
        // Setup toolbar
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnJoinGroup.setOnClickListener {
            val groupId = binding.etGroupId.text.toString().trim()
            validateAndJoinGroup(groupId)
        }
        
        // Auto-format group ID as user types
        binding.etGroupId.addTextChangedListener(object : android.text.TextWatcher {
            private var isFormatting = false
            
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            
            override fun afterTextChanged(s: android.text.Editable?) {
                if (isFormatting) return
                
                isFormatting = true
                val text = s.toString().replace("-", "").uppercase()
                
                if (text.length > 4) {
                    val formatted = text.substring(0, 4) + "-" + text.substring(4).take(4)
                    s?.replace(0, s.length, formatted)
                }
                
                isFormatting = false
            }
        })
    }
    
    private fun validateAndJoinGroup(groupId: String) {
        val normalizedId = GroupIdGenerator.normalizeGroupId(groupId)
        
        if (!GroupIdGenerator.isValidGroupIdFormat(normalizedId)) {
            binding.etGroupId.error = "Invalid Group ID format. Should be XXXX-XXXX"
            return
        }
        
        binding.etGroupId.error = null
        joinGroup(normalizedId)
    }
    
    private fun joinGroup(groupId: String) {
        binding.btnJoinGroup.isEnabled = false
        binding.btnJoinGroup.text = "Joining..."
        
        val userId = userRepository.getCurrentUserId()
        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        lifecycleScope.launch {
            val result = groupRepository.joinGroup(groupId, userId)
            
            result.onSuccess { group ->
                Toast.makeText(
                    this@JoinGroupActivity,
                    "Successfully joined \"${group.groupName}\"",
                    Toast.LENGTH_SHORT
                ).show()
                
                // Open the chat
                val intent = Intent(this@JoinGroupActivity, ChatActivity::class.java).apply {
                    putExtra("GROUP_ID", group.groupId)
                    putExtra("GROUP_NAME", group.groupName)
                }
                startActivity(intent)
                finish()
            }.onFailure { error ->
                Toast.makeText(
                    this@JoinGroupActivity,
                    error.message ?: "Failed to join group",
                    Toast.LENGTH_LONG
                ).show()
                binding.btnJoinGroup.isEnabled = true
                binding.btnJoinGroup.text = "Join Group"
            }
        }
    }
}
