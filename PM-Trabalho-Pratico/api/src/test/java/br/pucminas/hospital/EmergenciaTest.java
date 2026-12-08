package br.pucminas.hospital;
import br.pucminas.hospital.model.*;import br.pucminas.hospital.service.*;import br.pucminas.hospital.repository.*;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;import java.time.*;import java.util.*;
class EmergenciaTest {
 AtendimentoEmergencia emergencia(PrioridadeEmergencia prioridade,int hora){var e=new AtendimentoEmergencia();e.setPrioridade(prioridade);e.setData(LocalDate.of(2030,1,1));e.setHorario(LocalTime.of(hora,0));return e;}
 @Test void ordenaPorPrioridadeEAntiguidade(){var repo=mock(AtendimentoRepository.class, CALLS_REAL_METHODS);var baixa=emergencia(PrioridadeEmergencia.BAIXA,8);var criticaNova=emergencia(PrioridadeEmergencia.CRITICA,10);var criticaAntiga=emergencia(PrioridadeEmergencia.CRITICA,9);when(repo.findAll()).thenReturn(List.of(baixa,criticaNova,criticaAntiga));var s=new ConsultaService(repo,null,null,null,null,null);assertEquals(List.of(criticaAntiga,criticaNova,baixa),s.listarEmergencias(StatusEmergencia.AGUARDANDO_AVALIACAO));}
 @Test void validaTransicoes(){var e=emergencia(PrioridadeEmergencia.ALTA,9);assertThrows(IllegalStateException.class,e::concluir);e.iniciar();assertThrows(IllegalStateException.class,e::iniciar);e.concluir();assertEquals(StatusEmergencia.CONCLUIDO,e.getStatus());}
}
