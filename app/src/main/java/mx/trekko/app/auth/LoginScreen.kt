package mx.trekko.app.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.R
import mx.trekko.app.ui.i18n.t

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    AuthScreenContainer {
        AuthHeader(
            title = t(R.string.login_title),
            subtitle = t(R.string.login_welcome_subtitle)
        )

        Spacer(Modifier.height(32.dp))

        AuthTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = t(R.string.login_email),
            placeholder = t(R.string.login_email_placeholder),
            error = state.emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        Spacer(Modifier.height(16.dp))

        AuthTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = t(R.string.login_password),
            placeholder = t(R.string.login_password_placeholder),
            error = state.passwordError,
            trailingIcon = {
                AuthPasswordToggle(
                    visible = passwordVisible,
                    contentDescription = if (passwordVisible) {
                        t(R.string.login_hide_password)
                    } else {
                        t(R.string.login_show_password)
                    },
                    onToggle = { passwordVisible = !passwordVisible }
                )
            },
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { viewModel.submit() }
            )
        )

        state.generalError?.let { error ->
            Spacer(Modifier.height(16.dp))
            AuthErrorBanner(error)
        }

        Spacer(Modifier.height(24.dp))

        AuthPrimaryButton(
            text = t(R.string.login_submit),
            isLoading = state.isLoading,
            onClick = viewModel::submit
        )

        Spacer(Modifier.height(24.dp))
        AuthDivider()
        Spacer(Modifier.height(16.dp))

        AuthFooterPrompt(
            prefix = t(R.string.login_no_account),
            action = t(R.string.login_create_account_link),
            enabled = !state.isLoading,
            onActionClick = onRegisterClick
        )
    }
}
