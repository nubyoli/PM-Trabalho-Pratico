package br.pucminas.hospital;

import br.pucminas.hospital.exception.QuartoSemVagasException;
import br.pucminas.hospital.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class InternacaoTest {
    private final Quarto quarto = new Quarto();
    private final LocalDate entrada = LocalDate.of(2026, 10, 1);

    private Internacao internacao(long id) {
        Paciente paciente = new Paciente();
        ReflectionTestUtils.setField(paciente, "id", id);
        Internacao registro = new Internacao();
        registro.setPaciente(paciente);
        registro.setProfissional(new ClinicoGeral());
        registro.setQuarto(quarto);
        registro.setDataEntrada(entrada);
        registro.setHorario(LocalTime.NOON);
        registro.setDataPrevistaAlta(entrada.plusDays(3));
        return registro;
    }

    @Test
    void ultimaVagaSoReabreDepoisDaAlta() {
        quarto.setCapMax(2);
        Internacao primeira = internacao(1);
        primeira.registrarEntrada();
        assertTrue(quarto.possuiVaga());
        internacao(2).registrarEntrada();
        assertEquals(SituacaoQuarto.OCUPADO, quarto.getSituacao());
        assertThrows(QuartoSemVagasException.class, internacao(3)::registrarEntrada);
        assertEquals(2, quarto.getPacientesHospitalizados().size());

        primeira.registrarAlta(entrada.plusDays(1));
        assertEquals(SituacaoQuarto.DISPONIVEL, quarto.getSituacao());
        assertEquals(1, quarto.getPacientesHospitalizados().size());
        assertThrows(IllegalStateException.class, () -> primeira.registrarAlta(entrada.plusDays(2)));
        assertEquals(entrada.plusDays(1), primeira.getDataEfetAlta());
    }

    @Test
    void altaAnteriorAEntradaMantemLeitoOcupado() {
        quarto.setCapMax(1);
        Internacao registro = internacao(1);
        registro.registrarEntrada();
        assertThrows(IllegalArgumentException.class, () -> registro.registrarAlta(entrada.minusDays(1)));
        assertTrue(registro.estaAtiva());
        assertFalse(quarto.possuiVaga());
    }
}
