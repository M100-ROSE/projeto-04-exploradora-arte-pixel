package com.example.pixelapp.ui

import android.graphics.Bitmap
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.io.ByteArrayOutputStream

enum class Ferramenta(val rotulo: String) {
    LAPIS("Lápis"),
    BORRACHA("Borracha"),
    BALDE("Balde"),
}

/**
 * Estado do editor de pixel art.
 *
 * `pixels` é um IntArray (ARGB; 0 = transparente) mutado no lugar durante um traço.
 * Como o array mantém a mesma referência, `versao` é incrementada a cada alteração e é
 * usada como chave de recomposição/redesenho pelos componentes.
 */
class EditorViewModel : ViewModel() {

    companion object {
        val TAMANHOS = listOf(8, 12, 16, 24, 32, 48, 64)
        val PALETA_PADRAO = listOf(
            0xFF1E1B2E.toInt(), 0xFFFFFFFF.toInt(), 0xFFEF4444.toInt(), 0xFFF97316.toInt(),
            0xFFFACC15.toInt(), 0xFF22C55E.toInt(), 0xFF14B8A6.toInt(), 0xFF3B82F6.toInt(),
            0xFF8B5CF6.toInt(), 0xFFEC4899.toInt(), 0xFF92400E.toInt(), 0xFF9CA3AF.toInt(),
        )
    }

    var tamanho by mutableIntStateOf(16)
        private set

    var pixels by mutableStateOf(IntArray(16 * 16))
        private set

    var versao by mutableIntStateOf(0)
        private set

    var ferramenta by mutableStateOf(Ferramenta.LAPIS)
        private set

    var corAtual by mutableIntStateOf(PALETA_PADRAO[8])
        private set

    var paleta by mutableStateOf(PALETA_PADRAO)
        private set

    var mostrarGrade by mutableStateOf(true)
        private set

    var previewVisivel by mutableStateOf(false)
        private set

    var erroPaleta by mutableStateOf<String?>(null)
        private set

    var podeDesfazer by mutableStateOf(false)
        private set

    private val historico = ArrayDeque<IntArray>()
    private var snapshotAtual: IntArray? = null
    private var ultimaCelula = -1

    fun alterarTamanho(novo: Int) {
        if (novo == tamanho || novo !in TAMANHOS) return
        tamanho = novo
        pixels = IntArray(novo * novo)
        historico.clear()
        snapshotAtual = null
        ultimaCelula = -1
        podeDesfazer = false
        versao++
    }

    fun selecionarFerramenta(nova: Ferramenta) {
        ferramenta = nova
    }

    fun selecionarCor(cor: Int) {
        corAtual = cor
        erroPaleta = null
    }

    fun alternarGrade() {
        mostrarGrade = !mostrarGrade
    }

    fun abrirPreview() {
        previewVisivel = true
    }

    fun fecharPreview() {
        previewVisivel = false
    }

    fun limparErroPaleta() {
        erroPaleta = null
    }

    /** Adiciona uma cor hex `#RRGGBB` à paleta. Retorna true se adicionou. */
    fun adicionarCor(hex: String): Boolean {
        val normalizado = normalizarHex(hex)
        if (normalizado == null) {
            erroPaleta = "Use o formato #RRGGBB (ex.: #FF8800)."
            return false
        }
        val argb = 0xFF000000.toInt() or normalizado
        if (paleta.contains(argb)) {
            erroPaleta = "Essa cor já está na paleta."
            corAtual = argb
            return false
        }
        paleta = paleta + argb
        corAtual = argb
        erroPaleta = null
        return true
    }

    /** Remove uma cor da paleta (mantém pelo menos 2 cores). */
    fun removerCor(cor: Int) {
        if (paleta.size <= 2) {
            erroPaleta = "A paleta precisa ter pelo menos 2 cores."
            return
        }
        val nova = paleta - cor
        if (nova.size == paleta.size) return
        paleta = nova
        if (corAtual == cor) corAtual = nova.first()
        erroPaleta = null
    }

    private fun normalizarHex(hex: String): Int? {
        val limpo = hex.trim().removePrefix("#")
        if (limpo.length != 6) return null
        if (limpo.any { it.digitToIntOrNull(16) == null }) return null
        return limpo.toLong(16).toInt()
    }

    /**
     * Aplica a ferramenta atual na célula (x, y). O snapshot para desfazer é criado
     * automaticamente no primeiro toque do traço; chame [finalizarTraco] ao soltar.
     */
    fun aplicarEm(x: Int, y: Int) {
        if (x !in 0 until tamanho || y !in 0 until tamanho) return
        if (snapshotAtual == null) {
            snapshotAtual = pixels.copyOf()
        }
        val indice = y * tamanho + x
        when (ferramenta) {
            Ferramenta.LAPIS -> if (indice != ultimaCelula) pintar(indice, corAtual)
            Ferramenta.BORRACHA -> if (indice != ultimaCelula) pintar(indice, 0)
            Ferramenta.BALDE -> if (ultimaCelula == -1) balde(x, y, corAtual)
        }
        ultimaCelula = indice
    }

    /** Encerra o traço atual; guarda no histórico se algo mudou. */
    fun finalizarTraco() {
        val snapshot = snapshotAtual
        if (snapshot != null && !snapshot.contentEquals(pixels)) {
            historico.addLast(snapshot)
            if (historico.size > 40) historico.removeFirst()
            podeDesfazer = true
        }
        snapshotAtual = null
        ultimaCelula = -1
    }

    private fun pintar(indice: Int, cor: Int) {
        if (pixels[indice] == cor) return
        pixels[indice] = cor
        versao++
    }

    private fun balde(x0: Int, y0: Int, cor: Int) {
        val alvo = pixels[y0 * tamanho + x0]
        if (alvo == cor) return
        val pilha = ArrayDeque<Int>()
        pilha.addLast(y0 * tamanho + x0)
        while (pilha.isNotEmpty()) {
            val atual = pilha.removeLast()
            if (pixels[atual] != alvo) continue
            pixels[atual] = cor
            val cx = atual % tamanho
            val cy = atual / tamanho
            if (cx > 0) pilha.addLast(atual - 1)
            if (cx < tamanho - 1) pilha.addLast(atual + 1)
            if (cy > 0) pilha.addLast(atual - tamanho)
            if (cy < tamanho - 1) pilha.addLast(atual + tamanho)
        }
        versao++
    }

    fun desfazer() {
        val anterior = historico.removeLastOrNull() ?: return
        pixels = anterior.copyOf()
        snapshotAtual = null
        ultimaCelula = -1
        podeDesfazer = historico.isNotEmpty()
        versao++
    }

    fun limparTudo() {
        if (pixels.all { it == 0 }) return
        val snapshot = pixels.copyOf()
        pixels = IntArray(tamanho * tamanho)
        historico.addLast(snapshot)
        if (historico.size > 40) historico.removeFirst()
        podeDesfazer = true
        snapshotAtual = null
        ultimaCelula = -1
        versao++
    }

    fun gerarBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(tamanho, tamanho, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, tamanho, 0, 0, tamanho, tamanho)
        return bitmap
    }

    /** Exporta o canvas como PNG em data URL (pronto para o campo `imagem` de POST /api/artes). */
    fun gerarDataUrl(): String {
        val bitmap = gerarBitmap()
        val saida = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, saida)
        bitmap.recycle()
        return "data:image/png;base64," + Base64.encodeToString(saida.toByteArray(), Base64.NO_WRAP)
    }
}
