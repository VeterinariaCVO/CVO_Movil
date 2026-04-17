package me.cvo.movil.util

import me.cvo.movil.navigation.AppDestinations

object RoleRoutes {
    fun fromRole(roleId: Int): String {
        return when (roleId) {
            1 -> AppDestinations.ADMIN_HOME
            2 -> AppDestinations.RECEPCION_HOME
            3 -> AppDestinations.CLIENT_HOME
            4 -> AppDestinations.VET_HOME
            else -> AppDestinations.LOGIN
        }
    }
}