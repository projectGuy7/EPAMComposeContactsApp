package com.example.epamcomposecontactslist.presentation

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.core.net.toUri
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.epamcomposecontactslist.R
import kotlinx.serialization.Serializable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationRoot(
    contactsViewModel: ContactsViewModel,
    modifier: Modifier = Modifier
) {
    val controller = rememberNavController()
    val snackBarHostState = remember { SnackbarHostState() }
    val state by contactsViewModel.state.observeAsState()

    val backStackEntry by controller.currentBackStackEntryAsState()
    val onDetailsScreen = backStackEntry?.destination?.hasRoute(Route.ContactDetails::class) == true

    LaunchedEffect(
        state?.errorMessage
    ) {
        state?.errorMessage?.let {
            snackBarHostState.showSnackbar(
                message = it,
                duration = SnackbarDuration.Short
            )
        }
    }
    LaunchedEffect(Unit) {
        contactsViewModel.onEvent(ContactsIntent.LoadContacts)
    }
    Scaffold(
        modifier = modifier
            .fillMaxSize(),
        snackbarHost = {
            SnackbarHost(snackBarHostState)
        },
        topBar = {
            if(onDetailsScreen) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                controller.popBackStack()
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.outline_arrow_back_24),
                                contentDescription = "Go Back"
                            )
                        }
                    },
                    title = {
                        Text("Contact App")
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                modifier = Modifier
                    .fillMaxSize(),
                navController = controller,
                startDestination = Route.Contacts
            ) {
                composable<Route.Contacts> {
                    LaunchedEffect(Unit) {
                        contactsViewModel.onEvent(ContactsIntent.LoadContacts)
                    }
                    state?.contactList?.let {
                        ContactListScreen(
                            modifier = Modifier.fillMaxSize(),
                            contactList = it,
                            onEvent = contactsViewModel::onEvent,
                            onItemClick = { contactId ->
                                contactsViewModel.onEvent(ContactsIntent.LoadContact(contactId))
                                controller.navigate(Route.ContactDetails)
                            }
                        )
                    }
                }
                composable<Route.ContactDetails> {
                    val activity = LocalActivity.current
                    state?.selectedContact?.let {
                        ContactDetailsScreen(
                            modifier = Modifier.fillMaxSize(),
                            contact = it,
                            onPhoneNumberClick = { phoneNumber ->
                                val intent = Intent(Intent.ACTION_DIAL)
                                intent.data = "tel:${phoneNumber}".toUri()
                                activity?.startActivity(intent)
                            }
                        )
                    }
                }
            }
            if(state?.isLoading ?: false) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Serializable
sealed interface Route {

    @Serializable
    data object Contacts: Route

    @Serializable
    data object ContactDetails: Route

}