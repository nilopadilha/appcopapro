package br.com.solivos.appcopapro.domain.entity;

import br.com.solivos.appcopapro.domain.enums.StatusAlbum;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "usuarios_albuns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioAlbum {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_card_id", nullable = false)
    private JogadorCard jogadorCard;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAlbum status;
    
    @Column(nullable = false)
    @Builder.Default
    private int quantidade = 1;
    
    @Column(name = "adquirido_em", updatable = false)
    @Builder.Default
    private OffsetDateTime adquiridoEm = OffsetDateTime.now();

    public void incrementarQuantidade() {
        this.quantidade++;
    }
    
    public void decrementarQuantidade() {
        if (this.quantidade > 0) {
            this.quantidade--;
        }
    }
    
    public void marcarComoHistorico() {
        this.status = StatusAlbum.HISTORICA;
    }
}
