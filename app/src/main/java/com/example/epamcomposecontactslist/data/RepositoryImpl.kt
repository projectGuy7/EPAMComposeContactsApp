package com.example.epamcomposecontactslist.data

import android.content.ContentUris
import android.content.Context
import android.content.res.Resources
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import com.example.epamcomposecontactslist.domain.ContactItemUI
import com.example.epamcomposecontactslist.domain.ContactUI
import com.example.epamcomposecontactslist.domain.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RepositoryImpl(
    val context: Context
) : Repository {

    override suspend fun loadContacts(): List<ContactItemUI> {
        val contactsList: MutableMap<String, ContactItemData> = mutableMapOf()
        val projection = arrayOf(
            ContactsContract.Data.CONTACT_ID,
            ContactsContract.Data.DISPLAY_NAME,
            ContactsContract.Data.MIMETYPE,
            ContactsContract.CommonDataKinds.Phone.TYPE,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Email.TYPE,
            ContactsContract.CommonDataKinds.Email.ADDRESS,
            ContactsContract.Data.PHOTO_URI
        )
        withContext(Dispatchers.IO) {
            val dataCursor = context.contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projection,
                """
                    (${ContactsContract.Data.MIMETYPE} = ?)
                    OR
                    (${ContactsContract.Data.MIMETYPE} = ?)
                    """.trimIndent(),
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE
                ),
                ContactsContract.Data.DISPLAY_NAME + " ASC"
            )
            
            dataCursor?.use {
                val idCol = it.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
                val fullNameCol = it.getColumnIndexOrThrow(ContactsContract.Data.DISPLAY_NAME)
                val imageCol = it.getColumnIndexOrThrow(ContactsContract.Data.PHOTO_URI)
                val mimetypeCol = it.getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE)
                val phoneCol = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val emailCol = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS)
                while (it.moveToNext()) {
                    val id = it.getString(idCol)
                    val fullName = it.getString(fullNameCol)
                    val imageUri = it.getString(imageCol)
                    val contact = contactsList.getOrPut(id) { ContactItemData(
                        id = id,
                        fullName = fullName,
                        imageUri = imageUri
                    )}

                    when(it.getString(mimetypeCol)) {
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                            it.getString(phoneCol)?.let { phoneNumber ->
                                contactsList[id] = contact.copy(phoneNumber = phoneNumber)
                            }
                        }
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                            it.getString(emailCol)?.let { emailAddress ->
                                contactsList[id] = contact.copy(email = emailAddress)
                            }
                        }
                    }
                }
            }
        }
        return contactsList.map { entry ->
            entry.value.toContactItemUI()
        }
    }

    override suspend fun loadContact(contactId: String): ContactUI {
        val dataCursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            null,
            "${ContactsContract.Data.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        )
        val imageCursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.PHOTO_URI),
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
        )
        var imageUri: String? = null
        var fullName: String? = null
        var organization: String? = null
        var birthday: String? = null
        val phoneNumbers = mutableListOf<PhoneNumberData>()
        val emails = mutableListOf<EmailData>()
        val addresses = mutableListOf<AddressData>()
        fun receiveTypeLabel(
            dataCursor: Cursor,
            typeColumn: String,
            labelColumn: String,
            getTypeLabel: (Resources, Int, CharSequence) -> CharSequence
        ): String {
            val type =
                dataCursor.getInt(dataCursor.getColumnIndexOrThrow(typeColumn))
            val labelValue =
                dataCursor.getString(dataCursor.getColumnIndexOrThrow(labelColumn)) ?: ""
            return getTypeLabel(
                context.resources,
                type,
                labelValue
            ).toString()
        }
        dataCursor?.use {
            while (it.moveToNext()) {
                if (fullName == null)
                    fullName =
                        it.getString(it.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY))
                when (it.getString(it.getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE))) {
                    ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                        val number =
                            it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                        val typeLabel = receiveTypeLabel(
                            it,
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            ContactsContract.CommonDataKinds.Phone.LABEL,
                            ContactsContract.CommonDataKinds.Phone::getTypeLabel
                        )
                        phoneNumbers.add(PhoneNumberData(typeLabel, number))
                    }

                    ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                        val address =
                            it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS))
                        val typeLabel = receiveTypeLabel(
                            it,
                            ContactsContract.CommonDataKinds.Email.TYPE,
                            ContactsContract.CommonDataKinds.Email.LABEL,
                            ContactsContract.CommonDataKinds.Email::getTypeLabel
                        )
                        emails.add(EmailData(typeLabel, address))
                    }

                    ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE -> {
                        val formatted =
                            it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS))
                        val typeLabel = receiveTypeLabel(
                            it,
                            ContactsContract.CommonDataKinds.StructuredPostal.TYPE,
                            ContactsContract.CommonDataKinds.StructuredPostal.LABEL,
                            ContactsContract.CommonDataKinds.StructuredPostal::getTypeLabel
                        )
                        addresses.add(AddressData(typeLabel, formatted))
                    }

                    ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE -> {
                        organization =
                            it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Organization.COMPANY))
                    }

                    ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE -> {
                        val type =
                            it.getInt(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Event.TYPE))
                        if (type == ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY) {
                            birthday = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Event.START_DATE))
                        }
                    }

                    ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE -> {
                        imageUri =
                            it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Photo.PHOTO_URI))
                    }
                }
            }
        }
        return ContactData(
            id = contactId,
            imageUri = imageUri,
            fullName = fullName,
            phoneNumbers = phoneNumbers,
            emails = emails,
            addresses = addresses,
            organization = organization,
            birthday = birthday
        ).toContactUI()
    }


}