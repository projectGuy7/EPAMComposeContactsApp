package com.example.epamcomposecontactslist.domain

import android.net.Uri
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf


data class ContactUI(
    val id: String,
    val imageUri: Uri? = null,
    val fullName: String = "",
    val phoneNumbers: ImmutableList<PhoneNumber> = persistentListOf(),
    val emails: ImmutableList<Email> = persistentListOf(),
    val addresses: ImmutableList<Address> = persistentListOf(),
    val organization: String = "",
    val birthday: String = ""
)

data class PhoneNumber(
    val type: String,
    val phoneNumber: String
)

data class Email(
    val type: String,
    val email: String
)

data class Address(
    val type: String,
    val address: String
)