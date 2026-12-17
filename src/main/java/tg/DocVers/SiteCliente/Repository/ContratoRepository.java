package tg.DocVers.SiteCliente.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tg.DocVers.SiteCliente.Entity.Contrato;

@Repository
public interface ContratoRepository extends JpaRepository<Long, Contrato> {
}
