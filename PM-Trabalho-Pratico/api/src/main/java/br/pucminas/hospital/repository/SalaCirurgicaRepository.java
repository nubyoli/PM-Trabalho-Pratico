package br.pucminas.hospital.repository;
import br.pucminas.hospital.model.SalaCirurgica;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SalaCirurgicaRepository extends JpaRepository<SalaCirurgica,Long>{
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from SalaCirurgica x where x.id = :id")
    java.util.Optional<SalaCirurgica> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
}
