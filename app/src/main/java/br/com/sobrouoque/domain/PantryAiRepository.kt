package br.com.sobrouoque.domain

import android.graphics.Bitmap

/**
 * Contrato da integração com a IA (Google Gemini).
 * Implementação: data/ — responsável: @Lira95 (feat/ai-integration).
 */
interface PantryAiRepository {

    /** Analisa a foto da geladeira e devolve os ingredientes encontrados. */
    suspend fun identifyIngredients(image: Bitmap): Result<List<Ingredient>>

    /** Gera receitas rápidas usando apenas os ingredientes selecionados. */
    suspend fun suggestRecipes(ingredients: List<Ingredient>): Result<List<Recipe>>
}
