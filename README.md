# Field Inventory - App para Técnicos de Campo

Aplicativo Android **offline-first** para técnicos de campo gerenciarem estoque de peças e registrar consumo, com sincronização automática quando houver conexão com a internet.

## Visão Geral Offline-First

O app foi projetado para funcionar **totalmente offline**:

- **Estoque local**: Todas as peças são armazenadas no dispositivo via Room
- **Registro de consumo**: O técnico registra o uso de peças; o estoque é decrementado localmente
- **Pendências**: Consumos ficam salvos com status `PENDING` até a sincronização
- **Sync automático**: Quando a internet volta, o WorkManager envia automaticamente os consumos pendentes para o servidor (simulado)
- **Sem botão de sync**: O usuário não precisa clicar em nada; a sincronização é disparada por:
  - Constraints de rede (WorkManager)
  - NetworkMonitor (quando a conexão é restabelecida)
  - Ao abrir o app
  - Ao registrar um novo consumo

## Room Migrations

O banco possui **3 versões de schema** com **2 migrações** cadastradas:

### Versão 1
- Tabela `parts`: `id`, `sku`, `name`, `quantity`

### Versão 2 (Migração 1 → 2)
- Adiciona coluna `updatedAt` (Long, default 0) em `parts`

### Versão 3 (Migração 2 → 3)
- Cria tabela `consumptions` com: `id`, `partId`, `quantityUsed`, `createdAt`, `syncStatus`, `remoteId`
- Índices em `syncStatus` e `createdAt`

As migrações `MIGRATION_1_2` e `MIGRATION_2_3` estão registradas no `AppDatabase`.

## Sincronização Automática (WorkManager + Constraints)

### Como funciona

1. **WorkManager** com `Constraints`:
   - `NetworkType.CONNECTED` – executa apenas quando há internet

2. **SyncWorker**:
   - Busca consumos com status `PENDING`
   - Envia um a um para a API remota (fake)
   - Marca como `SYNCED` em caso de sucesso
   - Marca como `FAILED` e usa backoff exponencial em caso de falha

3. **Agendamento**:
   - `UniqueWork` com política `KEEP` (evita duplicatas)
   - Disparado ao abrir o app
   - Disparado ao registrar consumo
   - Disparado pelo `NetworkMonitor` quando a conexão volta

### NetworkMonitor

Usa `ConnectivityManager.NetworkCallback` para observar mudanças de rede e disparar o sync quando o dispositivo fica online.

## Stack e Arquitetura

| Tecnologia | Uso |
|-----------|-----|
| **Kotlin** | Linguagem |
| **Jetpack Compose** | UI |
| **Room** | Banco local SQLite |
| **Koin** | Injeção de dependência |
| **WorkManager** | Sincronização em background |
| **Coroutines + Flow** | Assincronismo |

### Arquitetura: MVVM + Repository Pattern

```
presentation/
├── viewmodel/     # ViewModels (sem lógica de persistência)
└── ui/            # Telas Compose

data/
├── local/         # Room (entities, dao, db)
├── remote/        # FakeApiService (API simulada)
└── repository/    # InventoryRepository (local + remoto)

domain/
└── model/         # Part, Consumption, SyncStatus

di/                # Módulos Koin
worker/            # SyncWorker
util/              # NetworkMonitor
```

## Como Rodar o Projeto

### Pré-requisitos

- Android Studio Ladybug (2024.2.1) ou superior
- JDK 17
- Android SDK 34

### Passos

1. Clone o repositório
2. Abra o projeto no Android Studio (File → Open → selecione a pasta do projeto)
3. O Android Studio irá sincronizar o Gradle automaticamente. Se o wrapper não existir, use **File → Sync Project with Gradle Files**
4. Execute em emulador ou dispositivo (Run → Run 'app')

> **Nota**: Se o `gradle-wrapper.jar` não existir, o Android Studio irá baixá-lo na primeira sincronização. Alternativamente, com Gradle instalado: `gradle wrapper --gradle-version 8.2`

### Testando offline

1. Ative o modo avião ou desligue Wi-Fi/dados
2. Registre consumos de peças
3. Reative a conexão
4. O sync será disparado automaticamente; os consumos pendentes serão enviados

## Dados Iniciais (Seed)

Na primeira execução, o app insere 5 peças de exemplo:

- Parafuso 6mm (SKU-001)
- Porca M6 (SKU-002)
- Arruela plana (SKU-003)
- Cabo elétrico 2,5mm (SKU-004)
- Conector RJ45 (SKU-005)

## Telas

1. **InventoryScreen**: Lista de peças com nome, SKU e quantidade; exibe pendências de sync; toque na peça abre a tela de consumo
2. **ConsumePartScreen**: Detalhe da peça, campo de quantidade e botão "Registrar Consumo"
3. **SyncStatusScreen**: Lista de consumos com status (PENDING, SYNCED, FAILED)

## Licença

Projeto de exemplo para fins educacionais.
# mobile-sat
