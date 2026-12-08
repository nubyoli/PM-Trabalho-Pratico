package br.pucminas.hospital;
import br.pucminas.hospital.exception.AtendimentoIndisponivelException;
import br.pucminas.hospital.exception.ProfissionalIncompativelException;
import br.pucminas.hospital.model.*;
import br.pucminas.hospital.repository.AtendimentoRepository;
import br.pucminas.hospital.service.AgendamentoService;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;import java.util.*;
class AgendamentoTest {
 AtendimentoRepository repository=mock(AtendimentoRepository.class); AgendamentoService service=new AgendamentoService(repository);
 Paciente paciente(long id){Paciente p=mock(Paciente.class);when(p.getId()).thenReturn(id);return p;}
 ClinicoGeral medico(long id){ClinicoGeral p=mock(ClinicoGeral.class);when(p.getId()).thenReturn(id);return p;}
 ConsultaRotina consulta(long paciente,long medico,int hora,int minuto){ConsultaRotina c=new ConsultaRotina();c.setPaciente(paciente(paciente));c.setProfissional(medico(medico));c.setData(LocalDate.of(2030,1,1));c.setHorario(LocalTime.of(hora,minuto));c.setMotivo("Avaliação");return c;}
 ProcedimentoCirurgico cirurgia(long paciente,long medico,long sala){ProcedimentoCirurgico c=new ProcedimentoCirurgico();Cirurgiao p=mock(Cirurgiao.class);when(p.getId()).thenReturn(medico);SalaCirurgica s=mock(SalaCirurgica.class);when(s.getId()).thenReturn(sala);when(s.isAtiva()).thenReturn(true);c.setPaciente(paciente(paciente));c.setProfissional(p);c.setSalaCirurgica(s);c.setDataHoraPrevista(LocalDateTime.of(2030,1,1,10,0));c.setDescricao("Teste");c.setTipoCirurgia("Geral");return c;}
 @Test void recusaProfissionalSobreposto(){var existente=consulta(1,1,10,0);when(repository.findAll()).thenReturn(List.of(existente));assertThrows(AtendimentoIndisponivelException.class,()->service.validar(consulta(2,1,10,15)));}
 @Test void recusaPacienteComOutroProfissional(){var existente=consulta(1,1,10,0);when(repository.findAll()).thenReturn(List.of(existente));assertThrows(AtendimentoIndisponivelException.class,()->service.validar(consulta(1,2,10,15)));}
 @Test void aceitaIntervalosAdjacentes(){var existente=consulta(1,1,10,0);when(repository.findAll()).thenReturn(List.of(existente));assertDoesNotThrow(()->service.validar(consulta(1,1,10,30)));}
 @Test void cancelamentoLiberaHorario(){var c=consulta(1,1,10,0);c.cancelar();when(repository.findAll()).thenReturn(List.of(c));assertDoesNotThrow(()->service.validar(consulta(1,1,10,0)));}
 @Test void naoComparecimentoLiberaHorario(){var c=consulta(1,1,10,0);c.marcarNaoCompareceu();when(repository.findAll()).thenReturn(List.of(c));assertDoesNotThrow(()->service.validar(consulta(1,1,10,0)));}
 @Test void recusaSalaComOutraEquipe(){var existente=cirurgia(1,1,1);when(repository.findAll()).thenReturn(List.of(existente));assertThrows(AtendimentoIndisponivelException.class,()->service.validar(cirurgia(2,2,1)));}
 @Test void cirurgiaCanceladaLiberaSala(){var c=cirurgia(1,1,1);c.cancelar();when(repository.findAll()).thenReturn(List.of(c));assertDoesNotThrow(()->service.validar(cirurgia(2,2,1)));}
 @Test void recusaPacienteEntreModalidades(){var existente=cirurgia(1,1,1);when(repository.findAll()).thenReturn(List.of(existente));assertThrows(AtendimentoIndisponivelException.class,()->service.validar(consulta(1,2,10,15)));}
 @Test void rotinaExigeClinico(){var c=consulta(1,1,10,0);c.setProfissional(new Cirurgiao());assertThrows(ProfissionalIncompativelException.class,c::validarCondicoes);}
 @Test void especializadaExigeMesmaArea(){var c=new ConsultaEspecializada();c.setPaciente(paciente(1));var e=new Especialista();e.setEspecialidade("Cardiologia");c.setProfissional(e);c.setData(LocalDate.now());c.setHorario(LocalTime.NOON);c.setMotivo("Teste");c.setEspecialidade("Ortopedia");assertThrows(ProfissionalIncompativelException.class,c::validarCondicoes);}
 @Test void recusaSalaInativa(){var c=cirurgia(1,1,1);when(c.getSalaCirurgica().isAtiva()).thenReturn(false);assertThrows(IllegalStateException.class,c::validarCondicoes);}
 @Test void recusaDuracaoInvalida(){var c=consulta(1,1,10,0);c.setDuracaoMinutos(0);assertThrows(IllegalArgumentException.class,c::validarCondicoes);}
 @Test void sobreposicaoCruzaMeiaNoite(){var c=consulta(1,1,23,45);var n=consulta(1,2,0,0);n.setData(c.getData().plusDays(1));when(repository.findAll()).thenReturn(List.of(c));assertThrows(AtendimentoIndisponivelException.class,()->service.validar(n));}
 @Test void transicoesConsulta(){var c=consulta(1,1,10,0);assertThrows(IllegalStateException.class,()->c.concluir(null));c.confirmar();c.iniciar();c.concluir("Concluído");assertEquals(StatusConsulta.CONCLUIDA,c.getStatus());assertThrows(IllegalStateException.class,c::cancelar);}
 @Test void transicoesCirurgia(){var c=cirurgia(1,1,1);assertThrows(IllegalStateException.class,c::concluir);c.iniciar();c.concluir();assertEquals(StatusProcedimento.CONCLUIDO,c.getStatus());assertThrows(IllegalStateException.class,c::cancelar);}

 @Test
 void cirurgiaExigeCirurgiao() {
     var procedimento = cirurgia(1, 1, 1);
     procedimento.setProfissional(medico(2));
     assertThrows(ProfissionalIncompativelException.class, procedimento::validarCondicoes);
 }

 @Test
 void aceitaEspecialistaDaAreaSolicitada() {
     var consulta = new ConsultaEspecializada();
     var especialista = new Especialista();
     especialista.setEspecialidade("Cardiologia");
     consulta.setProfissional(especialista);
     consulta.setPaciente(paciente(1));
     consulta.setData(LocalDate.now());
     consulta.setHorario(LocalTime.NOON);
     consulta.setMotivo("Avaliação");
     consulta.setEspecialidade("cardiologia");
     assertDoesNotThrow(consulta::validarCondicoes);
 }
}
