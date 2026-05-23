package br.com.solivos.appcopapro.domain.entity;

import br.com.solivos.appcopapro.domain.enums.TipoCard;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "jogadores_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JogadorCard {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "selecao_id", nullable = false)
    private Selecao selecao;
    
    @Column(nullable = false)
    private String nome;
    
    @Column(name = "codigo_visual", nullable = false, length = 10)
    private String codigoVisual;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_card", nullable = false)
    private TipoCard tipoCard;
    
    @Column(name = "esta_ativo", nullable = false)
    @Builder.Default
    private boolean estaAtivo = true;
    
    @Column(name = "imagem_url")
    private String imagemUrl;
    
    @Column(name = "criado_em", updatable = false)
    @Builder.Default
    private OffsetDateTime criadoEm = OffsetDateTime.now();
}
