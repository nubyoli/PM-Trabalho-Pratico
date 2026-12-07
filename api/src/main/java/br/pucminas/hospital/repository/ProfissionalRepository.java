package br.pucminas.hospital.repository;

import br.pucminas.hospital.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
<<<<<<< HEAD
=======
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Profissional x where x.id = :id")
    java.util.Optional<Profissional> bloquear(@org.springframework.data.repository.query.Param("id") Long id);

>>>>>>> 9b82416 (feat: completar agendamento e validar conflitos de paciente profissional e sala)

    boolean existsByRegProf(String regProf);
}
