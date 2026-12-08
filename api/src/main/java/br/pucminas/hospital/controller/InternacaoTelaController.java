package br.pucminas.hospital.controller;

import br.pucminas.hospital.model.SituacaoQuarto;
import br.pucminas.hospital.service.PacienteService;
import br.pucminas.hospital.service.ProfissionalService;
import br.pucminas.hospital.service.QuartoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/telas/internacoes")
public class InternacaoTelaController {
    private final InternacaoController internacoes;
    private final PacienteService pacientes;
    private final ProfissionalService profissionais;
    private final QuartoService quartos;

    public InternacaoTelaController(InternacaoController internacoes, PacienteService pacientes,
                                    ProfissionalService profissionais, QuartoService quartos) {
        this.internacoes = internacoes;
        this.pacientes = pacientes;
        this.profissionais = profissionais;
        this.quartos = quartos;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pacientes", pacientes.listar());
        model.addAttribute("profissionais", profissionais.listar(null, null, null));
        model.addAttribute("quartos", quartos.listar(SituacaoQuarto.DISPONIVEL));
        model.addAttribute("registros", internacoes.listar(null));
        return "internacoes";
    }

    @PostMapping
    public String internar(@ModelAttribute InternacaoController.InternacaoRequest dados,
                           RedirectAttributes avisos) {
        internacoes.internar(dados);
        avisos.addFlashAttribute("mensagem", "Internação registrada.");
        return "redirect:/telas/internacoes";
    }

    @PostMapping("/{id}/alta")
    public String registrarAlta(@PathVariable Long id, @RequestParam LocalDate dataAlta,
                                RedirectAttributes avisos) {
        internacoes.registrarAlta(id, new InternacaoController.AltaRequest(dataAlta));
        avisos.addFlashAttribute("mensagem", "Alta registrada e vaga liberada.");
        return "redirect:/telas/internacoes";
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, ResponseStatusException.class})
    public String tratarErro(RuntimeException erro, RedirectAttributes avisos) {
        avisos.addFlashAttribute("erro", erro instanceof ResponseStatusException e ? e.getReason() : erro.getMessage());
        return "redirect:/telas/internacoes";
    }
}
