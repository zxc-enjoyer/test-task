package com.dynamic.sdk.example.Screens.CryptoWallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynamic.sdk.android.DynamicSDK
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class LoginViewModel : ViewModel() {
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _showOtpDialog = MutableStateFlow(false)
    val showOtpDialog: StateFlow<Boolean> = _showOtpDialog.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _email.value = newEmail
        _errorMessage.value = null
    }

    fun sendOtp() {
        if (_email.value.isBlank()) {
            _errorMessage.value = "Please enter your email"
            return
        }

        if (!isValidEmail(_email.value)) {
            _errorMessage.value = "Please enter a valid email"
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                val sdk = DynamicSDK.getInstance()
                withTimeout(15000) {
                    sdk.auth.email.sendOTP(_email.value)
                }
                
                _showOtpDialog.value = true
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                _errorMessage.value = "OTP request timed out. Check your Dynamic environment settings."
            } catch (e: Exception) {
                _errorMessage.value = "Failed to send OTP: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun verifyOtp(otp: String) {
        if (otp.isBlank()) {
            _errorMessage.value = "Please enter the OTP"
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                val sdk = DynamicSDK.getInstance()
                withTimeout(15000) {
                    sdk.auth.email.verifyOTP(otp)
                }
                
                _isAuthenticated.value = true
                _showOtpDialog.value = false
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                _errorMessage.value = "OTP verification timed out. Check Dynamic Allowed Origins/Redirects."
            } catch (e: Exception) {
                _errorMessage.value = "Invalid OTP: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun dismissOtpDialog() {
        _showOtpDialog.value = false
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    init {
        // Check if already authenticated
        viewModelScope.launch {
            val sdk = DynamicSDK.getInstance()
            sdk.auth.tokenChanges.collect { token ->
                _isAuthenticated.value = !token.isNullOrEmpty()
            }
        }
    }
}
