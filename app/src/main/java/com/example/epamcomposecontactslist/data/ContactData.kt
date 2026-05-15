package com.example.epamcomposecontactslist.data

data class ContactData(
    val id: String,
    val imageUri: String? = null,
    val fullName: String? = null,
    val phoneNumbers: List<PhoneNumberData> = emptyList(),
    val emails: List<EmailData> = emptyList(),
    val addresses: List<AddressData> = emptyList(),
    val organization: String? = null,
    val birthday: String? = null
)

data class PhoneNumberData(
    val type: String,
    val phoneNumber: String
)

data class EmailData(
    val type: String,
    val email: String
)

data class AddressData(
    val type: String,
    val address: String
)