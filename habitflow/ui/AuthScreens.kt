package com.example.habitflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    error: String?,
    password: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard),
        modifier = Modifier.fillMaxWidth()
    )
}

// ---------- 1. Splash ----------
@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(1200); onDone() }
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("✅", fontSize = 72.sp)
            Spacer(Modifier.height(12.dp))
            Text("HabitFlow", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
            Text("Маленькие шаги — большие перемены", color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

// ---------- 2. Onboarding ----------
private data class OnbPage(val emoji: String, val title: String, val text: String)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pages = listOf(
        OnbPage("🎯", "Создавайте привычки", "Добавьте полезные привычки и выберите для каждой значок и цвет."),
        OnbPage("🔥", "Держите серию", "Отмечайте выполнение каждый день и не прерывайте цепочку."),
        OnbPage("📈", "Следите за прогрессом", "Статистика и награды помогут не сбиться с пути.")
    )
    val state = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = state.currentPage == pages.size - 1

    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDone) { Text("Пропустить") }
        }
        HorizontalPager(state = state, modifier = Modifier.weight(1f)) { i ->
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(pages[i].emoji, fontSize = 96.sp)
                Spacer(Modifier.height(24.dp))
                Text(pages[i].title, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(pages[i].text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(Modifier.padding(16.dp)) {
            repeat(pages.size) { i ->
                val active = state.currentPage == i
                Box(
                    Modifier.padding(4.dp)
                        .size(if (active) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
        Button(
            onClick = {
                if (last) onDone() else scope.launch { state.animateScrollToPage(state.currentPage + 1) }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (last) "Начать" else "Далее") }
    }
}

// ---------- 3. Login ----------
@Composable
fun LoginScreen(vm: MainVm, onSuccess: () -> Unit, onRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var formErr by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("👋", fontSize = 64.sp)
        Text("С возвращением!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Войдите, чтобы продолжить", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Field(email, { email = it; emailErr = null; formErr = null }, "Email", emailErr, keyboard = KeyboardType.Email)
        Field(pass, { pass = it; passErr = null; formErr = null }, "Пароль", passErr, password = true)
        formErr?.let { Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center) }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                emailErr = if (email.isBlank()) "Введите email" else null
                passErr = if (pass.isEmpty()) "Введите пароль" else null
                if (emailErr == null && passErr == null) {
                    formErr = vm.login(email.trim(), pass)
                    if (formErr == null) onSuccess()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Войти") }
        TextButton(onClick = onRegister) { Text("Нет аккаунта? Зарегистрироваться") }
    }
}

// ---------- 4. Register ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(vm: MainVm, onSuccess: () -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var nameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var pass2Err by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Регистрация") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад") }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Field(name, { name = it; nameErr = null }, "Имя", nameErr)
            Field(email, { email = it; emailErr = null }, "Email", emailErr, keyboard = KeyboardType.Email)
            Field(pass, { pass = it; passErr = null }, "Пароль (мин. 6 символов)", passErr, password = true)
            Field(pass2, { pass2 = it; pass2Err = null }, "Повторите пароль", pass2Err, password = true)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    nameErr = if (name.isBlank()) "Введите имя" else null
                    emailErr = if (!email.contains("@") || !email.contains(".")) "Некорректный email" else null
                    passErr = if (pass.length < 6) "Минимум 6 символов" else null
                    pass2Err = if (pass2 != pass) "Пароли не совпадают" else null
                    if (listOf(nameErr, emailErr, passErr, pass2Err).all { it == null }) {
                        vm.register(name.trim(), email.trim(), pass)
                        onSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Создать аккаунт") }
        }
    }
}
