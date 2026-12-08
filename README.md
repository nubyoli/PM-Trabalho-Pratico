# Sistema Hospitalar — projeto atualizado

Integração dos quatro blocos da Sprint 3, mantendo o domínio e a API existentes. O código original está preservado no histórico Git e a documentação anterior em `doc/README-SPRINTS-ANTERIORES.md`.

[Diagrama de classes UML v3 — Sprint 3](doc/UML-v3.png) · [Versão editável em SVG](doc/UML-v3.svg)

## Executar

Requisitos: **JDK 17 ou superior** e **Maven 3.9 ou superior**. A primeira execução precisa de internet para baixar as dependências.

```bash
cd api
mvn test
mvn spring-boot:run
```

Abra [o sistema local](http://localhost:8080/telas/painel). As telas agora são HTML renderizado no servidor com Thymeleaf e formulários nativos, reutilizando os controladores REST existentes para as operações de cadastro e agendamento. As páginas antigas servidas pela API redirecionam para as telas integradas. Abrir `src/index.html` diretamente ainda mostra o protótipo anterior: **para usar os dados reais, execute a API e acesse `/telas/painel`**.

Não foi acrescentada autenticação. Aplicação educacional, limitada por padrão à máquina local; não expor publicamente nem usar com dados clínicos reais sem segurança, autorização, auditoria e adequação à LGPD.

## Banco de dados

O grupo escolheu o **H2 em arquivo** como banco relacional padrão. O modelo relacional permite associar cada internação a um paciente, a um profissional e a um quarto por meio de chaves estrangeiras. Com o Spring Data JPA, a aplicação registra a alta e libera o leito na mesma transação. Se uma dessas operações falhar, a transação pode ser revertida para manter o histórico e a ocupação consistentes.

O H2 funciona dentro da aplicação e grava os dados em disco. Isso permite ao grupo e ao avaliador executar o sistema localmente sem instalar um servidor de banco separado. O teste `PersistenciaTest` confirma que os cadastros e a consulta continuam disponíveis depois de fechar a aplicação e reabri-la com o mesmo arquivo.

| Perfil | Banco | Finalidade |
|---|---|---|
| `dev` | H2 em memória | Desenvolvimento independente; dados descartados ao encerrar |
| `persistente` (padrão) | H2 em arquivo | Mantém registros entre reinícios; arquivo em `api/data` ao iniciar a partir de `api` |
| `postgres` | PostgreSQL externo | Configurado por variáveis de ambiente; servidor PostgreSQL não incluído |
| `demo` | H2 em memória isolado | Carrega registros sintéticos por SQL, sem depender dos formulários |

```bash
# Dados que permanecem após reiniciar
mvn spring-boot:run -Dspring-boot.run.profiles=persistente

# Painel com dados sintéticos
mvn spring-boot:run -Dspring-boot.run.profiles=demo

# Gerar o executável
mvn clean package
java -jar target/sistema-hospitalar-api-0.2.0.jar --spring.profiles.active=persistente
```

Não misture o perfil `demo` com perfis persistentes. No H2 em arquivo, mantenha o mesmo diretório de execução ou defina uma URL estável em `DB_URL` para não criar outro banco acidentalmente. Não apague `data` se desejar preservar os registros.

PostgreSQL: crie o banco `hospital`, defina `DB_URL`, `DB_USER` e `DB_PASSWORD` no ambiente e execute `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`. URL típica: `jdbc:postgresql://127.0.0.1:5432/hospital`. Não foram incluídas credenciais. O perfil foi configurado, mas não validado contra um servidor PostgreSQL real. `ddl-auto=update` serve ao trabalho acadêmico; produção exige migrações versionadas.

## Pessoa 1 — consultas e cirurgias

- Agendamento integrado em `/telas/agendamento` e acompanhamento em `/telas/atendimentos`.
- Rotina exige clínico geral; especializada exige especialista da mesma área; cirurgia exige cirurgião e sala ativa.
- Duração de 1 a 1440 minutos. Padrão da API: consulta 30 minutos; cirurgia 60 minutos. No formulário, a duração é explícita: ajuste para a cirurgia desejada.
- Conflitos por intervalo de profissional, paciente e sala, incluindo consultas versus cirurgias e passagem pela meia-noite. Intervalos são `[início, fim)`: um atendimento pode começar quando o anterior termina.
- Cancelamento e não comparecimento liberam reservas. Registros concluídos mantêm seus horários históricos.
- Consultas e cirurgias futuras não podem ser agendadas no passado. Procedimento já realizado pode ser registrado com data efetiva passada.
- Bloqueios transacionais de profissional, paciente e sala reduzem conflitos entre gravações concorrentes nos fluxos de agendamento.
- Testes JUnit de regras, transições, exceções, REST e formulários.

## Pessoa 2 — internações e quartos

- Cadastro e disponibilidade em `/telas/quartos`. Entrada, histórico e alta em `/telas/internacoes`.
- O sistema impede internações duplicadas e quartos acima da capacidade. A alta libera o leito e preserva o quarto e as datas no histórico.

## Pessoa 3 — cadastros, emergências e banco

- Cadastros e listagens de pacientes e profissionais ligados ao backend existente, com validação e mensagens de erro.
- Cadastro/listagem de salas cirúrgicas e quartos, sem dados fixos nas telas integradas.
- Emergência: registrar, iniciar e concluir; fila por prioridade decrescente, desempate pela chegada.
- Perfis separados permitem que as outras pessoas continuem no H2 em memória enquanto a persistência é integrada.
- Teste abre dois contextos completos da aplicação, encerrando o primeiro e reabrindo o banco em arquivo para confirmar paciente, profissional, sala e consulta.

## Pessoa 4 — histórico, filtros e indicadores

- Histórico individual inclui consultas, cirurgias, emergências e internações.
- Filtros por profissional, situação e período; quartos com vaga em `/telas/quartos`.
- Consultas realizadas por período = status `CONCLUIDA`, com limites de data inclusivos.
- Totais por modalidade e profissional incluem todos os registros do período, inclusive cancelados. Não representam apenas atendimentos concluídos.
- Quartos disponíveis = com pelo menos uma vaga; ocupados = sem vagas, seguindo o modelo original. Um quarto parcialmente ocupado pode continuar disponível. Também são exibidos leitos livres e ocupados.
- Ocupação dos quartos é atual, não histórica, e não muda com o filtro de período.
- `Predicate`, `Function`, referências de método e Streams nas consultas e cálculos.
- `demo.sql` insere dados diretamente no banco isolado. Para novembro de 2026: 2 consultas realizadas, 6 atendimentos no período, 1 quarto com vaga, 1 sem vaga, 2 leitos livres e 1 ocupado.

## API — acréscimos

| Recurso | Uso |
|---|---|
| `GET /consultas?profissionalId=...&status=...` | Consultas por profissional/situação |
| `GET /atendimentos` | Filtros opcionais `pacienteId`, `profissionalId`, `situacao`, `inicio`, `fim` |
| `GET /indicadores?inicio=2026-11-01&fim=2026-11-30` | Indicadores do painel |
| `GET /salas-cirurgicas` / `POST /salas-cirurgicas` | Listar e cadastrar salas |
| `POST /consultas` | Campo opcional novo: `duracaoMinutos` |
| `POST /profissionais/{id}/procedimentos` | Novos campos: `salaCirurgicaId` obrigatório, `duracaoMinutos` opcional |

Exemplo de consulta:

```json
{"tipo":"ROTINA","pacienteId":1,"profissionalId":1,"data":"2030-01-01","horario":"10:00","duracaoMinutos":30,"motivo":"Avaliação"}
```

Exemplo de cirurgia (o profissional na URL deve ser cirurgião):

```json
{"pacienteId":1,"salaCirurgicaId":1,"dataHoraPrevista":"2030-01-01T14:00:00","duracaoMinutos":90,"descricao":"Procedimento programado","tipoCirurgia":"Geral"}
```

Os IDs são exemplos: cadastre ou consulte os registros antes. Regras inválidas retornam 400 e recursos inexistentes 404 nas operações testadas. Os demais endpoints originais foram mantidos, incluindo internação e alta.

## Commits e validação

- [Plano de commits por pessoa, mensagens e arquivos](doc/planejamento/COMMITS.md)
- [Checklist de requisitos](doc/planejamento/REQUISITOS.md)
- [Relatório dos testes executados](doc/planejamento/VALIDACAO.md)
- [Manifesto JSON dos commits](doc/planejamento/commits.json)

O ZIP inclui o histórico `.git` com o projeto original e os commits desta atualização. Para inspecionar:

```bash
git log --oneline
git show --stat <hash>
git show --name-only <hash>
```

Autores técnicos `Pessoa 1`, `Pessoa 3` e `Pessoa 4` são rótulos de responsabilidade, não assinaturas das pessoas reais. Nenhum commit foi enviado a um repositório remoto. Não é necessário repetir commits que já estão no ZIP; use o plano para revisar ou reproduzir a divisão no repositório da equipe.

O ZIP contém fontes, testes, recursos, documentos originais e histórico Git. Não inclui JDK, Maven, dependências baixadas, banco com dados pessoais ou diretório `target`. O executável é gerado com `mvn package`.
