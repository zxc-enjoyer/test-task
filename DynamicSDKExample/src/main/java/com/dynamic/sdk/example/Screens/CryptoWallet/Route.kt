package com.dynamic.sdk.example.Screens.CryptoWallet

sealed class CryptoWalletRoute(val route: String) {
    object Login : CryptoWalletRoute("login")
    object WalletDetails : CryptoWalletRoute("wallet_details")
    object SendTransaction : CryptoWalletRoute("send_transaction")
    
    companion object {
        fun getStartRoute(): CryptoWalletRoute = Login
    }
}
