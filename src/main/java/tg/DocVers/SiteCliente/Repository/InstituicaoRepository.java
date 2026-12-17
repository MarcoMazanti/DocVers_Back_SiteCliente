package tg.DocVers.SiteCliente.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tg.DocVers.SiteCliente.Entity.Instituicao;

import java.util.Optional;

@Repository
public interface InstituicaoRepository extends JpaRepository<Instituicao, Long> {
    boolean existsByCnpj(String cnpj);
    Optional<Instituicao> findByClientId(String clientId);
}
