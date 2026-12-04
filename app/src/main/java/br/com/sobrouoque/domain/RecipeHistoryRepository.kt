package br.com.sobrouoque.domain

import kotlinx.coroutines.flow.Flow

/**
 * Contrato do armazenamento local (Room) das receitas favoritas.
 * Implementação: data/ — responsável: @gabrieldiferreira (feat/local-storage).
 */
interface RecipeHistoryRepository {

    /** Lista de favoritos, atualizada automaticamente quando o banco muda. */
    fun observeFavorites(): Flow<List<Recipe>>

    suspend fun getRecipeById(id: Int): Recipe?

    /** Salva (ou atualiza) a receita como favorita e devolve o id gerado. */
    suspend fun saveFavorite(recipe: Recipe): Int

    suspend fun removeFavorite(recipe: Recipe)
}
