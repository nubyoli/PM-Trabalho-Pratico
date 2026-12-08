package br.pucminas.hospital.service;
import br.pucminas.hospital.model.*;import br.pucminas.hospital.repository.*;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.*;import java.util.*;import java.util.function.*;import java.util.stream.Collectors;
@Service
public class IndicadoresService {
 private final AtendimentoRepository atendimentos; private final QuartoRepository quartos;
 public IndicadoresService(AtendimentoRepository atendimentos,QuartoRepository quartos){this.atendimentos=atendimentos;this.quartos=quartos;}
 public record Painel(long consultasRealizadas,Map<String,Long> atendimentosPorModalidade,Map<String,Long> atendimentosPorProfissional,long quartosDisponiveis,long quartosOcupados,long leitosDisponiveis,long leitosOcupados){}
 public static String situacao(Atendimento a){
  if(a instanceof Consulta c)return c.getStatus().name();if(a instanceof ProcedimentoCirurgico p)return p.getStatus().name();if(a instanceof AtendimentoEmergencia e)return e.getStatus().name();return ((Internacao)a).estaAtiva()?"ATIVA":"ALTA";
 }
 private Predicate<Atendimento> periodo(LocalDate inicio,LocalDate fim){if(inicio!=null && fim!=null && inicio.isAfter(fim))throw new IllegalArgumentException("O início não pode ser posterior ao fim.");return a->(inicio==null || !a.getData().isBefore(inicio)) && (fim==null || !a.getData().isAfter(fim));}
 @Transactional(readOnly=true)
 public List<Atendimento> filtrar(Long pacienteId,Long profissionalId,String situacao,LocalDate inicio,LocalDate fim){
  return filtrar(pacienteId, profissionalId, situacao, inicio, fim, atendimento -> true);
 }

 @Transactional(readOnly=true)
 public List<Atendimento> filtrar(Long pacienteId, Long profissionalId, String situacao,
                                 LocalDate inicio, LocalDate fim, Predicate<Atendimento> modalidade) {
  Predicate<Atendimento> filtro = periodo(inicio, fim).and(modalidade);
  filtro=filtro.and(a->pacienteId==null || a.getPaciente().getId().equals(pacienteId)).and(a->profissionalId==null || a.getProfissional().getId().equals(profissionalId)).and(a->situacao==null || situacao.isBlank() || situacao(a).equalsIgnoreCase(situacao));
  return atendimentos.findAll().stream().filter(filtro).sorted(Comparator.comparing(Atendimento::inicio).reversed().thenComparing(Atendimento::getId)).toList();
 }
 @Transactional(readOnly=true)
 public Painel painel(LocalDate inicio,LocalDate fim){
  var lista=atendimentos.findAll().stream().filter(periodo(inicio,fim)).toList();var qs=quartos.findAll();
  Function<Atendimento,String> modalidade=Atendimento::getTipo;
  Function<Atendimento,String> profissional=a->a.getProfissional().getId()+" - "+a.getProfissional().getNome();
  long realizadas=lista.stream().filter(a->a instanceof Consulta c && c.getStatus()==StatusConsulta.CONCLUIDA).count();
  long disponiveis=qs.stream().filter(Quarto::possuiVaga).count();long ocupados=qs.size()-disponiveis;
  long leitosOcupados=qs.stream().mapToLong(q->q.getPacientesHospitalizados().size()).sum();
  long leitosDisponiveis=qs.stream().mapToLong(q->q.getCapMax()-q.getPacientesHospitalizados().size()).sum();
  return new Painel(realizadas,agrupar(lista,modalidade),agrupar(lista,profissional),disponiveis,ocupados,leitosDisponiveis,leitosOcupados);
 }
 private Map<String,Long> agrupar(List<Atendimento> lista,Function<Atendimento,String> chave){return lista.stream().collect(Collectors.groupingBy(chave,TreeMap::new,Collectors.counting()));}
}
