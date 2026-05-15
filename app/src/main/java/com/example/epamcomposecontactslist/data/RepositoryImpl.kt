package com.example.epamcomposecontactslist.data

import android.content.ContentResolver
import android.content.Context
import android.content.res.Resources
import android.database.Cursor
import android.provider.ContactsContract
import com.example.epamcomposecontactslist.domain.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RepositoryImpl(
    val context: Context
) : Repository {

    override suspend fun loadContacts(): List<ContactData> {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        )
        val contactsList: MutableList<ContactData> = mutableListOf()
        withContext(Dispatchers.IO) {
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
            )
            cursor?.use {
                while (it.moveToNext()) {
                    val id =
                        it.getLong(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID))
                    val fullName =
                        it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY))
                    val phoneNumber =
                        it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                    val imageUri =
                        it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_URI))
                    contactsList.add(ContactData(
                        id = id.toString(),
                        fullName = fullName,
                        phoneNumbers = listOf(PhoneNumberData("Unspecified", phoneNumber)),
                        imageUri = imageUri
                    ))
                }
            }
        }
        return contactsList
    }

    override suspend fun loadContact(contactId: String): ContactData {
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            null,
            "${ContactsContract.Data.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        )
        var imageUri: String? = null
        var fullName: String? = null
        var organization: String? = null
        var birthday: String? = null
        val phoneNumbers = mutableListOf<PhoneNumberData>()
        val emails = mutableListOf<EmailData>()
        val addresses = mutableListOf<AddressData>()
        fun receiveTypeLabel(
            cursor: Cursor,
            typeColumn: String,
            labelColumn: String,
            getTypeLabel: (Resources, Int, CharSequence) -> CharSequence
        ): String {
            val type =
                cursor.getInt(cursor.getColumnIndexOrThrow(typeColumn))
            val labelValue =
                cursor.getString(cursor.getColumnIndexOrThrow(labelColumn)) ?: ""
            return getTypeLabel(
                context.resources,
                type,
                labelValue
            ).toString()
        }
        cursor?.use {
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
        )
    }


}