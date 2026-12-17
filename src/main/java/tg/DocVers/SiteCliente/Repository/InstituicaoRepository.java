package tg.DocVers.SiteCliente.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tg.DocVers.SiteCliente.Entity.Instituicao;

@Repository
public interface InstituicaoRepository extends JpaRepository<Long, Instituicao> {
}
