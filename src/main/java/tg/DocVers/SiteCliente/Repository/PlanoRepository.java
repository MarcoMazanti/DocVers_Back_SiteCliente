package tg.DocVers.SiteCliente.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tg.DocVers.SiteCliente.Entity.Plano;

@Repository
public interface PlanoRepository extends JpaRepository<Long, Plano> {
}
