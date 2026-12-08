package br.pucminas.hospital.controller;
import br.pucminas.hospital.model.SalaCirurgica;
import br.pucminas.hospital.repository.SalaCirurgicaRepository;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/salas-cirurgicas")
public class SalaCirurgicaController {
 private final SalaCirurgicaRepository salas;
 public SalaCirurgicaController(SalaCirurgicaRepository salas){this.salas=salas;}
 @GetMapping public List<SalaCirurgica> listar(){return salas.findAll();}
 @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
 public SalaCirurgica criar(@Valid @RequestBody SalaCirurgica sala){return salas.save(sala);}
}
