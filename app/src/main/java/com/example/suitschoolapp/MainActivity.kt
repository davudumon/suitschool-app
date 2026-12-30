package com.example.suitschoolapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { AppNav() } }
    }
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    var name by rememberSaveable { mutableStateOf("") }
    var selectedUser by rememberSaveable { mutableStateOf("") }

    NavHost(nav, startDestination = "first") {
        composable("first") {
            FirstScreen(name, onNameChange = { name = it }) {
                nav.navigate("second") { launchSingleTop = true }
            }
        }
        composable("second") {
            SecondScreen(name, selectedUser, onBack = { nav.popBackStack("first", false) }) {
                nav.navigate("third") { launchSingleTop = true }
            }
        }
        composable("third") {
            ThirdScreen(onBack = { nav.popBackStack("second", false) }) { user ->
                selectedUser = "${user.firstName} ${user.lastName}"
                nav.popBackStack("second", inclusive = false)
            }
        }
    }
}