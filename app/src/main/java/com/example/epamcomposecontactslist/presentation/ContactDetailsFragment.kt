package com.example.epamcomposecontactslist.presentation

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.fragment.app.commit
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.toUri
import com.example.epamcomposecontactslist.R
import com.example.epamcomposecontactslist.databinding.FragmentContactDetailsBinding
import com.example.epamcomposecontactslist.domain.Address
import com.example.epamcomposecontactslist.domain.ContactData
import com.example.epamcomposecontactslist.domain.ContactUI
import com.example.epamcomposecontactslist.domain.Email
import com.example.epamcomposecontactslist.domain.PhoneNumber
import com.example.epamcomposecontactslist.ui.theme.EPAMComposeContactsListTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import kotlin.properties.Delegates

class ContactDetailsFragment : Fragment() {

    private var _binding: FragmentContactDetailsBinding? = null
    private val binding get() = _binding!!
    private var userId by Delegates.notNull<Int>()
    private val contactsViewModel: ContactsViewModel by activityViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userId = requireArguments().getInt(ID_KEY)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentContactDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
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
                    contactsViewModel.onEvent(ContactsIntent.LoadContact(userId))
                }
                EPAMComposeContactsListTheme {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                navigationIcon = {
                                    IconButton(
                                        onClick = {
                                            parentFragmentManager.popBackStack()
                                            contactsViewModel.onEvent(ContactsIntent.ClearContact)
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
                        },
                        snackbarHost = { SnackbarHost(snackBarHostState) }
                    ) { paddingValues ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            ContactDetails(
                                modifier = Modifier
                                    .padding(paddingValues),
                                contact = contactsListState.pressedContact,
                                onEvent = contactsViewModel::onEvent,
                                onPhoneNumberClick = { phoneNumber ->
                                    val intent = Intent(Intent.ACTION_DIAL)
                                    intent.data = "tel:${phoneNumber}".toUri()
                                    requireActivity().startActivity(intent)
                                }
                            )
                            if(contactsListState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(ID_KEY, userId)
        super.onSaveInstanceState(outState)
    }

    companion object {
        fun newInstance(userId: Int): ContactDetailsFragment {
            val args = Bundle().apply {
                putInt(ID_KEY, userId)
            }
            val fragment = ContactDetailsFragment()
            fragment.arguments = args
            return fragment
        }
    }

}

const val ID_KEY = "CONTACT_DETAILS_FRAGMENT_ID_KEY"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetails(
    modifier: Modifier = Modifier,
    contact: ContactUI,
    onEvent: (ContactsIntent) -> Unit,
    onPhoneNumberClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .padding(8.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if(contact.imageUri != null && contact.imageUri.isNotBlank()) {
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                model = ImageRequest.Builder(LocalContext.current)
                    .data(contact.imageUri.toUri())
                    .crossfade(true)
                    .build(),
                contentScale = ContentScale.FillWidth,
                contentDescription = "${contact.fullName}'s profile picture"
            )
        } else {
            Image(
                modifier = Modifier
                    .fillMaxWidth(),
                painter = painterResource(id = R.drawable.outline_account_circle_24),
                contentDescription = "${contact.fullName}'s profile picture",
                contentScale = ContentScale.FillWidth
            )
        }
        Text(
            text = contact.fullName,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        ContactDataBlock(
            contactData = contact.phoneNumbers,
            onDataClick = onPhoneNumberClick
        )
        ContactDataBlock(contactData = contact.emails)
        ContactDataBlock(contactData = contact.addresses)
        if(contact.organization.isNotBlank()) {
            Column {
                Text(
                    text = "Organization",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = contact.organization,
                    modifier = Modifier.padding(start = 10.dp, top = 10.dp),
                    fontSize = 18.sp
                )
            }
        }
        if(contact.birthday.isNotBlank()) {
            Column {
                Text(
                    text = "Birthday",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = contact.birthday,
                    modifier = Modifier.padding(start = 10.dp, top = 10.dp),
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    device = Devices.PIXEL_9_PRO_XL
)
@Composable
fun ContactDetailsPreview() {
    ContactDetails(
        Modifier.fillMaxSize(),
        ContactUI(
            id = 42,
            imageUri = null,
            fullName = "Johnathan Doe",
            phoneNumbers = persistentListOf(
                PhoneNumber(type = "Mobile", data = "+1 (555) 019-2834"),
                PhoneNumber(type = "Work", data = "+1 (555) 014-5678")
            ),
            emails = persistentListOf(
                Email(type = "Personal", data = "john.doe@example.com"),
                Email(type = "Work", data = "jdoe@company.com")
            ),
            addresses = persistentListOf(
                Address(type = "Home", data = "123 Canvas Lane, Austin, TX 78701")
            ),
            organization = "TechNova Solutions Inc.",
            birthday = "1992-11-23"
        ),
        onEvent = {},
        onPhoneNumberClick = {}
    )
}

@Composable
fun ContactDataBlock(
    modifier: Modifier = Modifier,
    contactData: ImmutableList<ContactData>,
    onDataClick: ((String) -> Unit)? = null
) {
    val paddingInBetweenElements = 10.dp
    val blockTitle: String = when(contactData.firstOrNull()) {
        is Email -> "Emails:"
        is Address -> "Addresses:"
        is PhoneNumber -> "Phone Numbers:"
        null -> return
    }
    Column(modifier = modifier) {
        Text(
            text = blockTitle,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Column(
            modifier = Modifier.padding(start = 10.dp, top = paddingInBetweenElements),
            verticalArrangement = Arrangement.spacedBy(paddingInBetweenElements)
        ) {
            for (data in contactData) {
                val fontSize = 18.sp
                Row(
                    modifier = if(onDataClick != null) {
                        Modifier.clickable { onDataClick(data.data) }
                    } else Modifier
                ) {
                    Text("${data.type}: ", fontSize = fontSize)
                    Text(data.data, fontSize = fontSize)
                }
            }
        }
    }
}