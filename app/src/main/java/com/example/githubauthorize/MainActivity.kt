package com.example.githubauthorize

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                GitHubAuthScreen()
            }
        }
    }
}

@Composable
fun GitHubAuthScreen() {
    var username by remember { mutableStateOf("") }
    var userInfo by remember { mutableStateOf<GitHubUser?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Заголовок
        Text(
            text = "GitHub User Info",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Поле ввода
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Введите username GitHub") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Кнопка запроса
        Button(
            onClick = {
                if (username.isNotBlank()) {
                    isLoading = true
                    errorMessage = null
                    fetchUserData(username, { user ->
                        isLoading = false
                        userInfo = user
                    }, { error ->
                        isLoading = false
                        errorMessage = error
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    })
                } else {
                    Toast.makeText(context, "Введите username", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Загрузка...")
            } else {
                Text("Получить данные пользователя")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Отображение ошибки
        errorMessage?.let {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ошибка: $it",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Отображение информации о пользователе
        userInfo?.let { user ->
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Аватар
                    AsyncImage(
                        model = user.avatar_url,
                        contentDescription = "Avatar of ${user.login}",
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Информация
                    Text("Логин: ${user.login}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Имя: ${user.name ?: "не указано"}")
                    Text("Био: ${user.bio ?: "не указано"}")

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Репозитории", fontWeight = FontWeight.Bold)
                            Text(user.public_repos.toString())
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Подписчики", fontWeight = FontWeight.Bold)
                            Text(user.followers.toString())
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Подписки", fontWeight = FontWeight.Bold)
                            Text(user.following.toString())
                        }
                    }
                }
            }
        }
    }
}

// Функция для выполнения сетевого запроса
fun fetchUserData(
    username: String,
    onSuccess: (GitHubUser) -> Unit,
    onError: (String) -> Unit
) {
    RetrofitClient.api.getUser(username).enqueue(object : Callback<GitHubUser> {
        override fun onResponse(call: Call<GitHubUser>, response: Response<GitHubUser>) {
            if (response.isSuccessful) {
                response.body()?.let { user ->
                    onSuccess(user)
                } ?: onError("Пустой ответ от сервера")
            } else {
                val errorMsg = when (response.code()) {
                    404 -> "Пользователь '$username' не найден"
                    403 -> "Превышен лимит запросов (60/час)"
                    else -> "Ошибка ${response.code()}: ${response.message()}"
                }
                onError(errorMsg)
            }
        }

        override fun onFailure(call: Call<GitHubUser>, t: Throwable) {
            onError("Ошибка соединения: ${t.message}")
        }
    })
}