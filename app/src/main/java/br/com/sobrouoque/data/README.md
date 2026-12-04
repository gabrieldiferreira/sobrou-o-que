# Pacote `data`

Aqui ficam as **implementações** dos contratos de `domain/`:

| Arquivo esperado | Implementa | Responsável |
|---|---|---|
| `GeminiPantryAiRepository.kt` | `PantryAiRepository` | @Lira95 |
| `AppDatabase.kt`, `RecipeEntity.kt`, `RecipeDao.kt`, `RoomRecipeHistoryRepository.kt` | `RecipeHistoryRepository` | @gabrieldiferreira |

A chave do Gemini é lida com `BuildConfig.GEMINI_API_KEY` (vem do `local.properties`).
