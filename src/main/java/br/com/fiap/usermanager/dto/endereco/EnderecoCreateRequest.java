package br.com.fiap.usermanager.dto.endereco;

import br.com.fiap.usermanager.entity.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoCreateRequest(

        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "Informe um CEP válido.")
        String cep,

        @NotBlank(message = "A cidade é obrigatória.")
        @Size(min = 2, max = 100, message = "A cidade deve ter entre 2 e 100 caracteres.")
        String cidade,

        @NotBlank(message = "A rua é obrigatória.")
        @Size(min = 2, max = 150, message = "A rua deve ter entre 2 e 150 caracteres.")
        String rua,

        @NotBlank(message = "O número é obrigatório.")
        @Size(max = 10, message = "O número deve ter até 10 caracteres.")
        String numero,

        @Size(max = 100, message = "O complemento deve ter até 100 caracteres.")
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
