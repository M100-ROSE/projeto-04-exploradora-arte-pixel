package com.example.pixelapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pixelapp.model.Tela
import com.example.pixelapp.ui.EditorViewModel
import com.example.pixelapp.ui.PixelViewModel
import com.example.pixelapp.ui.screens.DetalheScreen
import com.example.pixelapp.ui.screens.EditorScreen
import com.example.pixelapp.ui.screens.GaleriaScreen
import com.example.pixelapp.ui.theme.PixelAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PixelAppTheme {
                PixelApp()
            }
        }
    }
}

private const val ROTA_GALERIA = "galeria"
private const val ROTA_EDITOR = "editor"

private fun rotaDe(tela: Tela): String = when (tela) {
    Tela.Galeria -> ROTA_GALERIA
    Tela.Editor -> ROTA_EDITOR
    is Tela.Detalhe -> "detalhe:${tela.arteId}"
}

private fun telaDe(rota: String): Tela = when {
    rota == ROTA_EDITOR -> Tela.Editor
    rota.startsWith("detalhe:") ->
        rota.removePrefix("detalhe:").toIntOrNull()?.let { Tela.Detalhe(it) } ?: Tela.Galeria
    else -> Tela.Galeria
}

/**
 * Navegação simples por estado (Galeria -> Editor | Detalhe), persistida em rememberSaveable.
 * Evita dependência de navigation-compose mantendo o back do sistema funcionando via BackHandler.
 */
@Composable
fun PixelApp(
    pixelVm: PixelViewModel = viewModel(),
    editorVm: EditorViewModel = viewModel(),
) {
    var rota by rememberSaveable { mutableStateOf(ROTA_GALERIA) }
    var salvando by remember { mutableStateOf(false) }
    val tela = telaDe(rota)
    val navegar: (Tela) -> Unit = { destino -> rota = rotaDe(destino) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (tela) {
            Tela.Galeria -> GaleriaScreen(
                state = pixelVm.galeria,
                artesVisiveis = pixelVm.artesVisiveis(),
                destaques = pixelVm.destaques(),
                avisoMock = pixelVm.avisoMock,
                onAtualizarFiltro = pixelVm::atualizarFiltro,
                onAtualizarOrdenacao = pixelVm::atualizarOrdenacao,
                onRecarregar = pixelVm::carregarGaleria,
                onNovaArte = { navegar(Tela.Editor) },
                onAbrirArte = { id -> navegar(Tela.Detalhe(id)) },
            )

            Tela.Editor -> {
                BackHandler { navegar(Tela.Galeria) }
                EditorScreen(
                    vm = editorVm,
                    avisoMock = if (pixelVm.galeria.usandoMock) pixelVm.avisoMock else null,
                    salvando = salvando,
                    onVoltar = { navegar(Tela.Galeria) },
                    onSalvar = { titulo ->
                        if (!salvando) {
                            salvando = true
                            val dataUrl = editorVm.gerarDataUrl()
                            pixelVm.salvarArte(
                                titulo = titulo,
                                dataUrl = dataUrl,
                                largura = editorVm.tamanho,
                                altura = editorVm.tamanho,
                            ) { criada ->
                                salvando = false
                                navegar(Tela.Detalhe(criada.id))
                            }
                        }
                    },
                )
            }

            is Tela.Detalhe -> {
                val id = tela.arteId
                BackHandler { navegar(Tela.Galeria) }
                LaunchedEffect(id) { pixelVm.carregarDetalhe(id) }
                DetalheScreen(
                    state = pixelVm.detalhe,
                    avisoMock = pixelVm.avisoMock,
                    onVoltar = { navegar(Tela.Galeria) },
                    onRecarregar = { pixelVm.carregarDetalhe(id, forcar = true) },
                    onCurtir = pixelVm::curtir,
                    onComentar = pixelVm::comentar,
                    onLimparMensagem = pixelVm::limparMensagem,
                )
            }
        }
    }
}
