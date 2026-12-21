package tg.DocVers.SiteCliente.DTO;

import tg.DocVers.SiteCliente.Entity.StatusContrato;

import java.time.LocalDate;

public record MeDTO(UsuarioInfo usuario, InstituicaoInfo instituicao, ContratoInfo contrato) {
    public record UsuarioInfo(Long id, String nome, String email) {}

    public record InstituicaoInfo(Long id, String tipo, String nomeFantasia, String razaoSocial, String cnpj) {}

    // contrato pode ser null (instituição sem contrato)
    public record ContratoInfo(StatusContrato status, LocalDate dataFim, boolean vigente) {}
}