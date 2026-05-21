package com.example.epamcomposecontactslist.data

import com.example.epamcomposecontactslist.domain.Address
import com.example.epamcomposecontactslist.domain.ContactItemUI
import com.example.epamcomposecontactslist.domain.ContactUI
import com.example.epamcomposecontactslist.domain.Email
import com.example.epamcomposecontactslist.domain.PhoneNumber
import kotlinx.collections.immutable.toPersistentList

fun ContactData.toContactUI(): ContactUI {
    return ContactUI(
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
    phoneNumber = phoneNumber
)

fun EmailData.toEmail() = Email(
    type = type,
    email = email
)

fun AddressData.toAddress() = Address(
    type = type,
    address = address
)

fun ContactItemData.toContactItemUI() = ContactItemUI(
    id = id.toIntOrNull() ?: 0,
    imageUri = imageUri,
    fullName = fullName,
    phoneNumber = phoneNumber,
    email = email
)