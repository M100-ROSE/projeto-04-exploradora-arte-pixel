package com.example.pixelapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pixelapp.data.ApiClient
import com.example.pixelapp.data.ArtRepository
import com.example.pixelapp.model.Arte
import com.example.pixelapp.model.Comentario
import com.example.pixelapp.model.Ordenacao
import kotlinx.coroutines.launch

data class GaleriaUiState(
    val artes: List<Arte> = emptyList(),
    val carregando: Boolean = false,
    val atualizando: Boolean = false,
    val erro: String? = null,
    val filtro: String = "",
    val ordenacao: Ordenacao = Ordenacao.RECENTES,
    val usandoMock: Boolean = false,
)

data class DetalheUiState(
    val arte: Arte? = null,
    val comentarios: List<Comentario> = emptyList(),
    val carregando: Boolean = false,
    val erro: String? = null,
    val enviandoComentario: Boolean = false,
    val curtindo: Boolean = false,
    val usandoMock: Boolean = false,
    val mensagem: String? = null,
)

class PixelViewModel : ViewModel() {

    var galeria by mutableStateOf(GaleriaUiState())
        private set

    var detalhe by mutableStateOf(DetalheUiState())
        private set

    private val repositorio = ArtRepository

    val avisoMock: String
        get() = "API indisponível em ${ApiClient.baseUrl}. Exibindo dados de demonstração locais — novas artes, curtidas e comentários ficam só neste dispositivo."

    init {
        carregarGaleria()
    }

    fun carregarGaleria() {
        viewModelScope.launch {
            galeria = galeria.copy(
                carregando = galeria.artes.isEmpty(),
                atualizando = galeria.artes.isNotEmpty(),
                erro = null,
            )
            try {
                val lista = repositorio.listarArtes()
                galeria = galeria.copy(
                    artes = lista,
                    carregando = false,
                    atualizando = false,
                    erro = null,
                    usandoMock = repositorio.usandoMock.value,
                )
            } catch (e: Exception) {
                galeria = galeria.copy(
                    carregando = false,
                    atualizando = false,
                    erro = "Não foi possível carregar a galeria: ${e.message ?: "erro inesperado"}",
                )
            }
        }
    }

    fun atualizarFiltro(texto: String) {
        galeria = galeria.copy(filtro = texto)
    }

    fun atualizarOrdenacao(ordenacao: Ordenacao) {
        galeria = galeria.copy(ordenacao = ordenacao)
    }

    /** Aplica filtro (título/autor) e ordenação sobre a lista carregada. */
    fun artesVisiveis(): List<Arte> {
        val filtro = galeria.filtro.trim()
        val filtradas = if (filtro.isEmpty()) {
            galeria.artes
        } else {
            galeria.artes.filter {
                it.titulo.contains(filtro, ignoreCase = true) || it.autor.contains(filtro, ignoreCase = true)
            }
        }
        return when (galeria.ordenacao) {
            Ordenacao.RECENTES -> filtradas.sortedByDescending { it.id }
            Ordenacao.CURTIDAS -> filtradas.sortedWith(compareByDescending<Arte> { it.curtidas }.thenByDescending { it.id })
            Ordenacao.ALFABETICA -> filtradas.sortedBy { it.titulo.lowercase() }
        }
    }

    /** Top 3 artes por curtidas. */
    fun destaques(): List<Arte> =
        galeria.artes.sortedWith(compareByDescending<Arte> { it.curtidas }.thenByDescending { it.id }).take(3)

    fun carregarDetalhe(id: Int, forcar: Boolean = false) {
        if (!forcar && detalhe.arte?.id == id && detalhe.erro == null && !detalhe.carregando) return
        viewModelScope.launch {
            val jaCarregada = detalhe.arte?.takeIf { it.id == id }
            detalhe = DetalheUiState(arte = jaCarregada, carregando = true)
            try {
                val resultado = repositorio.detalhe(id)
                detalhe = if (resultado == null) {
                    DetalheUiState(
                        erro = "Arte não encontrada. Ela pode ter sido removida da API.",
                        usandoMock = repositorio.usandoMock.value,
                    )
                } else {
                    DetalheUiState(
                        arte = resultado.first,
                        comentarios = resultado.second,
                        usandoMock = repositorio.usandoMock.value,
                    )
                }
            } catch (e: Exception) {
                detalhe = DetalheUiState(
                    arte = jaCarregada,
                    erro = "Falha ao carregar a arte: ${e.message ?: "erro inesperado"}",
                    usandoMock = repositorio.usandoMock.value,
                )
            }
        }
    }

    fun curtir() {
        val arte = detalhe.arte ?: return
        if (detalhe.curtindo) return
        viewModelScope.launch {
            detalhe = detalhe.copy(curtindo = true, erro = null)
            val atualizada = repositorio.curtir(arte.id)
            if (atualizada != null) {
                detalhe = detalhe.copy(
                    arte = atualizada,
                    curtindo = false,
                    usandoMock = repositorio.usandoMock.value,
                )
                galeria = galeria.copy(
                    artes = galeria.artes.map { if (it.id == atualizada.id) atualizada else it },
                    usandoMock = repositorio.usandoMock.value,
                )
            } else {
                detalhe = detalhe.copy(curtindo = false, erro = "Não foi possível registrar a curtida. Tente novamente.")
            }
        }
    }

    fun comentar(autor: String, texto: String) {
        val arte = detalhe.arte ?: return
        val limpo = texto.trim()
        if (limpo.isEmpty() || detalhe.enviandoComentario) return
        viewModelScope.launch {
            detalhe = detalhe.copy(enviandoComentario = true, erro = null)
            val comentario = repositorio.comentar(arte.id, autor.trim().ifBlank { "Anônimo" }, limpo)
            if (comentario != null) {
                val arteAtual = detalhe.arte
                val novaArte = arteAtual?.copy(comentarios = (arteAtual.comentarios) + 1)
                detalhe = detalhe.copy(
                    arte = novaArte,
                    comentarios = detalhe.comentarios + comentario,
                    enviandoComentario = false,
                    usandoMock = repositorio.usandoMock.value,
                    mensagem = if (repositorio.usandoMock.value) {
                        "Comentário salvo localmente (modo demonstração)."
                    } else {
                        "Comentário publicado!"
                    },
                )
                if (novaArte != null) {
                    galeria = galeria.copy(
                        artes = galeria.artes.map { if (it.id == novaArte.id) novaArte else it },
                        usandoMock = repositorio.usandoMock.value,
                    )
                }
            } else {
                detalhe = detalhe.copy(
                    enviandoComentario = false,
                    erro = "Não foi possível enviar o comentário. Tente novamente.",
                )
            }
        }
    }

    fun limparMensagem() {
        detalhe = detalhe.copy(mensagem = null)
    }

    /** Salva uma arte criada no editor e devolve a arte persistida (API ou mock). */
    fun salvarArte(titulo: String, dataUrl: String, largura: Int, altura: Int, aoConcluir: (Arte) -> Unit) {
        viewModelScope.launch {
            val tituloFinal = titulo.trim().ifBlank { "Arte sem título" }
            val criada = repositorio.salvar(tituloFinal, dataUrl, largura, altura)
            galeria = galeria.copy(
                artes = listOf(criada) + galeria.artes.filter { it.id != criada.id },
                erro = null,
                usandoMock = repositorio.usandoMock.value,
            )
            aoConcluir(criada)
        }
    }

    /** Lê o aviso atual do repositório (após qualquer operação). */
    fun usandoMockAgora(): Boolean = repositorio.usandoMock.value
}
