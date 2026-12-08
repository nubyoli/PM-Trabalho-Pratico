package br.pucminas.hospital.controller;
import br.pucminas.hospital.model.*;import br.pucminas.hospital.service.*;
import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;import org.springframework.web.servlet.mvc.support.RedirectAttributes;import java.time.LocalDate;
@Controller public class IndicadoresTelaController {
 private final IndicadoresService service;private final PacienteService pacientes;private final ProfissionalService profissionais;private final ConsultaController consultas;
 public IndicadoresTelaController(IndicadoresService service,PacienteService pacientes,ProfissionalService profissionais,ConsultaController consultas){this.service=service;this.pacientes=pacientes;this.profissionais=profissionais;this.consultas=consultas;}
 @GetMapping("/telas/painel") public String painel(@RequestParam(required=false) LocalDate inicio,@RequestParam(required=false) LocalDate fim,Model m){try{m.addAttribute("painel",service.painel(inicio,fim));}catch(IllegalArgumentException e){m.addAttribute("erro",e.getMessage());m.addAttribute("painel",service.painel(null,null));}m.addAttribute("inicio",inicio);m.addAttribute("fim",fim);return "painel";}
 @GetMapping("/telas/atendimentos")
 public String lista(@RequestParam(required = false) Long profissionalId,
                     @RequestParam(required = false) String situacao,
                     @RequestParam(required = false) LocalDate inicio,
                     @RequestParam(required = false) LocalDate fim,
                     @RequestParam(defaultValue = "false") boolean somenteConsultas, Model m) {
     try {
         m.addAttribute("registros", service.filtrar(null, profissionalId, situacao, inicio, fim,
                 atendimento -> !somenteConsultas || atendimento instanceof Consulta));
     } catch (IllegalArgumentException e) {
         m.addAttribute("erro", e.getMessage());
         m.addAttribute("registros", java.util.List.of());
     }
     m.addAttribute("somenteConsultas", somenteConsultas);
     m.addAttribute("profissionais", profissionais.listar(null, null, null));
     m.addAttribute("profissionalId", profissionalId);
     m.addAttribute("situacao", situacao);
     m.addAttribute("inicio", inicio);
     m.addAttribute("fim", fim);
     return "atendimentos";
 }
 @GetMapping("/telas/historico/{id}") public String historico(@PathVariable Long id,Model m){m.addAttribute("paciente",pacientes.buscar(id));m.addAttribute("registros",service.filtrar(id,null,null,null,null));return "historico";}
 @PostMapping("/telas/atendimentos/{id}/{acao}") public String acao(@PathVariable Long id,@PathVariable String acao,@RequestParam(defaultValue="") String observacoes,RedirectAttributes f){try{switch(acao){case "confirmar":consultas.confirmar(id);break;case "iniciar":consultas.iniciar(id);break;case "concluir":consultas.concluir(id,observacoes);break;case "cancelar":consultas.cancelar(id);break;case "nao-compareceu":consultas.marcarNaoCompareceu(id);break;default:throw new IllegalArgumentException("Ação inválida.");}f.addFlashAttribute("sucesso","Situação atualizada.");}catch(RuntimeException e){f.addFlashAttribute("erro",e.getMessage());}return "redirect:/telas/atendimentos";}
 @PostMapping("/telas/cirurgias/{profissionalId}/{id}/{acao}") public String cirurgia(@PathVariable Long profissionalId,@PathVariable Long id,@PathVariable String acao,RedirectAttributes f){try{switch(acao){case "iniciar":profissionais.iniciarProcedimento(profissionalId,id);break;case "concluir":profissionais.concluirProcedimento(profissionalId,id,null);break;case "cancelar":profissionais.cancelarProcedimento(profissionalId,id);break;default:throw new IllegalArgumentException("Ação inválida.");}f.addFlashAttribute("sucesso","Cirurgia atualizada.");}catch(RuntimeException e){f.addFlashAttribute("erro",e.getMessage());}return "redirect:/telas/atendimentos";}
}
