package com.example.groupchat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.groupchat.adapters.GroupListAdapter
import com.example.groupchat.databinding.ActivityMainBinding
import com.example.groupchat.models.Group
import com.example.groupchat.repository.GroupRepository
import com.example.groupchat.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

/**
 * Main Activity
 * Displays list of groups user is part of
 * Provides options to create or join groups
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val userRepository = UserRepository()
    private val groupRepository = GroupRepository()
    private lateinit var groupAdapter: GroupListAdapter
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Starting MainActivity")
        
        try {
            // Check authentication
            if (!userRepository.isUserAuthenticated()) {
                Log.d(TAG, "User not authenticated, navigating to login")
                navigateToLogin()
                return
            }
            
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            setupUI()
            loadUserGroups()
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
            Toast.makeText(this, "Error loading app: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupUI() {
        // Setup RecyclerView
        groupAdapter = GroupListAdapter { group ->
            openGroupChat(group)
        }
        
        binding.rvGroups.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = groupAdapter
        }
        
        // Setup FAB
        binding.fabCreateGroup.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }
        
        binding.fabJoinGroup.setOnClickListener {
            startActivity(Intent(this, JoinGroupActivity::class.java))
        }
        
        // Swipe to refresh
        binding.swipeRefresh.setOnRefreshListener {
            loadUserGroups()
        }
    }
    
    private fun loadUserGroups() {
        val userId = userRepository.getCurrentUserId()
        if (userId == null) {
            Log.e(TAG, "User ID is null in loadUserGroups")
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvGroups.visibility = View.GONE
            return
        }
        
        lifecycleScope.launch {
            try {
                groupRepository.getUserGroups(userId).collect { groups ->
                    binding.swipeRefresh.isRefreshing = false
                    
                    if (groups.isEmpty()) {
                        binding.tvEmptyState.visibility = View.VISIBLE
                        binding.rvGroups.visibility = View.GONE
                    } else {
                        binding.tvEmptyState.visibility = View.GONE
                        binding.rvGroups.visibility = View.VISIBLE
                        groupAdapter.submitList(groups)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading groups", e)
                binding.swipeRefresh.isRefreshing = false
                Toast.makeText(this@MainActivity, "Error loading groups: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun openGroupChat(group: Group) {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra("GROUP_ID", group.groupId)
            putExtra("GROUP_NAME", group.groupName)
        }
        startActivity(intent)
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        binding.toolbar.inflateMenu(R.menu.menu_main)
        binding.toolbar.setOnMenuItemClickListener { item ->
            onOptionsItemSelected(item)
        }
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                // Show profile dialog
                true
            }
            R.id.action_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        navigateToLogin()
    }
    
    private fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
