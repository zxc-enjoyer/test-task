package com.dynamic.sdk.example.Screens.CryptoWallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynamic.sdk.android.DynamicSDK
import com.dynamic.sdk.android.Models.Network
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class WalletInfo(
    val address: String,
    val balance: String,
    val networkName: String,
    val chainId: Long
)

class WalletDetailsViewModel : ViewModel() {
    private val _walletInfo = MutableStateFlow<WalletInfo?>(null)
    val walletInfo: StateFlow<WalletInfo?> = _walletInfo.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadWalletInfo()
    }

    fun loadWalletInfo() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                val sdk = DynamicSDK.getInstance()

                val evmWallet = withTimeoutOrNull(10000) {
                    sdk.wallets.userWalletsChanges.first { wallets ->
                        wallets.any { it.chain.uppercase() == "EVM" }
                    }.first { it.chain.uppercase() == "EVM" }
                }

                if (evmWallet == null) {
                    _errorMessage.value = "Wallet is still being created. Please try again."
                    return@launch
                }

                // Switch wallet to Sepolia testnet
                try {
                    val sepoliaNetwork = Network.evm(11155111)
                    sdk.wallets.switchNetwork(evmWallet, sepoliaNetwork)
                    android.util.Log.d("WalletDebug", "Switched to Sepolia testnet")
                } catch (e: Exception) {
                    android.util.Log.w("WalletDebug", "Failed to switch network: ${e.message}")
                }

                val ethBalance = try {
                    val balance = sdk.wallets.getBalance(evmWallet)
                    android.util.Log.d("WalletDebug", "Address: ${evmWallet.address}")
                    android.util.Log.d("WalletDebug", "Raw balance: $balance")
                    formatWeiToEth(balance ?: "0")
                } catch (e: Exception) {
                    android.util.Log.e("WalletDebug", "Balance error", e)
                    _errorMessage.value = "Balance load timed out. Please refresh."
                    "0.000000 ETH"
                }
                
                // Get network info (assuming Sepolia testnet)
                val networkName = "Sepolia"
                val chainId = 11155111L // Sepolia testnet chain ID

                _walletInfo.value = WalletInfo(
                    address = evmWallet.address,
                    balance = ethBalance,
                    networkName = networkName,
                    chainId = chainId
                )
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load wallet info: ${e.message}"
            } finally {
                _isLoading.value = false
                _isRefreshing.value = false
            }
        }
    }

    fun refresh() {
        _isRefreshing.value = true
        loadWalletInfo()
    }

    fun copyAddress(address: String) {
        // This will be handled by the UI layer
    }

    fun logout() {
        viewModelScope.launch {
            try {
                val sdk = DynamicSDK.getInstance()
                sdk.auth.logout()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to logout: ${e.message}"
            }
        }
    }

    private fun formatWeiToEth(wei: String): String {
        return try {
            "$wei ETH"
        } catch (e: Exception) {
            "0.000000 ETH"
        }
    }
}
