package com.example.epamcomposecontactslist.data

data class ContactItemData(
    val id: String,
    val imageUri: String? = null,
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String? = null
)