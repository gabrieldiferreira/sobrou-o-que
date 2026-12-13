package br.com.sobrouoque.data

import android.graphics.Bitmap
import br.com.sobrouoque.BuildConfig
import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.domain.PantryAiRepository
import br.com.sobrouoque.domain.Recipe
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import kotlin.coroutines.cancellation.CancellationException

/**
 * Esta classe é a ponte entre o app e o Gemini (a IA do Google).
 *
 * Ela sabe fazer duas perguntas:
 *  1. "O que tem nesta foto de geladeira?"  -> identifyIngredients
 *  2. "Que receitas dá pra fazer com isso?" -> suggestRecipes
 *
 * As telas só enxergam o contrato PantryAiRepository (em domain/), então nenhuma
 * delas precisa saber que por trás está o Gemini.
 */
class GeminiPantryAiRepository : PantryAiRepository {

    // O "cérebro" que vamos consultar. Usa a chave que fica no local.properties.
    // responseMimeType = "application/json" obriga o Gemini a responder só em JSON
    // (uma lista bem organizada), sem texto solto em volta. Assim o app consegue ler.
    private val model = GenerativeModel(
        modelName = MODEL_NAME,
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
        }
    )

    // PERGUNTA 1: captura o que vem da foto e devolve a lista de ingredientes.
    override suspend fun identifyIngredients(image: Bitmap): Result<List<Ingredient>> {
        // Sem chave não adianta tentar: avisa o erro logo, sem chamar a internet.
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return Result.failure(IllegalStateException("GEMINI_API_KEY nao configurada"))
        }
        return safeCall {
            val response = model.generateContent(
                content {
                    image(image)                 // manda a foto...
                    text(PROMPT_INGREDIENTS)     // ...junto com a pergunta (o prompt da geladeira)
                }
            )
            // Transforma a resposta do Gemini (texto JSON) em uma lista de Ingredient.
            parseIngredients(response.text.orEmpty())
        }
    }

    // PERGUNTA 2: manda os ingredientes escolhidos e devolve as receitas.
    override suspend fun suggestRecipes(ingredients: List<Ingredient>): Result<List<Recipe>> {
        // Só usamos os ingredientes que o usuário deixou marcados na tela.
        val selected = ingredients.filter { it.isSelected }.map { it.name }
        if (selected.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nenhum ingrediente selecionado"))
        }
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return Result.failure(IllegalStateException("GEMINI_API_KEY nao configurada"))
        }
        return safeCall {
            val response = model.generateContent(buildRecipesPrompt(selected))
            // Transforma a resposta do Gemini (texto JSON) em uma lista de Recipe.
            parseRecipes(response.text.orEmpty())
        }
    }

    /**
     * Protege as chamadas à internet: se algo der errado (sem internet, chave errada,
     * cota acabou, JSON quebrado), devolve Result.failure em vez de fechar o app.
     *
     * É parecido com o runCatching, mas com uma diferença importante: se o usuário
     * sair da tela no meio da chamada, o cancelamento NÃO vira erro, ele é repassado
     * (CancellationException é relançado) e a chamada é cancelada de verdade.
     */
    private suspend fun <T : Any> safeCall(block: suspend () -> T): Result<T> =
        try {
            val response = withTimeoutOrNull(30_000) { block() }
            if (response == null) {
                Result.failure(IllegalStateException("O Gemini demorou para responder."))
            } else {
                Result.success(response)
            }
        } catch (e: CancellationException) {
            throw e                    // cancelamento passa direto
        } catch (e: Exception) {
            Result.failure(e)          // qualquer outro erro vira Result.failure
        }

    // Lê a resposta do Gemini, algo como ["ovo", "tomate"], e monta a lista de
    // ingredientes. Tira espaços, remove itens vazios e repetidos.
    private fun parseIngredients(json: String): List<Ingredient> {
        val array = JSONArray(json)
        return List(array.length()) { i -> Ingredient(name = array.getString(i).trim()) }
            .filter { it.name.isNotEmpty() }
            .distinctBy { it.name.lowercase() }
    }

    // O prompt das receitas: monta a pergunta com os ingredientes escolhidos.
    // Os nomes title, prepTimeMinutes, ingredients e instructions precisam ser
    // iguais aos que o parseRecipes lê logo abaixo. Se mudar um, mude o outro.
    private fun buildRecipesPrompt(selected: List<String>): String =
        "Tenho estes ingredientes: ${selected.joinToString(", ")}. " +
            "Sugira 3 receitas rápidas usando apenas esses ingredientes " +
            "(pode assumir sal, água e óleo). Responda apenas com um array JSON. " +
            "Cada item deve ter: \"title\" (string), \"prepTimeMinutes\" (número inteiro), " +
            "\"ingredients\" (array de strings com as quantidades) e " +
            "\"instructions\" (array de strings, um passo curto por item). " +
            "Escreva tudo em português."

    // Lê a resposta do Gemini e monta uma Recipe para cada item da lista.
    // Os ids (1, 2, 3) são provisórios, só para a navegação até o detalhe funcionar.
    // Ao salvar favorito no Room, use o id gerado pelo banco.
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

    // Ajudante: transforma um JSONArray em uma lista de textos, sem itens vazios.
    private fun JSONArray.toStringList(): List<String> =
        List(length()) { getString(it).trim() }.filter { it.isNotEmpty() }

    companion object {
        private const val MODEL_NAME = "gemini-3.1-flash-lite"

        // O prompt da geladeira: a pergunta que acompanha a foto.
        // Pede uma lista JSON de nomes curtos e, se não houver comida, uma lista vazia [].
        private const val PROMPT_INGREDIENTS =
            "Esta é uma foto de uma geladeira ou dispensa. Liste os alimentos e ingredientes " +
                "que você consegue identificar. Responda apenas com um array JSON de strings, " +
                "em portugues, com nomes curtos no singular. Exemplo [\"ovo\", \"leite\", \"tomate\"]. " +
                "Se não houver comida na imagem, responda []"
    }
}
