package mx.trekko.app.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.R
import mx.trekko.app.navigation.SessionState
import mx.trekko.app.ui.components.TrekkoPrimaryButton
import mx.trekko.app.ui.components.TrekkoSecondaryButton
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.ProvideTrekkoLanguage
import mx.trekko.app.ui.i18n.t
import mx.trekko.app.ui.theme.TrekkoDimens
import mx.trekko.app.ui.theme.TrekkoTheme

@Composable
fun ProfileEditScreen(
    session: SessionState.LoggedIn,
    onBack: () -> Unit,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val editState by viewModel.editState.collectAsStateWithLifecycle()

    LaunchedEffect(session.userId) {
        viewModel.observeAccount(session)
        viewModel.prepareEditForm(session)
    }

    LaunchedEffect(editState.savedSuccessfully) {
        if (editState.savedSuccessfully) {
            viewModel.clearEditSavedFlag()
            onBack()
        }
    }

    ProfileEditScreenContent(
        state = editState,
        onNameChange = viewModel::onNameInputChange,
        onSave = viewModel::saveEditedName,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreenContent(
    state: ProfileEditUiState,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val displayMode = if (isEn) {
        when (state.modoLabel.trim().lowercase()) {
            "explorador" -> "Explorer"
            "anfitrión", "anfitrion" -> "Host"
            else -> state.modoLabel
        }
    } else {
        state.modoLabel
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (isEn) "Edit account" else "Editar cuenta") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(TrekkoDimens.MinTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isEn) "Back to account" else "Volver a cuenta"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = TrekkoDimens.ScreenHorizontalPadding,
                    vertical = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEn) {
                    "Update your display name on Trekko."
                } else {
                    "Actualiza el nombre visible de tu perfil en Trekko."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = state.nombreInput,
                onValueChange = onNameChange,
                label = { Text(if (isEn) "Full name" else "Nombre completo") },
                isError = state.nombreError != null,
                supportingText = {
                    val helper = state.nombreError ?: if (isEn) {
                        "Between 2 and 60 characters, no HTML tags."
                    } else {
                        "Entre 2 y 60 caracteres, sin etiquetas HTML."
                    }
                    Text(helper)
                },
                singleLine = true,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(TrekkoDimens.ButtonCornerRadius),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.correo,
                onValueChange = {},
                label = { Text(t(R.string.login_email)) },
                supportingText = {
                    Text(
                        if (isEn) {
                            "Email cannot be changed from the app."
                        } else {
                            "El correo no se puede modificar desde la aplicación."
                        }
                    )
                },
                enabled = false,
                singleLine = true,
                shape = RoundedCornerShape(TrekkoDimens.ButtonCornerRadius),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = displayMode,
                onValueChange = {},
                label = { Text(if (isEn) "Account mode" else "Modo de cuenta") },
                supportingText = {
                    Text(
                        if (isEn) {
                            "Account mode is managed by the platform."
                        } else {
                            "El modo de cuenta es administrado por la plataforma."
                        }
                    )
                },
                enabled = false,
                singleLine = true,
                shape = RoundedCornerShape(TrekkoDimens.ButtonCornerRadius),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            TrekkoPrimaryButton(
                text = t(R.string.action_save),
                onClick = onSave,
                loading = state.isSaving
            )

            TrekkoSecondaryButton(
                text = t(R.string.action_cancel),
                onClick = onBack,
                enabled = !state.isSaving
            )
        }
    }
}

@Preview(showBackground = true, name = "Editar Cuenta - Claro")
@Composable
private fun ProfileEditLightPreview() {
    ProvideTrekkoLanguage {
        TrekkoTheme(darkTheme = false) {
            ProfileEditScreenContent(
                state = ProfileEditUiState(
                    nombreInput = "Harold Isai",
                    correo = "demo@trekko.mx",
                    modoLabel = "Explorador"
                ),
                onNameChange = {},
                onSave = {},
                onBack = {}
            )
        }
    }
}