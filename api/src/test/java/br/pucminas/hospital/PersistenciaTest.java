package br.pucminas.hospital;
import br.pucminas.hospital.model.Paciente;import br.pucminas.hospital.repository.PacienteRepository;
import org.junit.jupiter.api.Test;import org.junit.jupiter.api.io.TempDir;import org.springframework.boot.builder.SpringApplicationBuilder;import java.nio.file.Path;import static org.junit.jupiter.api.Assertions.*;
class PersistenciaTest {
 Path dir;
 @Test void mantemRegistroAposReiniciarContexto() throws Exception{dir=java.nio.file.Files.createTempDirectory(Path.of("target"),"persistencia-test-");String url="jdbc:h2:file:"+dir.resolve("hospital").toAbsolutePath()+";DB_CLOSE_ON_EXIT=FALSE";Long id; Long profissionalId; Long salaId; Long consultaId;
  try(var c=new SpringApplicationBuilder(SistemaHospitalarApplication.class).profiles("persistente").run("--server.port=0","--spring.datasource.url="+url)){
   var p=new Paciente();p.setNome("Teste persistência");p.setCpf("52998224725");id=c.getBean(PacienteRepository.class).saveAndFlush(p).getId();
   var medico=new br.pucminas.hospital.model.ClinicoGeral();medico.setNome("Profissional persistente");medico.setRegProf("PERSIST-1");var equipe=c.getBean(br.pucminas.hospital.repository.ProfissionalRepository.class);medico=equipe.saveAndFlush(medico);profissionalId=medico.getId();
   var sala=new br.pucminas.hospital.model.SalaCirurgica();sala.setNome("Sala persistente");salaId=c.getBean(br.pucminas.hospital.repository.SalaCirurgicaRepository.class).saveAndFlush(sala).getId();
   var consulta=new br.pucminas.hospital.model.ConsultaRotina();consulta.setPaciente(p);consulta.setProfissional(medico);consulta.setMotivo("Persistência");consulta.setData(java.time.LocalDate.of(2030,1,1));consulta.setHorario(java.time.LocalTime.NOON);consultaId=c.getBean(br.pucminas.hospital.repository.AtendimentoRepository.class).saveAndFlush(consulta).getId();
  }
  try(var c=new SpringApplicationBuilder(SistemaHospitalarApplication.class).profiles("persistente").run("--server.port=0","--spring.datasource.url="+url)){
   assertEquals("Teste persistência",c.getBean(PacienteRepository.class).findById(id).orElseThrow().getNome());
   assertTrue(c.getBean(br.pucminas.hospital.repository.ProfissionalRepository.class).existsById(profissionalId));
   assertTrue(c.getBean(br.pucminas.hospital.repository.SalaCirurgicaRepository.class).existsById(salaId));
   assertEquals("Persistência",((br.pucminas.hospital.model.Consulta)c.getBean(br.pucminas.hospital.repository.AtendimentoRepository.class).findById(consultaId).orElseThrow()).getMotivo());
  }
 }
}
