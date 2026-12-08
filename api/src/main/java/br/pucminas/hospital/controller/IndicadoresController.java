package br.pucminas.hospital.controller;
import br.pucminas.hospital.model.Atendimento;import br.pucminas.hospital.service.IndicadoresService;
import org.springframework.web.bind.annotation.*;import java.time.LocalDate;import java.util.List;
@RestController public class IndicadoresController {
 private final IndicadoresService service;public IndicadoresController(IndicadoresService service){this.service=service;}
 @GetMapping("/indicadores") public IndicadoresService.Painel painel(@RequestParam(required=false) LocalDate inicio,@RequestParam(required=false) LocalDate fim){return service.painel(inicio,fim);}
 @GetMapping("/atendimentos") public List<Atendimento> listar(@RequestParam(required=false) Long pacienteId,@RequestParam(required=false) Long profissionalId,@RequestParam(required=false) String situacao,@RequestParam(required=false) LocalDate inicio,@RequestParam(required=false) LocalDate fim){return service.filtrar(pacienteId,profissionalId,situacao,inicio,fim);}
 @ExceptionHandler({IllegalArgumentException.class,IllegalStateException.class}) @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST) public String erro(RuntimeException e){return e.getMessage();}
}
