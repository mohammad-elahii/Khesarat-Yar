package com.example.insurance.shop.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute

@Serializable
data object Dashboard : AppRoute

@Serializable
data object Requests : AppRoute

@Serializable
data object Reserves : AppRoute

@Serializable
data object Notification : AppRoute

@Serializable
data object Account : AppRoute

@Serializable
data object EditShopProfile : AppRoute

@Serializable
data class UnderConstruction(
    val title: String
) : AppRoute
