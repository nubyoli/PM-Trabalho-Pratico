package br.pucminas.hospital;
import br.pucminas.hospital.service.*;import org.junit.jupiter.api.Test;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.context.SpringBootTest;import org.springframework.test.context.ActiveProfiles;import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;import java.time.LocalDate;
@SpringBootTest @ActiveProfiles("demo") @AutoConfigureMockMvc
class IndicadoresIntegrationTest {
 @Autowired IndicadoresService service;@Autowired MockMvc mvc;
 @Test void calculaPainelComRegistrosSql(){var p=service.painel(LocalDate.of(2026,11,1),LocalDate.of(2026,11,30));assertEquals(2,p.consultasRealizadas());assertEquals(6,p.atendimentosPorModalidade().values().stream().mapToLong(Long::longValue).sum());assertEquals(1,p.quartosDisponiveis());assertEquals(1,p.quartosOcupados());assertEquals(2,p.leitosDisponiveis());assertEquals(1,p.leitosOcupados());assertEquals(4,p.atendimentosPorProfissional().get("1001 - Clínico Demonstração"),p.atendimentosPorProfissional().toString());}
 @Test void filtraProfissionalESituacao(){assertEquals(2,service.filtrar(null,1001L,"CONCLUIDA",null,null).size());assertEquals(1,service.filtrar(null,1001L,"CANCELADA",null,null).size());}
 @Test void historicoIncluiTodasModalidades(){assertEquals(4,service.filtrar(1001L,null,null,null,null).size());assertEquals(3,service.filtrar(1002L,null,null,null,null).size());}
 @Test void periodoVazio(){assertEquals(0,service.painel(LocalDate.of(2050,1,1),LocalDate.of(2050,1,2)).consultasRealizadas());}
 @Test void periodoInvertidoRecusado(){assertThrows(IllegalArgumentException.class,()->service.painel(LocalDate.of(2026,12,1),LocalDate.of(2026,11,1)));}
 @Test void todasTelasRenderizamSemDadosFixos()throws Exception{for(String path:new String[]{"/telas/painel","/telas/pacientes","/telas/profissionais","/telas/agendamento","/telas/emergencias","/telas/quartos","/telas/salas","/telas/atendimentos","/telas/historico/1001"})mvc.perform(get(path)).andExpect(status().isOk());}
 @Test
 void telaFiltraSomenteConsultasDoProfissional() throws Exception {
     mvc.perform(get("/telas/atendimentos").param("profissionalId", "1001")
                     .param("somenteConsultas", "true"))
             .andExpect(status().isOk())
             .andExpect(model().attribute("registros", org.hamcrest.Matchers.hasSize(3)));
 }

 @Test void endpointsFiltros()throws Exception{mvc.perform(get("/consultas").param("profissionalId","1002")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));mvc.perform(get("/indicadores").param("inicio","2026-11-01").param("fim","2026-11-30")).andExpect(status().isOk()).andExpect(jsonPath("$.consultasRealizadas").value(2));mvc.perform(get("/quartos").param("situacao","DISPONIVEL")).andExpect(jsonPath("$.length()").value(1));}
}
