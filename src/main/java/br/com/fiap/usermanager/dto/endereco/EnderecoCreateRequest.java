package br.com.fiap.usermanager.dto.endereco;

import br.com.fiap.usermanager.entity.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EnderecoCreateRequest(

        @NotBlank(message = "O CEP é obrigatório")
        @Pattern(
                regexp = "\\d{5}-?\\d{3}",
                message = "Informe um CEP válido"
        )
        String cep,

        @NotBlank(message = "A cidade é obrigatória")
        String cidade,

        @NotBlank(message = "A rua é obrigatória")
        String rua,

        @NotBlank(message = "O número é obrigatório")
        String numero,

        String complemento
) {
    public Endereco toEntity() {
        Endereco endereco = new Endereco();
        endereco.setCep(cep);
        endereco.setCidade(cidade);
        endereco.setRua(rua);
        endereco.setNumero(numero);
        endereco.setComplemento(complemento);
        return endereco;
    }
}
