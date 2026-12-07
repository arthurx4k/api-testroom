package com.cefet.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255, unique = true)
    private String email;

    @Column(nullable = false, length = 255)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CargoUsuario cargo;

    @OneToOne(mappedBy = "usuario")
    private Professor professor;

    @Column(name = "email_verificado")
    private Boolean emailVerificado;

    @Column(name = "codigo_verificacao", length = 255)
    private String codigoVerificacao;

    @Column(name = "codigo_verificacao_expiracao")
    private LocalDateTime codigoVerificacaoExpiracao;

    @Column(name = "tentativas_verificacao")
    private Integer tentativasVerificacao;
}
