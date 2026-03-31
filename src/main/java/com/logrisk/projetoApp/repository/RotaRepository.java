package com.logrisk.projetoApp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.logrisk.projetoApp.model.Rota;
import com.logrisk.projetoApp.model.Usuario;

public interface RotaRepository extends JpaRepository<Rota, Long> {
    List<Rota> findByMotorista(Usuario motorista);
}
