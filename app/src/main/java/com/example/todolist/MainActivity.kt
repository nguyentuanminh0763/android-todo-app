package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todolist.auth.AuthViewModel
import com.example.todolist.ui.TodoViewModel
import com.example.todolist.ui.screens.AuthScreen
import com.example.todolist.ui.screens.TodoScreen
import com.example.todolist.ui.theme.TodoListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoListTheme {
                Surface {
                    val nav = rememberNavController()
                    val authVm: AuthViewModel = viewModel()
                    val loggedIn by authVm.isLoggedIn.collectAsState()

                    // Nav graph
                    NavHost(
                        navController = nav,
                        startDestination = "auth"
                    ) {
                        composable("auth") {
                            AuthScreen(authVm)
                        }
                        composable("todo") {
                            // ✅ lấy TodoViewModel trong composable này
                            val todoVm: TodoViewModel = viewModel()
                            TodoScreen(
                                vm = todoVm,
                                onSignOut = {
                                    authVm.signOut()
                                    // Điều hướng về auth & xóa backstack
                                    nav.navigate("auth") {
                                        popUpTo(0) // clear toàn bộ
                                    }
                                }
                            )
                        }
                    }

                    // ✅ Điều hướng khi trạng thái đăng nhập thay đổi
                    LaunchedEffect(loggedIn) {
                        if (loggedIn) {
                            nav.navigate("todo") {
                                popUpTo("auth") { inclusive = true }
                            }
                        } else {
                            nav.navigate("auth") {
                                popUpTo(0)
                            }
                        }
                    }
                }
            }
        }
    }
}
