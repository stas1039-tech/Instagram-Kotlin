package com.example.insta.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.TricolorLogo
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorRed

@Composable
fun AuthScreen(onLoggedIn: () -> Unit) {
    val container = LocalAppContainer.current
    val users by container.repository.users.collectAsState(initial = emptyList())
    var mode by remember { mutableStateOf<Mode>(Mode.Login) }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        TricolorLogo(fontSize = 40.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "Триколор-версия клона Instagram",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it; error = null },
            label = { Text("Имя пользователя") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        )
        Spacer(Modifier.height(12.dp))
        if (mode == Mode.SignUp) {
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Отображаемое имя") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.height(12.dp))
        }
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Пароль") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        )

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                val name = username.trim()
                if (name.isEmpty()) {
                    error = "Введите имя пользователя"
                } else if (mode == Mode.Login) {
                    val user = users.firstOrNull { it.username == name }
                    if (user != null) {
                        container.login(user.id)
                        onLoggedIn()
                    } else {
                        error = "Пользователь не найден. Попробуйте «Быстрый вход»."
                    }
                } else {
                    container.repository.signUp(name, displayName.trim().ifEmpty { name })
                    onLoggedIn()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TricolorBlue),
        ) {
            Text(if (mode == Mode.Login) "Войти" else "Создать аккаунт", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                container.login("u_self")
                onLoggedIn()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                Brush.horizontalGradient(listOf(TricolorBlue, TricolorRed)),
            ),
        ) {
            Text("Быстрый вход (демо)", color = TricolorBlue, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { mode = if (mode == Mode.Login) Mode.SignUp else Mode.Login }) {
            Text(
                if (mode == Mode.Login) "Нет аккаунта? Зарегистрируйтесь" else "Уже есть аккаунт? Войдите",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(32.dp))
    }

    Box(Modifier.size(0.dp))
}

private enum class Mode { Login, SignUp }
