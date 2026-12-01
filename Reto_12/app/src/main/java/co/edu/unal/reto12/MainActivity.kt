package co.edu.unal.reto12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import coil3.compose.AsyncImage
import co.edu.unal.reto12.ui.theme.Reto12Theme
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Reto12Theme {
                GoogleSignInScreen()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun GoogleSignInScreen() {
        val credentialManager = remember { CredentialManager.create(this) }
        val scope = rememberCoroutineScope()
        var email by rememberSaveable { mutableStateOf<String?>(null) }
        var photoUrl by rememberSaveable { mutableStateOf<String?>(null) }
        var message by rememberSaveable { mutableStateOf<Int?>(null) }
        var connecting by remember { mutableStateOf(false) }
        val accountEmail = email

        Scaffold(
            topBar = {
                TopAppBar(title = {
                    if (accountEmail == null) {
                        Text(stringResource(R.string.app_name))
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProfileAvatar(accountEmail, photoUrl)
                            Text(accountEmail, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                })
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (accountEmail != null) {
                        Text(
                            stringResource(R.string.sign_in_success_title),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(stringResource(R.string.sign_in_success))
                    } else {
                        Text(
                            stringResource(R.string.sign_in_title),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(stringResource(R.string.sign_in_description))
                        Button(
                            enabled = !connecting,
                            onClick = {
                                connecting = true
                                message = null
                                scope.launch {
                                    try {
                                        val option = GetSignInWithGoogleOption.Builder(
                                            getString(R.string.google_web_client_id)
                                        ).build()
                                        val request = GetCredentialRequest.Builder()
                                            .addCredentialOption(option)
                                            .build()
                                        val credential = credentialManager.getCredential(
                                            context = this@MainActivity,
                                            request = request
                                        ).credential
                                        if (credential is CustomCredential &&
                                            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                        ) {
                                            val profile = GoogleIdTokenCredential.createFrom(credential.data)
                                            photoUrl = profile.profilePictureUri?.toString()
                                            email = profile.id
                                        } else {
                                            message = R.string.sign_in_failed
                                        }
                                    } catch (_: GetCredentialCancellationException) {
                                        message = R.string.sign_in_canceled
                                    } catch (_: GetCredentialException) {
                                        message = R.string.sign_in_failed
                                    } catch (_: GoogleIdTokenParsingException) {
                                        message = R.string.sign_in_failed
                                    } finally {
                                        connecting = false
                                    }
                                }
                            }
                        ) {
                            Text(stringResource(if (connecting) R.string.sign_in_loading else R.string.sign_in_button))
                        }
                        message?.let { Text(stringResource(it)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(email: String, photoUrl: String?) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = email.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = stringResource(R.string.profile_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
