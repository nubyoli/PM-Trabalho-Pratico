# Commits por pessoa

Os commits abaixo já existem no histórico Git incluído no ZIP. A ordem de aplicação é a ordem global indicada, porque os blocos compartilham infraestrutura. Os rótulos numéricos não foram associados aos nomes dos integrantes.

## Pessoa 1

### Ordem global 1 — `22baa4f`

**Mensagem:** `feat: completar agendamento e validar conflitos de paciente profissional e sala`

**Arquivos:**

- `.gitignore`
- `api/pom.xml`
- `api/src/main/java/br/pucminas/hospital/controller/AgendamentoTelaController.java`
- `api/src/main/java/br/pucminas/hospital/controller/ConsultaController.java`
- `api/src/main/java/br/pucminas/hospital/controller/ProfissionalController.java`
- `api/src/main/java/br/pucminas/hospital/controller/SalaCirurgicaController.java`
- `api/src/main/java/br/pucminas/hospital/model/Atendimento.java`
- `api/src/main/java/br/pucminas/hospital/model/ProcedimentoCirurgico.java`
- `api/src/main/java/br/pucminas/hospital/model/SalaCirurgica.java`
- `api/src/main/java/br/pucminas/hospital/repository/PacienteRepository.java`
- `api/src/main/java/br/pucminas/hospital/repository/ProfissionalRepository.java`
- `api/src/main/java/br/pucminas/hospital/repository/SalaCirurgicaRepository.java`
- `api/src/main/java/br/pucminas/hospital/service/AgendamentoService.java`
- `api/src/main/java/br/pucminas/hospital/service/ConsultaService.java`
- `api/src/main/java/br/pucminas/hospital/service/ProfissionalService.java`
- `api/src/main/resources/templates/agendamento.html`
- `api/src/main/resources/templates/layout.html`
- `api/src/test/java/br/pucminas/hospital/AgendamentoTest.java`
- `doc/planejamento/MAPEAMENTO.md`
- `src/css/integracao.css`

Para reproduzir em uma base equivalente, selecione esses arquivos e use:

```bash
git add <arquivos listados acima>
git commit -m "feat: completar agendamento e validar conflitos de paciente profissional e sala"
```

### Ordem global 4 — `8e5cd7e`

**Mensagem:** `test: validar fluxos REST formularios e disponibilidade por intervalo`

**Arquivos:**

- `api/src/main/java/br/pucminas/hospital/model/Atendimento.java`
- `api/src/main/java/br/pucminas/hospital/model/Profissional.java`
- `api/src/main/java/br/pucminas/hospital/service/AgendamentoService.java`
- `api/src/test/java/br/pucminas/hospital/ApiFluxosIntegrationTest.java`

Para reproduzir em uma base equivalente, selecione esses arquivos e use:

```bash
git add <arquivos listados acima>
git commit -m "test: validar fluxos REST formularios e disponibilidade por intervalo"
```

## Pessoa 3

### Ordem global 2 — `8b4fedd`

**Mensagem:** `feat: integrar cadastros emergencias e perfis de banco persistente`

**Arquivos:**

- `api/src/main/java/br/pucminas/hospital/config/ValidacaoMvcConfig.java`
- `api/src/main/java/br/pucminas/hospital/controller/CadastroTelaController.java`
- `api/src/main/java/br/pucminas/hospital/controller/EntradaTelaController.java`
- `api/src/main/java/br/pucminas/hospital/service/PacienteService.java`
- `api/src/main/java/br/pucminas/hospital/service/ProfissionalService.java`
- `api/src/main/java/br/pucminas/hospital/service/ValidacaoEntrada.java`
- `api/src/main/resources/application-dev.properties`
- `api/src/main/resources/application-persistente.properties`
- `api/src/main/resources/application-postgres.properties`
- `api/src/main/resources/application.properties`
- `api/src/main/resources/templates/emergencias.html`
- `api/src/main/resources/templates/pacientes.html`
- `api/src/main/resources/templates/profissionais.html`
- `api/src/main/resources/templates/quartos.html`
- `api/src/main/resources/templates/salas.html`
- `api/src/test/java/br/pucminas/hospital/EmergenciaTest.java`
- `api/src/test/java/br/pucminas/hospital/PersistenciaTest.java`

Para reproduzir em uma base equivalente, selecione esses arquivos e use:

```bash
git add <arquivos listados acima>
git commit -m "feat: integrar cadastros emergencias e perfis de banco persistente"
```

### Ordem global 5 — `bc08881`

**Mensagem:** `test: comprovar persistencia de cadastros salas e agendamentos apos reinicio`

**Arquivos:**

- `api/src/test/java/br/pucminas/hospital/PersistenciaTest.java`

Para reproduzir em uma base equivalente, selecione esses arquivos e use:

```bash
git add <arquivos listados acima>
git commit -m "test: comprovar persistencia de cadastros salas e agendamentos apos reinicio"
```

## Pessoa 4

### Ordem global 3 — `be57bba`

**Mensagem:** `feat: adicionar historico filtros indicadores funcionais e dados SQL de demonstracao`

**Arquivos:**

- `api/src/main/java/br/pucminas/hospital/controller/ConsultaController.java`
- `api/src/main/java/br/pucminas/hospital/controller/IndicadoresController.java`
- `api/src/main/java/br/pucminas/hospital/controller/IndicadoresTelaController.java`
- `api/src/main/java/br/pucminas/hospital/service/IndicadoresService.java`
- `api/src/main/resources/application-demo.properties`
- `api/src/main/resources/demo.sql`
- `api/src/main/resources/templates/atendimentos.html`
- `api/src/main/resources/templates/historico.html`
- `api/src/main/resources/templates/painel.html`
- `api/src/test/java/br/pucminas/hospital/IndicadoresIntegrationTest.java`

Para reproduzir em uma base equivalente, selecione esses arquivos e use:

```bash
git add <arquivos listados acima>
git commit -m "feat: adicionar historico filtros indicadores funcionais e dados SQL de demonstracao"
```

## Fechamento da entrega

Commit compartilhado de documentação: `docs: atualizar requisitos execucao validacao e plano de commits`.

Arquivos:

- `README.md`
- `doc/README-SPRINTS-ANTERIORES.md`
- `doc/planejamento/COMMITS.md`
- `doc/planejamento/REQUISITOS.md`
- `doc/planejamento/VALIDACAO.md`
- `doc/planejamento/commits.json`

A infraestrutura compartilhada (dependências Maven, templates de layout e CSS) entrou no primeiro commit da Pessoa 1 para permitir que os outros blocos a reutilizassem. A Pessoa 4 conectou as ações de situação à listagem de atendimentos; o segundo commit da Pessoa 1 complementou os testes de ponta a ponta do backend e dos formulários.

Não foram criados commits nem novas atribuições para a Pessoa 2.
