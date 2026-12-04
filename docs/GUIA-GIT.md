# Guia de Git do Sobrou o Quê?

Siga este guia na ordem na primeira vez; depois, use só a rotina diária e a cola de comandos no final.

---

## 1. Antes de começar

**Git** é o programa no seu computador que guarda o histórico do código. **GitHub** é o site onde fica a cópia do grupo. Você trabalha no seu computador e, de tempos em tempos, envia (push) e baixa (pull) as mudanças.

| Palavra | O que é |
| --- | --- |
| Commit | Uma "foto" salva das suas mudanças, com uma mensagem explicando o que fez |
| Branch | Uma linha de trabalho separada. Cada um tem a sua, para não atrapalhar os outros |
| Pull Request (PR) | O pedido para juntar a sua branch na `main`, depois que alguém revisar |

1. **Aceite o convite** do repositório: veja o e-mail do GitHub ou abra <https://github.com/notifications>.
2. **Instale o Git.** Mac: abra o Terminal e rode `git --version` (se não tiver, o Mac oferece instalar). Windows: baixe em <https://git-scm.com> e use o **Git Bash**.
3. **Diga ao Git quem você é** (uma vez só, com o mesmo e-mail do GitHub):

   ```bash
   git config --global user.name "Seu Nome"
   git config --global user.email "seu-email@exemplo.com"
   ```

4. **Login no GitHub:** na primeira vez que o Git pedir senha, use um **token**, não a sua senha (GitHub → Settings → Developer settings → Personal access tokens). Mais fácil: instale a [GitHub CLI](https://cli.github.com) e rode `gh auth login`.

---

## 2. Primeira vez: baixar o projeto

1. **Clone o projeto:**

   ```bash
   cd ~/AndroidStudioProjects
   git clone https://github.com/gabrieldiferreira/sobrou-o-que.git
   cd sobrou-o-que
   ```

2. **Abra no Android Studio:** File → Open → pasta `sobrou-o-que`. Espere o Gradle sincronizar.
3. **Coloque a sua chave do Gemini.** Crie em <https://aistudio.google.com/app/apikey> e adicione no final do `local.properties` (raiz do projeto):

   ```properties
   GEMINI_API_KEY=sua_chave
   ```

   Esse arquivo nunca vai para o GitHub (está no `.gitignore`). Nunca cole a chave em outro arquivo nem no grupo.

4. **Vá para a sua branch:**

   ```bash
   git switch feat/sua-branch
   ```

   | Integrante | Sua branch |
   | --- | --- |
   | @Allyson1990 | `feat/camera-capture` |
   | @Lira95 | `feat/ai-integration` |
   | @marinaferreiradev | `feat/recipes-ui` |
   | @gabrieldiferreira | `feat/local-storage` |

5. **Rode o app** (▶️) e navegue pelas telas. Confira sua branch com `git branch` (a atual tem `*`).

---

## 3. Rotina de todo dia

Sempre **comece puxando a `main`** e **termine com push**.

1. Entre na sua branch e traga as novidades:

   ```bash
   git switch feat/sua-branch
   git pull origin main
   ```

2. Programe e teste no Android Studio.
3. Veja o que mudou: `git status` (vermelho = ainda fora do commit).
4. Salve um commit:

   ```bash
   git add .
   git commit -m "feat: abre a galeria ao tocar no botão"
   ```

5. Envie: `git push`

Faça commits pequenos, várias vezes por dia.

| Prefixo | Quando usar | Exemplo |
| --- | --- | --- |
| `feat:` | Funcionalidade nova | `feat: chama o Gemini com a foto` |
| `fix:` | Corrigiu um erro | `fix: app fechava sem permissão de câmera` |
| `ui:` | Ajuste visual | `ui: aumenta o botão Concluir` |
| `docs:` | Documentação | `docs: explica a chave do Gemini` |
| `refactor:` | Melhorou o código sem mudar o que faz | `refactor: separa o prompt em uma função` |

---

## 4. Juntar seu trabalho na main (Pull Request)

Ninguém faz push direto na `main`: o código só entra por um Pull Request revisado por um colega.

```mermaid
flowchart LR
    A[Commit e push] --> B[Abrir Pull Request]
    B --> C{Aprovado?}
    C -- sim --> D[Merge na main]
    D --> E[Todos puxam a main]
    C -- não --> F[Corrigir e dar push]
    F -- o PR se atualiza --> C
```

1. Faça `git pull origin main` e `git push` na sua branch.
2. No GitHub, clique em **Compare & pull request** (ou **Pull requests → New pull request**, base `main`, compare `feat/sua-branch`).
3. Título igual a uma mensagem de commit; na descrição: o que fez, como testar e um print se tiver tela.
4. Em **Reviewers**, escolha pelo menos 1 colega → **Create pull request**.
5. O revisor abre **Files changed**, comenta e clica em **Review changes → Approve** (ou **Request changes**).
6. Pediram mudanças? Corrija, commit e push: o PR se atualiza sozinho.
7. Aprovado: **Merge pull request**. Depois todos rodam `git pull origin main` na própria branch.

---

## 5. Deu problema? Como resolver

Na dúvida, **pare e pergunte no grupo antes de apagar qualquer coisa**.

**"rejected" ou "fetch first" ao dar push** → `git pull` e depois `git push`.

**"CONFLICT" depois de um pull** → você e alguém mexeram na mesma linha:

```text
<<<<<<< HEAD
seu código
=======
código do colega
>>>>>>> main
```

No Android Studio use **Git → Resolve Conflicts**, escolha o que fica e finalize:

```bash
git add .
git commit -m "fix: resolve conflito com a main"
git push
```

**Commit na branch errada (sem push ainda):**

```bash
git reset --soft HEAD~1
git stash
git switch feat/sua-branch
git stash pop
git add .
git commit -m "sua mensagem"
```

**"Your local changes would be overwritten":**

```bash
git stash
git pull origin main
git stash pop
```

**Senha não funciona no Terminal** → use token ou `gh auth login`.

**Chave do Gemini foi num commit** → avise o grupo, apague a chave em <https://aistudio.google.com/app/apikey> e crie outra (ela fica no histórico).

---

## 6. Regras do grupo

- Cada um trabalha **só na própria branch**.
- **Nunca** push direto na `main`; tudo por Pull Request com 1 aprovação.
- Comece com `git pull origin main`, termine com `git push`.
- Commits pequenos com prefixo (`feat:`, `fix:`...).
- `GEMINI_API_KEY` só no `local.properties`.
- Vai mudar algo em `domain/`? Avise o grupo antes.
- Travou mais de 30 minutos? Pergunte.

## 7. Cola de comandos

| Quero... | Comando |
| --- | --- |
| Ver branch atual e o que mudou | `git status` |
| Trocar para a minha branch | `git switch feat/sua-branch` |
| Trazer novidades da main | `git pull origin main` |
| Preparar para o commit | `git add .` |
| Salvar um commit | `git commit -m "feat: mensagem"` |
| Enviar para o GitHub | `git push` |
| Ver últimos commits | `git log --oneline -10` |
| Guardar mudanças temporariamente | `git stash` |
| Trazer de volta | `git stash pop` |
| Descartar mudanças de um arquivo (sem volta) | `git restore caminho/do/arquivo` |
