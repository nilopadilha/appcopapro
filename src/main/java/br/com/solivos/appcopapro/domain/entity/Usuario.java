package br.com.solivos.appcopapro.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String nome;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String senha;
    
    @Column(name = "saldo_moedas", nullable = false)
    @Builder.Default
    private BigDecimal saldoMoedas = BigDecimal.ZERO;
    
    @Column(name = "criado_em", updatable = false)
    @Builder.Default
    private OffsetDateTime criadoEm = OffsetDateTime.now();

    public void adicionarSaldo(BigDecimal valor) {
        if (valor != null) {
            this.saldoMoedas = this.saldoMoedas.add(valor);
        }
    }

    public void debitarSaldo(BigDecimal valor) {
        if (valor != null) {
            this.saldoMoedas = this.saldoMoedas.subtract(valor);
        }
    }
}
