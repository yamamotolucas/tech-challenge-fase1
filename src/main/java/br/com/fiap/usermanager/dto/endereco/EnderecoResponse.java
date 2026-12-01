package br.com.fiap.usermanager.dto.endereco;

import br.com.fiap.usermanager.entity.Endereco;
import io.swagger.v3.oas.annotations.media.Schema;

public record EnderecoResponse(

        String cep,

        String cidade,

        String rua,

        String numero,

        String complemento
) {

    public static EnderecoResponse toDto(Endereco endereco) {
        if (endereco == null) return null;

        return new EnderecoResponse(
                endereco.getCep(),
                endereco.getCidade(),
                endereco.getRua(),
                endereco.getNumero(),
                endereco.getComplemento()
        );
    }
}