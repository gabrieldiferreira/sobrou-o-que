# Sobrou o Quê? — relatório e roteiro de apresentação

**13 de dezembro de 2026**

O aplicativo ajuda a aproveitar os alimentos que já estão em casa. A pessoa fotografa os ingredientes, confirma o que tem e recebe sugestões de receitas. Ela pode ouvir o preparo enquanto cozinha e guardar a receita para usar depois.

## O que foi entregue

| Parte | O que funciona |
| --- | --- |
| Foto | A câmera captura uma foto e a galeria permite escolher uma existente. O app mostra a imagem e a reduz antes da análise. |
| Ingredientes | O Gemini identifica os alimentos da foto. A pessoa pode desmarcar itens, acrescentar ingredientes e corrigir omissões. Nomes iguais são tratados como o mesmo ingrediente, mesmo com letras maiúsculas diferentes. |
| Receitas | O Gemini recebe os ingredientes marcados. A lista abre o detalhe da receita escolhida, com tempo, ingredientes e preparo. A tela de carregamento acompanha as chamadas e permite voltar ou tentar novamente após uma falha. |
| Áudio | **Ouvir receita** lê o título, os ingredientes e o modo de preparo. O app usa o TTS do Android sem chave adicional, dá preferência às vozes de maior qualidade em português do Brasil e tenta uma voz local quando necessário e disponível. |
| Favoritos | O coração grava a receita no banco Room. **Minhas Receitas** permite abrir ou remover receitas salvas, inclusive após fechar e reabrir o app. |
| Demonstração | **Usar exemplo** abre ingredientes e receitas prontos, com geração local baseada na seleção. Esse caminho funciona sem chave do Gemini e identifica os dados como exemplo. |

O projeto usa Kotlin e Jetpack Compose para as telas, Navigation Compose para ligar o fluxo, Gemini para analisar e sugerir, Room para guardar favoritos e o TTS do sistema para o áudio. A foto e as sugestões da sessão ficam na memória enquanto a pessoa usa o fluxo.

## Revisão das contribuições no GitHub

As três contribuições abaixo estavam abertas durante a revisão. Seus commits originais foram incorporados à branch de integração, com autoria preservada.

| Participante | Contribuição e revisão |
| --- | --- |
| Marina Ferreira (@marinaferreiradev) | Criou a leitura em voz alta, fez o carregamento aguardar a busca e tratou ingredientes repetidos. Na integração, a tela passou a mostrar falhas e permitir nova tentativa. Os retornos do áudio agora atualizam a tela na thread principal e o app seleciona as vozes disponíveis por idioma e qualidade. [PR nº 1](https://github.com/gabrieldiferreira/sobrou-o-que/pull/1) |
| Gabriel Lira (@Lira95) | Criou o repositório do Gemini, com análise de foto e leitura do JSON de receitas. A versão final do PR já repassava o cancelamento da chamada, conforme a revisão anterior. Liguei os dois métodos às telas e limitei a espera por resposta a 30 segundos. [PR nº 2](https://github.com/gabrieldiferreira/sobrou-o-que/pull/2) |
| Gabriel Ferreira (@gabrieldiferreira) | Criou a estrutura, as telas de referência e o guia de Git. O PR registra que assumiu câmera e galeria após a saída de @Allyson1990. A branch de câmera atribuída ao Allyson apontava para o commit inicial. A integração aproveitou o trabalho local de captura e acrescentou a prévia, a análise, a navegação e os favoritos no Room. [PR nº 3](https://github.com/gabrieldiferreira/sobrou-o-que/pull/3), [histórico da main](https://github.com/gabrieldiferreira/sobrou-o-que/commits/main/) |

## Roteiro de 2 minutos

1. Comece pelo problema. “Às vezes a gente tem comida em casa e não sabe o que preparar. O Sobrou o Quê? dá ideias com o que já temos.”
2. Abra **Começar**. Use a câmera ou a galeria para mostrar o fluxo com Gemini. Para uma demonstração sem depender da conexão, toque em **Usar exemplo** e diga que está usando dados preparados.
3. Na lista de ingredientes, desmarque **Alface** para mostrar que a pessoa decide o que será usado. Toque em **Gerar receitas** e abra **Omelete de Caneca** no modo de exemplo.
4. Toque em **Ouvir receita** para demonstrar a leitura. Salve no coração, toque em **Concluir** e abra **Minhas Receitas** para mostrar que ficou salva.
5. Explique a divisão da equipe. “A Marina trabalhou nas telas e na leitura em voz alta, o Gabriel Lira fez a integração com o Gemini e eu fiquei com a estrutura, a câmera e o armazenamento dos favoritos.”

Antes da apresentação, execute o app uma vez no aparelho escolhido e teste **Ouvir receita**. A qualidade e o sotaque dependem da voz disponível naquele aparelho. Para usar a leitura offline, prepare uma voz local de **Português (Brasil)** em **Conversão de texto em voz**, nas configurações do Android. [Configuração do TTS no Android](https://support.google.com/accessibility/android/answer/6006983)

## Verificação

- O Gradle gerou o APK de desenvolvimento e o lint passou sem erros. A tarefa de testes unitários encontrou zero arquivos de teste. A verificação do fluxo foi feita no emulador Android 17.
- Testei câmera e galeria com prévia da imagem. Em uma foto de tomates, o Gemini retornou `tomate`. Acrescentei `ovo` pela tela e a API devolveu três receitas. [Foto de teste de MOIBARDE no Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Basket_of_tomatoes.jpg)
- Testei abrir a receita correta, iniciar e parar a leitura, concluir e voltar à tela inicial. Confirmei que a receita favorita reaparece depois de reinstalar a mesma aplicação sem apagar dados e reiniciar seu processo. Também testei a remoção.
- Desliguei a conexão do emulador e confirmei a opção **Tentar novamente** quando a análise falha, além do caminho **Usar exemplo → Gerar receitas → Detalhe** offline.
- A versão integrada está na branch `feat/mvp-integrado`. [Comparação com a main](https://github.com/gabrieldiferreira/sobrou-o-que/compare/main...feat/mvp-integrado)

## Opção de voz natural

O botão **Ouvir receita** pode usar **Francisca**, uma voz neural brasileira da Microsoft, na compilação de demonstração configurada com Azure Speech. O vídeo da primeira versão foi gravado com o TTS do Android. [Configuração para a demonstração](../README.md#demonstrar-com-voz-neural-da-microsoft)

No emulador, testei a reprodução e a interrupção de um MP3 de teste e o retorno à voz do Android quando a síntese falha. Para ouvir a Francisca no app, é preciso configurar a chave e a região do Azure Speech no projeto.
