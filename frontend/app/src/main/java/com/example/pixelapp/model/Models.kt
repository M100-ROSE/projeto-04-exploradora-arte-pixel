package com.example.pixelapp.model

/** Comentário de uma arte. */
data class Comentario(
    val id: Int,
    val autor: String,
    val texto: String,
    val criadoEm: String? = null,
)

/** Arte pixel salva na API (ou no armazenamento local de demonstração). */
data class Arte(
    val id: Int,
    val titulo: String,
    val imagem: String,
    val autor: String = "Anônimo",
    val curtidas: Int = 0,
    val comentarios: Int = 0,
    val largura: Int = 0,
    val altura: Int = 0,
    val criadoEm: String? = null,
) {
    /** A imagem veio do editor como PNG embutido em data URL. */
    val ehDataUrl: Boolean get() = imagem.startsWith("data:image")
}

enum class Ordenacao(val rotulo: String) {
    RECENTES("Recentes"),
    CURTIDAS("Mais curtidas"),
    ALFABETICA("A-Z"),
}

/** Rotas simples do app (sem dependência de navigation-compose). */
sealed interface Tela {
    data object Galeria : Tela
    data object Editor : Tela
    data class Detalhe(val arteId: Int) : Tela
}
