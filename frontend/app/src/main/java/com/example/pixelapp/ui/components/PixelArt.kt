package com.example.pixelapp.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pixelapp.model.Arte
import com.example.pixelapp.ui.theme.XadrezClaro
import com.example.pixelapp.ui.theme.XadrezEscuro
import kotlin.random.Random

/** Fundo xadrez (transparência) desenhado atrás do conteúdo. */
fun Modifier.xadrez(tamanhoCelula: Dp = 8.dp): Modifier = drawBehind {
    val passo = tamanhoCelula.toPx()
    if (passo <= 0f) return@drawBehind
    drawRect(XadrezClaro)
    val colunas = (size.width / passo).toInt() + 1
    val linhas = (size.height / passo).toInt() + 1
    for (linha in 0 until linhas) {
        for (coluna in 0 until colunas) {
            if ((linha + coluna) % 2 == 1) {
                drawRect(
                    color = XadrezEscuro,
                    topLeft = Offset(coluna * passo, linha * passo),
                    size = Size(passo, passo),
                )
            }
        }
    }
}

/** Decodifica imagens vindas do editor (`data:image/png;base64,...`). Retorna null para outros formatos. */
fun decodificarDataUrl(dataUrl: String): Bitmap? {
    if (!dataUrl.startsWith("data:image")) return null
    return try {
        val virgula = dataUrl.indexOf(',')
        if (virgula < 0) return null
        val bytes = Base64.decode(dataUrl.substring(virgula + 1), Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }
}

private val CORES_PADRAO = intArrayOf(
    0xFFB794F6.toInt(),
    0xFF5EEAD4.toInt(),
    0xFFF9A8D4.toInt(),
    0xFFFACC15.toInt(),
    0xFF60A5FA.toInt(),
    0xFF34D399.toInt(),
    0xFFFB923C.toInt(),
    0xFFF472B6.toInt(),
)

/**
 * Gera um padrão pixel simétrico determinístico (9 colunas x 9 linhas, espelhado no eixo X).
 * Usado quando a arte não tem uma data URL decodificável (ex.: backend devolve apenas um nome de arquivo).
 */
fun gerarPadraoPixel(semente: Int): IntArray {
    val aleatorio = Random(semente)
    val lado = 9
    val metade = (lado + 1) / 2
    val grade = IntArray(lado * lado)
    val corFundo = 0xFF1A1526.toInt()
    val cor1 = CORES_PADRAO[aleatorio.nextInt(CORES_PADRAO.size)]
    var cor2 = CORES_PADRAO[aleatorio.nextInt(CORES_PADRAO.size)]
    if (cor2 == cor1) cor2 = CORES_PADRAO[(CORES_PADRAO.indexOf(cor1) + 3) % CORES_PADRAO.size]
    for (y in 0 until lado) {
        for (x in 0 until metade) {
            val valor = aleatorio.nextInt(100)
            val cor = when {
                valor < 52 -> corFundo
                valor < 80 -> cor1
                else -> cor2
            }
            grade[y * lado + x] = cor
            grade[y * lado + (lado - 1 - x)] = cor
        }
    }
    return grade
}

/**
 * Renderiza a imagem de uma arte:
 * 1. data URL PNG -> bitmap com filtro nearest-neighbor (mantém o look pixelado);
 * 2. caso contrário -> padrão procedural determinístico (sempre há algo visível).
 */
@Composable
fun PixelArtView(
    arte: Arte,
    modifier: Modifier = Modifier,
    descricao: String? = null,
) {
    val bitmap = remember(arte.imagem) { decodificarDataUrl(arte.imagem) }
    val descricaoFinal = descricao ?: "Arte pixel intitulada ${arte.titulo}"
    if (bitmap != null) {
        Box(
            modifier = modifier
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .xadrez(10.dp)
                .semantics {
                    contentDescription = descricaoFinal
                    role = Role.Image
                },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(6.dp),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None,
            )
        }
    } else {
        val semente = remember(arte.id, arte.titulo) { arte.id * 31 + arte.titulo.hashCode() }
        val celulas = remember(semente) { gerarPadraoPixel(semente) }
        Canvas(
            modifier = modifier
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .xadrez(10.dp)
                .semantics {
                    contentDescription = descricaoFinal
                    role = Role.Image
                },
        ) {
            val lado = 9
            val area = kotlin.math.min(size.width, size.height)
            val celula = area / lado
            val inicioX = (size.width - area) / 2f
            val inicioY = (size.height - area) / 2f
            for (y in 0 until lado) {
                for (x in 0 until lado) {
                    drawRect(
                        color = Color(celulas[y * lado + x]),
                        topLeft = Offset(inicioX + x * celula, inicioY + y * celula),
                        size = Size(celula + 0.5f, celula + 0.5f),
                    )
                }
            }
        }
    }
}
