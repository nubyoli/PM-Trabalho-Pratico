package br.pucminas.hospital.service;
import br.pucminas.hospital.exception.AtendimentoIndisponivelException;
import br.pucminas.hospital.model.*;
import br.pucminas.hospital.repository.AtendimentoRepository;
import org.springframework.stereotype.Service;
import java.util.Objects;
@Service
public class AgendamentoService {
 private final AtendimentoRepository repository;
 public AgendamentoService(AtendimentoRepository repository){this.repository=repository;}
 public static boolean reservaHorario(Atendimento a){
  return a.reservaHorario();
 }
 public static boolean sobrepoe(Atendimento a, Atendimento b){return a.inicio().isBefore(b.fim()) && b.inicio().isBefore(a.fim());}
 public void validar(Atendimento novo){
  novo.validarCondicoes();
  for(Atendimento a:repository.findAll()){
   if(!reservaHorario(a) || a.getId()!=null && a.getId().equals(novo.getId()) || !sobrepoe(novo,a)) continue;
   if(Objects.equals(a.getProfissional().getId(),novo.getProfissional().getId())) throw new AtendimentoIndisponivelException("O profissional já possui atendimento nesse intervalo.");
   if(Objects.equals(a.getPaciente().getId(),novo.getPaciente().getId())) throw new AtendimentoIndisponivelException("O paciente já possui atendimento nesse intervalo.");
   if(a instanceof ProcedimentoCirurgico x && novo instanceof ProcedimentoCirurgico y && Objects.equals(x.getSalaCirurgica().getId(),y.getSalaCirurgica().getId())) throw new AtendimentoIndisponivelException("A sala cirúrgica já está reservada nesse intervalo.");
  }
 }
}
