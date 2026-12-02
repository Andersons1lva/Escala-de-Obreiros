package com.example.escaladeobreiros.escala.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escaladeobreiros.escala.viewModel.ImportarExcelViewModel
import com.example.escaladeobreiros.login.data.User

private val AzulConfiancaBase = Color(0xFF0F1E36)
private val AzulEscuroVariante = Color(0xFF1C2331)
private val DouradoOrganizacao = Color(0xFFD4AF37)
private val BrancoNeutro = Color(0xFFFFFFFF)
private val CinzaFundoLight = Color(0xFFF5F7FA)

private const val EXEMPLO_CSV = """DIAS, PROGRAMAÇÃO, RECOLHER OFERTA, ÁGUA DO PASTOR, BERÇÁRIO, SANTA CEIA
2026-11-01, CULTO DE LOUVOR E ADORAÇÃO, FÁTIMA E MÔNICA, HÉLIA, TATIANA SILVINO, X
2026-11-03, CULTO DE ENSINO E DOUTRINA, REBECKA E TATIANA GOMES, HELOISA, VALDINETE, X
2026-11-05, CÍRCULO DE ORAÇÃO, TATIANA SILVINO, MERCÊS, ALBA, X
2026-11-08, CULTO DE LOUVOR E ADORAÇÃO, ALBA E CARMEN, JOYCE, CARMEN, X
2026-11-15, ENCERRAMENTO FESTA DA IGREJA, VALDEMIRO E ESDRAS, ISNALDI, JOYCE, X"""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportarExcelScreen(
    user: User?,
    onVoltar: () -> Unit,
    viewModel: ImportarExcelViewModel = viewModel()
) {
    var textoCsv by remember { mutableStateOf(EXEMPLO_CSV) }
    var mostrarCampoTextoManual by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()

    // Lançador do Seletor de Arquivos Nativo do Celular
    val abrirSeletorArquivo = rememberFilePicker { textoLido ->
        textoCsv = textoLido
        viewModel.parsearPlanilha(textoLido)
    }

    // Se publicou com sucesso, volta para a tela anterior
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onVoltar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Importar Escala Mensal", color = BrancoNeutro, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = BrancoNeutro)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulConfiancaBase)
            )
        },
        containerColor = CinzaFundoLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Carregar Planilha do Dispositivo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Clique no botão abaixo para escolher o arquivo (.csv / .xlsx) salvo no seu celular ou Google Drive:",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 📁 BOTÃO PRINCIPAL: SELETOR NATIVO DE ARQUIVOS
            Button(
                onClick = { abrirSeletorArquivo() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DouradoOrganizacao),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = AzulConfiancaBase)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Selecionar Arquivo no Celular",
                    color = AzulConfiancaBase,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { mostrarCampoTextoManual = !mostrarCampoTextoManual },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = if (mostrarCampoTextoManual) "Ocultar entrada de texto" else "Ou cole/edite o texto da planilha manualmente",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            if (mostrarCampoTextoManual) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = textoCsv,
                    onValueChange = { textoCsv = it },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    colors = textFieldColorsParaFundoClaro()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { viewModel.parsearPlanilha(textoCsv) },
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulEscuroVariante)
                ) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = DouradoOrganizacao)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analisar Texto da Planilha", color = BrancoNeutro, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // EXIBIÇÃO DA PRÉ-VISUALIZAÇÃO DAS ESCALAS ANALISADAS
            if (uiState.escalasPrevia.isNotEmpty()) {
                Text(
                    text = "Pré-Visualização (${uiState.escalasPrevia.size} Cultos Encontrados)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulConfiancaBase
                )

                Spacer(modifier = Modifier.height(12.dp))

                uiState.escalasPrevia.forEach { escala ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = AzulConfiancaBase)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${escala.data} - ${escala.titulo}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DouradoOrganizacao
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            escala.funcoes.forEach { f ->
                                Text(
                                    text = "• ${f.nomeFuncao}: ${f.nomesObreiros}",
                                    fontSize = 12.sp,
                                    color = BrancoNeutro
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // BOTÃO DE PUBLICAR MÊS INTEIRO NO SUPABASE
                Button(
                    onClick = {
                        user?.igrejaId?.let { id ->
                            viewModel.publicarEscalas(id)
                        }
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DouradoOrganizacao)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AzulConfiancaBase)
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AzulConfiancaBase)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Publicar Mês Inteiro no Supabase",
                            color = AzulConfiancaBase,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = error, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun textFieldColorsParaFundoClaro() = TextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedIndicatorColor = AzulConfiancaBase,
    unfocusedIndicatorColor = Color.Gray,
    focusedLabelColor = AzulConfiancaBase,
    unfocusedLabelColor = Color.DarkGray,
    focusedTextColor = AzulConfiancaBase,
    unfocusedTextColor = AzulConfiancaBase,
    cursorColor = AzulConfiancaBase
)
