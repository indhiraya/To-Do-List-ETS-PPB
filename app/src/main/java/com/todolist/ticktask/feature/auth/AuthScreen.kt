package com.todolist.ticktask.feature.auth

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.todolist.ticktask.DatabaseHelper
import com.todolist.ticktask.R
import com.todolist.ticktask.ui.theme.*

@Composable
fun AuthScreen(onLoginSuccess: (String) -> Unit = {}) {
    var isLoginMode by remember { mutableStateOf(true) }
    var showForgotDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo", modifier = Modifier.size(80.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("TickTask", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
            Text("Join TickTask and organize your life", fontSize = 14.sp, color = DarkOliveText)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TextButton(onClick = { isLoginMode = true }) {
                            Text("Login", color = if (isLoginMode) GreenPrimary else DarkOliveText, fontWeight = if (isLoginMode) FontWeight.Bold else FontWeight.Normal)
                        }
                        TextButton(onClick = { isLoginMode = false }) {
                            Text("Register", color = if (!isLoginMode) GreenPrimary else DarkOliveText, fontWeight = if (!isLoginMode) FontWeight.Bold else FontWeight.Normal)
                        }
                    }

                    HorizontalDivider(color = CreamBackground, thickness = 2.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLoginMode) {
                        LoginView(
                            onLoginSuccess = onLoginSuccess,
                            onForgotPasswordClick = { showForgotDialog = true }
                        )
                    } else {
                        RegisterView(
                            onRegisterSuccess = { isLoginMode = true },
                            onGuestClick = { onLoginSuccess("Guest") },
                            onGoogleClick = { onLoginSuccess("Google User") }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        if (showForgotDialog) ForgotPasswordDialog(onDismiss = { showForgotDialog = false })
    }
}

@Composable
fun ForgotPasswordDialog(onDismiss: () -> Unit) {
    var email by remember { mutableStateOf("") }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CreamBackground),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Forgot Password?",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkOliveText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Forgot Password? No Problem. Just let us know your email address and we will email you a password reset link that will allow you to change your password.",
                    fontSize = 12.sp,
                    color = DarkOliveText,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("Email address", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = Color.Gray)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (email.isNotBlank()) {
                            Toast.makeText(context, "Reset link sent to $email", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        } else {
                            Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Send Password Reset Link", color = CreamBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "← Back to login",
                    color = DarkOliveText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }
        }
    }
}

@Composable
fun LoginView(onLoginSuccess: (String) -> Unit, onForgotPasswordClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }

    Column {
        CustomTextField("Email or Username", "you@example.com", Icons.Default.Email, value = email, onValueChange = { email = it })
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("Forgot password?", color = DarkOliveText, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp, bottom = 4.dp).clickable { onForgotPasswordClick() })
        }
        CustomTextField("Password", "••••••••", Icons.Default.Lock, isPassword = true, value = password, onValueChange = { password = it })
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                } else {
                    val isSuccess = dbHelper.loginUser(email, password)
                    if (isSuccess) {
                        Toast.makeText(context, "Login Successful!", Toast.LENGTH_SHORT).show()
                        val displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                        onLoginSuccess(displayName)
                    } else {
                        Toast.makeText(context, "Invalid email or password", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Login", color = CreamBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        SocialLoginSection(
            onGoogleClick = { onLoginSuccess("Google User") },
            onGuestClick = { onLoginSuccess("Guest") })
    }
}

@Composable
fun RegisterView(
    onRegisterSuccess: () -> Unit,
    onGuestClick: () -> Unit,
    onGoogleClick: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isChecked by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }

    Column {
        CustomTextField("Username", "Enter your username", Icons.Default.Person, value = username, onValueChange = { username = it })
        CustomTextField("Email", "hello@example.com", Icons.Default.Email, value = email, onValueChange = { email = it })
        CustomTextField("Password", "••••••••", Icons.Default.Lock, isPassword = true, value = password, onValueChange = { password = it })
        CustomTextField("Confirm Password", "••••••••", Icons.Default.Refresh, isPassword = true, value = confirmPassword, onValueChange = { confirmPassword = it })

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
            Checkbox(checked = isChecked, onCheckedChange = { isChecked = it }, colors = CheckboxDefaults.colors(checkedColor = GreenPrimary, uncheckedColor = DarkOliveText))
            Text("I agree to the Terms of Service and Privacy Policy", fontSize = 11.sp, color = DarkOliveText)
        }

        Button(
            onClick = {
                if (username.isBlank() || email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                } else if (password != confirmPassword) {
                    Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                } else if (!isChecked) {
                    Toast.makeText(context, "Please agree to Terms of Service", Toast.LENGTH_SHORT).show()
                } else {
                    val isSuccess = dbHelper.registerUser(username, email, password)
                    if (isSuccess) {
                        Toast.makeText(context, "Registration Successful!", Toast.LENGTH_SHORT).show()
                        onRegisterSuccess()
                    } else {
                        Toast.makeText(context, "Email already exists", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Sign Up", color = CreamBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        SocialLoginSection(
            onGoogleClick = onGoogleClick,
            onGuestClick = onGuestClick)
    }
}

@Composable
fun SocialLoginSection(
    onGoogleClick: () -> Unit = {},
    onGuestClick: () -> Unit = {}
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = CreamBackground, thickness = 1.dp)
            Text(" OR ", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
            HorizontalDivider(modifier = Modifier.weight(1f), color = CreamBackground, thickness = 1.dp)
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { onGoogleClick() },
            colors = ButtonDefaults.outlinedButtonColors(containerColor = CreamBackground),
            border = BorderStroke(1.dp, CreamBackground),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.google),
                    contentDescription = "Google Logo",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Continue with Google",
                    color = DarkOliveText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Continue as Guest",
            color = GreenPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.clickable { onGuestClick() }
        )
    }
}
@Composable
fun CustomTextField(
    label: String,
    placeholder: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    value: String,
    onValueChange: (String) -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DarkOliveText,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder, color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = {
                Icon(imageVector = icon, contentDescription = null)
            },
            trailingIcon = if (isPassword) {
                {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = "Toggle Password Visibility")
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CreamBackground,
                unfocusedContainerColor = CreamBackground,
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                focusedLeadingIconColor = GreenPrimary,
                unfocusedLeadingIconColor = DarkOliveText,
                focusedTrailingIconColor = GreenPrimary,
                unfocusedTrailingIconColor = DarkOliveText
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}