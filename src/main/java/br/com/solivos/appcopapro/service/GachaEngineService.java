package br.com.solivos.appcopapro.service;

import br.com.solivos.appcopapro.domain.dto.CardDto;
import br.com.solivos.appcopapro.domain.dto.PacoteAbertoDto;
import br.com.solivos.appcopapro.domain.entity.JogadorCard;
import br.com.solivos.appcopapro.domain.entity.Usuario;
import br.com.solivos.appcopapro.domain.entity.UsuarioAlbum;
import br.com.solivos.appcopapro.domain.enums.StatusAlbum;
import br.com.solivos.appcopapro.domain.enums.TipoCard;
import br.com.solivos.appcopapro.repository.JogadorCardRepository;
import br.com.solivos.appcopapro.repository.UsuarioAlbumRepository;
import br.com.solivos.appcopapro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.lang.NonNull;

import java.security.SecureRandom;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GachaEngineService {

    private static final int CARDS_POR_PACOTE = 10;
    private static final double PROBABILIDADE_REGULAR = 0.82;
    private static final double PROBABILIDADE_DESTAQUE = 0.97; // 0.82 + 0.15
    
    private final JogadorCardRepository cardRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioAlbumRepository albumRepository;
    private final SecureRandom random = new SecureRandom();

    @Cacheable(value = "cardsAtivos", key = "#tipoCard.name()")
    public List<JogadorCard> buscarCardsAtivosPorTipo(@NonNull TipoCard tipoCard) {
        return cardRepository.findByEstaAtivoTrueAndTipoCard(tipoCard);
    }

    @Transactional
    public PacoteAbertoDto abrirPacote(@NonNull UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        List<CardDto> cardsSorteados = new ArrayList<>(CARDS_POR_PACOTE);
        List<UsuarioAlbum> atualizacoesAlbum = new ArrayList<>(CARDS_POR_PACOTE);

        for (int i = 0; i < CARDS_POR_PACOTE; i++) {
            TipoCard tipoSorteado = sortearTipoCard();
            List<JogadorCard> poolCards = buscarCardsAtivosPorTipo(tipoSorteado);
            
            if (poolCards.isEmpty()) {
                throw new IllegalStateException("Não há cards ativos disponíveis para o tipo: " + tipoSorteado);
            }
            
            JogadorCard cardSorteado = poolCards.get(random.nextInt(poolCards.size()));
            
            cardsSorteados.add(new CardDto(
                    cardSorteado.getId(),
                    cardSorteado.getNome(),
                    cardSorteado.getCodigoVisual(),
                    cardSorteado.getTipoCard(),
                    cardSorteado.getImagemUrl()
            ));

            processarPosseDoCard(usuario, cardSorteado, atualizacoesAlbum);
        }

        albumRepository.saveAll(atualizacoesAlbum);

        return new PacoteAbertoDto(cardsSorteados);
    }

    private TipoCard sortearTipoCard() {
        double sorteio = random.nextDouble();
        if (sorteio < PROBABILIDADE_REGULAR) {
            return TipoCard.REGULAR;
        } else if (sorteio < PROBABILIDADE_DESTAQUE) {
            return TipoCard.DESTAQUE;
        } else {
            return TipoCard.REVELACAO;
        }
    }

    private void processarPosseDoCard(Usuario usuario, JogadorCard cardSorteado, List<UsuarioAlbum> atualizacoes) {
        boolean jaProcessadaNestePacote = atualizacoes.stream()
                .anyMatch(a -> a.getJogadorCard().getId().equals(cardSorteado.getId()) && a.getStatus() == StatusAlbum.COLADA);

        if (!jaProcessadaNestePacote) {
            Optional<UsuarioAlbum> coladaOpt = albumRepository.findByUsuarioIdAndJogadorCardIdAndStatus(
                    usuario.getId(), cardSorteado.getId(), StatusAlbum.COLADA);
                    
            if (coladaOpt.isEmpty()) {
                atualizacoes.add(UsuarioAlbum.builder()
                        .usuario(usuario)
                        .jogadorCard(cardSorteado)
                        .status(StatusAlbum.COLADA)
                        .quantidade(1)
                        .build());
                return;
            }
        }
        
        Optional<UsuarioAlbum> repetidaExistente = atualizacoes.stream()
                .filter(a -> a.getJogadorCard().getId().equals(cardSorteado.getId()) && a.getStatus() == StatusAlbum.REPETIDA)
                .findFirst();
                
        if (repetidaExistente.isPresent()) {
            repetidaExistente.get().incrementarQuantidade();
        } else {
            Optional<UsuarioAlbum> repetidaDb = albumRepository.findByUsuarioIdAndJogadorCardIdAndStatus(
                    usuario.getId(), cardSorteado.getId(), StatusAlbum.REPETIDA);
                    
            if (repetidaDb.isPresent()) {
                UsuarioAlbum rep = repetidaDb.get();
                rep.incrementarQuantidade();
                atualizacoes.add(rep);
            } else {
                atualizacoes.add(UsuarioAlbum.builder()
                        .usuario(usuario)
                        .jogadorCard(cardSorteado)
                        .status(StatusAlbum.REPETIDA)
                        .quantidade(1)
                        .build());
            }
        }
    }
}
