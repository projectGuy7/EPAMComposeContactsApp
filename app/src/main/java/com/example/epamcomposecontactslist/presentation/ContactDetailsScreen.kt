package com.example.epamcomposecontactslist.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.epamcomposecontactslist.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(
    modifier: Modifier = Modifier,
    contact: ContactScreenState,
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
    ContactDetailsScreen(
        Modifier.fillMaxSize(),
        ContactScreenState(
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