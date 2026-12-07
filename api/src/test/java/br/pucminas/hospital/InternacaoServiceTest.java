package br.pucminas.hospital;

import br.pucminas.hospital.model.*;
import br.pucminas.hospital.service.InternacaoService;
import br.pucminas.hospital.service.QuartoService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testeInternacao")
@Transactional
class InternacaoServiceTest {
    @Autowired EntityManager banco;
    @Autowired InternacaoService internacoes;
    @Autowired QuartoService quartos;

    private Quarto criarQuarto(int numero) {
        Quarto quarto = new Quarto();
        quarto.setNumIdentificacao(numero);
        quarto.setAndar(1);
        quarto.setTipo(TipoQuarto.UTI);
        quarto.setCapMax(1);
        return quartos.criar(quarto);
    }

    @Test
    void bloqueiaSegundaInternacaoMesmoEmOutroQuarto() {
        Internacao registro = internar();
        Long outro = criarQuarto(102).getId();
        var erro = assertThrows(IllegalStateException.class, () -> internacoes.internar(
                registro.getPaciente().getId(), registro.getProfissional().getId(), outro, new Internacao()));
        assertTrue(erro.getMessage().contains("internação ativa"));
    }

    @Test
    void preservaHistoricoELiberaVagaNoBanco() {
        Long id = internar().getId();
        banco.flush();
        banco.clear();
        assertFalse(internacoes.buscar(id).getQuarto().possuiVaga());
        internacoes.registrarAlta(id, LocalDate.of(2026, 10, 2));
        banco.flush();
        banco.clear();
        Internacao registro = internacoes.buscar(id);
        assertEquals(101, registro.getQuarto().getNumIdentificacao());
        assertEquals(LocalDate.of(2026, 10, 1), registro.getDataEntrada());
        assertEquals(LocalDate.of(2026, 10, 2), registro.getDataEfetAlta());
        assertTrue(registro.getQuarto().possuiVaga());
    }

    private Internacao internar() {
        Paciente paciente = new Paciente();
        paciente.setNome("Paciente teste");
        banco.persist(paciente);
        ClinicoGeral medico = new ClinicoGeral();
        medico.setNome("Profissional teste");
        medico.setRegProf("CRM-12345");
        banco.persist(medico);
        Internacao registro = new Internacao();
        registro.setDataEntrada(LocalDate.of(2026, 10, 1));
        registro.setDataPrevistaAlta(LocalDate.of(2026, 10, 3));
        return internacoes.internar(paciente.getId(), medico.getId(), criarQuarto(101).getId(), registro);
    }
}
