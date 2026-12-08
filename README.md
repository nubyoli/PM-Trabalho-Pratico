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

- [Checklist de requisitos](doc/planejamento/REQUISITOS.md)
- [Relatório dos testes executados](doc/planejamento/VALIDACAO.md)

