package br.com.solivos.appcopapro.domain.dto;

import java.util.List;
import org.springframework.lang.NonNull;

public record PacoteAbertoDto(
    @NonNull List<CardDto> cards
) {}
