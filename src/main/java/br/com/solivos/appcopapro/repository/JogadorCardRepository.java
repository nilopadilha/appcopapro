package br.com.solivos.appcopapro.repository;

import br.com.solivos.appcopapro.domain.entity.JogadorCard;
import br.com.solivos.appcopapro.domain.enums.TipoCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JogadorCardRepository extends JpaRepository<JogadorCard, UUID> {
    List<JogadorCard> findByEstaAtivoTrueAndTipoCard(TipoCard tipoCard);
}
