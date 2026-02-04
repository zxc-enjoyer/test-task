package com.dynamic.sdk.example.App

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dynamic.sdk.android.DynamicSDK
import com.dynamic.sdk.android.Models.BaseWallet
import com.dynamic.sdk.example.Screens.*
import com.dynamic.sdk.example.Screens.Wallet.*
import com.dynamic.sdk.example.Screens.CryptoWallet.CryptoWalletApp

@Composable
fun AppRootView() {
    // Use the new Crypto Wallet App
    CryptoWalletApp()
}

private fun findWalletByAddress(address: String): BaseWallet? {
    val sdk = DynamicSDK.getInstance()
    return sdk.wallets.userWallets.find { it.address == address }
}
