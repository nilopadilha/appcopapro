package br.com.solivos.appcopapro.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "selecoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Selecao {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String nome;
    
    @Column(nullable = false, unique = true, length = 3)
    private String codigo;
    
    @Column(nullable = false, length = 1)
    private String grupo;
}
