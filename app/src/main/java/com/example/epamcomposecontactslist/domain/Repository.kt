package com.example.epamcomposecontactslist.domain

import com.example.epamcomposecontactslist.data.ContactData

interface Repository {

    suspend fun loadContacts(): List<ContactItemUI>

    suspend fun loadContact(contactId: String): ContactUI

}