# 🥚 Sobrou o Quê?

> Aplicativo Android nativo em Kotlin e Jetpack Compose que usa a API do Google Gemini para identificar ingredientes da geladeira por foto e sugerir receitas rápidas.

![Mockup das telas](docs/mockup.jpeg)

**Objetivo:** evitar o desperdício de comida. O usuário tira uma foto da geladeira, a IA lista o que encontrou, o usuário confirma os ingredientes e recebe receitas rápidas que pode ouvir em voz alta e salvar nos favoritos.

---

## 🧱 Stack

| Camada | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| Navegação | Navigation Compose (`NavHost`) |
| IA | Google Generative AI SDK (`com.google.ai.client.generativeai`) — modelo Gemini |
| Banco local | Room Database |
| Imagens | Coil |
| Áudio | TextToSpeech (TTS) nativo do Android |

---

## 📱 Fluxo das telas

```
welcome ──► capture ──► loading ──► ingredients ──► results ──► detail
   │
   └──► favorites (Minhas Receitas)
```

| # | Rota | O que faz |
|---|---|---|
| 1 | `welcome` | Tela inicial com o mascote, botão **Começar** e link **Minhas Receitas** |
| 2 | `capture` | Tirar foto com a câmera ou escolher da galeria; botão **Analisar Geladeira** |
| 3 | `loading` | Animação enquanto o Gemini procura ingredientes e pensa em receitas |
| 4 | `ingredients` | Lista dos ingredientes encontrados — o usuário marca/desmarca antes de gerar receitas |
| 5 | `results` | Cards com as receitas sugeridas (foto, título, tempo, ❤️ favoritar) |
| 6 | `detail` | Ingredientes, modo de preparo, botão **Ouvir receita** (TTS) e **Concluir** |
| — | `favorites` | Receitas salvas no Room |

---

## 🗂️ Arquitetura

Simples, em 3 pacotes (mais o tema):

```
app/src/main/java/br/com/sobrouoque/
├── MainActivity.kt
├── domain/          # Modelos e contratos (NÃO dependem de Android UI)
│   ├── Ingredient.kt
│   ├── Recipe.kt
│   ├── PantryAiRepository.kt
│   └── RecipeHistoryRepository.kt
├── data/            # Implementações: Gemini + Room
└── ui/
    ├── navigation/AppNavigation.kt   # NavHost com todas as rotas
    ├── theme/                        # Design System
    │   ├── Color.kt
    │   ├── Type.kt
    │   └── Theme.kt
    └── (telas de cada integrante)
```

**Regra de ouro:** as telas (`ui`) só conversam com as **interfaces** do `domain`. Quem implementa (`data`) pode mudar sem quebrar as telas.

### 🎨 Design System

| Cor | Hex | Uso |
|---|---|---|
| Verde Primário | `#1E5E4E` | Topo das telas, botões principais |
| Verde Container | `#D3EAE1` | Botões secundários, chips, player de áudio |
| Terracota Secundário | `#B14E24` | Destaques, favoritos |
| Fundo Creme | `#FDFBEE` | Fundo das telas |

Use sempre `MaterialTheme.colorScheme.primary`, `.secondary` etc. — **nunca** escreva cores direto nas telas.

---

## 🚀 Como rodar o projeto (passo a passo)

### Pré-requisitos
- **Android Studio** atualizado (Ladybug ou mais novo)
- **JDK 17** (já vem com o Android Studio)
- Conta no GitHub com o convite do repositório **aceito** (veja seu e-mail ou https://github.com/notifications)

### 1. Clone o repositório
```bash
git clone https://github.com/gabrieldiferreira/sobrou-o-que.git
cd sobrou-o-que
```

### 2. Gere sua chave do Gemini
1. Acesse https://aistudio.google.com/app/apikey
2. Clique em **Create API key** e copie a chave.

### 3. Adicione a chave no `local.properties`
Abra o projeto no Android Studio uma vez (ele cria o arquivo `local.properties` na raiz). Depois adicione **uma linha** no final:

```properties
sdk.dir=/caminho/do/seu/Android/sdk
GEMINI_API_KEY=sua_chave
```

> ⚠️ O `local.properties` está no `.gitignore`. **Nunca** coloque a chave em outro arquivo nem faça commit dela.

No código, a chave é lida assim:
```kotlin
val apiKey = BuildConfig.GEMINI_API_KEY
```

### 4. Sincronize e rode
- Clique em **Sync Project with Gradle Files** (ícone do elefante 🐘)
- Escolha um emulador ou celular e clique em **Run ▶️**

### 5. Vá para a sua branch
```bash
git fetch origin
git switch feat/sua-branch      # ex.: git switch feat/camera-capture
```

---

## 👥 Divisão de responsabilidades

| Integrante | GitHub | Branch | Responsabilidade |
|---|---|---|---|
| Integrante 1 (vaga assumida) | [@gabrieldiferreira](https://github.com/gabrieldiferreira) | `feat/camera-capture` | Tela de Câmera/Galeria + otimização da imagem (redimensionar/comprimir antes de enviar à IA). Antes era do Allyson1990, que saiu do projeto |
| Integrante 2 | [@Lira95](https://github.com/Lira95) | `feat/ai-integration` | Integração com a Google Gemini API + leitura dos ingredientes e das receitas (implementa `PantryAiRepository`) |
| Integrante 3 | [@marinaferreiradev](https://github.com/marinaferreiradev) | `feat/recipes-ui` | Telas de carregamento, ingredientes encontrados, receitas, detalhes e áudio TTS |
| Integrante 4 (Líder) | [@gabrieldiferreira](https://github.com/gabrieldiferreira) | `feat/local-storage` | Tela inicial, navegação `NavHost`, Room Database e Favoritos (implementa `RecipeHistoryRepository`) |

### 🖍️ Telas de cada integrante (com componentes marcados)

Cada prancha mostra a tela com **riscos vermelhos numerados** e a lista dos componentes Compose a usar. As telas 4 e 7 não estão no mockup original, então são wireframes no mesmo estilo.

| Integrante | Telas |
|---|---|
| @gabrieldiferreira (assumiu do Allyson1990) | [2 — Câmera/Galeria](docs/telas/02-capture.png) |
| @Lira95 | Sem tela própria: entrega os dados para as telas [3](docs/telas/03-loading.png), [4](docs/telas/04-ingredients.png) e [5](docs/telas/05-results.png) |
| @marinaferreiradev | [3 — Carregando](docs/telas/03-loading.png) · [4 — Ingredientes](docs/telas/04-ingredients.png) · [5 — Receitas](docs/telas/05-results.png) · [6 — Detalhe + TTS](docs/telas/06-detail.png) |
| @gabrieldiferreira | [1 — Inicial](docs/telas/01-welcome.png) · [7 — Favoritos](docs/telas/07-favorites.png) |

<details>
<summary>Ver todas as pranchas</summary>

![Tela 1](docs/telas/01-welcome.png)
![Tela 2](docs/telas/02-capture.png)
![Tela 3](docs/telas/03-loading.png)
![Tela 4](docs/telas/04-ingredients.png)
![Tela 5](docs/telas/05-results.png)
![Tela 6](docs/telas/06-detail.png)
![Tela 7](docs/telas/07-favorites.png)

</details>

### Pontos de contato entre as tarefas
- **Câmera (Gabriel) → Lira:** a captura entrega um `Bitmap` já otimizado para `PantryAiRepository.identifyIngredients(image)`.
- **Lira → Marina:** as telas recebem `List<Ingredient>` e `List<Recipe>` (modelos do `domain`).
- **Marina → Gabriel:** o ❤️ chama `RecipeHistoryRepository.saveFavorite(recipe)`.
- Mudou um contrato do `domain`? **Avise o grupo antes** — ele é compartilhado por todos.

---

## 🌿 Fluxo de trabalho com Git

> 📘 Nunca usou Git? Leia primeiro o **[Guia de Git do projeto](docs/GUIA-GIT.md)**.

1. Sempre comece atualizando sua branch:
   ```bash
   git switch feat/sua-branch
   git pull origin main
   ```
2. Faça commits pequenos e com mensagens claras:
   ```bash
   git add .
   git commit -m "feat: adiciona botão de galeria na tela de captura"
   git push
   ```
3. Quando terminar uma parte, abra um **Pull Request** para a `main` no GitHub e peça revisão de pelo menos 1 colega.
4. **Não faça push direto na `main`.**

### Padrão de mensagens de commit
| Prefixo | Quando usar |
|---|---|
| `feat:` | Nova funcionalidade |
| `fix:` | Correção de bug |
| `ui:` | Ajuste visual |
| `docs:` | Documentação |
| `refactor:` | Melhoria de código sem mudar comportamento |

---

## ✅ Checklist do MVP
- [ ] Tela inicial e navegação completas
- [ ] Captura por câmera e galeria
- [ ] Gemini retorna ingredientes da foto
- [ ] Usuário edita a lista de ingredientes
- [ ] Gemini retorna receitas em JSON
- [ ] Tela de receitas e de detalhes
- [ ] Áudio da receita (TTS em pt-BR)
- [ ] Favoritos salvos no Room
