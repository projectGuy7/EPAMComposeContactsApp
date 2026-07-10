package com.example.epamcomposecontactslist.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.epamcomposecontactslist.domain.Repository
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ContactsViewModel(val repository: Repository): ViewModel() {
    private val _state: MutableLiveData<ContactsListScreenState> = MutableLiveData(ContactsListScreenState())
    val state: LiveData<ContactsListScreenState> = _state

    var selectedContactJob: Job? = null

    fun onEvent(intent: ContactsIntent) {
        when(intent) {
            ContactsIntent.LoadContacts -> {
                viewModelScope.launch {
                    try {
                        addLoadingKey(LoadingKey.LoadingContactsList)
                        _state.value = _state.value?.copy(
                            contactList = repository.loadContacts().toPersistentList()
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _state.value = _state.value?.copy(errorMessage = e.message)
                    } finally {
                        removeLoadingKey(LoadingKey.LoadingContactsList)
                    }
                }
            }
            is ContactsIntent.LoadContact -> {
                selectedContactJob?.cancel()
                selectedContactJob = viewModelScope.launch {
                    try {
                        addLoadingKey(LoadingKey.LoadingContact)
                        _state.value = _state.value?.copy(
                            selectedContact = repository.loadContact(intent.id.toString())
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _state.value = _state.value?.copy(errorMessage = e.message)
                    } finally {
                        removeLoadingKey(LoadingKey.LoadingContact)
                    }
                }
            }
            is ContactsIntent.ChangeExpandStatus -> {
                _state.value = _state.value?.let { s ->
                    s.copy(
                        contactList = s.contactList.mutate { list ->
                            val index = list.indexOfFirst { it.id == intent.id }
                            if (index != -1) {
                                list[index] = list[index].copy(isExpanded = !list[index].isExpanded)
                            }
                        }
                    )
                }
            }
        }
    }

    private fun addLoadingKey(loadingKey: LoadingKey) {
        _state.value = _state.value?.copy(
            loadingKeys = _state.value?.loadingKeys?.mutate {
                it + loadingKey
            } ?: persistentSetOf()
        )
    }

    private fun removeLoadingKey(loadingKey: LoadingKey) {
        _state.value = _state.value?.copy(
            loadingKeys = _state.value?.loadingKeys?.mutate {
                it - loadingKey
            } ?: persistentSetOf()
        )
    }

}

sealed interface ContactsIntent {
    data object LoadContacts: ContactsIntent
    data class ChangeExpandStatus(val id: Int): ContactsIntent
    data class LoadContact(val id: Int): ContactsIntent
}