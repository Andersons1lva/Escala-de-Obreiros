package com.example.escaladeobreiros.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.home.viewModel.EscalaCompletaUi
import com.example.escaladeobreiros.home.viewModel.HomeUiState
import com.example.escaladeobreiros.home.viewModel.HomeViewModel
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.utils.formatarDataParaExibicao
import com.example.escaladeobreiros.utils.rememberAgendarLembretesAutomaticos
import com.example.escaladeobreiros.utils.rememberDispararNotificacaoNativa
import com.example.escaladeobreiros.utils.rememberNotificationPermissionLauncher
import com.example.escaladeobreiros.utils.rememberShareLauncher
import escaladeobreiros.shared.generated.resources.Emblema_Dourado_sem_nome
import escaladeobreiros.shared.generated.resources.Res
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource

// Paleta de Cores Oficial GESOB
private val AzulConfiancaBase = Color(0xFF0F1E36)
private val AzulEscuroVariante = Color(0xFF1C2331)
private val DouradoOrganizacao = Color(0xFFD4AF37)
private val OuroClaroDestaque = Color(0xFFF4D068)
private val OuroBadgeFundo = Color(0xFFF6ECC9)
private val OuroTextoBadge = Color(0xFF7A5D00)
private val BrancoNeutro = Color(0xFFFFFFFF)
private val CinzaFundoLight = Color(0xFFF7F9FC)
private val CinzaBordaSuave = Color(0xFFE4E9F1)
private val CinzaSuperficieSuave = Color(0xFFF1F5F9)
private val CinzaTextoSecundario = Color(0xFF64748B)
private val VerdeImportar = Color(0xFF1E7E45)

private data class DiaSemanaReal(
    val dataIso: String,
    val diaNumero: String,
    val diaSemana: String,
    val isHoje: Boolean = false
)

private data class DiaCalendarioMensal(
    val dataIso: String,
    val diaNumero: String,
    val isMesAtual: Boolean,
    val isHoje: Boolean = false,
    val diaDaSemanaIndex: Int
)

// Calcula os dias reais da semana corrente
private fun obterSemanaAtual(): List<DiaSemanaReal> {
    val timeZone = TimeZone.currentSystemDefault()
    val hoje = kotlin.time.Clock.System.now().toLocalDateTime(timeZone).date

    val diasDesdeSegunda = when (hoje.dayOfWeek) {
        DayOfWeek.MONDAY -> 0
        DayOfWeek.TUESDAY -> 1
        DayOfWeek.WEDNESDAY -> 2
        DayOfWeek.THURSDAY -> 3
        DayOfWeek.FRIDAY -> 4
        DayOfWeek.SATURDAY -> 5
        DayOfWeek.SUNDAY -> 6
    }

    val segundaFeira = hoje.minus(diasDesdeSegunda, DateTimeUnit.DAY)
    val nomesDias = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

    return (0..6).map { i ->
        val dataDia = segundaFeira.plus(i, DateTimeUnit.DAY)
        val diaNum = dataDia.dayOfMonth
        val numeroFormatado = if (diaNum < 10) "0$diaNum" else "$diaNum"

        DiaSemanaReal(
            dataIso = dataDia.toString(),
            diaNumero = numeroFormatado,
            diaSemana = nomesDias[i],
            isHoje = dataDia == hoje
        )
    }
}

// Calcula a grade de dias de um mês específico
private fun obterGridMes(offsetMeses: Int = 0): Pair<String, List<DiaCalendarioMensal>> {
    val timeZone = TimeZone.currentSystemDefault()
    val hoje = kotlin.time.Clock.System.now().toLocalDateTime(timeZone).date

    var ano = hoje.year
    var mesVal = hoje.monthNumber + offsetMeses

    while (mesVal > 12) {
        mesVal -= 12
        ano += 1
    }
    while (mesVal < 1) {
        mesVal += 12
        ano -= 1
    }

    val nomesMeses = listOf(
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    )
    val tituloMesAno = "${nomesMeses[mesVal - 1]} $ano"

    val primeiroDiaDoMes = kotlinx.datetime.LocalDate(ano, mesVal, 1)
    val totalDiasNoMes = when (mesVal) {
        2 -> if ((ano % 4 == 0 && ano % 100 != 0) || (ano % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    val offsetDiaSemana = when (primeiroDiaDoMes.dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }

    val diasList = mutableListOf<DiaCalendarioMensal>()

    for (i in 0 until offsetDiaSemana) {
        diasList.add(
            DiaCalendarioMensal(
                dataIso = "",
                diaNumero = "",
                isMesAtual = false,
                diaDaSemanaIndex = i
            )
        )
    }

    for (diaNum in 1..totalDiasNoMes) {
        val dateObj = kotlinx.datetime.LocalDate(ano, mesVal, diaNum)
        val numStr = if (diaNum < 10) "0$diaNum" else "$diaNum"
        val mesStr = if (mesVal < 10) "0$mesVal" else "$mesVal"

        val dayOfWeekIndex = when (dateObj.dayOfWeek) {
            DayOfWeek.SUNDAY -> 0
            DayOfWeek.MONDAY -> 1
            DayOfWeek.TUESDAY -> 2
            DayOfWeek.WEDNESDAY -> 3
            DayOfWeek.THURSDAY -> 4
            DayOfWeek.FRIDAY -> 5
            DayOfWeek.SATURDAY -> 6
        }

        diasList.add(
            DiaCalendarioMensal(
                dataIso = "$ano-$mesStr-$numStr",
                diaNumero = numStr,
                isMesAtual = true,
                isHoje = dateObj == hoje,
                diaDaSemanaIndex = dayOfWeekIndex
            )
        )
    }

    return Pair(tituloMesAno, diasList)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: User?,
    onLogout: () -> Unit,
    onCriarEscalaClick: () -> Unit = {},
    onEditarEscalaClick: (String) -> Unit = {},
    onImportarExcelClick: () -> Unit = {},
    onGerarEscalaAutomaticaClick: () -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {
    var selectedBottomNavIndex by remember { mutableStateOf(0) }
    var exibirDialogCodigo by remember { mutableStateOf(false) }

    // Pede permissão e configura os Lembretes Nativos do Android
    rememberNotificationPermissionLauncher()
    val dispararNotificacaoNativa = rememberDispararNotificacaoNativa()

    val diasSemana = remember { obterSemanaAtual() }
    val isGestor = user?.role == "GESTOR"

    val homeUiState by homeViewModel.uiState.collectAsState()

    // ⏰ Agendador de Lembretes Automáticos no Celular (08:00 AM e 2 Horas Antes)
    rememberAgendarLembretesAutomaticos(user, homeUiState.escalasDoBanco)

    // Recarrega as escalas do Supabase sempre que a tela, usuário ou aba for selecionada
    LaunchedEffect(user?.id, user?.igrejaId, selectedBottomNavIndex) {
        user?.igrejaId?.let { id ->
            homeViewModel.carregarEscalasDaIgreja(id, user, forcarRecarga = true)
        }
    }

    val indexHoje = remember(diasSemana) {
        val found = diasSemana.indexOfFirst { it.isHoje }
        if (found >= 0) found else 0
    }

    var selectedDayIndex by remember { mutableStateOf(indexHoje) }
    var jaSelecionouDiaInicial by remember { mutableStateOf(false) }

    // Seleciona o dia com escala APENAS na carga inicial, sem puxar o usuário de volta ao clicar no dia!
    LaunchedEffect(homeUiState.escalasDoBanco) {
        if (!jaSelecionouDiaInicial && homeUiState.escalasDoBanco.isNotEmpty()) {
            val idxComEscala = diasSemana.indexOfFirst { dia ->
                val idx = diasSemana.indexOf(dia)
                idx >= indexHoje && homeUiState.escalasDoBanco.any { it.escalaData.data == dia.dataIso }
            }
            if (idxComEscala >= 0) {
                selectedDayIndex = idxComEscala
            }
            jaSelecionouDiaInicial = true
        }
    }

    val diaSelecionadoReal = diasSemana.getOrNull(selectedDayIndex)

    val escalasDoDiaSelecionado =
        remember(selectedDayIndex, homeUiState.escalasDoBanco, diaSelecionadoReal) {
            if (diaSelecionadoReal == null) emptyList()
            else homeUiState.escalasDoBanco.filter { it.escalaData.data == diaSelecionadoReal.dataIso }
        }

    val clipboardManager = LocalClipboardManager.current
    val shareLauncher = rememberShareLauncher()
    var codigoCopiadoAviso by remember { mutableStateOf(false) }

    if (exibirDialogCodigo) {
        val codigoIgreja = user?.igrejaId ?: "CONVITE-7890"

        AlertDialog(
            onDismissRequest = {
                exibirDialogCodigo = false
                codigoCopiadoAviso = false
            },
            containerColor = BrancoNeutro,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    "Código de Convite da Igreja",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulConfiancaBase
                )
            },
            text = {
                Column {
                    Text(
                        "Compartilhe este código com seus obreiros para eles se cadastrarem no GESOB:",
                        color = CinzaTextoSecundario,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = CinzaFundoLight,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CinzaBordaSuave),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = codigoIgreja,
                                color = AzulConfiancaBase,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            IconButton(onClick = {
                                clipboardManager.setText(AnnotatedString(codigoIgreja))
                                codigoCopiadoAviso = true
                            }) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar",
                                    tint = AzulConfiancaBase
                                )
                            }
                        }
                    }

                    if (codigoCopiadoAviso) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ Código copiado para a área de transferência!",
                            color = VerdeImportar,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val mensagem =
                                "Olá Obreiro(a)! Baixe o aplicativo GESOB e use o código de convite da nossa igreja para acessar as escalas:\n\nCódigo da Igreja: $codigoIgreja"
                            shareLauncher(mensagem)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Text(
                            "Compartilhar",
                            color = BrancoNeutro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            exibirDialogCodigo = false
                            codigoCopiadoAviso = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CinzaBordaSuave),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AzulConfiancaBase),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Fechar", fontSize = 12.sp, color = AzulConfiancaBase)
                    }
                }
            }
        )
    }

    val temNotificacaoNaoLida = remember(homeUiState.notificacoes) {
        homeUiState.notificacoes.any { !it.lida }
    }

    Scaffold(
        topBar = {
            TopAppBarGESOB(
                user = user,
                onIrParaPerfil = { selectedBottomNavIndex = 3 }
            )
        },
        bottomBar = {
            BottomNavGESOB(
                selectedIndex = selectedBottomNavIndex,
                temNotificacaoNaoLida = temNotificacaoNaoLida,
                onItemSelected = { selectedBottomNavIndex = it }
            )
        },
        containerColor = CinzaFundoLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedBottomNavIndex) {
                0 -> ConteudoInicio(
                    user = user,
                    isGestor = isGestor,
                    diasSemana = diasSemana,
                    selectedDayIndex = selectedDayIndex,
                    onSelectDay = { selectedDayIndex = it },
                    escalasDoDia = escalasDoDiaSelecionado,
                    escalasDoBanco = homeUiState.escalasDoBanco,
                    isLoading = homeUiState.isLoading,
                    onCriarEscalaClick = onCriarEscalaClick,
                    onImportarExcelClick = onImportarExcelClick,
                    onGerarEscalaAutomaticaClick = onGerarEscalaAutomaticaClick,
                    onCompartilharCodigoClick = { exibirDialogCodigo = true },
                    onConfirmarPresenca = { itemEscalaId ->
                        user?.igrejaId?.let { id ->
                            homeViewModel.confirmarPresenca(itemEscalaId, id, user)
                        }
                    },
                    onRecusarPresenca = { itemEscalaId ->
                        user?.igrejaId?.let { id ->
                            homeViewModel.recusarPresenca(itemEscalaId, id, user)
                        }
                    },
                    onDeletarEscala = { escalaId ->
                        user?.igrejaId?.let { id ->
                            homeViewModel.deletarEscala(escalaId, id, user)
                        }
                    },
                    onEditarEscala = onEditarEscalaClick
                )

                1 -> ConteudoEscalasMensal(
                    user = user,
                    isGestor = isGestor,
                    homeUiState = homeUiState,
                    onConfirmarPresenca = { itemEscalaId ->
                        user?.igrejaId?.let { id ->
                            homeViewModel.confirmarPresenca(itemEscalaId, id, user)
                        }
                    },
                    onRecusarPresenca = { itemEscalaId ->
                        user?.igrejaId?.let { id ->
                            homeViewModel.recusarPresenca(itemEscalaId, id, user)
                        }
                    },
                    onDeletarEscala = { escalaId ->
                        user?.igrejaId?.let { id ->
                            homeViewModel.deletarEscala(escalaId, id, user)
                        }
                    },
                    onEditarEscala = onEditarEscalaClick
                )

                // 🔔 ABA 2: NOTIFICAÇÕES (Central completa de Avisos e RSVP)
                2 -> ConteudoNotificacoesScreen(
                    notificacoes = homeUiState.notificacoes,
                    onMarcarLidas = {
                        user?.igrejaId?.let { id ->
                            homeViewModel.marcarNotificacoesComoLidas(id, user)
                        }
                    },
                    onDeletarNotificacao = { notifId ->
                        homeViewModel.deletarNotificacao(notifId)
                    }
                )

                3 -> ConteudoPerfil(
                    user = user,
                    onLogout = onLogout
                )
            }
        }
    }
}

// ==========================================
// TELA PRINCIPAL (INÍCIO)
// ==========================================
@Composable
private fun ConteudoInicio(
    user: User?,
    isGestor: Boolean,
    diasSemana: List<DiaSemanaReal>,
    selectedDayIndex: Int,
    onSelectDay: (Int) -> Unit,
    escalasDoDia: List<EscalaCompletaUi>,
    escalasDoBanco: List<EscalaCompletaUi>,
    isLoading: Boolean,
    onCriarEscalaClick: () -> Unit,
    onImportarExcelClick: () -> Unit,
    onGerarEscalaAutomaticaClick: () -> Unit = {},
    onCompartilharCodigoClick: () -> Unit,
    onConfirmarPresenca: (String) -> Unit,
    onRecusarPresenca: (String) -> Unit,
    onDeletarEscala: (String) -> Unit = {},
    onEditarEscala: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = if (isGestor) "GESTÃO DA IGREJA" else "MINHA ESCALA",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = CinzaTextoSecundario
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Olá, ${user?.name ?: ""}",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Calendário semanal",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(diasSemana) { index, dia ->
                val temEscalaNesteDia = escalasDoBanco.any { it.escalaData.data == dia.dataIso }
                CardDiaSemana(
                    dia = dia,
                    isSelected = index == selectedDayIndex,
                    temEscala = temEscalaNesteDia,
                    onClick = { onSelectDay(index) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isGestor) "Escalas do dia" else "Minha escala",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(12.dp))

        val escalasParaExibir = if (isGestor) {
            escalasDoDia
        } else {
            escalasDoDia.filter { escalaUi ->
                escalaUi.minhaFuncao != null ||
                        escalaUi.itensComObreiros.any {
                            it.first.usuarioId == user?.id ||
                                    it.second?.id == user?.id
                        }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AzulConfiancaBase)
            }
        } else if (escalasParaExibir.size == 1) {
            CardItemEscalaReal(
                user = user,
                escalaUi = escalasParaExibir.first(),
                isGestor = isGestor,
                onConfirmarPresenca = onConfirmarPresenca,
                onRecusarPresenca = onRecusarPresenca,
                onDeletarEscala = onDeletarEscala,
                onEditarEscala = onEditarEscala
            )
        } else if (escalasParaExibir.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(escalasParaExibir) { escalaUi ->
                    Box(modifier = Modifier.fillParentMaxWidth(0.92f)) {
                        CardItemEscalaReal(
                            user = user,
                            escalaUi = escalaUi,
                            isGestor = isGestor,
                            onConfirmarPresenca = onConfirmarPresenca,
                            onRecusarPresenca = onRecusarPresenca,
                            onDeletarEscala = onDeletarEscala,
                            onEditarEscala = onEditarEscala
                        )
                    }
                }
            }
        } else {
            CardSemEscala()
        }

        if (isGestor) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Ações do gestor",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            Spacer(modifier = Modifier.height(12.dp))

            CardAtalhoGestor(
                onCriarEscalaClick = onCriarEscalaClick,
                onImportarExcelClick = onImportarExcelClick,
                onGerarEscalaAutomaticaClick = onGerarEscalaAutomaticaClick,
                onCompartilharCodigoClick = onCompartilharCodigoClick
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

// ==========================================
// 🗓️ ABA "ESCALAS" - VISÃO MENSAL COMPLETA
// ==========================================
@Composable
private fun ConteudoEscalasMensal(
    user: User?,
    isGestor: Boolean,
    homeUiState: HomeUiState,
    onConfirmarPresenca: (String) -> Unit,
    onRecusarPresenca: (String) -> Unit,
    onDeletarEscala: (String) -> Unit = {},
    onEditarEscala: (String) -> Unit = {}
) {
    var offsetMeses by remember { mutableStateOf(0) }
    val (tituloMesAno, diasDoGrid) = remember(offsetMeses) { obterGridMes(offsetMeses) }

    var dataIsoSelecionada by remember { mutableStateOf("") }

    var filtroApenasDomingos by remember { mutableStateOf(false) }
    var obreiroFiltroSelecionado by remember { mutableStateOf<User?>(null) }
    var dropdownObreirosExpandido by remember { mutableStateOf(false) }

    val cabecalhoDiasSemana = listOf("DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SÁB")

    val escalasFiltradas =
        remember(homeUiState.escalasDoBanco, filtroApenasDomingos, obreiroFiltroSelecionado) {
            homeUiState.escalasDoBanco.filter { escalaUi ->
                var atendeFiltro = true

                if (filtroApenasDomingos) {
                    try {
                        val dateObj = kotlinx.datetime.LocalDate.parse(escalaUi.escalaData.data)
                        if (dateObj.dayOfWeek != DayOfWeek.SUNDAY) {
                            atendeFiltro = false
                        }
                    } catch (e: Exception) {
                        atendeFiltro = false
                    }
                }

                if (atendeFiltro && obreiroFiltroSelecionado != null) {
                    val obreiroId = obreiroFiltroSelecionado?.id
                    val temObreiroNaEscala =
                        escalaUi.itensComObreiros.any { it.second?.id == obreiroId }
                    if (!temObreiroNaEscala) {
                        atendeFiltro = false
                    }
                }

                atendeFiltro
            }
        }

    val escalasDoDiaClicado = remember(dataIsoSelecionada, escalasFiltradas) {
        if (dataIsoSelecionada.isBlank()) emptyList()
        else escalasFiltradas.filter { it.escalaData.data == dataIsoSelecionada }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { offsetMeses -= 1 }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Mês Anterior",
                    tint = AzulConfiancaBase
                )
            }

            Text(
                text = tituloMesAno,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            IconButton(onClick = { offsetMeses += 1 }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Próximo Mês",
                    tint = AzulConfiancaBase
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isGestor) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = filtroApenasDomingos,
                    onClick = { filtroApenasDomingos = !filtroApenasDomingos },
                    label = { Text("Apenas Domingos", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DouradoOrganizacao,
                        selectedLabelColor = AzulConfiancaBase
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    FilterChip(
                        selected = obreiroFiltroSelecionado != null,
                        onClick = { dropdownObreirosExpandido = true },
                        label = {
                            Text(
                                obreiroFiltroSelecionado?.name ?: "Filtrar por Obreiro",
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DouradoOrganizacao,
                            selectedLabelColor = AzulConfiancaBase
                        )
                    )

                    DropdownMenu(
                        expanded = dropdownObreirosExpandido,
                        onDismissRequest = { dropdownObreirosExpandido = false },
                        modifier = Modifier
                            .background(BrancoNeutro)
                            .heightIn(max = 260.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos os Obreiros", color = AzulConfiancaBase) },
                            onClick = {
                                obreiroFiltroSelecionado = null
                                dropdownObreirosExpandido = false
                            }
                        )
                        HorizontalDivider(color = CinzaBordaSuave)
                        homeUiState.obreirosDaIgreja.forEach { ob ->
                            DropdownMenuItem(
                                text = { Text(ob.name, color = AzulConfiancaBase) },
                                onClick = {
                                    obreiroFiltroSelecionado = ob
                                    dropdownObreirosExpandido = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF217346)))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Confirmado", fontSize = 11.sp, color = Color.Gray)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(DouradoOrganizacao))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pendente", fontSize = 11.sp, color = Color.Gray)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Red))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Impedido", fontSize = 11.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            cabecalhoDiasSemana.forEach { nomeDia ->
                Text(
                    text = nomeDia,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulConfiancaBase,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val colunas = 7
        val linhas = (diasDoGrid.size + colunas - 1) / colunas

        Column {
            for (r in 0 until linhas) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (c in 0 until colunas) {
                        val index = r * colunas + c
                        val dia = diasDoGrid.getOrNull(index)

                        if (dia != null && dia.isMesAtual) {
                            val isSelecionado = dia.dataIso == dataIsoSelecionada
                            val escalasNoDia =
                                escalasFiltradas.filter { it.escalaData.data == dia.dataIso }
                            val temEscala = escalasNoDia.isNotEmpty()

                            val corStatus = remember(escalasNoDia, user, isGestor) {
                                val itensRelevantes =
                                    escalasNoDia.flatMap { e -> e.itensComObreiros }
                                        .filter { isGestor || it.first.usuarioId == user?.id }

                                when {
                                    !temEscala -> Color.Transparent
                                    itensRelevantes.any { it.first.statusPresenca == "IMPEDIDO" } -> Color.Red
                                    itensRelevantes.any { it.first.statusPresenca == "CONFIRMADO" } -> Color(
                                        0xFF217346
                                    )

                                    else -> DouradoOrganizacao
                                }
                            }

                            Card(
                                modifier = Modifier
                                    .size(42.dp)
                                    .padding(2.dp)
                                    .clickable { dataIsoSelecionada = dia.dataIso },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelecionado) OuroBadgeFundo else if (dia.isHoje) OuroBadgeFundo.copy(alpha = 0.45f) else BrancoNeutro
                                ),
                                border = BorderStroke(
                                    if (isSelecionado) 1.5.dp else 1.dp,
                                    if (isSelecionado || dia.isHoje) DouradoOrganizacao else CinzaBordaSuave
                                )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dia.diaNumero,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AzulConfiancaBase
                                        )

                                        if (temEscala) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelecionado) AzulConfiancaBase else corStatus)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Box(modifier = Modifier.size(42.dp).padding(2.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (dataIsoSelecionada.isNotBlank()) {
            Text(
                text = "Escalas de ${formatarDataParaExibicao(dataIsoSelecionada)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (escalasDoDiaClicado.size == 1) {
                CardItemEscalaReal(
                    user = user,
                    escalaUi = escalasDoDiaClicado.first(),
                    isGestor = isGestor,
                    onConfirmarPresenca = onConfirmarPresenca,
                    onRecusarPresenca = onRecusarPresenca,
                    onDeletarEscala = onDeletarEscala,
                    onEditarEscala = onEditarEscala
                )
            } else if (escalasDoDiaClicado.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(escalasDoDiaClicado) { escalaUi ->
                        Box(modifier = Modifier.fillParentMaxWidth(0.92f)) {
                            CardItemEscalaReal(
                                user = user,
                                escalaUi = escalaUi,
                                isGestor = isGestor,
                                onConfirmarPresenca = onConfirmarPresenca,
                                onRecusarPresenca = onRecusarPresenca,
                                onDeletarEscala = onDeletarEscala,
                                onEditarEscala = onEditarEscala
                            )
                        }
                    }
                }
            } else {
                CardSemEscala()
            }
        }
    }
}

// ==========================================
// 🔔 ABA 2: NOTIFICAÇÕES - DEDICADA NO RODAPÉ
// ==========================================
@Composable
private fun ConteudoNotificacoesScreen(
    notificacoes: List<NotificacaoData>,
    onMarcarLidas: () -> Unit,
    onDeletarNotificacao: (String) -> Unit
) {
    // Marca todas as notificações como lidas assim que a aba é aberta!
    LaunchedEffect(Unit) {
        onMarcarLidas()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Central de Notificações",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (notificacoes.isNotEmpty()) {
            notificacoes.forEach { notif ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
                    border = BorderStroke(1.dp, CinzaBordaSuave)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = notif.titulo,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (notif.tipo == "IMPEDIMENTO") Color(0xFFC62828) else AzulConfiancaBase,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    notif.id?.let { id -> onDeletarNotificacao(id) }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Excluir Notificação",
                                    tint = CinzaTextoSecundario,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = notif.mensagem,
                            fontSize = 13.sp,
                            color = CinzaTextoSecundario
                        )
                    }
                }
            }
        } else {
            CardSemNotificacao()
        }
    }
}

@Composable
private fun CardSemNotificacao() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
        border = BorderStroke(1.dp, CinzaBordaSuave)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = CinzaTextoSecundario,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Nenhuma notificação recente.",
                fontSize = 14.sp,
                color = CinzaTextoSecundario,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CardSemEscala() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
        border = BorderStroke(1.dp, CinzaBordaSuave)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.EventAvailable,
                contentDescription = null,
                tint = CinzaTextoSecundario,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Você não está escalado(a) para este dia.",
                fontSize = 14.sp,
                color = CinzaTextoSecundario,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// CARD DINÂMICO DE ESCALA COM BOTÕES DE CONFIRMAÇÃO REATIVOS E OPÇÃO DE EXCLUSÃO PARA O GESTOR
@Composable
private fun CardItemEscalaReal(
    user: User?,
    escalaUi: EscalaCompletaUi,
    isGestor: Boolean,
    onConfirmarPresenca: (String) -> Unit = {},
    onRecusarPresenca: (String) -> Unit = {},
    onDeletarEscala: (String) -> Unit = {},
    onEditarEscala: (String) -> Unit = {}
) {
    val escala = escalaUi.escalaData
    var exibirDialogExcluir by remember { mutableStateOf(false) }

    if (exibirDialogExcluir) {
        AlertDialog(
            onDismissRequest = { exibirDialogExcluir = false },
            containerColor = BrancoNeutro,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    "Excluir Escala",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )
            },
            text = {
                Text(
                    "Tem certeza que deseja excluir a escala \"${escala.titulo}\"? Esta ação removerá o culto e todas as funções designadas.",
                    color = CinzaTextoSecundario,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        exibirDialogExcluir = false
                        escala.id?.let { id -> onDeletarEscala(id) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Excluir", color = BrancoNeutro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { exibirDialogExcluir = false },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CinzaBordaSuave),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AzulConfiancaBase)
                ) {
                    Text("Cancelar", color = AzulConfiancaBase)
                }
            }
        )
    }

    var exibirMenuOpcoes by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
        border = BorderStroke(1.dp, CinzaBordaSuave)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = OuroBadgeFundo,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = AzulConfiancaBase,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = escala.horario,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AzulConfiancaBase
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = escala.titulo,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulConfiancaBase
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = CinzaTextoSecundario,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = escala.local,
                            fontSize = 13.sp,
                            color = CinzaTextoSecundario
                        )
                    }
                }

                if (isGestor) {
                    Box {
                        Surface(
                            onClick = { exibirMenuOpcoes = true },
                            color = CinzaSuperficieSuave,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = "Mais opções",
                                    tint = AzulConfiancaBase,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = exibirMenuOpcoes,
                            onDismissRequest = { exibirMenuOpcoes = false },
                            modifier = Modifier
                                .background(BrancoNeutro)
                                .heightIn(max = 260.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Editar escala", color = AzulConfiancaBase) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = AzulConfiancaBase,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    exibirMenuOpcoes = false
                                    escala.id?.let { id -> onEditarEscala(id) }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Excluir escala", color = Color(0xFFC62828)) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    exibirMenuOpcoes = false
                                    exibirDialogExcluir = true
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = CinzaBordaSuave)
            Spacer(modifier = Modifier.height(12.dp))

            if (!isGestor) {
                val itensDoObreiro = escalaUi.itensComObreiros
                    .filter { it.first.usuarioId == user?.id || it.second?.id == user?.id }
                    .map { it.first }
                    .sortedBy { it.nomeFuncao.lowercase() }
                    .ifEmpty {
                        listOfNotNull(escalaUi.itensComObreiros.firstOrNull()?.first)
                    }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (itensDoObreiro.size > 1) {
                            "Suas Funções (${itensDoObreiro.size})"
                        } else {
                            "Sua Função"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulConfiancaBase
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                itensDoObreiro.forEachIndexed { idx, itemObreiro ->
                    val statusPresenca = itemObreiro.statusPresenca
                    val (bgStatus, fgStatus, labelStatus) = when (statusPresenca) {
                        "CONFIRMADO" -> Triple(Color(0xFFE6F4EC), VerdeImportar, "Confirmado")
                        "IMPEDIDO" -> Triple(Color(0xFFFDECEC), Color(0xFFC62828), "Impedido")
                        else -> Triple(OuroBadgeFundo, OuroTextoBadge, "Pendente")
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = itemObreiro.nomeFuncao.ifBlank { "Escalado" },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = CinzaTextoSecundario,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(fgStatus)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (statusPresenca) {
                                        "CONFIRMADO" -> "Presença confirmada"
                                        "IMPEDIDO" -> "Solicitação de troca"
                                        else -> "Aguardando confirmação"
                                    },
                                    fontSize = 11.sp,
                                    color = fgStatus,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val isConfirmado = statusPresenca == "CONFIRMADO"
                        val isImpedido = statusPresenca == "IMPEDIDO"

                        val confirmarBg = when {
                            isConfirmado -> Color(0xFFE6F4EC)
                            isImpedido -> BrancoNeutro
                            else -> OuroBadgeFundo
                        }
                        val confirmarBorder = when {
                            isConfirmado -> BorderStroke(1.dp, VerdeImportar)
                            isImpedido -> BorderStroke(1.dp, CinzaBordaSuave)
                            else -> BorderStroke(1.dp, DouradoOrganizacao)
                        }
                        val confirmarFg = when {
                            isConfirmado -> VerdeImportar
                            isImpedido -> CinzaTextoSecundario
                            else -> OuroTextoBadge
                        }

                        val recusarBg = when {
                            isConfirmado -> BrancoNeutro
                            else -> Color(0xFFFDECEC)
                        }
                        val recusarBorder = when {
                            isImpedido -> BorderStroke(1.dp, Color(0xFFC62828))
                            isConfirmado -> BorderStroke(1.dp, CinzaBordaSuave)
                            else -> BorderStroke(1.dp, Color(0xFFE53935))
                        }
                        val recusarFg = when {
                            isConfirmado -> CinzaTextoSecundario
                            else -> Color(0xFFC62828)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (!isConfirmado) {
                                        itemObreiro.id?.let { id -> onConfirmarPresenca(id) }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = confirmarBorder,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = confirmarBg,
                                    contentColor = confirmarFg
                                )
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = confirmarFg,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isConfirmado) "Confirmado" else "Confirmar",
                                    color = confirmarFg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!isImpedido) {
                                        itemObreiro.id?.let { id -> onRecusarPresenca(id) }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = recusarBorder,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = recusarBg,
                                    contentColor = recusarFg
                                )
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = null,
                                    tint = recusarFg,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Não Posso Ir",
                                    color = recusarFg,
                                    fontSize = 12.sp,
                                    fontWeight = if (isImpedido) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (idx < itensDoObreiro.lastIndex) {
                        HorizontalDivider(color = CinzaBordaSuave.copy(alpha = 0.6f))
                    }
                }
            } else {
                escalaUi.itensComObreiros.forEachIndexed { idx, (item, obreiro) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.nomeFuncao,
                                fontSize = 12.sp,
                                color = CinzaTextoSecundario
                            )
                            Text(
                                text = obreiro?.name ?: "Em aberto",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AzulConfiancaBase
                            )
                        }

                        val (bgStatus, fgStatus, labelStatus) = when (item.statusPresenca) {
                            "CONFIRMADO" -> Triple(Color(0xFFE6F4EC), VerdeImportar, "Confirmado")
                            "IMPEDIDO" -> Triple(Color(0xFFFDECEC), Color(0xFFC62828), "Impedido")
                            else -> Triple(OuroBadgeFundo, OuroTextoBadge, "Pendente")
                        }

                        Surface(
                            color = bgStatus,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(fgStatus)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = labelStatus,
                                    fontSize = 12.sp,
                                    color = fgStatus,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (idx < escalaUi.itensComObreiros.lastIndex) {
                        HorizontalDivider(color = CinzaBordaSuave.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

// ==========================================
// TELA DE PERFIL
// ==========================================
@Composable
private fun ConteudoPerfil(
    user: User?,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AvatarComIniciais(
                nome = user?.name ?: "Usuario",
                tamanho = 90.dp,
                tamanhoTexto = 32.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = user?.name ?: "Usuário",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = user?.email ?: "",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = if (user?.role == "GESTOR") DouradoOrganizacao else AzulEscuroVariante,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Perfil: ${user?.role ?: "OBREIRO"}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = if (user?.role == "GESTOR") AzulConfiancaBase else BrancoNeutro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        TextButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.BottomCenter),
            elevation = null
        ) {
            Text(
                text = "Sair do aplicativo",
                color = Color.Red,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// COMPONENTES AUXILIARES
// ==========================================

@Composable
private fun TopAppBarGESOB(
    user: User?,
    onIrParaPerfil: () -> Unit
) {
    Surface(
        color = AzulConfiancaBase,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.Emblema_Dourado_sem_nome),
                    contentDescription = "Logo GESOB",
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "GESOB",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrancoNeutro
                )
            }

            Box(
                modifier = Modifier.clickable { onIrParaPerfil() }
            ) {
                AvatarComIniciais(
                    nome = user?.name ?: "U",
                    tamanho = 40.dp,
                    tamanhoTexto = 16.sp
                )
            }
        }
    }
}

@Composable
private fun AvatarComIniciais(
    nome: String,
    tamanho: androidx.compose.ui.unit.Dp,
    tamanhoTexto: androidx.compose.ui.unit.TextUnit
) {
    val iniciais = remember(nome) {
        val partes = nome.trim().split(" ").filter { it.isNotBlank() }
        when {
            partes.size >= 2 -> "${partes[0].take(1)}${partes[1].take(1)}".uppercase()
            partes.size == 1 -> partes[0].take(2).uppercase()
            else -> "U"
        }
    }

    Box(
        modifier = Modifier
            .size(tamanho)
            .clip(CircleShape)
            .background(DouradoOrganizacao),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciais,
            fontSize = tamanhoTexto,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )
    }
}

@Composable
private fun CardDiaSemana(
    dia: DiaSemanaReal,
    isSelected: Boolean,
    temEscala: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(64.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) OuroBadgeFundo else BrancoNeutro,
        border = BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) DouradoOrganizacao else CinzaBordaSuave
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dia.diaSemana,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) AzulConfiancaBase else CinzaTextoSecundario
                )
                if (temEscala) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AzulConfiancaBase else DouradoOrganizacao)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = dia.diaNumero,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )
        }
    }
}

@Composable
private fun CardAtalhoGestor(
    onCriarEscalaClick: () -> Unit,
    onImportarExcelClick: () -> Unit = {},
    onGerarEscalaAutomaticaClick: () -> Unit = {},
    onCompartilharCodigoClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onCriarEscalaClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DouradoOrganizacao),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = OuroBadgeFundo,
                contentColor = OuroTextoBadge
            )
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                tint = OuroTextoBadge,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Nova escala",
                color = OuroTextoBadge,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BotaoAcaoSecundaria(
                titulo = "Gerar auto.",
                icon = {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AzulConfiancaBase,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = onGerarEscalaAutomaticaClick,
                modifier = Modifier.weight(1f)
            )

            BotaoAcaoSecundaria(
                titulo = "Importar Excel",
                icon = {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = VerdeImportar,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = onImportarExcelClick,
                modifier = Modifier.weight(1f)
            )

            BotaoAcaoSecundaria(
                titulo = "Código",
                icon = {
                    Icon(
                        Icons.Default.Code,
                        contentDescription = null,
                        tint = AzulConfiancaBase,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = onCompartilharCodigoClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BotaoAcaoSecundaria(
    titulo: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = BrancoNeutro,
        border = BorderStroke(1.dp, CinzaBordaSuave)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = titulo,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = AzulConfiancaBase,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BottomNavGESOB(
    selectedIndex: Int,
    temNotificacaoNaoLida: Boolean = false,
    onItemSelected: (Int) -> Unit
) {
    Column {
        HorizontalDivider(color = CinzaBordaSuave)
        NavigationBar(
            containerColor = BrancoNeutro,
            contentColor = AzulConfiancaBase,
            tonalElevation = 0.dp
        ) {
            val navColors = NavigationBarItemDefaults.colors(
                selectedIconColor = AzulConfiancaBase,
                selectedTextColor = AzulConfiancaBase,
                indicatorColor = OuroBadgeFundo,
                unselectedIconColor = CinzaTextoSecundario,
                unselectedTextColor = CinzaTextoSecundario
            )

            NavigationBarItem(
                selected = selectedIndex == 0,
                onClick = { onItemSelected(0) },
                icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                label = {
                    Text(
                        "Início",
                        fontWeight = if (selectedIndex == 0) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = navColors
            )

            NavigationBarItem(
                selected = selectedIndex == 1,
                onClick = { onItemSelected(1) },
                icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Escalas") },
                label = {
                    Text(
                        "Escalas",
                        fontWeight = if (selectedIndex == 1) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = navColors
            )

            NavigationBarItem(
                selected = selectedIndex == 2,
                onClick = { onItemSelected(2) },
                icon = {
                    Box {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificações")
                        if (temNotificacaoNaoLida) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                },
                label = {
                    Text(
                        "Notificações",
                        fontWeight = if (selectedIndex == 2) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = navColors
            )
        }
    }
}
