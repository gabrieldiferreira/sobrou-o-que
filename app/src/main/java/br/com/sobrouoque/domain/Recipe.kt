package br.com.sobrouoque.domain

/** Receita sugerida pela IA ou salva nos favoritos. */
data class Recipe(
    val id: Int = 0,
    val title: String,
    val prepTimeMinutes: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
    val isFavorite: Boolean = false
)
