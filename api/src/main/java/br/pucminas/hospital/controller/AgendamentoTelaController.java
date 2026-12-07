package br.pucminas.hospital.controller;
import br.pucminas.hospital.model.*;
import br.pucminas.hospital.repository.SalaCirurgicaRepository;
import br.pucminas.hospital.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.*;
@Controller
public class AgendamentoTelaController {
 private final ConsultaController consultas; private final ProfissionalController profissionais;
 private final PacienteService pacientes; private final ProfissionalService equipe; private final SalaCirurgicaRepository salas;
 public AgendamentoTelaController(ConsultaController consultas, ProfissionalController profissionais, PacienteService pacientes, ProfissionalService equipe, SalaCirurgicaRepository salas){this.consultas=consultas;this.profissionais=profissionais;this.pacientes=pacientes;this.equipe=equipe;this.salas=salas;}
 @GetMapping("/telas/agendamento") public String tela(Model m){m.addAttribute("pacientes",pacientes.listar());m.addAttribute("profissionais",equipe.listar(null,null,null));m.addAttribute("salas",salas.findAll());return "agendamento";}
 @PostMapping("/telas/agendamento") public String agendar(@RequestParam String modalidade,@RequestParam Long pacienteId,@RequestParam Long profissionalId,@RequestParam LocalDate data,@RequestParam LocalTime horario,@RequestParam int duracaoMinutos,@RequestParam String motivo,@RequestParam(defaultValue="") String especialidade,@RequestParam(required=false) Long salaCirurgicaId,RedirectAttributes flash){
  try{
   if("CIRURGIA".equals(modalidade)) profissionais.registrarProcedimento(profissionalId,new ProfissionalController.ProcedimentoRequest(pacienteId,LocalDateTime.of(data,horario),null,motivo,especialidade,null,null,salaCirurgicaId,duracaoMinutos));
   else consultas.agendar(new ConsultaController.ConsultaRequest(modalidade,pacienteId,profissionalId,data,horario,motivo,especialidade,duracaoMinutos));
   flash.addFlashAttribute("sucesso","Agendamento salvo.");
  }catch(RuntimeException e){flash.addFlashAttribute("erro",e.getMessage());}
  return "redirect:/telas/agendamento";
 }
}
