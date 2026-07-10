package com.example.epamcomposecontactslist.domain

import com.example.epamcomposecontactslist.presentation.ContactItemUI
import com.example.epamcomposecontactslist.presentation.ContactScreenState

interface Repository {

    suspend fun loadContacts(): List<ContactItemUI>

    suspend fun loadContact(contactId: String): ContactScreenState

}