package tg.DocVers.SiteCliente.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tg.DocVers.SiteCliente.Entity.CicloCobranca;

public record ContratacaoDTO(
        @NotBlank String plano, // código: ESSENCIAL, PROFISSIONAL, REDE
        @NotNull CicloCobranca ciclo,
        @Valid @NotNull InstituicaoDados instituicao,
        @Valid @NotNull EnderecoDados endereco,
        @Valid @NotNull UsuarioDados usuario) {

    public record InstituicaoDados(
            @NotBlank String cnpj,
            @NotBlank String razaoSocial,
            @NotBlank String nomeFantasia,
            @NotBlank @Email String emailInstitucional,
            String telefone) {}

    public record EnderecoDados(
            @NotBlank String cep,
            @NotBlank String logradouro,
            @NotBlank String numero,
            String complemento,
            @NotBlank String bairro,
            @NotBlank String cidade,
            @NotBlank @Size(min = 2, max = 2) String uf) {}

    public record UsuarioDados(
            @NotBlank String nome,
            @NotBlank @Email String email,
            String telefone,
            @NotBlank String senha) {}
}