// com/example/insurance/navigation/AppRoutes.kt
package com.example.insurance.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoutes

@Serializable
data object Home : AppRoutes

@Serializable
data object Requests : AppRoutes

@Serializable
data object SubmitRequest : AppRoutes

@Serializable
data object Notifications : AppRoutes

@Serializable
data object Account : AppRoutes

@Serializable
data class UnderConstruction(
    val title: String
) : AppRoutes

@Serializable
data class ShopDetail(
    val shopId: Int
) : AppRoutes

@Serializable
data object EditProfile: AppRoutes{

}