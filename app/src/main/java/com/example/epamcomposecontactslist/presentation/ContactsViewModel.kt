package com.example.epamcomposecontactslist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.epamcomposecontactslist.domain.ContactListUI
import com.example.epamcomposecontactslist.domain.ContactUI
import com.example.epamcomposecontactslist.domain.Repository
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.lang.Exception

class ContactsViewModel(val repository: Repository): ViewModel() {

    private val _state: MutableStateFlow<ContactListUI> = MutableStateFlow(ContactListUI())
    val state = _state.asStateFlow()

    fun onEvent(intent: ContactsIntent) {
        viewModelScope.launch {
            when(intent) {
                ContactsIntent.LoadContacts -> {
                    _state.update { _state.value.copy(isLoading = true) }
                    try {
                        _state.update {
                            _state.value.copy(
                                contactList = repository.loadContacts().toPersistentList(),
                            )
                        }
                    } catch (e: Exception) {
                        _state.update {
                            _state.value.copy(
                                errorMessage = e.message
                            )
                        }
                    } finally {
                        _state.update {
                            _state.value.copy(
                                isLoading = false
                            )
                        }
                    }
                }
                ContactsIntent.ClearErrorMessage -> { _state.update { _state.value.copy(errorMessage = null) } }
                is ContactsIntent.ChangeExpandStatus -> {
                    _state.update {
                        _state.value.copy(
                            contactList = _state.value.contactList.mutate { list ->
                                val index = list.indexOfFirst { it.id == intent.id }
                                if (index != -1) {
                                    list[index] = list[index].copy(isExpanded = !list[index].isExpanded)
                                }
                            }
                        )
                    }
                }
                is ContactsIntent.LoadContact -> {
                    _state.update { _state.value.copy(isLoading = true) }
                    try {
                        _state.update {
                            _state.value.copy(
                                pressedContact = repository.loadContact(intent.id.toString())
                            )
                        }
                    } catch (e: Exception) {
                        _state.update {
                            _state.value.copy(
                                errorMessage = e.message
                            )
                        }
                    } finally {
                        _state.update {
                            _state.value.copy(
                                isLoading = false
                            )
                        }
                    }
                }
                ContactsIntent.ClearContact -> {
                    _state.update { _state.value.copy(pressedContact = ContactUI()) }
                }
            }
        }
    }

}

sealed interface ContactsIntent {
    data object LoadContacts: ContactsIntent
    data object ClearErrorMessage: ContactsIntent
    data class ChangeExpandStatus(val id: Int): ContactsIntent
    data class LoadContact(val id: Int): ContactsIntent
    data object ClearContact: ContactsIntent
}