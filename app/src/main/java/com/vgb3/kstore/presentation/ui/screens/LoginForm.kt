package com.vgb3.kstore.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.FieldErrorCode
import com.vgb3.kstore.presentation.model.RecordForm
import com.vgb3.kstore.presentation.model.VaultFormInputs
import com.vgb3.kstore.presentation.ui.model.DropdownOption
import com.vgb3.kstore.presentation.ui.widgets.DropdownField
import com.vgb3.kstore.presentation.ui.widgets.FieldLabel
import com.vgb3.kstore.presentation.ui.widgets.Form
import com.vgb3.kstore.presentation.ui.widgets.GroupContent
import com.vgb3.kstore.presentation.ui.widgets.InputField
import com.vgb3.kstore.presentation.ui.widgets.RecordFormTopBar
import com.vgb3.kstore.presentation.ui.widgets.RecordTypePlate
import com.vgb3.kstore.presentation.ui.widgets.bottomBorder
import com.vgb3.kstore.presentation.ui.widgets.styleFor
import com.vgb3.kstore.ui.theme.KStoreTheme
import kotlin.String

@Composable
fun LoginForm(
    loginFormState: RecordForm.Login,
    categories: List<DropdownOption>,
    onInput: (VaultFormInputs, String) -> Unit,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }
    Form(
        modifier = modifier,
        formContent = { onInput, onSelect ->
            RecordTypePlate(
                style = styleFor("login")
            )
            GroupContent {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    //TODO: сверстать экран возникшей ошибки и если что-то пошло не так, нужно отобразить это пользователю.
                    //TODO: upd по поводу экрана ошибки, я думаю будет не экран ошибки, а мб какой-нибудь тост или модалка, так как нет смысла отображать экран при ошибке в текущем экране.
                    val appName = loginFormState.appNameInputState
                    val focusManager = LocalFocusManager.current
                    InputField(
                        value = appName.value,
                        onValueChange = { onInput(VaultFormInputs.Login.APP_NAME_INPUT, it) },
                        titleField = {
                            FieldLabel(
                                text = stringResource(R.string.app_name_title),
                                required = appName.field.required,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.app_icon),
                                contentDescription = "",
                            )
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.app_name_placeholder),
                                fontSize = 16.sp
                            )
                        }
                    )

                    val url = loginFormState.urlInputState
                    InputField(
                        value = url.value,
                        onValueChange = { onInput(VaultFormInputs.Login.URL_INPUT, it) },
                        titleField = {
                            FieldLabel(
                                text = stringResource(R.string.url_title),
                                required = url.field.required,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.www_icon),
                                contentDescription = "",
                            )
                        },
                        placeholder = {
                            Text(
                                text = "https://example.com",
                                fontSize = 16.sp
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Next
                        )
                    )

                    val userName = loginFormState.loginInputState
                    val showLoginError = userName.error != FieldErrorCode.NO_ERROR
                    InputField(
                        value = userName.value,
                        isError = showLoginError,
                        supportingText = if (showLoginError) {
                            { Text(stringResource(R.string.error_login_required)) }
                        } else null,
                        onValueChange = {
                            onInput(VaultFormInputs.Login.LOGIN_INPUT, it)
                        },
                        titleField = {
                            FieldLabel(
                                text = stringResource(R.string.login_email),
                                required = userName.field.required,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.user_icon),
                                contentDescription = "",
                            )
                        },
                        placeholder = {
                            Text(
                                text = "vgb3@gmail.com",
                                fontSize = 16.sp
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    val password = loginFormState.passwordInputState
                    val showPasswordError = password.error != FieldErrorCode.NO_ERROR
                    InputField(
                        value = password.value,
                        onValueChange = { onInput(VaultFormInputs.Login.PASSWORD_INPUT, it) },
                        isError = showPasswordError,
                        supportingText = if (showPasswordError) {
                            { Text(stringResource(R.string.error_password_required)) }
                        } else null,
                        titleField = {
                            FieldLabel(
                                text = stringResource(R.string.password),
                                required = password.field.required,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.secure_icon),
                                contentDescription = "",
                            )
                        },
                        visualTransformation = if (isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { isPasswordVisible = !isPasswordVisible }
                            ) {
                                Icon(
                                    imageVector = if (isPasswordVisible) {
                                        Icons.Outlined.Visibility
                                    } else {
                                        Icons.Outlined.VisibilityOff
                                    },
                                    contentDescription = stringResource(
                                        if (isPasswordVisible) {
                                            R.string.hide_password
                                        } else {
                                            R.string.show_password
                                        }
                                    ),
                                )
                            }
                        },
                        placeholder = {
                            Text(
                                text = "foo-bar-foo",
                                fontSize = 16.sp
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        )
                    )

                    val selectedCategoryId = loginFormState.selectedCategoryId
                    DropdownField(
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.category_folder),
                                contentDescription = "",
                            )
                        },
                        titleField = {
                            FieldLabel(text = stringResource(R.string.app_category))
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.no_selected),
                                fontSize = 16.sp
                            )
                        },
                        options = categories,
                        selected = selectedCategoryId ?: 0,
                        onSelect = onSelect
                    )
                }
            }
        },
        onInput = onInput,
        onSelect = onSelect
    )
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun LoginFormPreview() {
    var loginFormState by remember {
        val initial = RecordForm.Login()
        mutableStateOf(
            initial.copy(
                loginInputState = initial.loginInputState.copy(
                    error = FieldErrorCode.REQUIRED
                ),
                passwordInputState = initial.passwordInputState.copy(
                    error = FieldErrorCode.REQUIRED
                )
            )
        )
    }
    KStoreTheme {
        Scaffold(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            topBar = {
                RecordFormTopBar(
                    "Создать пароль",
                    canSave = true,
                    imageVector = Icons.Default.Close,
                    modifier = Modifier.bottomBorder(1.dp, MaterialTheme.colorScheme.outline),
                    onSave = {},
                    onBack = {}
                )
            }
        ) { innerPadding ->
            val topPadding = innerPadding.calculateTopPadding() + 16.dp
            val bottomPadding = innerPadding.calculateTopPadding()
            LoginForm(
                categories = emptyList(),
                loginFormState = loginFormState,
                onInput = { formInput, formValue ->
                    val fieldsState = formInput as VaultFormInputs.Login
                    loginFormState = when (fieldsState) {
                        VaultFormInputs.Login.APP_NAME_INPUT -> loginFormState.copy(appNameInputState = loginFormState.appNameInputState.copy(value = formValue))
                        VaultFormInputs.Login.URL_INPUT -> loginFormState.copy(urlInputState = loginFormState.urlInputState.copy(value = formValue))
                        VaultFormInputs.Login.LOGIN_INPUT -> loginFormState.copy(loginInputState = loginFormState.loginInputState.copy(value = formValue))
                        VaultFormInputs.Login.PASSWORD_INPUT -> loginFormState.copy(passwordInputState = loginFormState.passwordInputState.copy(value = formValue))
                    }
                },
                onSelect = {},
                modifier = Modifier.padding(
                    top = topPadding,
                    start = 16.dp,
                    bottom = bottomPadding,
                    end = 16.dp,
                )
            )
        }
    }
}