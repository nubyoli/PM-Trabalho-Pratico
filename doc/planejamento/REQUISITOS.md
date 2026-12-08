# Checklist das novas necessidades

| Pessoa | Necessidade | Implementação / evidência |
|---|---|---|
| 1 | Completar agendamento de consultas e cirurgias | `AgendamentoTelaController`, `ConsultaService`, `ProfissionalService`, `agendamento.html` |
| 1 | Conflitos de profissional e paciente | `AgendamentoService`, intervalos e bloqueios transacionais |
| 1 | Conflito de sala cirúrgica | Entidade/repositório/controlador de sala, associação no procedimento e validação de reserva |
| 1 | Compatibilidade de profissional | Validações de `ConsultaRotina`, `ConsultaEspecializada`, `ProcedimentoCirurgico` |
| 1 | Telas conectadas e JUnit | Agendamento/listagem/ações; `AgendamentoTest`, `ApiFluxosIntegrationTest` |
| 3 | Cadastros/listagens nos endpoints existentes | `CadastroTelaController` delega aos controladores existentes, com validação nos serviços |
| 3 | Emergência e fila por prioridade | `emergencias.html`, endpoints existentes, `EmergenciaTest` |
| 3 | Banco persistente e reinício | Perfis `persistente` e `postgres`; `PersistenciaTest` verifica H2 em arquivo |
| 3 | Manter H2 atual para outros blocos | Perfil `dev` opcional em memória. O padrão é `persistente` (H2 em arquivo) |
| 4 | Histórico por paciente | `/telas/historico/{id}`, `IndicadoresService.filtrar` e endpoint original de histórico |
| 4 | Consultas por profissional | `GET /consultas?profissionalId=` e filtro da agenda |
| 4 | Atendimentos por situação | `/atendimentos? situacao=`, `/telas/atendimentos` |
| 4 | Quartos disponíveis | `/quartos?situacao=DISPONIVEL`, filtro na tela |
| 4 | Consultas realizadas por período | Contagem de `CONCLUIDA` com período inclusivo |
| 4 | Indicadores por modalidade/profissional | Agrupamentos do painel e endpoint `/indicadores` |
| 4 | Quartos disponíveis/ocupados | Situação atual, acrescida de leitos livres/ocupados |
| 4 | Interfaces funcionais | `Predicate`, `Function`, Streams e referências de método |
| 4 | Dados diretos no banco | `demo.sql`, perfil isolado `demo`, `IndicadoresIntegrationTest` |

## Critérios e limites

- A integração usa HTML no servidor: formulários nativos, navegação e recarregamento. Não há aplicação JavaScript nem necessidade de CORS, pois frontend e API usam a mesma origem.
- As páginas estáticas originais continuam como referência da Sprint 1; as telas funcionais ficam em `api/src/main/resources/templates`.
- Não foi adicionado um módulo novo de internação/alta para a Pessoa 2; as funcionalidades existentes foram mantidas.
- Banco PostgreSQL: configuração entregue, execução externa não comprovada. Persistência comprovada no perfil H2 em arquivo.
- Bloqueios de agendamento implementados, mas não foi executado teste de carga ou de múltiplas instâncias concorrentes.
- Navegação e HTML foram testados por MockMvc; não foi realizada inspeção visual em navegador nem testes de acessibilidade completos.
