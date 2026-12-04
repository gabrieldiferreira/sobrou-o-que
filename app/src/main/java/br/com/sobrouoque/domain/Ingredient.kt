package br.com.sobrouoque.domain

/** Ingrediente identificado pela IA na foto da geladeira. */
data class Ingredient(
    val name: String,
    val isSelected: Boolean = true
)
