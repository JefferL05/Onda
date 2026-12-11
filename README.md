# Onda — Android

Versão **1.0.2** ("Corrente"). Player musical Android com identidade própria:
busca nativa no YouTube com capas, player unificado online/offline, fila,
biblioteca local, letras sincronizadas fornecidas pelo usuário e descoberta
calculada no aparelho a partir do que você realmente ouve.

Baixe o APK da versão desejada nas
[GitHub Releases](https://github.com/JefferL05/Onda/releases) e instale por
cima da versão anterior, sem desinstalar ou limpar dados. Os APKs não ficam
mais versionados na árvore do repositório (a antiga pasta `dist/` saiu; os
arquivos antigos continuam acessíveis pelo histórico do Git). Relatórios: [auditoria 1.0](docs/AUDITORIA-1.0.md) ·
[validação 1.0.0](docs/VALIDACAO-1.0.0.md) ·
[validação 1.0.1](docs/VALIDACAO-1.0.1.md).

## O que há de novo na 1.0

- **Nova arquitetura de telas**: shell com 4 destinos persistentes, mini-player
  único e telas próprias (Início, Explorar, Buscar, Biblioteca, Coleção,
  Artista, Fila, Ajustes, Player). O estado da tela é preservado ao navegar.
- **Design system "Corrente"**: paleta e escala tipográfica próprias, ícones
  vetoriais desenhados em código, modo escuro coerente, alvos de toque grandes.
- **Player profissional**: crossfade opcional, equalizador real com presets
  (quando o aparelho suporta), letras sincronizadas por marcação `[m:ss]`,
  notificação que abre o player e modo de recuperação quando uma fonte falha.
- **Descoberta real**: Daily Mix, Descobertas da semana e "porque você ouviu X"
  calculados no aparelho; nada de recomendações aleatórias apresentadas como IA.
- **Busca melhor**: sugestões enquanto digita, histórico, filtros por tipo,
  agrupamento e ranking local de relevância.
- **Biblioteca completa**: favoritas, recentes, playlists com reordenação,
  artistas, álbuns salvos, downloads e histórico — tudo sincronizado entre telas.
- **Desempenho**: cache da biblioteca com invalidação, consultas O(1) nos
  caminhos quentes, listas paginadas e eventos do serviço só quando mudam.

## Limites e privacidade

Busca, streaming e downloads dependem do YouTube/Google e podem mudar sem
aviso. Favoritas, playlists, histórico, letras e arquivos ficam no armazenamento
privado do app; não há conta nem sincronização entre aparelhos. O app não raspa
sites de letras e não usa analytics próprio. Remover o app apaga tudo.

## Compilar

Requer JDK 17 e Android SDK 35 (o Gradle 8.11.1 vem pelo wrapper). Abra esta
pasta no Android Studio ou configure `local.properties` com `sdk.dir`.

Windows (PowerShell):

```powershell
.\gradlew.bat assembleDebug lintDebug testDebugUnitTest
```

Linux/macOS:

```bash
chmod +x gradlew   # o wrapper está versionado sem bit de execução
./gradlew assembleDebug lintDebug testDebugUnitTest
```

No computador de desenvolvimento, `powershell -ExecutionPolicy Bypass -File .\build.ps1`
localiza as ferramentas em `%LOCALAPPDATA%\AndroidBuild`, roda os testes
puros, compila, roda lint, verifica a assinatura e copia o APK para
`dist\Onda-<versão>-debug.apk` com o respectivo `.sha256` (pasta local, fora
do Git; a publicação para download é feita como GitHub Release, com o APK e o
`.sha256` anexados). Para incluir os
testes reais com o YouTube, use `build.ps1 -LiveTests` (ou `-PliveTests` no
Gradle); eles ficam desligados por padrão.

O APK de desenvolvimento fica em `app/build/outputs/apk/debug/app-debug.apk`.
A assinatura é de depuração, não uma chave de publicação. Para instalar com um
dispositivo autorizado conectado: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

A mesma validação roda no GitHub Actions a cada push na `main` e a cada
pull request (testes puros, build debug, lint e testes unitários), pelo
workflow em `.github/workflows/android.yml`.

## Funcionalidades

- **Início** com Daily Mix, tocadas recentemente, recomendações "porque você
  ouviu" e seus artistas — tudo calculado a partir do seu uso no aparelho.
- **Explorar** com descobertas da semana, prateleiras por artista e por gênero
  e um resumo do que você mais ouviu.
- **Buscar** com sugestões enquanto digita, "você quis dizer", histórico,
  filtros Músicas/Artistas/Álbuns/Playlists/Vídeos e ranking local de relevância.
- **Biblioteca** com favoritas, recentes, playlists (reordenáveis, com capa e
  descrição), artistas seguidos, álbuns salvos, downloads e histórico.
- **Coleções** (playlist, álbum, mix, download) com reproduzir/embaralhar,
  filtro, ordenação, baixar a lista e salvar como playlist.
- **Player** em tela cheia com transporte completo, aleatório, repetição
  (tudo/uma), temporizador de sono, fila, crossfade opcional, equalizador real
  e letras sincronizadas.
- **Mini-player** persistente com capa, título, artista, curtir, play/pause,
  próxima e barra de progresso, presente em todas as abas.
- **Serviço de mídia** com notificação, controles de tela bloqueada, foco de
  áudio, pausa ao desconectar fones e restauração do estado ao reabrir.
- **Downloads** com fila de até 50 itens, progresso, cancelar, tentar falhas,
  baixar lista inteira e modo offline automático em Wi-Fi.
- **Navegador YouTube** mantido para vídeo (tela cheia, voltar, salvar vídeo),
  com o player nativo por cima para ouvir com a tela apagada.
- **Ajustes** com rádio automática, Wi-Fi apenas, economia de dados, download
  automático, apagamento de histórico/recomendações e licenças.

## Ouvir com a tela bloqueada

Na busca ou numa coleção, toque em Reproduzir. Depois de começar a tocar,
bloqueie a tela pelo botão do celular e use a notificação ou os controles de
mídia para pausar, voltar ou avançar. A apresentação na tela bloqueada depende
das configurações de privacidade do aparelho.

O player usa o arquivo baixado quando disponível; caso contrário, tenta o
fluxo online. Se uma fonte online falhar, o player tenta uma qualidade
alternativa antes de mostrar o erro.

## Ouvir offline

1. Na busca, toque em Baixar numa música; ou abra uma coleção e use **Baixar
   esta lista**.
2. Acompanhe em Ajustes ou no Player → Detalhes.
3. Depois de concluído, toque em Reproduzir. A reprodução usa somente o arquivo local.

O app salva M4A ou WebM, sem conversão para MP3, em armazenamento privado.
Desinstalar ou limpar dados apaga tudo. Limite de 512 MB por arquivo, fila de
até 50 itens e até 3 tentativas por item.

## Limites desta versão

Busca, streaming e downloads dependem do YouTube e podem mudar sem aviso,
exigindo atualização do extrator. Capas vêm dos servidores de imagem do YouTube
e são cacheadas no aparelho. Não há catálogo próprio, conta ou sincronização
entre aparelhos. Forçar parada encerra o serviço; reabrir restaura a seleção
pausada. O temporizador de sono não persiste após encerrar o processo.

## Dados

Favoritas, playlists, buscas, histórico, sessão de reprodução, fila de
downloads e arquivos ficam no armazenamento privado. Capas ficam em cache
privado. Remover o app apaga tudo. Buscas, streaming, capas e downloads são
enviados ao YouTube/Google. Não há analytics do Onda. Os formatos antigos de
biblioteca/downloads continuam sendo lidos; os campos novos são opcionais.

## Licença

O Onda é software livre licenciado sob a **GNU General Public License
v3.0 ou posterior (GPL-3.0-or-later)**; o texto completo está no arquivo
[`LICENSE`](LICENSE) na raiz deste repositório. Você pode usar, estudar,
modificar e redistribuir o código nos termos dessa licença.

A escolha acompanha a dependência principal de extração, o
NewPipeExtractor, também GPL-3.0-or-later: como o APK distribuído linka essa
biblioteca, o conjunto distribuído cumpre a GPL de qualquer forma, e
licenciar o Onda na mesma licença deixa isso explícito para quem lê o
repositório.

## Licenças das dependências

Dependência de extração fixada em `NewPipeExtractor:v0.26.5` (GPL-3.0-or-later).
Avisos, licenças e referências de fontes estão em
`app/src/main/assets/licenses` e em **Sobre → Licenças** no app.

## Teste local das regras puras (sem Android SDK)

```bash
mkdir -p build/policy-test
javac -encoding UTF-8 -d build/policy-test \
  app/src/main/java/app/onda/mobile/UrlPolicy.java \
  app/src/main/java/app/onda/mobile/LibraryQuery.java \
  app/src/main/java/app/onda/mobile/QueueNavigator.java \
  tests/UrlPolicyTest.java tests/LibraryRulesTest.java
java -cp build/policy-test UrlPolicyTest
java -cp build/policy-test LibraryRulesTest
```

## Verificação em aparelho

1. Abra Buscar, pesquise uma música e reproduza um vídeo.
2. Salve em Favoritos e numa nova playlist; volte à biblioteca e abra os itens.
3. Reinicie o app e confirme a persistência das coleções e do histórico.
4. Teste tela cheia, botão Voltar e rotação durante reprodução.
5. Desative/ative a proteção pelo menu do navegador; confirme o carregamento.
6. Teste sem internet, com teclado aberto e fontes grandes.
7. Confira os controles de notificação com tela apagada, tanto para arquivo baixado quanto para streaming no player nativo.
8. Atualize por cima da versão anterior e confira a manutenção dos favoritos. Renomeie uma playlist, filtre sem acentos e alterne ordenação.
9. Inicie uma fila, espere o fim de faixa, teste anterior/próxima, aleatório e os três modos de repetição. Abra o player pela barra.
10. Reinicie o app e confirme que fila e buscas recentes foram preservadas.
11. Baixe um áudio, ative modo avião e teste reprodução, pausa, busca de posição e tela apagada.
12. Teste cancelar um download, perda de conexão, nova tentativa e exclusão. Um download parcial não deve aparecer como pronto.
13. Teste a notificação, desconexão de fones e interrupção por outro app de áudio.
14. Pare/reabra o app: deve restaurar seleção/posição sem começar sozinho. Teste temporizador e edição da fila durante reprodução.

Reprodução real e comportamento específico do YouTube precisam ser validados em um aparelho ou emulador com WebView atualizado.
