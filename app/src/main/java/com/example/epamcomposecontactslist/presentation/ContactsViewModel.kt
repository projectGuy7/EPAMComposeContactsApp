package com.example.epamcomposecontactslist.presentation

import androidx.lifecycle.ViewModel
import com.example.epamcomposecontactslist.domain.ContactUI
import com.example.epamcomposecontactslist.domain.Repository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ContactsViewModel(repository: Repository): ViewModel() {

    private val _state: MutableStateFlow<ImmutableList<ContactUI>> = MutableStateFlow(persistentListOf())
    val state = _state.asStateFlow()

    fun onEvent(intent: ContactsIntent) {
        when(intent) {
            ContactsIntent.LoadContacts -> TODO()
        }
    }

}

sealed interface ContactsIntent {
    object LoadContacts: ContactsIntent
}