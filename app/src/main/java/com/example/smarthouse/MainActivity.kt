package com.example.smarthouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smarthouse.screens.*
import com.example.smarthouse.theme.SmartHouseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartHouseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") { SplashScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("pin_create") { PinCodeScreen(navController, isCreation = true) }
        composable("pin_enter") { PinCodeScreen(navController, isCreation = false) }
        composable("add_address") { AddAddressScreen(navController) }
        composable("main_home") { MainHomeScreen(navController) }
        composable("add_room") { AddRoomScreen(navController) }
        composable("add_device") { AddDeviceScreen(navController) }
        composable("device_detail/{deviceId}") { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId")?.toIntOrNull() ?: 1
            DeviceDetailScreen(navController, deviceId)
        }
        composable("profile") { ProfileScreen(navController) }
        composable("users") { UsersScreen(navController) }
        composable("add_user") { UsersScreen(navController) }
        composable("room_devices/{roomId}") { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId")?.toIntOrNull() ?: 1
            RoomDevicesScreen(navController, roomId)
        }
    }
}