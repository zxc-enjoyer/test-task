package com.dynamic.sdk.example.Screens.CryptoWallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynamic.sdk.android.DynamicSDK
import com.dynamic.sdk.android.Models.BaseWallet
import com.dynamic.sdk.android.Chains.EVM.EthereumTransaction
import com.dynamic.sdk.android.Chains.EVM.convertEthToWei
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.BigInteger

data class TransactionResult(
    val success: Boolean,
    val transactionHash: String? = null,
    val error: String? = null
)

class SendTransactionViewModel : ViewModel() {
    private val _recipientAddress = MutableStateFlow("")
    val recipientAddress: StateFlow<String> = _recipientAddress.asStateFlow()

    private val _amount = MutableStateFlow("")
    val amount: StateFlow<String> = _amount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _transactionResult = MutableStateFlow<TransactionResult?>(null)
    val transactionResult: StateFlow<TransactionResult?> = _transactionResult.asStateFlow()

    fun onRecipientAddressChange(address: String) {
        _recipientAddress.value = address
        _errorMessage.value = null
        _transactionResult.value = null
    }

    fun onAmountChange(amount: String) {
        _amount.value = amount
        _errorMessage.value = null
        _transactionResult.value = null
    }

    fun sendTransaction(walletAddress: String) {
        if (!validateInputs()) return

        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _transactionResult.value = null

                val sdk = DynamicSDK.getInstance()
                
                // Find EVM wallet
                val wallet = sdk.wallets.userWallets
                    .find { it.chain.uppercase() == "EVM" && it.address == walletAddress }
                
                if (wallet == null) {
                    _errorMessage.value = "Wallet not found"
                    return@launch
                }

                // Create client for Sepolia testnet
                val client = sdk.evm.createPublicClient(11155111) // Sepolia chain ID

                // Get gas price
                val gasPrice = client.getGasPrice()

                // Calculate max fee per gas (2x gas price for EIP-1559)
                val maxFeePerGas = gasPrice * BigInteger.valueOf(2)
                val maxPriorityFeePerGas = gasPrice

                // Convert amount to wei
                val weiAmount = convertEthToWei(_amount.value)

                // Create transaction
                val transaction = EthereumTransaction(
                    from = wallet.address,
                    to = _recipientAddress.value,
                    value = weiAmount,
                    gas = BigInteger.valueOf(21000), // Standard gas limit for ETH transfer
                    maxFeePerGas = maxFeePerGas,
                    maxPriorityFeePerGas = maxPriorityFeePerGas
                )

                // Send transaction
                val txHash = sdk.evm.sendTransaction(transaction, wallet)

                _transactionResult.value = TransactionResult(
                    success = true,
                    transactionHash = txHash
                )
                
                // Clear form
                _recipientAddress.value = ""
                _amount.value = ""
                
            } catch (e: Exception) {
                _errorMessage.value = "Transaction failed: ${e.message}"
                _transactionResult.value = TransactionResult(
                    success = false,
                    error = e.message
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun validateInputs(): Boolean {
        if (_recipientAddress.value.isBlank()) {
            _errorMessage.value = "Please enter recipient address"
            return false
        }

        if (!isValidEthereumAddress(_recipientAddress.value)) {
            _errorMessage.value = "Invalid Ethereum address"
            return false
        }

        if (_amount.value.isBlank()) {
            _errorMessage.value = "Please enter amount"
            return false
        }

        val amountValue = _amount.value.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _errorMessage.value = "Please enter a valid amount"
            return false
        }

        return true
    }

    private fun isValidEthereumAddress(address: String): Boolean {
        return address.startsWith("0x") && 
               address.length == 42 && 
               address.substring(2).all { it in "0123456789abcdefABCDEF" }
    }

    private fun convertEthToWei(ethAmount: String): BigInteger {
        return try {
            val eth = BigDecimal(ethAmount)
            eth.multiply(BigDecimal("1000000000000000000")).toBigInteger()
        } catch (e: Exception) {
            BigInteger.ZERO
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearTransactionResult() {
        _transactionResult.value = null
    }
}
