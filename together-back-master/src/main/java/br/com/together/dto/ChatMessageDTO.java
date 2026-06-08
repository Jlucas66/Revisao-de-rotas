package br.com.together.dto;

import br.com.together.model.MensagemChat;
import br.com.together.model.TipoMensagem;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChatMessageDTO(
        String id,
        String conteudo,
        String tipo,
        RemetenteDTO remetente,
        OffsetDateTime enviadaEm,
        Map<String, String> metadata
) {

    public record RemetenteDTO(
            String id,
            String nome,
            String fotoPerfil
    ) {}

    public static ChatMessageDTO from(MensagemChat mensagem) {
        boolean isSistema = mensagem.getTipo() == TipoMensagem.SISTEMA;

        RemetenteDTO remetenteDTO = null;
        if (!isSistema && mensagem.getRemetente() != null) {
            remetenteDTO = new RemetenteDTO(
                    mensagem.getRemetente().getId(),
                    mensagem.getRemetente().getNome(),
                    mensagem.getRemetente().getFotoPerfil()
            );
        }

        Map<String, String> metadata = null;
        if (isSistema && mensagem.getMetadata() != null) {
            metadata = mensagem.getMetadata();
        }

        return new ChatMessageDTO(
                mensagem.getId(),
                mensagem.getConteudo(),
                isSistema ? "SISTEMA" : "USUARIA",
                remetenteDTO,
                mensagem.getDataEnvio(),
                metadata
        );
    }
}