package com.example.escaladeobreiros.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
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
private val BrancoNeutro = Color(0xFFFFFFFF)
private val CinzaFundoLight = Color(0xFFF5F7FA)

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
    val nomesDias = listOf("SEG", "TER", "QUA", "QUI", "SEX", "SÁB", "DOM")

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

    val escalasDoDiaSelecionado = remember(selectedDayIndex, homeUiState.escalasDoBanco, diaSelecionadoReal) {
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
            containerColor = AzulEscuroVariante,
            title = {
                Text(
                    "Código de Convite da Igreja",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DouradoOrganizacao
                )
            },
            text = {
                Column {
                    Text(
                        "Compartilhe este código com seus obreiros para eles se cadastrarem no GESOB:",
                        color = BrancoNeutro
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = AzulConfiancaBase,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = codigoIgreja,
                                color = DouradoOrganizacao,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            IconButton(onClick = {
                                clipboardManager.setText(AnnotatedString(codigoIgreja))
                                codigoCopiadoAviso = true
                            }) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar",
                                    tint = BrancoNeutro
                                )
                            }
                        }
                    }

                    if (codigoCopiadoAviso) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ Código copiado para a área de transferência!",
                            color = OuroClaroDestaque,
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Spacer(modifier = Modifier.width(4.dp))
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
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrancoNeutro),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Fechar", fontSize = 12.sp, color = BrancoNeutro)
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
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = if (isGestor) "Olá, Gestor ${user?.name ?: ""}" else "Olá, Obreiro ${user?.name ?: ""}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Calendário Semanal",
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

        if (isGestor) {
            Text(
                text = "Gestão da Igreja",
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

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Escalas do Dia Selecionado",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )
        } else {
            Text(
                text = "Minha Escala",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val escalasParaExibir = if (isGestor) {
            escalasDoDia
        } else {
            escalasDoDia.filter { escalaUi ->
                escalaUi.minhaFuncao != null || escalaUi.itensComObreiros.any { it.first.usuarioId == user?.id || it.second?.id == user?.id }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AzulConfiancaBase)
            }
        } else if (escalasParaExibir.isNotEmpty()) {
            escalasParaExibir.forEach { escalaUi ->
                CardItemEscalaReal(
                    user = user,
                    escalaUi = escalaUi,
                    isGestor = isGestor,
                    onConfirmarPresenca = onConfirmarPresenca,
                    onRecusarPresenca = onRecusarPresenca,
                    onDeletarEscala = onDeletarEscala,
                    onEditarEscala = onEditarEscala
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            CardSemEscala()
        }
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

    val escalasFiltradas = remember(homeUiState.escalasDoBanco, filtroApenasDomingos, obreiroFiltroSelecionado) {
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
                val temObreiroNaEscala = escalaUi.itensComObreiros.any { it.second?.id == obreiroId }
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Mês Anterior", tint = AzulConfiancaBase)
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
                        modifier = Modifier.background(AzulEscuroVariante)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos os Obreiros", color = BrancoNeutro) },
                            onClick = {
                                obreiroFiltroSelecionado = null
                                dropdownObreirosExpandido = false
                            }
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                        homeUiState.obreirosDaIgreja.forEach { ob ->
                            DropdownMenuItem(
                                text = { Text(ob.name, color = BrancoNeutro) },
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
                            val escalasNoDia = escalasFiltradas.filter { it.escalaData.data == dia.dataIso }
                            val temEscala = escalasNoDia.isNotEmpty()

                            val corStatus = remember(escalasNoDia, user, isGestor) {
                                val itensRelevantes = escalasNoDia.flatMap { e -> e.itensComObreiros }
                                    .filter { isGestor || it.first.usuarioId == user?.id }

                                when {
                                    !temEscala -> Color.Transparent
                                    itensRelevantes.any { it.first.statusPresenca == "IMPEDIDO" } -> Color.Red
                                    itensRelevantes.any { it.first.statusPresenca == "CONFIRMADO" } -> Color(0xFF217346)
                                    else -> DouradoOrganizacao
                                }
                            }

                            Card(
                                modifier = Modifier
                                    .size(42.dp)
                                    .padding(2.dp)
                                    .clickable { dataIsoSelecionada = dia.dataIso },
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelecionado) DouradoOrganizacao else if (dia.isHoje) AzulConfiancaBase else Color.White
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
                                            color = if (isSelecionado) AzulConfiancaBase else if (dia.isHoje) BrancoNeutro else Color.Black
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

            if (escalasDoDiaClicado.isNotEmpty()) {
                escalasDoDiaClicado.forEach { escalaUi ->
                    CardItemEscalaReal(
                        user = user,
                        escalaUi = escalaUi,
                        isGestor = isGestor,
                        onConfirmarPresenca = onConfirmarPresenca,
                        onRecusarPresenca = onRecusarPresenca,
                        onDeletarEscala = onDeletarEscala,
                        onEditarEscala = onEditarEscala
                    )
                    Spacer(modifier = Modifier.height(12.dp))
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
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AzulConfiancaBase)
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
                                color = if (notif.tipo == "IMPEDIMENTO") Color.Red else OuroClaroDestaque,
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
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = notif.mensagem,
                            fontSize = 13.sp,
                            color = BrancoNeutro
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
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                tint = Color.Gray,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Nenhuma notificação recente.",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CardSemEscala() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                tint = Color.Gray,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Você não está escalado(a) para este dia.",
                fontSize = 14.sp,
                color = Color.Gray,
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
            containerColor = AzulEscuroVariante,
            title = {
                Text(
                    "Excluir Escala",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            },
            text = {
                Text(
                    "Tem certeza que deseja excluir a escala \"${escala.titulo}\"? Esta ação removerá o culto e todas as funções designadas.",
                    color = BrancoNeutro,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        exibirDialogExcluir = false
                        escala.id?.let { id -> onDeletarEscala(id) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Excluir", color = BrancoNeutro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { exibirDialogExcluir = false },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrancoNeutro)
                ) {
                    Text("Cancelar", color = BrancoNeutro)
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AzulConfiancaBase)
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
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(38.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(DouradoOrganizacao)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "${escala.horario} - ${escala.titulo}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DouradoOrganizacao
                        )
                        Text(
                            text = escala.local,
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                }

                if (isGestor) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { escala.id?.let { id -> onEditarEscala(id) } },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar Escala",
                                tint = DouradoOrganizacao,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { exibirDialogExcluir = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Excluir Escala",
                                tint = Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            if (!isGestor) {
                val itemObreiro = escalaUi.itensComObreiros.firstOrNull { it.first.usuarioId == user?.id }?.first
                    ?: escalaUi.itensComObreiros.firstOrNull { it.second?.id == user?.id }?.first
                    ?: escalaUi.itensComObreiros.firstOrNull()?.first
                val statusPresenca = itemObreiro?.statusPresenca ?: "PENDENTE"

                val dispararNotificacaoNativa = rememberDispararNotificacaoNativa()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sua Função: ${escalaUi.minhaFuncao ?: itemObreiro?.nomeFuncao ?: "Escalado"}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = OuroClaroDestaque
                    )

                    TextButton(
                        onClick = {
                            val funcaoNome = escalaUi.minhaFuncao ?: itemObreiro?.nomeFuncao ?: "Escalado"
                            dispararNotificacaoNativa(
                                "Lembrete de Escala GESOB",
                                "Olá ${user?.name ?: ""}! Hoje você está escalado(a) para o ${escala.titulo} às ${escala.horario} (Função: $funcaoNome)."
                            )
                        }
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = OuroClaroDestaque, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Testar Lembrete", color = OuroClaroDestaque, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Status: ", fontSize = 12.sp, color = Color.LightGray)
                    Text(
                        text = when (statusPresenca) {
                            "CONFIRMADO" -> "PRESENÇA CONFIRMADA ✅"
                            "IMPEDIDO" -> "SOLICITAÇÃO DE TROCA ❌"
                            else -> "Aguardando confirmação ⏳"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (statusPresenca) {
                            "CONFIRMADO" -> Color(0xFF217346)
                            "IMPEDIDO" -> Color.Red
                            else -> DouradoOrganizacao
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            itemObreiro?.id?.let { id -> onConfirmarPresenca(id) }
                        },
                        enabled = statusPresenca != "CONFIRMADO",
                        modifier = Modifier.weight(1f).height(40.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DouradoOrganizacao)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = AzulConfiancaBase)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Confirmar", color = AzulConfiancaBase, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            itemObreiro?.id?.let { id -> onRecusarPresenca(id) }
                        },
                        enabled = statusPresenca != "IMPEDIDO",
                        modifier = Modifier.weight(1f).height(40.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Não Posso Ir", color = Color.Red, fontSize = 12.sp)
                    }
                }
            } else {
                escalaUi.itensComObreiros.forEach { (item, obreiro) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.6f)) {
                            Text(
                                text = "${item.nomeFuncao}:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = OuroClaroDestaque
                            )
                            Text(
                                text = obreiro?.name ?: "Pendente",
                                fontSize = 13.sp,
                                color = BrancoNeutro
                            )
                        }

                        Surface(
                            color = when (item.statusPresenca) {
                                "CONFIRMADO" -> Color(0xFF217346)
                                "IMPEDIDO" -> Color.Red
                                else -> DouradoOrganizacao
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = when (item.statusPresenca) {
                                    "CONFIRMADO" -> "Confirmado"
                                    "IMPEDIDO" -> "Impedido"
                                    else -> "Pendente"
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = if (item.statusPresenca == "CONFIRMADO" || item.statusPresenca == "IMPEDIDO") BrancoNeutro else AzulConfiancaBase,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
    Card(
        modifier = Modifier
            .width(62.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DouradoOrganizacao else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dia.diaSemana,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) AzulConfiancaBase else Color.Gray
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

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = dia.diaNumero,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) AzulConfiancaBase else Color.Black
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AzulEscuroVariante)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Ações do Gestor",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DouradoOrganizacao
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCriarEscalaClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DouradoOrganizacao),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = AzulConfiancaBase)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Nova Escala",
                        color = AzulConfiancaBase,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onGerarEscalaAutomaticaClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulConfiancaBase),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = DouradoOrganizacao)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Gerar Auto",
                        color = BrancoNeutro,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onImportarExcelClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF217346)),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        "Importar Excel",
                        color = BrancoNeutro,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onCompartilharCodigoClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrancoNeutro),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = DouradoOrganizacao)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Código", color = BrancoNeutro, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun BottomNavGESOB(
    selectedIndex: Int,
    temNotificacaoNaoLida: Boolean = false,
    onItemSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = AzulConfiancaBase,
        contentColor = BrancoNeutro
    ) {
        NavigationBarItem(
            selected = selectedIndex == 0,
            onClick = { onItemSelected(0) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
            label = { Text("Início") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AzulConfiancaBase,
                selectedTextColor = DouradoOrganizacao,
                indicatorColor = DouradoOrganizacao,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = selectedIndex == 1,
            onClick = { onItemSelected(1) },
            icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Escalas") },
            label = { Text("Escalas") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AzulConfiancaBase,
                selectedTextColor = DouradoOrganizacao,
                indicatorColor = DouradoOrganizacao,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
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
            label = { Text("Notificações") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AzulConfiancaBase,
                selectedTextColor = DouradoOrganizacao,
                indicatorColor = DouradoOrganizacao,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}
