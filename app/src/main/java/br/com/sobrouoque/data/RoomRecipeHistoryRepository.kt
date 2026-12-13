package br.com.sobrouoque.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import br.com.sobrouoque.domain.Recipe
import br.com.sobrouoque.domain.RecipeHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

@Entity(tableName = "favorites")
internal data class FavoriteRecipe(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val prepTimeMinutes: Int,
    val ingredients: String,
    val instructions: String
) {
    fun toRecipe() = Recipe(
        id = id,
        title = title,
        prepTimeMinutes = prepTimeMinutes,
        ingredients = JSONArray(ingredients).let { list -> List(list.length()) { list.getString(it) } },
        instructions = JSONArray(instructions).let { list -> List(list.length()) { list.getString(it) } },
        isFavorite = true
    )
}

@Dao
internal interface FavoriteRecipeDao {
    @Query("SELECT * FROM favorites ORDER BY id DESC")
    fun observeAll(): Flow<List<FavoriteRecipe>>

    @Query("SELECT * FROM favorites WHERE id = :id")
    suspend fun findById(id: Int): FavoriteRecipe?

    @Query("""
        SELECT id FROM favorites WHERE title = :title AND prepTimeMinutes = :minutes
        AND ingredients = :ingredients AND instructions = :instructions LIMIT 1
    """)
    suspend fun findMatchingId(title: String, minutes: Int, ingredients: String, instructions: String): Int?

    @Insert
    suspend fun insert(recipe: FavoriteRecipe): Long

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Database(entities = [FavoriteRecipe::class], version = 1, exportSchema = false)
internal abstract class RecipeDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteRecipeDao
}

class RoomRecipeHistoryRepository private constructor(context: Context) : RecipeHistoryRepository {
    private val database = Room.databaseBuilder(context, RecipeDatabase::class.java, "recipes.db").build()
    private val dao = database.favorites()

    override fun observeFavorites(): Flow<List<Recipe>> =
        dao.observeAll().map { favorites -> favorites.map { it.toRecipe() } }

    override suspend fun getRecipeById(id: Int): Recipe? = dao.findById(id)?.toRecipe()

    override suspend fun saveFavorite(recipe: Recipe): Int = database.withTransaction {
        val favorite = FavoriteRecipe(
            title = recipe.title,
            prepTimeMinutes = recipe.prepTimeMinutes,
            ingredients = JSONArray(recipe.ingredients).toString(),
            instructions = JSONArray(recipe.instructions).toString()
        )
        dao.findMatchingId(favorite.title, favorite.prepTimeMinutes, favorite.ingredients, favorite.instructions)
            ?: dao.insert(favorite).toInt()
    }

    override suspend fun removeFavorite(recipe: Recipe) = dao.deleteById(recipe.id)

    companion object {
        private var instance: RoomRecipeHistoryRepository? = null

        @Synchronized
        fun getInstance(context: Context): RoomRecipeHistoryRepository =
            instance ?: RoomRecipeHistoryRepository(context.applicationContext).also { instance = it }
    }
}
