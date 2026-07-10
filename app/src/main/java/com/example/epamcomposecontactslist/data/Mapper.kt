package com.example.epamcomposecontactslist.data

import com.example.epamcomposecontactslist.presentation.Address
import com.example.epamcomposecontactslist.presentation.ContactItemUI
import com.example.epamcomposecontactslist.presentation.ContactScreenState
import com.example.epamcomposecontactslist.presentation.Email
import com.example.epamcomposecontactslist.presentation.PhoneNumber
import kotlinx.collections.immutable.toPersistentList

fun ContactData.toContactUI(): ContactScreenState {
    return ContactScreenState(
        id = id.toIntOrNull() ?: 0,
        imageUri = imageUri,
        fullName = fullName.orEmpty(),
        phoneNumbers = phoneNumbers.map { it.toPhoneNumber() }.toPersistentList(),
        emails = emails.map { it.toEmail() }.toPersistentList(),
        addresses = addresses.map { it.toAddress() }.toPersistentList(),
        organization = organization.orEmpty(),
        birthday = birthday.orEmpty()
    )
}

fun PhoneNumberData.toPhoneNumber() = PhoneNumber(
    type = type,
    data = phoneNumber
)

fun EmailData.toEmail() = Email(
    type = type,
    data = email
)

fun AddressData.toAddress() = Address(
    type = type,
    data = address
)

fun ContactItemData.toContactItemUI() = ContactItemUI(
    id = id.toIntOrNull() ?: 0,
    imageUri = imageUri,
    fullName = fullName,
    phoneNumber = phoneNumber,
    email = email
)