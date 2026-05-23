package br.com.solivos.appcopapro.repository;

import br.com.solivos.appcopapro.domain.entity.UsuarioAlbum;
import br.com.solivos.appcopapro.domain.enums.StatusAlbum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioAlbumRepository extends JpaRepository<UsuarioAlbum, UUID> {
    Optional<UsuarioAlbum> findByUsuarioIdAndJogadorCardIdAndStatus(UUID usuarioId, UUID jogadorCardId, StatusAlbum status);
}
