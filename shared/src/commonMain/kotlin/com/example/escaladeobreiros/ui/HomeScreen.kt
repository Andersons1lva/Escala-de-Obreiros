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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escaladeobreiros.login.data.User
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

private data class FuncaoEscalaItem(
    val nomeFuncao: String,
    val obreirosNomes: String
)

private data class EscalaCompleta(
    val diaIndex: Int, // Índice do dia na semana (0=SEG, 1=TER, 2=QUA, 3=QUI, 4=SEX, 5=SÁB, 6=DOM)
    val horario: String,
    val titulo: String,
    val local: String,
    val minhaFuncao: String, // Função específica do Obreiro logado
    val funcoesGerais: List<FuncaoEscalaItem> = emptyList()
)

// Função que calcula automaticamente as datas reais da semana atual (Segunda a Domingo)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: User?,
    onLogout: () -> Unit
) {
    var selectedBottomNavIndex by remember { mutableStateOf(0) }

    // Calcula os dias reais da semana corrente
    val diasSemana = remember { obterSemanaAtual() }

    // Seleciona o dia de hoje automaticamente no arranque
    val indexHoje = remember(diasSemana) {
        val found = diasSemana.indexOfFirst { it.isHoje }
        if (found >= 0) found else 0
    }
    var selectedDayIndex by remember { mutableStateOf(indexHoje) }

    val isGestor = user?.role == "GESTOR"

    // MOCK: Escalas vinculadas aos dias da semana (ex: Quarta [2] e Domingo [6])
    val escalasMock = remember {
        listOf(
            EscalaCompleta(
                diaIndex = 2, // Quarta-feira
                horario = "19:00",
                titulo = "Culto de Ensino e Doutrina",
                local = "Templo Principal",
                minhaFuncao = "Recolher Oferta",
                funcoesGerais = listOf(
                    FuncaoEscalaItem("Recolher Oferta", "Rebecka e Tatiana Gomes"),
                    FuncaoEscalaItem("Água do Pastor", "Heloisa"),
                    FuncaoEscalaItem("Berçário", "Valdinete")
                )
            ),
            EscalaCompleta(
                diaIndex = 6, // Domingo
                horario = "19:00",
                titulo = "Culto de Louvor e Adoração",
                local = "Templo Principal",
                minhaFuncao = "Recolher Oferta",
                funcoesGerais = listOf(
                    FuncaoEscalaItem("Recolher Oferta", "Fátima, Socorro e Mônica"),
                    FuncaoEscalaItem("Água do Pastor", "Hélia"),
                    FuncaoEscalaItem("Berçário", "Tatiana e Silvino"),
                    FuncaoEscalaItem("Santa Ceia", "Jurandir, Luiz Paulo e Magno")
                )
            )
        )
    }

    // Filtra as escalas do dia selecionado pelo usuário no carrossel
    val escalasDoDiaSelecionado = remember(selectedDayIndex, escalasMock) {
        escalasMock.filter { it.diaIndex == selectedDayIndex }
    }

    Scaffold(
        topBar = {
            TopAppBarGESOB(
                user = user,
                onLogout = onLogout,
                onIrParaPerfil = { selectedBottomNavIndex = 3 }
            )
        },
        bottomBar = {
            BottomNavGESOB(
                selectedIndex = selectedBottomNavIndex,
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
                    escalasDoDia = escalasDoDiaSelecionado
                )

                1 -> ConteudoPlaceholder("Escalas da Igreja")
                2 -> ConteudoPlaceholder("Central de Mensagens")
                3 -> ConteudoPerfil(user = user)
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
    escalasDoDia: List<EscalaCompleta>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 1. Saudação do Usuário
        Text(
            text = if (isGestor) "Olá, Gestor ${user?.name ?: ""}" else "Olá, Obreiro ${user?.name ?: ""}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Seção Calendário Semanal
        Text(
            text = "Calendário Semanal",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 🔄 CARROSSEL HORIZONTAL COM INTERAÇÃO AO CLICAR NO DIA
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(diasSemana) { index, dia ->
                CardDiaSemana(
                    dia = dia,
                    isSelected = index == selectedDayIndex,
                    onClick = { onSelectDay(index) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Seção Específica: Gestão vs Minha Escala
        if (isGestor) {
            Text(
                text = "Gestão da Igreja",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            Spacer(modifier = Modifier.height(12.dp))

            CardAtalhoGestor(
                onCriarEscalaClick = { },
                onCompartilharCodigoClick = { }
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

        // 4. Exibição Dinâmica: Se houver escala no dia selecionado exibe o Card; se não, exibe aviso!
        if (escalasDoDia.isNotEmpty()) {
            escalasDoDia.forEach { escala ->
                CardItemEscalaDinamico(escala = escala, isGestor = isGestor)
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            // CARD DE ESTADO VAZIO (Sem escala para o dia selecionado)
            CardSemEscala()
        }
    }
}

// ==========================================
// CARD QUANDO NÃO HÁ ESCALA NO DIA
// ==========================================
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

// ==========================================
// CARD DE ESCALA DINÂMICO
// ==========================================
@Composable
private fun CardItemEscalaDinamico(
    escala: EscalaCompleta,
    isGestor: Boolean
) {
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
            // Cabeçalho do Card (Horário, Título e Local)
            Row(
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

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            if (!isGestor) {
                // 👥 VISÃO DO OBREIRO: Mostra APENAS a função dele (sem lista de nomes de terceiros)
                Text(
                    text = "Sua Função: ${escala.minhaFuncao}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = OuroClaroDestaque
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { /* CONFIRMAR PRESENÇA */ },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DouradoOrganizacao)
                ) {
                    Text(
                        text = "Confirmar Presença",
                        color = AzulConfiancaBase,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // 🏢 VISÃO DO GESTOR: Mostra o quadro de funções da igreja
                escala.funcoesGerais.forEach { funcao ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${funcao.nomeFuncao}:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OuroClaroDestaque,
                            modifier = Modifier.weight(0.42f)
                        )
                        Text(
                            text = funcao.obreirosNomes,
                            fontSize = 13.sp,
                            color = BrancoNeutro,
                            modifier = Modifier.weight(0.58f)
                        )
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
    user: User?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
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
}

@Composable
private fun ConteudoPlaceholder(titulo: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = titulo, fontSize = 20.sp, color = Color.Gray)
    }
}

// ==========================================
// COMPONENTES AUXILIARES
// ==========================================

@Composable
private fun TopAppBarGESOB(
    user: User?,
    onLogout: () -> Unit,
    onIrParaPerfil: () -> Unit
) {
    var menuExpandido by remember { mutableStateOf(false) }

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

            Box {
                Box(
                    modifier = Modifier.clickable { menuExpandido = true }
                ) {
                    AvatarComIniciais(
                        nome = user?.name ?: "U",
                        tamanho = 40.dp,
                        tamanhoTexto = 16.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .align(Alignment.TopEnd)
                    )
                }

                DropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Meu Perfil") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        onClick = {
                            menuExpandido = false
                            onIrParaPerfil()
                        }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Sair da Conta", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.ExitToApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpandido = false
                            onLogout()
                        }
                    )
                }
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
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dia.diaSemana,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) AzulConfiancaBase else Color.Gray
            )
            Spacer(modifier = Modifier.height(2.dp))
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
                    colors = ButtonDefaults.buttonColors(containerColor = DouradoOrganizacao)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = AzulConfiancaBase)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Nova Escala",
                        color = AzulConfiancaBase,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onCompartilharCodigoClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrancoNeutro)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = DouradoOrganizacao)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Código", color = BrancoNeutro, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun BottomNavGESOB(
    selectedIndex: Int,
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
            icon = { Icon(Icons.Default.Mail, contentDescription = "Mensagens") },
            label = { Text("Mensagens") },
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
