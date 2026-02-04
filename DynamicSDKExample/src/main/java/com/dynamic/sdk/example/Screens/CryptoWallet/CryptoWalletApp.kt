package com.dynamic.sdk.example.Screens.CryptoWallet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dynamic.sdk.android.DynamicSDK

@Composable
fun CryptoWalletApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val startDestination = CryptoWalletRoute.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(CryptoWalletRoute.Login.route) {
            LoginScreen(
                onNavigateToWalletDetails = {
                    navController.navigate(CryptoWalletRoute.WalletDetails.route) {
                        popUpTo(CryptoWalletRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(CryptoWalletRoute.WalletDetails.route) {
            WalletDetailsScreen(
                onNavigateToSendTransaction = { walletAddress ->
                    navController.navigate("${CryptoWalletRoute.SendTransaction.route}?walletAddress=$walletAddress")
                },
                onNavigateToLogin = {
                    navController.navigate(CryptoWalletRoute.Login.route) {
                        popUpTo(CryptoWalletRoute.WalletDetails.route) { inclusive = true }
                    }
                }
            )
        }

        composable("${CryptoWalletRoute.SendTransaction.route}?walletAddress={walletAddress}") { backStackEntry ->
            val walletAddress = backStackEntry.arguments?.getString("walletAddress") ?: ""
            
            SendTransactionScreen(
                walletAddress = walletAddress,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
