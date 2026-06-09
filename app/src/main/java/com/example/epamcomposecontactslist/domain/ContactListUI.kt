package com.example.epamcomposecontactslist.domain

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

data class ContactListUI(
    val contactList: PersistentList<ContactItemUI> = persistentListOf(),
    val pressedContact: ContactUI = ContactUI(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)