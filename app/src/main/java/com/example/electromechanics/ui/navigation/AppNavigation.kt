package com.example.electromechanics.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.electromechanics.ui.screen.HomeScreen
import com.example.electromechanics.ui.screen.JornadaScreen
import com.example.electromechanics.ui.screen.LoginScreen
import com.example.electromechanics.ui.screen.Register
import com.example.electromechanics.ui.screen.ReporteScreen
import com.example.electromechanics.ui.screen.Start
import com.example.electromechanics.ui.screen.AdminScreen
import com.example.electromechanics.ui.screen.UsuariosScreen
import com.example.electromechanics.ui.screen.AdminJornadasScreen
import com.example.electromechanics.ui.screen.AdminReportesScreen
import com.example.electromechanics.ui.screen.RecoveryScreen
import com.example.electromechanics.ui.screen.PerfilScreen
import com.example.electromechanics.data.remote.SessionManager

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val START = "start"
    const val HOME = "home"
    const val REPORTE = "reporte"
    const val JORNADA = "jornada"
    const val ADMIN = "admin"
    const val USUARIOS = "usuarios"
    const val ADMIN_JORNADAS = "admin_jornadas"
    const val ADMIN_REPORTES = "admin_reportes"
    const val RECOVERY = "recovery"
    const val PERFIL = "perfil"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.START
    ) {

        composable(Routes.START) {
            Start(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN)
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onNavigateToRecovery = {
                    navController.navigate(Routes.RECOVERY)
                },
                onLoginSuccess = { rol ->
                    val destino = when (rol.uppercase()) {
                        "SUPERVISOR" -> Routes.ADMIN
                        "TRABAJADOR" -> Routes.HOME
                        else -> null
                    }

                    if (destino != null) {
                        navController.navigate(destino) {
                            popUpTo(Routes.START) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.RECOVERY) {
            RecoveryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.REGISTER) {
            Register(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onLogout = {
                    SessionManager.cerrarSesion()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onReporte = {
                    navController.navigate(Routes.REPORTE)
                },
                onJornada = {
                    navController.navigate(Routes.JORNADA)
                },
                onPerfil = {
                    navController.navigate(Routes.PERFIL)
                }
            )
        }

        composable(Routes.ADMIN) {
            AdminScreen(
                onEmpleadosClick = {
                    navController.navigate(Routes.USUARIOS)
                },
                onJornadasClick = {
                    navController.navigate(Routes.ADMIN_JORNADAS)
                },
                onReportesClick = {
                    navController.navigate(Routes.ADMIN_REPORTES)
                },
                onCerrarSesion = {
                    SessionManager.cerrarSesion()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onPerfil = {
                    navController.navigate(Routes.PERFIL)
                }
            )
        }

        composable(Routes.PERFIL) {
            PerfilScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.USUARIOS) {
            UsuariosScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.ADMIN_JORNADAS) {
            AdminJornadasScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.ADMIN_REPORTES) {
            AdminReportesScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.REPORTE) {
            ReporteScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.JORNADA) {
            JornadaScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}