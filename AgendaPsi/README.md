# AgendaPsi

## Arquitetura da atividade: ViewModel e Repository

A tela **Início** atende ao requisito individual de integrar banco e API. `InicioScreen` recebe o estado do `InicioViewModel`, que depende de `TarefasRepository`. A implementação `RoomTarefasRepository` recebe dois Data Sources no construtor: `TarefaDao` (Room, local) e `TarefasApi` (Retrofit, remoto). A criação dessas dependências fica no `AppContainer`.

Ao consultar tarefas, o Repository chama o dbfake em `https://fake-db-pi.vercel.app/dbfake/tbarrosodev/AgentaPsi/tarefas` e substitui a cópia na tabela `tarefas_demo` em uma transação. A rota retorna uma lista JSON com os campos `descricao` e `concluida`. Se a chamada remota falhar, recupera as tarefas salvas no Room. Sem tarefas salvas, o ViewModel publica o estado de erro e a tela oferece uma nova tentativa. Respostas vazias bem-sucedidas limpam a cópia anterior. Cancelamentos de coroutines são propagados.

### Publicar os dados no dbfake

O arquivo `db.json` fica na raiz do repositório Git, ao lado da pasta `AgendaPsi`. Ele contém somente três tarefas fictícias; nenhum dado de pacientes é enviado. Publique esse arquivo na branch padrão do repositório público `tbarrosodev/AgentaPsi`. Depois abra [dbfake com o repositório](https://fake-db-pi.vercel.app/?repo=tbarrosodev%2FAgentaPsi) e confira a rota `GET /tarefas`. A configuração do aplicativo usa a URL sem sessão, para ler o arquivo publicado. Enquanto o `db.json` não estiver no GitHub, a nova rota não fornecerá as tarefas.

Para demonstrar: abra o Início com internet, confira as tarefas e depois desative a conexão e toque em **Atualizar tarefas**. A seção deve continuar exibindo as tarefas e informar que está usando a cópia salva. Reabrir o aplicativo sem conexão também permite consultar essa cópia. Na primeira execução sem conexão, ainda não existe cópia local e a seção mostra erro.

O resumo do Início e a tela **Agenda** continuam usando seus ViewModels e `ClinicaRepository` para observar os agendamentos locais. A Agenda não consulta uma API própria; nesta atividade, a tela que reúne as duas fontes para a parte individual é o Início. Cada colega deve implementar os requisitos na própria tela.

O banco passa da versão 3 para a 4 com migração automática, adicionando a tabela de tarefas. As migrações anteriores permanecem disponíveis. Não há recriação destrutiva do banco.

Referências: [exemplo AulaPRMO](https://github.com/tarsisms/AulaPRMO), [camada de UI](https://developer.android.com/topic/architecture/ui-layer) e [camada de dados](https://developer.android.com/topic/architecture/data-layer).

Os testes unitários cobrem a consulta remota, a substituição do cache, a recuperação offline, falhas sem cache, cancelamento e estados do ViewModel. Os testes instrumentados verificam a persistência após reabrir o banco, a reversão da transação com falha e a migração da versão 3 para a 4 preservando dados. Para executar, use `:app:testDebugUnitTest` e, com um dispositivo conectado, `:app:connectedDebugAndroidTest`.

## Etapa 2: telas de Avisos e Feriados

Parte de Ilky André Ramos de Lima. Segui o exemplo da Aula 10 do AulaPRMO, com ViewModel na camada de UI e Repository na camada de dados.

A tela **Feriados** recebe o estado do `FeriadosViewModel`. O ViewModel chama o `FeriadoRepository`, que tem dois Data Sources: o `FeriadoDao` (Room, tabela `feriados`) e o `RemoteFeriadosApiDataSource` (Retrofit, rota `feriados/v1/{ano}` da BrasilAPI). O repositório busca os feriados na API e salva no banco. Quando a API falha, ele devolve os feriados daquele ano que já estão salvos. Se ainda não tiver nada salvo, a tela mostra a mensagem de erro e o botão Tentar novamente.

A tela **Avisos** também passou a usar ViewModel (`AvisosViewModel`) e Repository (`AvisoRepository`, com o `AvisoDao`).

Os repositórios são criados no `AppContainer` e os ViewModels no `AppNavHost`, com `viewModel(initializer = { ... })`, como no exemplo da aula. O banco foi para a versão 5 com migração automática, que cria a tabela `feriados`.

Para testar sem internet: abra Feriados com internet, volte, ative o modo avião e abra de novo. Os feriados do ano continuam aparecendo, agora vindos do banco.

Projeto acadêmico Android em Kotlin e Jetpack Compose. Telas implementadas: Início e Agenda.

## Abrir e executar

1. Abra esta pasta `AgendaPsi` no Android Studio.
2. Aguarde o Gradle Sync e instale o SDK exigido pelo projeto (API 37, minor 1).
3. Execute em um emulador ou celular com API 26 ou superior.

A configuração atual do daemon Gradle usa JDK 25, conforme `gradle/gradle-daemon-jvm.properties`. O documento de referência indica JDK 21; o grupo deve combinar essa configuração antes de unificar as máquinas.

## Nesta etapa

- Início com resumo diário, próximos atendimentos e filtro por profissional.
- Agenda com seleção de data, dia anterior/seguinte, filtro e lista ordenada, incluindo cancelados.
- Navegação entre Início e Agenda e rotas preparadas para integração das telas dos colegas.
- Novo agendamento encaminha a data e o profissional selecionados. Os destinos ainda não implementados exibem um aviso temporário.
- Quatro previews por tela: conteúdo, vazio, erro e carregamento, todos com as mesmas dimensões.

Os dados são salvos localmente com Room e observados pelos ViewModels de Início e Agenda. A primeira abertura grava dois profissionais, quatro pacientes fictícios e atendimentos de exemplo uma única vez. Datas sem registros mostram a agenda vazia. O repositório fornece as consultas da agenda e a lista de profissionais para os filtros. Os quatro destinos dos colegas ainda aguardam suas telas.

## Verificação

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Com um aparelho ou emulador conectado, execute também `:app:connectedDebugAndroidTest` para verificar as consultas, os filtros e a persistência no Room. Os testes usam bancos próprios, separados do banco do aplicativo.
