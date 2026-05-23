package br.com.solivos.appcopapro.domain.dto;

import java.util.UUID;
import br.com.solivos.appcopapro.domain.enums.TipoCard;
import org.springframework.lang.NonNull;

public record CardDto(
    @NonNull UUID id,
    @NonNull String nome,
    @NonNull String codigoVisual,
    @NonNull TipoCard tipoCard,
    String imagemUrl
) {}
