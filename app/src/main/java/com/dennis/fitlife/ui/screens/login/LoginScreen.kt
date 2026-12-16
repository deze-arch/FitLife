
package com.dennis.fitlife.ui.screens.login

import android.content.Context
import android.content.ContextWrapper
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.foundation.BorderStroke
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun LoginScreen(viewModel: FitLifeViewModel) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    val database = remember {
        FirebaseDatabase.getInstance().reference
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1E1E2C),
                        Color(0xFF121219)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // APP LOGO
            Box(
                modifier = Modifier
                    .background(
                        Color(0xFF2D2D44),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = "FitLife Logo",
                    tint = Color(0xFF6C63FF),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Welcome Back",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Login to continue your fitness journey",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(
                    top = 4.dp,
                    bottom = 32.dp
                )
            )

            // EMAIL FIELD
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = {
                    Text("Email Address")
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        tint = Color(0xFF6C63FF)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6C63FF),
                    unfocusedBorderColor = Color(0xFF2D2D44),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = Color(0xFF6C63FF),
                    unfocusedLabelColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PASSWORD FIELD
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = {
                    Text("Password")
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFF6C63FF)
                    )
                },
                trailingIcon = {
                    val image = if (passwordVisible)
                        Icons.Default.Visibility
                    else
                        Icons.Default.VisibilityOff

                    val description = if (passwordVisible) "Hide password" else "Show password"

                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description, tint = Color(0xFF6C63FF))
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6C63FF),
                    unfocusedBorderColor = Color(0xFF2D2D44),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = Color(0xFF6C63FF),
                    unfocusedLabelColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            // LOGIN BUTTON
            Button(
                onClick = {

                    when {

                        email.isBlank() -> {
                            Toast.makeText(
                                context,
                                "Please enter your email address",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        !Patterns.EMAIL_ADDRESS
                            .matcher(email.trim())
                            .matches() -> {

                            Toast.makeText(
                                context,
                                "Please enter a valid email address",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        password.isBlank() -> {
                            Toast.makeText(
                                context,
                                "Please enter your password",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {

                            isLoading = true

                            // FIREBASE AUTHENTICATION LOGIN
                            auth.signInWithEmailAndPassword(
                                email.trim(),
                                password
                            ).addOnCompleteListener { task ->

                                if (task.isSuccessful) {

                                    val user = auth.currentUser

                                    if (user != null) {

                                        val userId = user.uid

                                        // RETRIEVE USER PROFILE
                                        database
                                            .child("Users")
                                            .child(userId)
                                            .get()
                                            .addOnCompleteListener { dbTask ->

                                                isLoading = false

                                                if (dbTask.isSuccessful &&
                                                    dbTask.result.exists()
                                                ) {

                                                    val userName =
                                                        dbTask.result
                                                            .child("name")
                                                            .getValue(String::class.java)
                                                            ?: "User"

                                                    Toast.makeText(
                                                        context,
                                                        "Welcome back, $userName!",
                                                        Toast.LENGTH_LONG
                                                    ).show()

                                                    // NAVIGATE INTO FITLIFE
                                                    viewModel.navigateTo(
                                                        AppScreen.HOME
                                                    )

                                                } else {

                                                    Toast.makeText(
                                                        context,
                                                        "Login successful, but user profile could not be retrieved. Please check your database.",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            }

                                    } else {

                                        isLoading = false

                                        Toast.makeText(
                                            context,
                                            "Unable to retrieve user account",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }

                                } else {

                                    isLoading = false

                                    Toast.makeText(
                                        context,
                                        task.exception?.localizedMessage
                                            ?: "Invalid email or password",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6C63FF)
                )
            ) {

                if (isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = "Login",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // FINGERPRINT BIOMETRIC LOGIN BUTTON
            OutlinedButton(
                onClick = {
                    val activity = context.findFragmentActivity()
                    if (activity != null) {
                        val executor = ContextCompat.getMainExecutor(context)
                        val biometricPrompt = BiometricPrompt(activity, executor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    super.onAuthenticationSucceeded(result)
                                    val currentUser = FirebaseAuth.getInstance().currentUser
                                    if (currentUser != null) {
                                        database.child("Users").child(currentUser.uid).get().addOnCompleteListener { task ->
                                            if (task.isSuccessful && task.result.exists()) {
                                                val name = task.result.child("name").getValue(String::class.java) ?: "User"
                                                Toast.makeText(context, "Fingerprint login successful. Welcome back, $name!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Fingerprint login successful!", Toast.LENGTH_SHORT).show()
                                            }
                                            viewModel.navigateTo(AppScreen.HOME)
                                        }
                                    } else {
                                        Toast.makeText(context, "Please sign in with email and password once before using fingerprint login.", Toast.LENGTH_LONG).show()
                                    }
                                }
                                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                    super.onAuthenticationError(errorCode, errString)
                                    Toast.makeText(context, "Biometric error: $errString", Toast.LENGTH_SHORT).show()
                                }
                                override fun onAuthenticationFailed() {
                                    super.onAuthenticationFailed()
                                    Toast.makeText(context, "Fingerprint authentication failed.", Toast.LENGTH_SHORT).show()
                                }
                            })

                        val promptInfo = BiometricPrompt.PromptInfo.Builder()
                            .setTitle("FitLife Biometric Login")
                            .setSubtitle("Touch the fingerprint sensor to log in")
                            .setNegativeButtonText("Cancel")
                            .build()

                        biometricPrompt.authenticate(promptInfo)
                    } else {
                        Toast.makeText(context, "Biometric login is not available on this context", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF6C63FF)
                ),
                border = BorderStroke(1.dp, Color(0xFF6C63FF))
            ) {
                Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, tint = Color(0xFF6C63FF))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Login with Fingerprint",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // REGISTRATION NAVIGATION
            TextButton(
                onClick = {
                    viewModel.navigateTo(
                        AppScreen.REGISTRATION
                    )
                },
                enabled = !isLoading
            ) {

                Text(
                    text = "Don't have an account? Sign Up",
                    color = Color(0xFF6C63FF)
                )
            }
        }
    }
}

private fun Context.findFragmentActivity(): FragmentActivity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
