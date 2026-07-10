package com.example.epamcomposecontactslist.presentation

data class ContactItemUI(
    val id: Int = 0,
    val imageUri: String? = null,
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String? = null,
    val isExpanded: Boolean = false
)