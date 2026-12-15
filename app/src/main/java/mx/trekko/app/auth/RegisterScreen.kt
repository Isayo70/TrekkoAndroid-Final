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
fun RegisterScreen(
    onLoginClick: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val passwordToggleDescription = if (passwordVisible) {
        t(R.string.login_hide_password)
    } else {
        t(R.string.login_show_password)
    }

    AuthScreenContainer {
        AuthHeader(
            title = t(R.string.register_title),
            subtitle = t(R.string.register_subtitle)
        )

        Spacer(Modifier.height(28.dp))

        AuthTextField(
            value = state.nombre,
            onValueChange = viewModel::onNombreChange,
            label = t(R.string.register_name),
            placeholder = t(R.string.register_name_placeholder),
            error = state.nombreError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
        )

        Spacer(Modifier.height(16.dp))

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
            placeholder = t(R.string.register_password_placeholder),
            error = state.passwordError,
            hint = t(R.string.register_password_hint),
            trailingIcon = {
                AuthPasswordToggle(
                    visible = passwordVisible,
                    contentDescription = passwordToggleDescription,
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
                imeAction = ImeAction.Next
            )
        )

        Spacer(Modifier.height(16.dp))

        AuthTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmChange,
            label = t(R.string.register_confirm_password),
            placeholder = t(R.string.register_confirm_password_placeholder),
            error = state.confirmError,
            trailingIcon = {
                AuthPasswordToggle(
                    visible = passwordVisible,
                    contentDescription = passwordToggleDescription,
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
            text = t(R.string.register_submit),
            isLoading = state.isLoading,
            onClick = viewModel::submit
        )

        Spacer(Modifier.height(24.dp))
        AuthDivider()
        Spacer(Modifier.height(16.dp))

        AuthFooterPrompt(
            prefix = t(R.string.register_have_account),
            action = t(R.string.register_login_link),
            enabled = !state.isLoading,
            onActionClick = onLoginClick
        )

        Spacer(Modifier.height(8.dp))
    }
}
