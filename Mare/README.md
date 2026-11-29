# Maré – App de música (Android / Kotlin)

Aplicativo Android desenvolvido para a disciplina **Códigos de Alta Performance**.
Permite montar uma biblioteca de músicas, favoritar, excluir, cadastrar manualmente e buscar novas músicas em uma API pública.

## Funcionalidades

- **Biblioteca:** lista as músicas salvas no banco local, com favoritar (♥) e excluir (✕).
- **Nova música:** formulário com validação (título, artista e duração no formato `mm:ss`).
- **Buscar:** pesquisa músicas na API do iTunes e salva as escolhidas na biblioteca.
- Tema roxo e preto, com indicador de carregamento e mensagens de erro claras.

## Tecnologias

| Item | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| Interface | Jetpack Compose (Material 3) |
| Banco de dados | SQLite via Room |
| Rede (REST/JSON) | Retrofit + Gson |
| Segundo plano | Kotlin Coroutines e Flow |
| Arquitetura | Camadas com ViewModel e Repository |

## Como executar

**Requisitos:** Android Studio (versão recente), JDK 17 (já incluído no Android Studio), internet para sincronizar o Gradle e para a aba Buscar, e emulador ou celular Android com API 24 ou superior.

1. Clone o repositório ou baixe o ZIP.
2. No Android Studio, abra **File > Open** e selecione a pasta do projeto (a que contém `settings.gradle.kts`).
3. Aguarde a sincronização do Gradle terminar.
4. Selecione um emulador ou dispositivo e clique em **Run ▶** (módulo `app`).

## Arquitetura e a rubrica de avaliação

```
app/src/main/java/com/mare/musica/
├── MainActivity.kt          # Só monta a tela; sem regra de negócio
├── MareApp.kt               # Cria o repositório (banco + API)
├── ui/                      # Camada visual
│   ├── MusicViewModel.kt    # Estado da tela e chamadas em segundo plano
│   ├── LibraryScreen.kt     # Biblioteca e formulário de nova música
│   ├── SearchScreen.kt      # Busca na API
│   └── Theme.kt             # Cores roxo e preto
├── domain/
│   └── TrackValidator.kt    # Regras de validação (Kotlin puro)
└── data/
    ├── TrackRepository.kt   # Única porta de acesso aos dados
    ├── local/               # SQLite (Room)
    │   ├── TrackEntity.kt   # Esquema da tabela (DDL)
    │   ├── TrackDao.kt      # INSERT, SELECT, UPDATE, DELETE (DML)
    │   └── AppDatabase.kt
    └── remote/
        └── ItunesApi.kt     # Retrofit: API REST/JSON
```

1. **Arquitetura e estruturação de código:** a interface (`ui`) não acessa o banco nem a rede diretamente. Ela fala com o `MusicViewModel`, que usa o `TrackRepository`. As regras de validação ficam em `domain`.
2. **Persistência (SQLite):** a tabela `tracks` é definida em `TrackEntity` (DDL). O `TrackDao` faz inserção, listagem, atualização (favoritar) e exclusão (DML). Os dados são mantidos localmente no aparelho.
3. **Rede e segundo plano:** a busca usa `GET https://itunes.apple.com/search` (JSON) com Retrofit e funções `suspend`, executadas em corrotinas, sem bloquear a interface.
4. **Interface, usabilidade e validações:** duas telas com navegação inferior. Entradas vazias ou inválidas mostram mensagens de erro nos campos. Falhas de rede e buscas sem resultado são tratadas sem fechar o app.

## Validações implementadas

- Título e artista não podem ficar vazios.
- Duração deve seguir `mm:ss` (por exemplo `3:45`) e ser maior que `0:00`.
- Música repetida (mesmo título e artista) é recusada.
- Busca vazia, sem internet e sem resultados exibem mensagens específicas.

## Limitações conhecidas

- O app não reproduz áudio; ele gerencia a biblioteca e a busca.
- A API do iTunes não exige chave, mas depende de internet e pode mudar ou limitar acessos.

## Autor

<!-- Preencha com seu nome, curso e turma. -->
