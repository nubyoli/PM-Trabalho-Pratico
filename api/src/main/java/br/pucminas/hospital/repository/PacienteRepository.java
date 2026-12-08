package br.pucminas.hospital.repository;

import br.pucminas.hospital.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Paciente x where x.id = :id")
    java.util.Optional<Paciente> bloquear(@org.springframework.data.repository.query.Param("id") Long id);


    boolean existsByCpf(String cpf);
}
