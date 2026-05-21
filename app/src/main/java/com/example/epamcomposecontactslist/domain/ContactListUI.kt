package com.example.epamcomposecontactslist.domain

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

data class ContactListUI(
    val contactList: PersistentList<ContactItemUI> = persistentListOf(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)