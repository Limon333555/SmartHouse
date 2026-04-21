package com.example.smarthouse.screens

data class UserProfile(
    var username: String = "",
    var email: String = "",
    var address: String = "",
    var password: String = "",
    var avatarUrl: String? = null,
    var avatarUri: String? = null
)