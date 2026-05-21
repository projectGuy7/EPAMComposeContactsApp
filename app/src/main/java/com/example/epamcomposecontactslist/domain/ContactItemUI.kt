package com.example.epamcomposecontactslist.domain

import android.net.Uri

data class ContactItemUI(
    val id: Int,
    val imageUri: String? = null,
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String? = null,
    val isExpanded: Boolean = false
)