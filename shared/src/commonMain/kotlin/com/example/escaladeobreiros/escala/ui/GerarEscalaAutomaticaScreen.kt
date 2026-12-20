package com.example.escaladeobreiros.escala.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escaladeobreiros.escala.domain.DiaCultoConfig
import com.example.escaladeobreiros.escala.domain.EscalaGeradaPrevia
import com.example.escaladeobreiros.escala.domain.FuncaoConfig
import com.example.escaladeobreiros.escala.domain.RestricaoGenero
import com.example.escaladeobreiros.escala.viewModel.EtapaGeracaoAutomatica
import com.example.escaladeobreiros.escala.viewModel.GerarEscalaAutomaticaUiState
import com.example.escaladeobreiros.escala.viewModel.GerarEscalaAutomaticaViewModel
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.utils.formatarDataParaExibicao
import kotlinx.datetime.DayOfWeek

private val AzulConfiancaBase = Color(0xFF0F1E36)
private val DouradoOrganizacao = Color(0xFFD4AF37)
private val OuroBadgeFundo = Color(0xFFF6ECC9)
private val OuroTextoBadge = Color(0xFF7A5D00)
private val BrancoNeutro = Color(0xFFFFFFFF)
private val CinzaFundoLight = Color(0xFFF7F9FC)
private val CinzaBordaSuave = Color(0xFFE4E9F1)
private val CinzaTextoSecundario = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GerarEscalaAutomaticaScreen(
    user: User?,
    onVoltar: () -> Unit,
    viewModel: GerarEscalaAutomaticaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(user?.igrejaId) {
        user?.igrejaId?.let { igrejaId ->
            viewModel.carregarDados(igrejaId)
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onVoltar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.etapaAtual == EtapaGeracaoAutomatica.CONFIGURACAO) {
                            "Gerar Escala Automática"
                        } else {
                            "Prévia da Escala Gerada"
                        },
                        color = BrancoNeutro,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (uiState.etapaAtual == EtapaGeracaoAutomatica.PREVIA) {
                                viewModel.voltarParaConfiguracao()
                            } else {
                                onVoltar()
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = BrancoNeutro
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulConfiancaBase)
            )
        },
        containerColor = CinzaFundoLight
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isCarregandoDados) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AzulConfiancaBase
                )
            } else {
                when (uiState.etapaAtual) {
                    EtapaGeracaoAutomatica.CONFIGURACAO -> EtapaConfiguracao(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                    EtapaGeracaoAutomatica.PREVIA -> EtapaPrevia(
                        uiState = uiState,
                        user = user,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun EtapaConfiguracao(
    uiState: GerarEscalaAutomaticaUiState,
    viewModel: GerarEscalaAutomaticaViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "1. Período da Escala",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = uiState.dataInicioBr,
                onValueChange = { viewModel.atualizarDataInicio(it) },
                label = { Text("Data Início") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = textFieldColorsParaFundoClaro()
            )
            OutlinedTextField(
                value = uiState.dataFimBr,
                onValueChange = { viewModel.atualizarDataFim(it) },
                label = { Text("Data Fim") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = textFieldColorsParaFundoClaro()
            )
        }

        HorizontalDivider()

        Text(
            text = "2. Dias de Culto",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        uiState.diasCulto.forEach { dia ->
            CardDiaCulto(
                dia = dia,
                onToggle = { viewModel.alternarDiaCulto(dia.diaDaSemana) },
                onAtualizar = { titulo, horario, local, restricao ->
                    viewModel.atualizarDiaCulto(dia.diaDaSemana, titulo, horario, local, restricao)
                }
            )
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "3. Funções e Vagas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )
            TextButton(onClick = { viewModel.adicionarFuncao() }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AzulConfiancaBase)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Adicionar", color = AzulConfiancaBase, fontWeight = FontWeight.Bold)
            }
        }

        uiState.funcoes.forEach { funcao ->
            CardFuncaoConfig(
                funcao = funcao,
                onAtualizar = { nome, qtd, restricao ->
                    viewModel.atualizarFuncao(funcao.id, nome, qtd, restricao)
                },
                onRemover = { viewModel.removerFuncao(funcao.id) }
            )
        }

        HorizontalDivider()

        Text(
            text = "4. Obreiros no Sorteio",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = AzulConfiancaBase
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
            border = BorderStroke(1.dp, CinzaBordaSuave)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Incluir Gestor no sorteio",
                        color = AzulConfiancaBase,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Switch(
                        checked = uiState.incluirGestor,
                        onCheckedChange = { viewModel.alternarIncluirGestor(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AzulConfiancaBase,
                            checkedTrackColor = DouradoOrganizacao
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = { viewModel.marcarTodosObreiros(true) }) {
                        Text("Marcar todos", fontSize = 12.sp, color = AzulConfiancaBase)
                    }
                    TextButton(onClick = { viewModel.marcarTodosObreiros(false) }) {
                        Text("Limpar seleção", fontSize = 12.sp, color = Color.Gray)
                    }
                }

                val elegiveis = uiState.obreirosDaIgreja.filter {
                    uiState.incluirGestor || !it.role.equals("GESTOR", ignoreCase = true)
                }

                if (elegiveis.isEmpty()) {
                    Text(
                        text = "Nenhum obreiro elegível encontrado.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    elegiveis.forEach { obreiro ->
                        val id = obreiro.id ?: return@forEach
                        val selecionado = id in uiState.obreirosSelecionadosIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selecionado,
                                onCheckedChange = { viewModel.alternarObreiroSelecionado(id) },
                                colors = CheckboxDefaults.colors(checkedColor = AzulConfiancaBase)
                            )
                            Text(
                                text = obreiro.name,
                                color = AzulConfiancaBase,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (obreiro.role.equals("GESTOR", ignoreCase = true)) {
                                Text(
                                    text = "GESTOR",
                                    fontSize = 10.sp,
                                    color = DouradoOrganizacao,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        uiState.errorMessage?.let { erro ->
            Text(text = erro, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
        }

        Button(
            onClick = { viewModel.gerarPrevia() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            border = BorderStroke(1.dp, DouradoOrganizacao),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF6ECC9),
                contentColor = Color(0xFF7A5D00)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF7A5D00))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Gerar Prévia da Escala",
                color = Color(0xFF7A5D00),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun CardDiaCulto(
    dia: DiaCultoConfig,
    onToggle: () -> Unit,
    onAtualizar: (String, String, String, RestricaoGenero) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
        border = BorderStroke(1.dp, if (dia.ativo) DouradoOrganizacao else CinzaBordaSuave)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = nomeDiaSemanaPt(dia.diaDaSemana),
                    color = AzulConfiancaBase,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Checkbox(
                    checked = dia.ativo,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = DouradoOrganizacao,
                        checkmarkColor = AzulConfiancaBase
                    )
                )
            }

            if (dia.ativo) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = dia.titulo,
                    onValueChange = { onAtualizar(it, dia.horario, dia.local, dia.restricaoGenero) },
                    label = { Text("Título do Culto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColorsParaFundoClaro()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dia.horario,
                        onValueChange = { onAtualizar(dia.titulo, it, dia.local, dia.restricaoGenero) },
                        label = { Text("Horário") },
                        singleLine = true,
                        modifier = Modifier.weight(0.4f),
                        colors = textFieldColorsParaFundoClaro()
                    )
                    OutlinedTextField(
                        value = dia.local,
                        onValueChange = { onAtualizar(dia.titulo, dia.horario, it, dia.restricaoGenero) },
                        label = { Text("Local") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f),
                        colors = textFieldColorsParaFundoClaro()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SeletorRestricaoGenero(
                    selecionado = dia.restricaoGenero,
                    onSelecionar = { novaRestricao ->
                        onAtualizar(dia.titulo, dia.horario, dia.local, novaRestricao)
                    }
                )
            }
        }
    }
}

@Composable
private fun CardFuncaoConfig(
    funcao: FuncaoConfig,
    onAtualizar: (String, Int, RestricaoGenero) -> Unit,
    onRemover: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
        border = BorderStroke(1.dp, CinzaBordaSuave)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = funcao.nomeFuncao,
                    onValueChange = { onAtualizar(it, funcao.quantidade, funcao.restricaoGenero) },
                    label = { Text("Nome da Função") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = textFieldColorsParaFundoClaro()
                )
                IconButton(
                    onClick = { onAtualizar(funcao.nomeFuncao, funcao.quantidade - 1, funcao.restricaoGenero) },
                    enabled = funcao.quantidade > 1
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Diminuir", tint = AzulConfiancaBase)
                }
                Text(
                    text = "${funcao.quantidade}",
                    fontWeight = FontWeight.Bold,
                    color = AzulConfiancaBase,
                    fontSize = 15.sp
                )
                IconButton(
                    onClick = { onAtualizar(funcao.nomeFuncao, funcao.quantidade + 1, funcao.restricaoGenero) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Aumentar", tint = AzulConfiancaBase)
                }
                IconButton(onClick = onRemover) {
                    Icon(Icons.Default.Delete, contentDescription = "Remover", tint = Color(0xFFC62828))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            SeletorRestricaoGenero(
                selecionado = funcao.restricaoGenero,
                onSelecionar = { novaRestricao ->
                    onAtualizar(funcao.nomeFuncao, funcao.quantidade, novaRestricao)
                }
            )
        }
    }
}

@Composable
private fun SeletorRestricaoGenero(
    selecionado: RestricaoGenero,
    onSelecionar: (RestricaoGenero) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val opcoes = listOf(
            RestricaoGenero.QUALQUER to "Todos",
            RestricaoGenero.MASCULINO to "Homens",
            RestricaoGenero.FEMININO to "Mulheres"
        )
        opcoes.forEach { (valor, label) ->
            FilterChip(
                selected = selecionado == valor,
                onClick = { onSelecionar(valor) },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = OuroBadgeFundo,
                    selectedLabelColor = AzulConfiancaBase,
                    labelColor = CinzaTextoSecundario
                )
            )
        }
    }
}

@Composable
private fun EtapaPrevia(
    uiState: GerarEscalaAutomaticaUiState,
    user: User?,
    viewModel: GerarEscalaAutomaticaViewModel
) {
    val elegiveis = uiState.obreirosDaIgreja.filter {
        uiState.incluirGestor || !it.role.equals("GESTOR", ignoreCase = true)
    }

    val totalConflitos = uiState.escalasPrevia.count { it.possuiConflitoDataHorario }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (totalConflitos > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = OuroBadgeFundo),
                border = BorderStroke(1.dp, DouradoOrganizacao)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = OuroTextoBadge)
                    Text(
                        text = "${totalConflitoTexto(totalConflitos)} — verifique os cultos marcados abaixo antes de publicar.",
                        fontSize = 13.sp,
                        color = AzulConfiancaBase,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (uiState.resumoDistribuicao.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
                border = BorderStroke(1.dp, CinzaBordaSuave)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Resumo de Distribuição (${uiState.escalasPrevia.size} cultos)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulConfiancaBase
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    uiState.resumoDistribuicao.entries.forEach { (nome, qtd) ->
                        Text(
                            text = "• $nome: ${qtd}x",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { viewModel.sortearNovamente() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = AzulConfiancaBase)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Sortear Novamente", color = AzulConfiancaBase, fontWeight = FontWeight.Bold)
        }

        uiState.escalasPrevia.forEachIndexed { escalaIndex, escala ->
            CardEscalaPrevia(
                escala = escala,
                obreirosDisponiveis = elegiveis,
                onRemoverCulto = { viewModel.removerCultoDaPrevia(escalaIndex) },
                onTrocarObreiro = { itemIndex, novoObreiro ->
                    viewModel.trocarObreiroNaPrevia(escalaIndex, itemIndex, novoObreiro)
                }
            )
        }

        uiState.errorMessage?.let { erro ->
            Text(text = erro, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
        }

        Button(
            onClick = {
                user?.igrejaId?.let { id ->
                    viewModel.publicarEscalas(id)
                }
            },
            enabled = !uiState.isPublicando && uiState.escalasPrevia.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            border = BorderStroke(1.dp, DouradoOrganizacao),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF6ECC9),
                contentColor = Color(0xFF7A5D00)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (uiState.isPublicando) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFF7A5D00))
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF7A5D00))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Publicar ${uiState.escalasPrevia.size} Escalas",
                    color = Color(0xFF7A5D00),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardEscalaPrevia(
    escala: EscalaGeradaPrevia,
    obreirosDisponiveis: List<User>,
    onRemoverCulto: () -> Unit,
    onTrocarObreiro: (Int, User?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoNeutro),
        border = BorderStroke(1.dp, if (escala.possuiConflitoDataHorario) DouradoOrganizacao else CinzaBordaSuave)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = OuroBadgeFundo,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${formatarDataParaExibicao(escala.dataIso)} às ${escala.horario}",
                            color = AzulConfiancaBase,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${escala.titulo} • ${escala.local}",
                        color = AzulConfiancaBase,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
                IconButton(onClick = onRemoverCulto) {
                    Icon(Icons.Default.Delete, contentDescription = "Remover culto", tint = Color(0xFFC62828))
                }
            }

            if (escala.possuiConflitoDataHorario) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = OuroTextoBadge,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Já existe uma escala salva nesta data e horário.",
                        color = OuroTextoBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CinzaBordaSuave)
            Spacer(modifier = Modifier.height(8.dp))

            escala.itens.forEachIndexed { itemIndex, item ->
                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = item.obreiro?.name ?: "Sem obreiro disponível",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(item.nomeFuncao) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = textFieldColorsParaFundoClaro()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Deixar em aberto") },
                            onClick = {
                                expanded = false
                                onTrocarObreiro(itemIndex, null)
                            }
                        )
                        obreirosDisponiveis.forEach { obreiro ->
                            DropdownMenuItem(
                                text = { Text(obreiro.name) },
                                onClick = {
                                    expanded = false
                                    onTrocarObreiro(itemIndex, obreiro)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun totalConflitoTexto(total: Int): String =
    if (total == 1) "1 culto coincide com escala já existente"
    else "$total cultos coincidem com escalas já existentes"

private fun nomeDiaSemanaPt(dia: DayOfWeek): String = when (dia) {
    DayOfWeek.SUNDAY -> "Domingo"
    DayOfWeek.MONDAY -> "Segunda-feira"
    DayOfWeek.TUESDAY -> "Terça-feira"
    DayOfWeek.WEDNESDAY -> "Quarta-feira"
    DayOfWeek.THURSDAY -> "Quinta-feira"
    DayOfWeek.FRIDAY -> "Sexta-feira"
    DayOfWeek.SATURDAY -> "Sábado"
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

@Composable
private fun textFieldCustomColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = DouradoOrganizacao,
    unfocusedIndicatorColor = Color.Gray,
    focusedLabelColor = DouradoOrganizacao,
    unfocusedLabelColor = Color.LightGray,
    focusedTextColor = BrancoNeutro,
    unfocusedTextColor = BrancoNeutro,
    cursorColor = DouradoOrganizacao
)
