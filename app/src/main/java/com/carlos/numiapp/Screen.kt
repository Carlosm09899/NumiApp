package com.carlos.numiapp

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object Retos : Screen("retos")
    object Insights : Screen("insights")
    object Tienda : Screen("tienda")
    object Perfil : Screen("perfil")
}