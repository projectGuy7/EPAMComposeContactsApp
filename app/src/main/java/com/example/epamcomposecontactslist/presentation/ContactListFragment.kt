package com.example.epamcomposecontactslist.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.toUri
import com.example.epamcomposecontactslist.R
import com.example.epamcomposecontactslist.databinding.FragmentContactListBinding
import com.example.epamcomposecontactslist.domain.ContactItemUI
import com.example.epamcomposecontactslist.domain.ContactListUI
import com.example.epamcomposecontactslist.ui.theme.EPAMComposeContactsListTheme
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class ContactListFragment : Fragment() {

    private var _binding: FragmentContactListBinding? = null
    private val binding get() = _binding!!
    private val contactsViewModel: ContactsViewModel by activityViewModel()

    private val contactsPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            setupComposeView()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentContactListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            setupComposeView()
        } else {
            contactsPermissionRequest.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    fun setupComposeView() {
        binding.composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                EPAMComposeContactsListTheme {
                    val contactsListState by contactsViewModel.state.collectAsState()
                    val snackBarHostState = remember { SnackbarHostState() }
                    LaunchedEffect(contactsListState.errorMessage) {
                        contactsListState.errorMessage?.let {
                            snackBarHostState.showSnackbar(
                                message = it,
                                duration = SnackbarDuration.Short
                            )
                        }
                        contactsViewModel.onEvent(ContactsIntent.ClearErrorMessage)
                    }
                    LaunchedEffect(Unit) {
                        contactsViewModel.onEvent(ContactsIntent.LoadContacts)
                    }
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackBarHostState) }
                    ) { paddingValues ->
                        ContactList(
                            modifier = Modifier
                                .padding(paddingValues)
                                .fillMaxSize(),
                            contactsListState,
                            onEvent = contactsViewModel::onEvent,
                            onItemClick = { id ->
                                parentFragmentManager.commit {
                                    replace(R.id.contact_fragment, ContactDetailsFragment.newInstance(id))
                                    addToBackStack(null)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactList(
    modifier: Modifier = Modifier,
    contactsListState: ContactListUI,
    onEvent: (ContactsIntent) -> Unit,
    onItemClick: (Int) -> Unit
) {
    Box(
        modifier = modifier
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(contactsListState.contactList) { contact ->
                ContactItem(
                    modifier = Modifier
                        .clickable(onClick = { onItemClick(contact.id) })
                        .fillMaxWidth(),
                    contact = contact,
                    onEvent = onEvent
                )
            }
        }
        if(contactsListState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Preview(
    showBackground = true,
    device = Devices.PIXEL_9_PRO_XL
)
@Composable
fun ContactListPreview() {
    ContactList(
        Modifier.fillMaxSize(),
        contactsListState = ContactListUI(),
        onEvent = {},
        onItemClick = {}
    )
}

@Composable
fun ContactItem(
    modifier: Modifier = Modifier,
    contact: ContactItemUI,
    onEvent: (ContactsIntent) -> Unit
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .padding(8.dp)
        ) {
            if(contact.imageUri != null && contact.imageUri.isNotBlank()) {
                AsyncImage(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(contact.imageUri.toUri())
                        .crossfade(true)
                        .build(),
                    contentScale = ContentScale.Crop,
                    contentDescription = "${contact.fullName}'s profile picture"
                )
            } else {
                Image(
                    modifier = Modifier
                        .size(60.dp),
                    painter = painterResource(id = R.drawable.outline_account_circle_24),
                    contentDescription = "${contact.fullName}'s profile picture"
                )
            }
            Column(
                modifier = Modifier.padding(start = 8.dp).weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = contact.fullName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Phone: ${contact.phoneNumber}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 18.sp,
                    color = Color.Black.copy(alpha = 0.7f)
                )
                AnimatedVisibility(contact.isExpanded) {
                    Text(
                        text = "Email: ${contact.email}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 18.sp,
                        color = Color.Black.copy(alpha = 0.7f)
                    )
                }

            }
            if(contact.email != null) {
                IconButton(
                    onClick = { onEvent(ContactsIntent.ChangeExpandStatus(contact.id)) }
                ) {
                    if(contact.isExpanded) {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_keyboard_arrow_up_24),
                            contentDescription = "Collapse"
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_keyboard_arrow_down_24),
                            contentDescription = "Expand"
                        )
                    }
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(top = 8.dp),
            thickness = 1.5.dp
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 450,
    heightDp = 120
)
@Composable
fun ContactItemPreview() {
    var expanded by remember { mutableStateOf(false) }
    ContactItem(
        contact = ContactItemUI(
            id = 1,
            imageUri = null,
            fullName = "John Smith",
            phoneNumber = "+12 345 678 910",
            email = "johnsmith@gmail.com",
            isExpanded = expanded
        ),
        onEvent = { expanded = !expanded }
    )
}