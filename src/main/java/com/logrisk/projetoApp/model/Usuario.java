package com.logrisk.projetoApp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;
    private String senha;
    private String nome;
    private LocalDate dataNascimento;
    private String celular;
    private String placaCaminhao;

    @Enumerated(EnumType.STRING)
    private Perfil tipoPerfil;

    private boolean ativo = true;
    private boolean primeiroAcesso = true;
}
