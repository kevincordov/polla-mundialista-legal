package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TournamentViewModel

@Composable
fun AuthScreen(
    viewModel: TournamentViewModel,
    modifier: Modifier = Modifier
) {
    var isRegisterState by remember { mutableStateOf(false) } // False = Login, True = Register
    
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    
    var selectedAvatar by remember { mutableStateOf("⚽") }
    var isAvatarPickerOpen by remember { mutableStateOf(false) }
    var isPasswordVisible by remember { mutableStateOf(false) }
    
    // Simulate Custom Social Dialog Popups
    var shownSocialProvider by remember { mutableStateOf<String?>(null) } // "Google" or "Facebook"
    var showErrorMessage by remember { mutableStateOf<String?>(null) }

    val avatars = listOf("⚽", "🏆", "🏃‍♂️", "🏃‍♀️", "🧤", "🕶️", "🚀", "🔥", "🦁", "🦊", "👩‍🦰", "👨‍🦳")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .testTag("auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Identity Logo Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🏆", fontSize = 42.sp)
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Polla Mundialista 2026",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Únete a la mejor comunidad de pronósticos de fútbol",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Custom Modern M3 Tab Selector
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Button(
                        onClick = { isRegisterState = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isRegisterState) MaterialTheme.colorScheme.primary else Color.Transparent,
                            contentColor = if (!isRegisterState) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_login"),
                        shape = RoundedCornerShape(12.dp),
                        elevation = null
                    ) {
                        Text("Iniciar Sesión", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { isRegisterState = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRegisterState) MaterialTheme.colorScheme.primary else Color.Transparent,
                            contentColor = if (isRegisterState) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_register"),
                        shape = RoundedCornerShape(12.dp),
                        elevation = null
                    ) {
                        Text("Registrarse", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Main Credential Card Wrapper
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedContent(
                        targetState = isRegisterState,
                        label = "form_transition"
                    ) { isRegister ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (isRegister) {
                                // AVATAR PICKER FOR REGISTER
                                Text(
                                    "Elige tu Avatar de la Porra",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .clickable { isAvatarPickerOpen = true }
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(selectedAvatar, fontSize = 22.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Avatar Seleccionado", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Toca aquí para cambiar tu avatar", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }

                                // REGISTER NAME
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Nombre completo") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .testTag("auth_name_field"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            // EMAIL FIELD
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Correo Electrónico") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("auth_email_field"),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )

                            // PASSWORD FIELD
                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it },
                                label = { Text("Contraseña") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                trailingIcon = {
                                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Visualizar contraseña"
                                        )
                                    }
                                },
                                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .testTag("auth_password_field"),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Main Action Submit Button
                    Button(
                        onClick = {
                            showErrorMessage = null
                            if (emailInput.isBlank() || passwordInput.isBlank()) {
                                showErrorMessage = "Por favor, completa los campos obligatorios."
                                return@Button
                            }
                            if (isRegisterState && nameInput.isBlank()) {
                                showErrorMessage = "Por favor, introduce tu nombre."
                                return@Button
                            }

                            if (isRegisterState) {
                                // Register new custom user in dynamic DB!
                                viewModel.registerOrLogin(nameInput, emailInput, selectedAvatar, "Email")
                            } else {
                                // Login: Find if email exists, if so switch to them.
                                // If not, register them dynamically so the user gets straight into play instead of hitting empty errors!
                                val existing = viewModel.allUsers.value.find { it.email.lowercase().trim() == emailInput.lowercase().trim() }
                                if (existing != null) {
                                    viewModel.registerOrLogin(existing.name, existing.email, existing.avatar, "Email")
                                } else {
                                    // Make active right away so it is incredibly robust!
                                    viewModel.registerOrLogin("Jugador", emailInput, "⚽", "Email")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isRegisterState) "Crear mi Cuenta" else "Entrar a la Porra",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    // Error Message Banner
                    if (showErrorMessage != null) {
                        Text(
                            text = showErrorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SOCIAL AUTH ENGINES ROW
            Text(
                text = "O conéctate de forma rápida usando:",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // GOOGLE SIGN IN
                OutlinedButton(
                    onClick = { shownSocialProvider = "Google" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("auth_social_google"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("🌐 Google", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }

                // FACEBOOK SIGN IN
                OutlinedButton(
                    onClick = { shownSocialProvider = "Facebook" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("auth_social_facebook"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("📘 Facebook", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // QUICK DEMO ACCESS PANEL TO SAVE TIME!
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Acceso de Prueba Rápido (Demo) ⚡",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Toca abajo para re-ingresar inmediatamente con el perfil predeterminado",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = {
                                viewModel.registerOrLogin("Kevin (Tú)", "kevin@mundial.com", "⚽", "Demo Local")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("auth_quick_demo_button")
                        ) {
                            Text("Ingresar como Kevin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Custom Bottom Sheet Dialog simulator for Soccer Avatar Picker in Registration
        if (isAvatarPickerOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { isAvatarPickerOpen = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .padding(bottom = 8.dp)
                        .testTag("auth_register_avatar_panel"),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Elige tu Avatar Mundialista 🏆",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { isAvatarPickerOpen = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar")
                            }
                        }

                        Text(
                            "Representa tu personalidad polla con cualquiera de estos emojis",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(avatars) { emoji ->
                                val isSelected = emoji == selectedAvatar
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable {
                                            selectedAvatar = emoji
                                            isAvatarPickerOpen = false
                                        }
                                        .testTag("avatar_option_$emoji"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 28.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom Simulated Dialog popups for Google and Facebook authenticators!
        if (shownSocialProvider != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { shownSocialProvider = null },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clickable(enabled = false) {}
                        .testTag("social_popup_dialog"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (shownSocialProvider == "Google") "Servicio de Google Identity" else "Servicio de Facebook Log In",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(14.dp))
                        Icon(
                            imageVector = if (shownSocialProvider == "Google") Icons.Default.VerifiedUser else Icons.Default.AccountBalance,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Selecciona una cuenta registrada para iniciar sesión:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Acc 1
                        val name1 = if (shownSocialProvider == "Google") "Lucas Goycochea" else "Zulma Zaracho"
                        val email1 = if (shownSocialProvider == "Google") "lucas.goy@gmail.com" else "zulma.zaracho@fb.com"
                        val av1 = if (shownSocialProvider == "Google") "🦁" else "🔥"
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.registerOrLogin(name1, email1, av1, shownSocialProvider!!)
                                    shownSocialProvider = null
                                }
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(MaterialTheme.colorScheme.surface, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(av1, fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(name1, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(email1, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Acc 2
                        val name2 = if (shownSocialProvider == "Google") "María José (Majo)" else "Andres Iniesta"
                        val email2 = if (shownSocialProvider == "Google") "majo.soccer@gmail.com" else "iniesta.legend@facebook.com"
                        val av2 = if (shownSocialProvider == "Google") "👩" else "🕶️"

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.registerOrLogin(name2, email2, av2, shownSocialProvider!!)
                                    shownSocialProvider = null
                                }
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(MaterialTheme.colorScheme.surface, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(av2, fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(name2, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(email2, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { shownSocialProvider = null }) {
                                Text("Cancelar")
                            }
                        }
                    }
                }
            }
        }
    }
}
