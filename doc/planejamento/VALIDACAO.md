# Validação executada

## Resultado

**36 testes JUnit executados, 0 falhas, 0 erros, 0 ignorados.** O projeto também foi compilado e empacotado com Maven, gerando o JAR executável da aplicação.

Ambiente: JDK 17, Maven 3.9.9, Spring Boot 3.5.16, banco H2. As ferramentas instaladas para a validação não fazem parte da entrega.

```bash
cd api
mvn test
mvn -DskipTests package
```

| Classe | Testes | Falhas | Erros |
|---|---|---|---|
| `AgendamentoTest` | 15 | 0 | 0 |
| `ApiFluxosIntegrationTest` | 11 | 0 | 0 |
| `EmergenciaTest` | 2 | 0 | 0 |
| `IndicadoresIntegrationTest` | 7 | 0 | 0 |
| `PersistenciaTest` | 1 | 0 | 0 |

## Cobertura comprovada

- Conflitos de profissional, paciente, sala, modalidades diferentes e passagem pela meia-noite.
- Horários adjacentes, cancelamentos e não comparecimento.
- Compatibilidade do profissional, especialidade, sala ativa, duração e transições.
- Agendamento real nos serviços, rejeição de datas passadas e registro cirúrgico histórico com data efetiva.
- Respostas REST 400/404 nas operações testadas.
- Formulário de agendamento gravando no banco e CPF inválido recusado no cadastro.
- Conteúdo textual de paciente escapado no HTML.
- Prioridade e ordem de chegada das emergências.
- Painel, filtros, histórico e quartos com dados SQL independentes dos cadastros.
- Nove telas integradas renderizadas por MockMvc sem erro.
- Dois contextos completos da aplicação são abertos em sequência usando o mesmo H2 em arquivo: paciente, profissional, sala e consulta continuam disponíveis após fechar e reiniciar o contexto.

## Não comprovado nesta execução

- PostgreSQL real, concorrência sob carga e múltiplas instâncias.
- Inspeção visual e interação em navegador real.
- Inicialização separada do JAR em processo independente; o JAR foi gerado e os contextos completos de aplicação foram inicializados nos testes.
- Fluxos fora dos blocos pedidos não receberam suíte completa de regressão.

Para confirmar manualmente: iniciar no perfil `persistente`, cadastrar dados, encerrar a API, reiniciar com o mesmo perfil/diretório e consultar os registros. Para o painel, iniciar no perfil `demo` e filtrar novembro de 2026 (2 consultas realizadas e 6 atendimentos no período).
