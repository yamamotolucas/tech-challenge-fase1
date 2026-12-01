package br.com.fiap.usermanager.dto.endereco;

import br.com.fiap.usermanager.entity.Endereco;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoPatchRequest(

        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP inválido.")
        String cep,

        @Size(min = 2, max = 100, message = "A cidade deve ter entre 2 e 100 caracteres.")
        String cidade,

        @Size(min = 2, max = 150, message = "A rua deve ter entre 2 e 150 caracteres.")
        String rua,

        @Size(max = 10, message = "O número deve ter até 10 caracteres.")
        String numero,

        @Size(max = 100, message = "O complemento deve ter até 100 caracteres.")
        String complemento
) {
        public void aplicarEm(Endereco destino) {
                if (cep != null) destino.setCep(cep);
                if (cidade != null) destino.setCidade(cidade);
                if (rua != null) destino.setRua(rua);
                if (numero != null) destino.setNumero(numero);
                if (complemento != null) destino.setComplemento(complemento);
        }
}