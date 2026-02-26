package com.example.groupchat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.groupchat.databinding.ActivityLoginBinding
import com.example.groupchat.repository.UserRepository
import com.example.groupchat.utils.ValidationUtils
import kotlinx.coroutines.launch

/**
 * Login Activity
 * Handles user authentication (anonymous login with display name)
 */
class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private val userRepository = UserRepository()
    
    companion object {
        private const val TAG = "LoginActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Starting LoginActivity")
        
        try {
            // Check if user is already authenticated
            if (userRepository.isUserAuthenticated()) {
                Log.d(TAG, "User already authenticated")
                navigateToMain()
                return
            }
            
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            setupUI()
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupUI() {
        binding.btnLogin.setOnClickListener {
            val displayName = binding.etDisplayName.text.toString().trim()
            validateAndLogin(displayName)
        }
    }
    
    private fun validateAndLogin(displayName: String) {
        val (isValid, errorMessage) = ValidationUtils.isValidDisplayName(displayName)
        
        if (!isValid) {
            binding.etDisplayName.error = errorMessage
            return
        }
        
        binding.etDisplayName.error = null
        performLogin(displayName)
    }
    
    private fun performLogin(displayName: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Signing in..."
        
        lifecycleScope.launch {
            try {
                val result = userRepository.signInAnonymously(displayName)
                
                result.onSuccess {
                    Toast.makeText(this@LoginActivity, "Welcome, $displayName!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                }.onFailure { error ->
                    Log.e(TAG, "Login failed", error)
                    val errorMsg = when {
                        error.message?.contains("FirebaseApp") == true || 
                        error.message?.contains("FirebaseDatabase") == true ->
                            "Firebase not configured. Please add google-services.json file and setup Firebase. See FIREBASE_SETUP.md for instructions."
                        else -> "Login failed: ${error.message}"
                    }
                    Toast.makeText(
                        this@LoginActivity,
                        errorMsg,
                        Toast.LENGTH_LONG
                    ).show()
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Continue"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception during login", e)
                Toast.makeText(
                    this@LoginActivity,
                    "Error: ${e.message}. Check if Firebase is configured properly.",
                    Toast.LENGTH_LONG
                ).show()
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Continue"
            }
        }
    }
    
    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
