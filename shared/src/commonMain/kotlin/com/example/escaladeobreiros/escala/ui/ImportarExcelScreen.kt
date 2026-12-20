package com.example.escaladeobreiros.escala.ui

import androidx.compose.foundation.BorderStroke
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
private val DouradoOrganizacao = Color(0xFFD4AF37)
private val OuroBadgeFundo = Color(0xFFF6ECC9)
private val BrancoNeutro = Color(0xFFFFFFFF)
private val CinzaFundoLight = Color(0xFFF7F9FC)
private val CinzaBordaSuave = Color(0xFFE4E9F1)
private val CinzaTextoSecundario = Color(0xFF64748B)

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
                modifier = Modifier.fillMaxWidth().height(54.dp),
                border = BorderStroke(1.dp, DouradoOrganizacao),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF6ECC9),
                    contentColor = Color(0xFF7A5D00)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color(0xFF7A5D00))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Selecionar Arquivo no Celular",
                    color = Color(0xFF7A5D00),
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
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulConfiancaBase)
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
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
                        border = BorderStroke(1.dp, CinzaBordaSuave)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = OuroBadgeFundo,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = escala.data,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AzulConfiancaBase,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = escala.titulo,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AzulConfiancaBase
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = CinzaBordaSuave)
                            Spacer(modifier = Modifier.height(8.dp))
                            escala.funcoes.forEach { f ->
                                Text(
                                    text = "• ${f.nomeFuncao}: ${f.nomesObreiros}",
                                    fontSize = 13.sp,
                                    color = CinzaTextoSecundario,
                                    modifier = Modifier.padding(vertical = 2.dp)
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
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    border = BorderStroke(1.dp, DouradoOrganizacao),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF6ECC9),
                        contentColor = Color(0xFF7A5D00)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFF7A5D00))
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF7A5D00))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Publicar Mês Inteiro",
                            color = Color(0xFF7A5D00),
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
    unfocusedIndicatorColor = CinzaBordaSuave,
    focusedLabelColor = AzulConfiancaBase,
    unfocusedLabelColor = CinzaTextoSecundario,
    focusedTextColor = AzulConfiancaBase,
    unfocusedTextColor = AzulConfiancaBase,
    cursorColor = AzulConfiancaBase
)
