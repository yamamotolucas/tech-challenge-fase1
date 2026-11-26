package br.com.fiap.usermanager.dto.user;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizarSenhaRequest(

        @NotBlank(message = "A senha atual é obrigatória.")
        String senhaAtual,

        @NotBlank(message = "A nova senha é obrigatória.")
        String novaSenha,

        @NotBlank(message = "A confirmação da nova senha é obrigatória.")
        String confirmaSenha
) {
    @AssertTrue(message = "A confirmação deve ser igual à nova senha.")
    public boolean isSenhasConferem() {
        if (novaSenha == null || confirmaSenha == null) {
            return true;
        }
        return novaSenha.equals(confirmaSenha);
    }
}