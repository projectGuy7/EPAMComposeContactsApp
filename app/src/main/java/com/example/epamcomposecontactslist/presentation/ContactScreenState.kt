package com.example.epamcomposecontactslist.presentation

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf


data class ContactScreenState(
    val id: Int = 0,
    val imageUri: String? = null,
    val fullName: String = "",
    val phoneNumbers: ImmutableList<PhoneNumber> = persistentListOf(),
    val emails: ImmutableList<Email> = persistentListOf(),
    val addresses: ImmutableList<Address> = persistentListOf(),
    val organization: String = "",
    val birthday: String = ""
)

sealed class ContactData() {
    abstract val type: String
    abstract val data: String
}
data class PhoneNumber(
    override val type: String,
    override val data: String
): ContactData()

data class Email(
    override val type: String,
    override val data: String
): ContactData()

data class Address(
    override val type: String,
    override val data: String
): ContactData()