package br.pucminas.hospital.service;

import br.pucminas.hospital.model.Internacao;
import br.pucminas.hospital.repository.AtendimentoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class InternacaoService {

    private final EntityManager entityManager;
    private final AtendimentoRepository atendimentoRepository;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;
    private final QuartoService quartoService;

    public InternacaoService(AtendimentoRepository atendimentoRepository, PacienteService pacienteService,
                             ProfissionalService profissionalService, QuartoService quartoService, EntityManager entityManager) {
        this.entityManager = entityManager;
        this.atendimentoRepository = atendimentoRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
        this.quartoService = quartoService;
    }

    public List<Internacao> listar(Boolean ativas) {
        return atendimentoRepository.listar(Internacao.class).stream()
                .filter(i -> ativas == null || i.estaAtiva() == ativas)
                .toList();
    }

    public Internacao buscar(Long id) {
        return atendimentoRepository.findById(id)
                .filter(Internacao.class::isInstance)
                .map(Internacao.class::cast)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Internação não encontrada."));
    }

    @Transactional
    public Internacao internar(Long pacienteId, Long profissionalId, Long quartoId, Internacao internacao) {
        var paciente = pacienteService.buscar(pacienteId);
        entityManager.lock(paciente, LockModeType.PESSIMISTIC_WRITE);
        boolean jaInternado = atendimentoRepository.findByPacienteId(pacienteId).stream()
                .filter(Internacao.class::isInstance)
                .map(Internacao.class::cast)
                .anyMatch(Internacao::estaAtiva);
        if (jaInternado) {
            throw new IllegalStateException("O paciente já possui uma internação ativa.");
        }
        internacao.setPaciente(paciente);
        internacao.setProfissional(profissionalService.buscar(profissionalId));
        internacao.setQuarto(quartoService.buscar(quartoId));
        entityManager.refresh(internacao.getQuarto(), LockModeType.PESSIMISTIC_WRITE);
        if (internacao.getHorario() == null) {
            internacao.setHorario(LocalTime.now().withSecond(0).withNano(0));
        }
        internacao.registrarEntrada();
        return atendimentoRepository.save(internacao);
    }

    @Transactional
    public Internacao registrarAlta(Long id, LocalDate dataAlta) {
        Internacao internacao = buscar(id);
        entityManager.flush();
        entityManager.refresh(internacao, LockModeType.PESSIMISTIC_WRITE);
        entityManager.refresh(internacao.getQuarto(), LockModeType.PESSIMISTIC_WRITE);
        internacao.registrarAlta(dataAlta);
        return internacao;
    }
}
