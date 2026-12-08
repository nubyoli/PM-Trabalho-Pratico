package br.pucminas.hospital.repository;

import br.pucminas.hospital.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Profissional x where x.id = :id")
    java.util.Optional<Profissional> bloquear(@org.springframework.data.repository.query.Param("id") Long id);


    boolean existsByRegProf(String regProf);
}
