# Mapeamento da atualização

- Java 17 / Spring Boot / JPA; frontend original HTML/CSS sem integração.
- Consultas e emergências já possuem endpoints e transições; faltam conflitos de paciente e sala.
- Procedimentos não têm sala nem duração.
- H2 é em memória; nenhum teste JUnit existente.
- Painel e listagens exibem dados fixos.
- Integração será servida pela própria API com templates HTML e formulários, sem exigir outro servidor.
- Conflitos serão calculados por intervalos [início, fim), com duração padrão de 30 minutos para consulta e 60 para cirurgia.
