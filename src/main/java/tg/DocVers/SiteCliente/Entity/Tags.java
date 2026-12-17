package tg.DocVers.SiteCliente.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "tags")
public class Tags {
    @Id
    private int id;
    private Long idInstituicao;
    private String tag;

    public Tags(Long idInstituicao, String tag) {
        this.idInstituicao = idInstituicao;
        this.setTag(tag);
    }

    public Tags(int id, Long idInstituicao, String tag) {
        this.id = id;
        this.idInstituicao = idInstituicao;
        this.setTag(tag);
    }

    public void setTag(String tag) {
        this.tag = tag.toUpperCase().replace(" ", "_");
    }

    // Esta API não é responsável pelo CRUD das tags, mas sim a API que as instituições conectam nos seus sites
}
