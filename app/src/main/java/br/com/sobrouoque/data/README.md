# Pacote `data`

Aqui ficam as implementações dos contratos de `domain/`.

| Arquivo | Implementa | Responsável |
|---|---|---|
| `GeminiPantryAiRepository.kt` | `PantryAiRepository` | @Lira95 |
| `RoomRecipeHistoryRepository.kt` (inclui banco, tabela e consultas) | `RecipeHistoryRepository` | @gabrieldiferreira |

A chave do Gemini é lida com `BuildConfig.GEMINI_API_KEY` (vem do `local.properties`).
