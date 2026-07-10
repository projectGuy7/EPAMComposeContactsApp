package com.example.epamcomposecontactslist.presentation

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

data class ContactsListScreenState(
    val contactList: PersistentList<ContactItemUI> = persistentListOf(),
    val selectedContact: ContactScreenState = ContactScreenState(),
    val loadingKeys: PersistentSet<LoadingKey> = persistentSetOf(),
    val errorMessage: String? = null
) {
    val isLoading: Boolean get() = loadingKeys.isNotEmpty()
}

sealed interface LoadingKey {
    data object LoadingContactsList: LoadingKey
    data object LoadingContact: LoadingKey
}