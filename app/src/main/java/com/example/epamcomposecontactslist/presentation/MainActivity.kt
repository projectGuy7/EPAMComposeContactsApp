package com.example.epamcomposecontactslist.presentation

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import com.example.epamcomposecontactslist.ui.theme.EPAMComposeContactsListTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val contactsViewModel: ContactsViewModel by viewModel()

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val contactsPermissionState = rememberPermissionState(
                Manifest.permission.READ_CONTACTS
            )
            EPAMComposeContactsListTheme {
                if (contactsPermissionState.status.isGranted) {
                    NavigationRoot(contactsViewModel = contactsViewModel)
                } else {
                    val requestText = if(contactsPermissionState.status.shouldShowRationale) {
                        "Contacts permission is important for our app. Please grant the permission"
                    } else {
                        "Contacts permission is required for our app to work. " +
                                "Please grant the permission"
                    }
                    Text(requestText)
                    Button(onClick = { contactsPermissionState.launchPermissionRequest() }) {
                        Text("Request permission")
                    }
                }
            }
        }
    }
}