package br.pucminas.hospital.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpServletRequest;
@Controller public class EntradaTelaController {
 @GetMapping({"/","/index.html","/pages/**"}) public String entrada(HttpServletRequest request){String path=request.getRequestURI();String tela="painel";
 if(path.contains("pacientes"))tela="pacientes";else if(path.contains("profissionais"))tela="profissionais";else if(path.contains("quartos"))tela="quartos";else if(path.contains("agenda/"))tela="atendimentos";else if(path.contains("cadastro/cadastro"))tela="agendamento";else if(path.contains("atendimentos"))tela="atendimentos";
 return "redirect:/telas/"+tela;}
}
