package br.pucminas.hospital.controller;
import br.pucminas.hospital.model.*;
import br.pucminas.hospital.service.*;
import br.pucminas.hospital.repository.SalaCirurgicaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
@Controller
public class CadastroTelaController {
 private final PacienteController pacientes; private final ProfissionalController profissionais; private final QuartoController quartos; private final SalaCirurgicaController salas; private final ConsultaController consultas;
 public CadastroTelaController(PacienteController pacientes,ProfissionalController profissionais,QuartoController quartos,SalaCirurgicaController salas,ConsultaController consultas){this.pacientes=pacientes;this.profissionais=profissionais;this.quartos=quartos;this.salas=salas;this.consultas=consultas;}
 @GetMapping("/telas/pacientes") public String pacientes(Model m){m.addAttribute("registros",pacientes.listar());return "pacientes";}
 @PostMapping("/telas/pacientes") public String paciente(@ModelAttribute Paciente paciente,RedirectAttributes f){return executar(()->pacientes.criar(paciente),"pacientes",f);}
 @GetMapping("/telas/profissionais") public String profissionais(Model m){m.addAttribute("registros",profissionais.listar(null,null,null));return "profissionais";}
 @PostMapping("/telas/profissionais") public String profissional(@RequestParam String categoria,@RequestParam String nome,@RequestParam String regProf,@RequestParam(defaultValue="") String especialidade,@RequestParam(defaultValue="") String telefone,@RequestParam(defaultValue="") String email,RedirectAttributes f){
  return executar(()->{Profissional p;
   switch(categoria){case "CLINICO_GERAL":p=new ClinicoGeral();break;case "ESPECIALISTA":var e=new Especialista();e.setEspecialidade(especialidade);p=e;break;case "CIRURGIAO":var c=new Cirurgiao();c.setAreaCirurgica(especialidade);p=c;break;default:throw new IllegalArgumentException("Categoria inválida.");}
   p.setNome(nome);p.setRegProf(regProf);p.setTelefone(telefone);p.setEmail(email);profissionais.criar(p);
  },"profissionais",f);
 }
 @GetMapping("/telas/salas") public String salas(Model m){m.addAttribute("registros",salas.listar());return "salas";}
 @PostMapping("/telas/salas") public String sala(@RequestParam String nome,RedirectAttributes f){return executar(()->{SalaCirurgica s=new SalaCirurgica();s.setNome(nome);salas.criar(s);},"salas",f);}
 @GetMapping("/telas/quartos") public String quartos(@RequestParam(required=false) SituacaoQuarto situacao,Model m){m.addAttribute("registros",quartos.listar(situacao));return "quartos";}
 @PostMapping("/telas/quartos") public String quarto(@ModelAttribute Quarto quarto,RedirectAttributes f){return executar(()->quartos.criar(quarto),"quartos",f);}
 @GetMapping("/telas/emergencias") public String emergencias(@RequestParam(defaultValue="AGUARDANDO_AVALIACAO") StatusEmergencia status,Model m){m.addAttribute("registros",consultas.listarEmergencias(status));m.addAttribute("pacientes",pacientes.listar());m.addAttribute("profissionais",profissionais.listar(null,null,null));return "emergencias";}
 @PostMapping("/telas/emergencias") public String emergencia(@RequestParam Long pacienteId,@RequestParam Long profissionalId,@RequestParam PrioridadeEmergencia prioridade,@RequestParam(defaultValue="") String observacoes,RedirectAttributes f){return executar(()->consultas.registrarEmergencia(new ConsultaController.EmergenciaRequest(pacienteId,profissionalId,prioridade,observacoes)),"emergencias",f);}
 @PostMapping("/telas/emergencias/{id}/{acao}") public String acaoEmergencia(@PathVariable Long id,@PathVariable String acao,RedirectAttributes f){return executar(()->{switch(acao){case "iniciar":consultas.iniciarEmergencia(id);break;case "concluir":consultas.concluirEmergencia(id,null);break;default:throw new IllegalArgumentException("Ação inválida.");}},"emergencias",f);}
 private String executar(Runnable r,String tela,RedirectAttributes f){try{r.run();f.addFlashAttribute("sucesso","Operação realizada.");}catch(RuntimeException e){f.addFlashAttribute("erro",e.getMessage());}return "redirect:/telas/"+tela;}
}
