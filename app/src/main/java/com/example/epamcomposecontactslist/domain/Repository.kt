package com.example.epamcomposecontactslist.domain

import com.example.epamcomposecontactslist.data.ContactData

interface Repository {

    suspend fun loadContacts(): List<ContactData>

    suspend fun loadContact(contactId: String): ContactData

}