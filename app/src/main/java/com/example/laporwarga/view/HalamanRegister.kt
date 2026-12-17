package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.FormRegisterState
import com.example.laporwarga.ui.theme.InputBorder
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.TealBorder
import com.example.laporwarga.ui.theme.TealSoftBg
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextMuted

@Composable
fun RegisterNoticeBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = TealSoftBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, TealBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = TealText,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.register_notice_banner),
                style = MaterialTheme.typography.bodySmall,
                color = TealText
            )
        }
    }
}

@Composable
fun FormRegistrasiWarga(
    formState: FormRegisterState,
    enabled: Boolean,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onNoTeleponChange: (String) -> Unit,
    onAlamatChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = formState.username,
            onValueChange = onUsernameChange,
            label = { Text(stringResource(R.string.label_username)) },
            placeholder = { Text(stringResource(R.string.hint_username), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = TextMuted) },
            isError = formState.usernameError != null,
            supportingText = formState.usernameError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.label_email)) },
            placeholder = { Text(stringResource(R.string.hint_email), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = TextMuted) },
            isError = formState.emailError != null,
            supportingText = formState.emailError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.noTelepon,
            onValueChange = onNoTeleponChange,
            label = { Text(stringResource(R.string.label_no_telepon)) },
            placeholder = { Text(stringResource(R.string.hint_no_telepon), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = TextMuted) },
            isError = formState.noTeleponError != null,
            supportingText = formState.noTeleponError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.alamat,
            onValueChange = onAlamatChange,
            label = { Text(stringResource(R.string.label_alamat)) },
            placeholder = { Text(stringResource(R.string.hint_alamat), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextMuted) },
            isError = formState.alamatError != null,
            supportingText = formState.alamatError?.let { err -> { Text(err) } },
            singleLine = false,
            maxLines = 2,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.label_password)) },
            placeholder = { Text(stringResource(R.string.hint_password), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextMuted) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = null,
                        tint = TextMuted
                    )
                }
            },
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            isError = formState.passwordError != null,
            supportingText = formState.passwordError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmitDone() }),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
