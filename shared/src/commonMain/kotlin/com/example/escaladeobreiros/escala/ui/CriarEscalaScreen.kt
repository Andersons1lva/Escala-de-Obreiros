package com.example.escaladeobreiros.escala.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.viewModel.CriarEscalaViewModel
import com.example.escaladeobreiros.home.viewModel.EscalaCompletaUi
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.utils.converterDataBrParaIso
import com.example.escaladeobreiros.utils.formatarDataParaExibicao
import com.example.escaladeobreiros.utils.obterDataHojeFormatadaBr

private val AzulConfiancaBase = Color(0xFF0F1E36)
private val DouradoOrganizacao = Color(0xFFD4AF37)
private val BrancoNeutro = Color(0xFFFFFFFF)
private val CinzaFundoLight = Color(0xFFF7F9FC)
private val CinzaBordaSuave = Color(0xFFE4E9F1)
private val CinzaTextoSecundario = Color(0xFF64748B)

private data class ItemFuncaoLocal(
    val localId: Int,
    val nomeFuncao: String = "",
    val obreiroSelecionado: User? = null,
    val usuarioIdOriginal: String? = null,
    val statusPresencaOriginal: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CriarEscalaScreen(
    user: User?,
    onVoltar: () -> Unit,
    escalaParaEditar: EscalaCompletaUi? = null,
    viewModel: CriarEscalaViewModel = viewModel()
) {
    val isModoEdicao = escalaParaEditar != null
    val escalaKey = escalaParaEditar?.escalaData?.id

    var dataTexto by remember(escalaKey) {
        mutableStateOf(
            escalaParaEditar?.escalaData?.data?.let { formatarDataParaExibicao(it) }
                ?: obterDataHojeFormatadaBr()
        )
    }
    var horario by remember(escalaKey) {
        mutableStateOf(escalaParaEditar?.escalaData?.horario ?: "19:00")
    }
    var titulo by remember(escalaKey) {
        mutableStateOf(escalaParaEditar?.escalaData?.titulo ?: "")
    }
    var local by remember(escalaKey) {
        mutableStateOf(escalaParaEditar?.escalaData?.local ?: "Templo Principal")
    }

    var proximoLocalId by remember(escalaKey) {
        mutableStateOf(escalaParaEditar?.itensComObreiros?.size ?: 0)
    }

    // Lista dinâmica de funções a serem adicionadas ou editadas nessa escala
    val listaFuncoes = remember(escalaKey) {
        mutableStateListOf<ItemFuncaoLocal>().apply {
            escalaParaEditar?.itensComObreiros?.forEachIndexed { index, (item, obreiro) ->
                add(
                    ItemFuncaoLocal(
                        localId = index,
                        nomeFuncao = item.nomeFuncao,
                        obreiroSelecionado = obreiro,
                        usuarioIdOriginal = item.usuarioId,
                        statusPresencaOriginal = item.statusPresenca
                    )
                )
            }
        }
    }

    val uiState by viewModel.uiState.collectAsState()

    // Carrega a lista de obreiros da igreja ao abrir a tela
    LaunchedEffect(user?.igrejaId) {
        user?.igrejaId?.let { id ->
            viewModel.carregarObreiros(id)
        }
    }

    // Se salvou com sucesso, volta para a tela anterior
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
                        if (isModoEdicao) "Editar Escala" else "Nova Escala",
                        color = BrancoNeutro,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            Icons.Default.ArrowBack,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Informações do Culto / Evento",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulConfiancaBase
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo Data
            OutlinedTextField(
                value = dataTexto,
                onValueChange = { dataTexto = it },
                label = { Text("Data (DD/MM/YYYY)") },
                placeholder = { Text("Ex: 15/11/2026") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColorsParaFundoClaro()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo Horário
            OutlinedTextField(
                value = horario,
                onValueChange = { horario = it },
                label = { Text("Horário") },
                placeholder = { Text("Ex: 19:00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColorsParaFundoClaro()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo Título
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Nome da Programação / Culto") },
                placeholder = { Text("Ex: Culto de Louvor e Adoração") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColorsParaFundoClaro()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo Local
            OutlinedTextField(
                value = local,
                onValueChange = { local = it },
                label = { Text("Local") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColorsParaFundoClaro()
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Seção de Adicionar Funções
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Designação de Obreiros",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulConfiancaBase
                )

                TextButton(onClick = {
                    listaFuncoes.add(ItemFuncaoLocal(localId = proximoLocalId))
                    proximoLocalId += 1
                }) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = DouradoOrganizacao)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Adicionar Função",
                        color = AzulConfiancaBase,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Lista de itens de funções adicionados
            listaFuncoes.forEachIndexed { index, item ->
                key(item.localId) {
                    CardItemFuncaoForm(
                        item = item,
                        obreirosDisponiveis = uiState.obreirosDaIgreja,
                        onRemover = { listaFuncoes.removeAt(index) },
                        onAtualizar = { nomeFuncao, obreiro ->
                            listaFuncoes[index] = item.copy(
                                nomeFuncao = nomeFuncao,
                                obreiroSelecionado = obreiro
                            )
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Exibe mensagem de erro se houver
            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Botão de Salvar
            Button(
                onClick = {
                    val itensData = listaFuncoes.map {
                        val obreiroId = it.obreiroSelecionado?.id
                        val userId = user?.id
                        val statusPresenca = when {
                            isModoEdicao &&
                                obreiroId != null &&
                                obreiroId == it.usuarioIdOriginal &&
                                !it.statusPresencaOriginal.isNullOrBlank() -> it.statusPresencaOriginal
                            obreiroId != null && userId != null && obreiroId == userId -> "CONFIRMADO"
                            else -> "PENDENTE"
                        }
                        ItemEscalaData(
                            nomeFuncao = it.nomeFuncao,
                            usuarioId = obreiroId,
                            statusPresenca = statusPresenca
                        )
                    }

                    val dataIso = converterDataBrParaIso(dataTexto)
                    val escalaIdEdicao = escalaParaEditar?.escalaData?.id

                    if (isModoEdicao && !escalaIdEdicao.isNullOrBlank()) {
                        viewModel.atualizarEscala(
                            escalaId = escalaIdEdicao,
                            dataIso = dataIso,
                            horario = horario,
                            titulo = titulo,
                            local = local,
                            igrejaId = user?.igrejaId ?: "",
                            itensDaEscala = itensData,
                            escalaOriginal = escalaParaEditar.escalaData,
                            itensOriginais = escalaParaEditar.itensComObreiros.map { it.first }
                        )
                    } else {
                        viewModel.salvarEscala(
                            dataIso = dataIso,
                            horario = horario,
                            titulo = titulo,
                            local = local,
                            igrejaId = user?.igrejaId ?: "",
                            itensDaEscala = itensData
                        )
                    }
                },
                enabled = !uiState.isSalvando,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                border = BorderStroke(1.dp, DouradoOrganizacao),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF6ECC9),
                    contentColor = Color(0xFF7A5D00)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isSalvando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFF7A5D00)
                    )
                } else {
                    Text(
                        if (isModoEdicao) "Salvar Alterações" else "Salvar e Publicar Escala",
                        color = Color(0xFF7A5D00),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardItemFuncaoForm(
    item: ItemFuncaoLocal,
    obreirosDisponiveis: List<User>,
    onRemover: () -> Unit,
    onAtualizar: (String, User?) -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Text("Função & Obreiro", color = AzulConfiancaBase, fontWeight = FontWeight.Bold)
                IconButton(onClick = onRemover) {
                    Icon(Icons.Default.Delete, contentDescription = "Remover", tint = Color(0xFFC62828))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nome da Função
            OutlinedTextField(
                value = item.nomeFuncao,
                onValueChange = {
                    onAtualizar(it, item.obreiroSelecionado)
                },
                label = { Text("Nome da Função (ex: Oferta, Água)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColorsParaFundoClaro()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Seletor de Obreiro (Exibição)
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = item.obreiroSelecionado?.name ?: "Selecionar Obreiro...",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Obreiro Escalado") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = textFieldColorsParaFundoClaro()
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier
                        .background(Color.White)
                        .heightIn(max = 260.dp)
                ) {
                    obreirosDisponiveis.forEach { obreiro ->
                        DropdownMenuItem(
                            text = { Text(obreiro.name, color = AzulConfiancaBase) },
                            onClick = {
                                dropdownExpanded = false
                                onAtualizar(item.nomeFuncao, obreiro)
                            }
                        )
                    }
                }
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


