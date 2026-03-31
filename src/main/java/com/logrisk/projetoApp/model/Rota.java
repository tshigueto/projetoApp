package com.logrisk.projetoApp.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String origem;
    private String destino;
    private String status;

    @ManyToOne
    @JoinColumn(name = "motorista_id", nullable = true)
    private Usuario motorista;

    private String fotoChegada;
    private String fotoSaida;
}
