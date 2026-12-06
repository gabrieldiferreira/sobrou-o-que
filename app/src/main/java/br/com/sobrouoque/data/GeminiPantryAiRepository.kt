package br.com.sobrouoque.data

import android.graphics.Bitmap
import br.com.sobrouoque.BuildConfig
import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.domain.PantryAiRepository
import br.com.sobrouoque.domain.Recipe
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import org.json.JSONArray


class GeminiPantryAiRepository : PantryAiRepository{
    private val model = GenerativeModel(
        modelName = MODEL_NAME,
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
        }
    )

    override suspend fun identifyIngredients(image: Bitmap): Result<List<Ingredient>> {
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return Result.failure(IllegalStateException("GEMINI_API_KEY nao configurada"))
        }
            return runCatching {
                val response = model.generateContent(
                    content {
                        image(image)
                        text(PROMPT_INGREDIENTS)
                    }
                )
                parseIngredients(response.text.orEmpty())
            }
    }

    private fun parseIngredients(json: String): List<Ingredient> {
        val array = JSONArray(json)
        return List(array.length()) { i -> Ingredient(name = array.getString(i).trim()) }
            .filter { it.name.isNotEmpty() }
            .distinctBy { it.name.lowercase() }
    }

    override suspend fun suggestRecipes(ingredients: List<Ingredient>): Result<List<Recipe>> {
        val selected = ingredients.filter { it.isSelected }.map { it.name }
        if (selected.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nenhum ingrediente selecionado"))
        }
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return Result.failure(IllegalStateException("GEMINI_API_KEY nao configurada"))
        }
        return runCatching {
            val response = model.generateContent(buildRecipesPrompt(selected))
            parseRecipes(response.text.orEmpty())
        }
    }

    private fun buildRecipesPrompt(selected: List<String>): String =
        "Tenho estes ingredientes: ${selected.joinToString(", ")}. " +
                "Sugira 3 receitas rápidas usando apenas esses ingredientes " +
                "(pode assumir sal, água e óleo). Responda apenas com um array JSON. " +
                "Cada item deve ter: \"title\" (string), \"prepTimeMinutes\" (número inteiro), " +
                "\"ingredients\" (array de strings com as quantidades) e " +
                "\"instructions\" (array de strings, um passo curto por item). " +
                "Escreva tudo em português."

    private fun parseRecipes(json: String): List<Recipe> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            Recipe(
                id = i + 1,
                title = obj.getString("title").trim(),
                prepTimeMinutes = obj.optInt("prepTimeMinutes", 0),
                ingredients = obj.getJSONArray("ingredients").toStringList(),
                instructions = obj.getJSONArray("instructions").toStringList()
            )
        }
    }

    private fun JSONArray.toStringList(): List<String> =
        List(length()) { getString(it).trim() }.filter { it.isNotEmpty() }
           companion object {
               //Conferir no AI Studio um modelo "Flash" atual

               private const val MODEL_NAME = "gemini-3.1-flash-lite"

               private const val PROMPT_INGREDIENTS  =
                   "Esta é uma foto de uma geladeira ou dispensa. Liste os alimentos e ingredientes " +
                           "que você consegue identificar. Responda apenas com um array JSON de strings, " +
                           "em portugues, com nomes curtos no singular. Exemplo [\"ovo\", \"leite\", \"tomate\"]. "+
                                "Se não houver comida na imagem, responda []"
           }
}