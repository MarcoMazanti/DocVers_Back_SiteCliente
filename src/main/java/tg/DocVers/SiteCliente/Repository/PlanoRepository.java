package tg.DocVers.SiteCliente.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tg.DocVers.SiteCliente.Entity.Plano;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanoRepository extends JpaRepository<Plano, Long> {
    List<Plano> findByAtivoTrueOrderByOrdemAsc();
    Optional<Plano> findByCodigoAndAtivoTrue(String codigo);
}
