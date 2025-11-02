package com.example.todolist.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.todolist.auth.AuthMode
import com.example.todolist.auth.AuthViewModel
import androidx.compose.runtime.remember


@Composable
fun AuthScreen(vm: AuthViewModel) {
    val ui by vm.ui.collectAsState()

    // Nền gradient + vài blob trang trí nhẹ như ảnh
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = .95f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        DecorativeBackground()

        // Thẻ nội dung chính
        AuthCard(
            mode = ui.mode,
            email = ui.email,
            password = ui.password,
            isLoading = ui.isLoading,
            error = ui.error,
            onEmailChange = vm::updateEmail,
            onPasswordChange = vm::updatePassword,
            onSubmit = vm::submit,
            onToggleMode = vm::toggleMode,
            onForgotPassword = { /* TODO: hook forgot flow if any */ }
        )
    }
}

@Composable
private fun AuthCard(
    mode: AuthMode,
    email: String,
    password: String,
    isLoading: Boolean,
    error: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
    onForgotPassword: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf("") }
    val isSignIn = mode == AuthMode.SignIn

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
        ) {
            // Phần đầu gợn sóng + gradient cam hồng
            WaveHeader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                brush = Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = .85f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = .85f)
                    )
                )
            )

            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Text(
                    text = if (isSignIn) "Sign In" else "Sign Up",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = if (isSignIn)
                        "Sign in to your Registered Account."
                    else
                        "Register with your valid email address",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Email Address") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation =
                        if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff
                                else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isSignIn) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it },
                        label = { Text("Confirm Password") },
                        singleLine = true,
                        visualTransformation =
                            if (showPassword) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Forgot Password?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onForgotPassword)
                    )
                }

                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Cụm nút giống ảnh: primary pill + outlined pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = onToggleMode,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(if (isSignIn) "SIGN UP" else "SIGN IN")
                    }
                    Button(
                        onClick = onSubmit,
                        enabled = !isLoading,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (isSignIn) "SIGN IN" else "SIGN UP")
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Link chuyển chế độ nhỏ ở góc phải như mô tả phụ
                Text(
                    text = if (isSignIn)
                        "Chưa có tài khoản? Đăng ký"
                    else
                        "Đã có tài khoản? Đăng nhập",
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable(onClick = onToggleMode),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/** Vẽ nền trang trí nhạt như mockup (blob, chấm, góc bo) */
@Composable
private fun DecorativeBackground() {
    Box(Modifier.fillMaxSize()) {
        // góc trái trên
        Box(
            modifier = Modifier
                .size(140.dp, 120.dp)
                .clip(RoundedCornerShape(bottomEnd = 40.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = .25f),
                            MaterialTheme.colorScheme.primary.copy(alpha = .15f)
                        )
                    )
                )
        )
        // chấm tròn
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 8.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = .25f))
        )
        // blob dưới phải
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(180.dp, 160.dp)
                .clip(RoundedCornerShape(topStart = 56.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.tertiary.copy(alpha = .20f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = .10f)
                        )
                    )
                )
        )
    }
}

/** Header gợn sóng ở đầu thẻ */
@Composable
private fun WaveHeader(modifier: Modifier = Modifier, brush: Brush) {
    // ✅ Lấy colorScheme ngoài Canvas (đây là @Composable nên hợp lệ)
    val colorScheme = MaterialTheme.colorScheme
    val bg = colorScheme.background
    val primary = colorScheme.primary
    val tertiary = colorScheme.tertiary
    val onPrimary = colorScheme.onPrimary

    // ✅ Tạo brush ngoài Canvas và nhớ bằng remember với KEY là Color (không còn @Composable trong lambda vẽ)
    val headerBrush = remember(primary, tertiary) {
        Brush.linearGradient(
            listOf(
                primary.copy(alpha = .85f),
                tertiary.copy(alpha = .85f)
            )
        )
    }
    val overlayBrush = remember(onPrimary) {
        Brush.linearGradient(
            listOf(
                onPrimary.copy(alpha = .06f),
                onPrimary.copy(alpha = .03f)
            )
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // ⬇️ KHÔNG gọi MaterialTheme.* trong khối này
        drawRect(brush = headerBrush)

        val path = Path().apply {
            moveTo(0f, h * .55f)
            quadraticBezierTo(w * .25f, h * .35f, w * .50f, h * .45f)
            quadraticBezierTo(w * .80f, h * .60f, w, h * .35f)
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }

        drawPath(path = path, color = bg, style = Fill)

        drawCircle(brush = overlayBrush, radius = h * .9f, center = Offset(w * .2f, h * .9f))
        drawCircle(brush = overlayBrush, radius = h * .7f, center = Offset(w * .9f, -h * .2f))
    }
}


