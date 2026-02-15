package com.mobilesat.fieldinventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mobilesat.fieldinventory.presentation.theme.FieldInventoryTheme
import com.mobilesat.fieldinventory.presentation.ui.ConsumePartScreen
import com.mobilesat.fieldinventory.presentation.ui.InventoryScreen
import com.mobilesat.fieldinventory.presentation.ui.SyncStatusScreen
import com.mobilesat.fieldinventory.worker.SyncWorker
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val networkMonitor: com.mobilesat.fieldinventory.util.NetworkMonitor by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FieldInventoryTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    LaunchedEffect(Unit) {
                        networkMonitor.networkStatusFlow().collect { isOnline ->
                            if (isOnline) {
                                SyncWorker.enqueue(this@MainActivity)
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "inventory"
                    ) {
                        composable("inventory") {
                            InventoryScreen(
                                onPartClick = { partId ->
                                    navController.navigate("consume/$partId")
                                },
                                onSyncStatusClick = {
                                    navController.navigate("sync_status")
                                }
                            )
                        }
                        composable(
                            route = "consume/{partId}",
                            arguments = listOf(navArgument("partId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val partId = backStackEntry.arguments?.getLong("partId") ?: 0L
                            ConsumePartScreen(
                                partId = partId,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("sync_status") {
                            SyncStatusScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
