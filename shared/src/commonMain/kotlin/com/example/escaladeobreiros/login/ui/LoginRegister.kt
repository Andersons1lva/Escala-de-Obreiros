package com.example.escaladeobreiros.login.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformParagraphStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escaladeobreiros.login.viewModel.LoginRegisterViewModel
import escaladeobreiros.shared.generated.resources.Res
import escaladeobreiros.shared.generated.resources.montserrat_extrabold
import org.jetbrains.compose.resources.Font

@Composable
fun LoginRegister(
    onReturnToLogin: () -> Unit,
    viewModel: LoginRegisterViewModel = viewModel()
) {
    // Estado do Seletor: false = Obreiro, true = Gestor
    var isGestor by remember { mutableStateOf(false) }

    // Campos de Texto
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showpassword by remember { mutableStateOf(false) }

    // Campo exclusivo para Gestor
    var churchName by remember { mutableStateOf("") }

    // Campo de Código (Código de Convite se Obreiro / Código de Licença se Gestor)
    var codeInput by remember { mutableStateOf("") }

    // Gênero obrigatório ("M" = Homem, "F" = Mulher)
    var sexoSelecionado by remember { mutableStateOf("") }

    val montserratextraBold = FontFamily(Font(Res.font.montserrat_extrabold, weight = FontWeight.ExtraBold))
    val uiState by viewModel.uiState.collectAsState()

    // Se o cadastro der certo, volta para o login automaticamente
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onReturnToLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "GESOB",
            fontSize = 48.sp,
            fontFamily = montserratextraBold,
            style = LocalTextStyle.current.copy(
                lineHeight = 1.sp, // Use o mesmo valor do seu fontSize
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both // Remove o espaço extra no topo e na base
                )
            )
        )

        Text(
            text = if (isGestor) "Cadastre sua Igreja no GESOB" else "Cadastre-se para acessar suas escalas",
            fontSize = 14.sp,
            fontFamily = montserratextraBold,
            color = MaterialTheme.colorScheme.primary,
            style = LocalTextStyle.current.copy(
                lineHeight = 1.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 🔘 SELETOR DE PERFIL (Obreiro vs Gestor)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !isGestor,
                onClick = { isGestor = false },
                label = {
                    Text("Sou Obreiro",
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center)
                },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFD4AF37),
                    selectedLabelColor = Color.Black
                )
            )

            FilterChip(
                selected = isGestor,
                onClick = { isGestor = true },
                label = {
                    Text("Criar Igreja (Gestor)",
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFD4AF37),
                    selectedLabelColor = Color.Black
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Campo Nome da Igreja (visível APENAS para Gestor)
        AnimatedVisibility(visible = isGestor, enter = fadeIn(), exit = fadeOut()) {
            Column {
                OutlinedTextField(
                    value = churchName,
                    onValueChange = { churchName = it },
                    label = { Text("Nome da Igreja") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = textFieldCustomColors()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Campo Nome
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text(if (isGestor) "Seu Nome (Gestor)" else "Seu Nome Completo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldCustomColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo E-mail
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldCustomColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo Senha
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showpassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showpassword = !showpassword }) {
                    Icon(
                        imageVector = if (showpassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = textFieldCustomColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de Código (Código de Convite se Obreiro / Licença se Gestor)
        OutlinedTextField(
            value = codeInput,
            onValueChange = { codeInput = it },
            label = {
                Text(
                    if (isGestor) "Código da Licença GESOB"
                    else "Código da Igreja (Convite)"
                )
            },
            placeholder = {
                Text(
                    if (isGestor) "Ex: LIC-GESOB-1234"
                    else "Ex: CONVITE-9988"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldCustomColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Seletor obrigatório de sexo (Homem / Mulher)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = sexoSelecionado == "M",
                onClick = { sexoSelecionado = "M" },
                label = {
                    Text(
                        "Homem",
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFD4AF37),
                    selectedLabelColor = Color.Black
                )
            )

            FilterChip(
                selected = sexoSelecionado == "F",
                onClick = { sexoSelecionado = "F" },
                label = {
                    Text(
                        "Mulher",
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFD4AF37),
                    selectedLabelColor = Color.Black
                )
            )
        }

        // Exibe mensagem de erro se o ViewModel retornar algum problema
        uiState.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botão de Cadastrar
        Button(
            onClick = {
                if (isGestor) {
                    viewModel.registerGestor(
                        nomeIgreja = churchName,
                        name = fullName,
                        email = email,
                        password = password,
                        codigoLicenca = codeInput,
                        sexo = sexoSelecionado
                    )
                } else {
                    viewModel.registerObreiro(
                        name = fullName,
                        email = email,
                        password = password,
                        codigoConvite = codeInput,
                        sexo = sexoSelecionado
                    )
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
            shape = RoundedCornerShape(5.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.Black
                )
            } else {
                Text(
                    text = if (isGestor) "Criar Igreja e Conta" else "Cadastrar como Obreiro",
                    fontSize = 16.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { onReturnToLogin() }) {
            Text("Já possui uma conta? Entrar")
        }
    }
}

// Função auxiliar para manter o estilo visual padronizado dos campos de texto
@Composable
private fun textFieldCustomColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.White,
    focusedLabelColor = Color.White,
    focusedTrailingIconColor = Color.White,
    cursorColor = Color.White
)