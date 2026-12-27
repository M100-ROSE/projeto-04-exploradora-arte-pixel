package com.example.pixelapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pixelapp.ui.EditorViewModel
import com.example.pixelapp.ui.Ferramenta
import com.example.pixelapp.ui.components.AvisoMock
import com.example.pixelapp.ui.components.xadrez
import kotlin.math.floor
import kotlin.math.min

/**
 * Editor de pixel art: canvas de 8 a 64 px, paleta editável, lápis/borracha/balde,
 * grade opcional, desfazer, pré-visualização e publicação (POST /api/artes via ViewModel pai).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    vm: EditorViewModel,
    avisoMock: String?,
    salvando: Boolean,
    onVoltar: () -> Unit,
    onSalvar: (titulo: String) -> Unit,
) {
    var mostrarDialogoSalvar by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Editor de pixel", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Canvas ${vm.tamanho}×${vm.tamanho} px",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar para a galeria")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.desfazer() }, enabled = vm.podeDesfazer) {
                        Icon(Icons.Default.Undo, contentDescription = "Desfazer última alteração")
                    }
                    IconButton(onClick = { mostrarDialogoSalvar = true }) {
                        Icon(Icons.Default.Save, contentDescription = "Salvar arte")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val telaLarga = maxWidth >= 840.dp
            if (telaLarga) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (avisoMock != null) {
                            AvisoMock(avisoMock)
                        }
                        PainelCanvas(vm = vm)
                        Text(
                            text = "Arraste o dedo para pintar. O traço termina ao soltar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .width(360.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp),
                    ) {
                        PainelFerramentas(vm = vm, onSalvar = { mostrarDialogoSalvar = true })
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (avisoMock != null) {
                        AvisoMock(avisoMock)
                    }
                    PainelCanvas(vm = vm)
                    PainelFerramentas(vm = vm, onSalvar = { mostrarDialogoSalvar = true })
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    if (mostrarDialogoSalvar) {
        var titulo by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { if (!salvando) mostrarDialogoSalvar = false },
            title = { Text("Salvar arte") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Dê um nome para sua arte de ${vm.tamanho}×${vm.tamanho} px. Ela será publicada na galeria.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it.take(60) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Título") },
                        placeholder = { Text("Ex.: Cogumelo da Aurora") },
                        singleLine = true,
                        enabled = !salvando,
                        shape = RoundedCornerShape(12.dp),
                    )
                    if (avisoMock != null) {
                        AvisoMock(avisoMock)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onSalvar(titulo) },
                    enabled = !salvando,
                ) {
                    if (salvando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Salvando...")
                    } else {
                        Text("Publicar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoSalvar = false },
                    enabled = !salvando,
                ) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (vm.previewVisivel) {
        AlertDialog(
            onDismissRequest = { vm.fecharPreview() },
            title = { Text("Pré-visualização") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CanvasPixels(
                        pixels = vm.pixels,
                        tamanho = vm.tamanho,
                        versao = vm.versao,
                        mostrarGrade = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        descricao = "Pré-visualização da arte ${vm.tamanho} por ${vm.tamanho} pixels sem grade",
                    )
                    Text(
                        text = "${vm.tamanho}×${vm.tamanho} px · exportada como PNG ${vm.tamanho}×${vm.tamanho} com fundo transparente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.fecharPreview() }) {
                    Text("Fechar")
                }
            },
        )
    }
}

@Composable
private fun PainelCanvas(vm: EditorViewModel, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        CanvasPixels(
            pixels = vm.pixels,
            tamanho = vm.tamanho,
            versao = vm.versao,
            mostrarGrade = vm.mostrarGrade,
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(vm.tamanho) {
                    val n = vm.tamanho
                    fun pintarEm(posicao: Offset) {
                        val lado = min(size.width, size.height).toFloat()
                        if (lado <= 0f) return
                        val celula = lado / n
                        val ox = (size.width - lado) / 2f
                        val oy = (size.height - lado) / 2f
                        val x = floor((posicao.x - ox) / celula).toInt()
                        val y = floor((posicao.y - oy) / celula).toInt()
                        if (x in 0 until n && y in 0 until n) {
                            vm.aplicarEm(x, y)
                        }
                    }
                    detectDragGestures(
                        onDragStart = { posicao -> pintarEm(posicao) },
                        onDrag = { change, _ ->
                            change.consume()
                            pintarEm(change.position)
                        },
                        onDragEnd = { vm.finalizarTraco() },
                        onDragCancel = { vm.finalizarTraco() },
                    )
                }
                .pointerInput(vm.tamanho) {
                    val n = vm.tamanho
                    detectTapGestures { posicao ->
                        val lado = min(size.width, size.height).toFloat()
                        if (lado > 0f) {
                            val celula = lado / n
                            val ox = (size.width - lado) / 2f
                            val oy = (size.height - lado) / 2f
                            val x = floor((posicao.x - ox) / celula).toInt()
                            val y = floor((posicao.y - oy) / celula).toInt()
                            if (x in 0 until n && y in 0 until n) {
                                vm.aplicarEm(x, y)
                                vm.finalizarTraco()
                            }
                        }
                    }
                },
            descricao = "Canvas de pixel art ${vm.tamanho} por ${vm.tamanho}. Toque ou arraste para pintar com a ferramenta ${vm.ferramenta.rotulo}.",
        )
    }
}

@Composable
private fun CanvasPixels(
    pixels: IntArray,
    tamanho: Int,
    versao: Int,
    mostrarGrade: Boolean,
    descricao: String,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .xadrez(if (tamanho <= 16) 10.dp else 6.dp)
            .semantics { contentDescription = descricao },
    ) {
        // A leitura de `versao` aqui dentro garante o redesenho a cada alteração dos pixels.
        if (versao < 0) return@Canvas
        val n = tamanho
        val lado = size.minDimension
        val celula = lado / n
        val ox = (size.width - lado) / 2f
        val oy = (size.height - lado) / 2f

        for (y in 0 until n) {
            for (x in 0 until n) {
                val cor = pixels[y * n + x]
                if ((cor ushr 24) != 0) {
                    drawRect(
                        color = Color(cor),
                        topLeft = Offset(ox + x * celula, oy + y * celula),
                        size = Size(celula + 0.5f, celula + 0.5f),
                    )
                }
            }
        }

        if (mostrarGrade && celula >= 5.dp.toPx()) {
            val linhaFina = Color(0x55261E3A)
            val linhaGrossa = Color(0xAA261E3A)
            val fina = 1.dp.toPx()
            val grossa = 2.dp.toPx()
            for (i in 0..n) {
                val p = i * celula
                val cor = if (i % 4 == 0) linhaGrossa else linhaFina
                val espessura = if (i % 4 == 0) grossa else fina
                drawLine(cor, Offset(ox + p, oy), Offset(ox + p, oy + lado), espessura)
                drawLine(cor, Offset(ox, oy + p), Offset(ox + lado, oy + p), espessura)
            }
        }
    }
}

@Composable
private fun PainelFerramentas(vm: EditorViewModel, onSalvar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // ---------------- Ferramentas ----------------
        Secao(titulo = "Ferramenta") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Ferramenta.values().forEach { ferramenta ->
                    FilterChip(
                        selected = vm.ferramenta == ferramenta,
                        onClick = { vm.selecionarFerramenta(ferramenta) },
                        label = { Text(ferramenta.rotulo) },
                    )
                }
            }
            Text(
                text = when (vm.ferramenta) {
                    Ferramenta.LAPIS -> "Pinta a célula com a cor selecionada."
                    Ferramenta.BORRACHA -> "Deixa a célula transparente."
                    Ferramenta.BALDE -> "Preenche a região contínua da mesma cor."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // ---------------- Paleta ----------------
        Secao(titulo = "Paleta de cores") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(vm.corAtual))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Cor atual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = corParaHex(vm.corAtual),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.paleta.chunked(6).forEach { linha ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        linha.forEach { cor ->
                            AmostraCor(
                                cor = cor,
                                selecionada = cor == vm.corAtual,
                                onClick = { vm.selecionarCor(cor) },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${vm.paleta.size} cores · toque para escolher",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { vm.removerCor(vm.corAtual) },
                    enabled = vm.paleta.size > 2 && vm.paleta.contains(vm.corAtual),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remover cor")
                }
            }

            var hexInput by rememberSaveable { mutableStateOf("#") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { texto ->
                        hexInput = texto.take(7)
                        if (vm.erroPaleta != null) vm.limparErroPaleta()
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("Nova cor (#RRGGBB)") },
                    placeholder = { Text("#FF8800") },
                    isError = vm.erroPaleta != null,
                    supportingText = {
                        if (vm.erroPaleta != null) {
                            Text(vm.erroPaleta ?: "")
                        }
                    },
                    trailingIcon = {
                        if (hexInput.isNotEmpty()) {
                            IconButton(onClick = { hexInput = "#" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpar campo de cor")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                )
                FilledTonalButton(
                    onClick = {
                        if (vm.adicionarCor(hexInput)) {
                            hexInput = "#"
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Adicionar")
                }
            }
        }

        // ---------------- Canvas ----------------
        Secao(titulo = "Tamanho do canvas") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (opcao in EditorViewModel.TAMANHOS) {
                    FilterChip(
                        selected = vm.tamanho == opcao,
                        onClick = { vm.alterarTamanho(opcao) },
                        label = { Text("${opcao}px") },
                    )
                }
            }
            Text(
                text = "Trocar o tamanho cria um canvas novo em branco (limpa o desenho atual).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = vm.mostrarGrade,
                    onClick = { vm.alternarGrade() },
                    label = { Text("Grade") },
                    leadingIcon = {
                        Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                )
                FilledTonalButton(onClick = { vm.abrirPreview() }) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pré-visualizar")
                }
                TextButton(
                    onClick = { vm.limparTudo() },
                    enabled = vm.pixels.any { it != 0 },
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Limpar")
                }
            }
        }

        Button(
            onClick = onSalvar,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Salvar arte", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Secao(titulo: String, conteudo: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            conteudo()
        }
    }
}

@Composable
private fun AmostraCor(cor: Int, selecionada: Boolean, onClick: () -> Unit) {
    val hex = corParaHex(cor)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(cor))
            .border(
                width = if (selecionada) 3.dp else 1.dp,
                color = if (selecionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Cor $hex"
                role = Role.RadioButton
                selected = selecionada
            },
    )
}

private fun corParaHex(argb: Int): String =
    "#" + Integer.toHexString(argb and 0xFFFFFF).uppercase().padStart(6, '0')
