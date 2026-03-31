package com.logrisk.projetoApp.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.logrisk.projetoApp.model.Rota;
import com.logrisk.projetoApp.model.Usuario;
import com.logrisk.projetoApp.repository.RotaRepository;
import com.logrisk.projetoApp.repository.UsuarioRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class GestaoLogisticaController {

    @Autowired private UsuarioRepository userRepo;
    @Autowired private RotaRepository rotaRepo;
    
    @PostMapping("/login/verificar")
    public ResponseEntity<?> verificarAcesso(@RequestBody Usuario userReq) {
        return userRepo.findByEmail(userReq.getEmail())
            .map(u -> ResponseEntity.ok(u))
            .orElse(ResponseEntity.status(404).build());
    }

    @PostMapping("/login/entrar")
    public ResponseEntity<?> login(@RequestBody Usuario loginReq) {
        return userRepo.findByEmail(loginReq.getEmail())
            .map(u -> {
                if (u.getSenha().equals(loginReq.getSenha()) && u.isAtivo()) {
                    return ResponseEntity.ok(u);
                }
                return ResponseEntity.status(401).body("Senha incorreta ou usuário inativo");
            })
            .orElse(ResponseEntity.status(404).body("Usuário não encontrado"));
    }

    @PatchMapping("/login/primeiro-acesso/{id}")
    public ResponseEntity<?> definirSenha(@PathVariable Long id, @RequestBody String novaSenha) {
        return userRepo.findById(id).map(u -> {
            u.setSenha(novaSenha);
            u.setPrimeiroAcesso(false);
            userRepo.save(u);
            return ResponseEntity.ok(u);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/logrisk/usuarios")
    public List<Usuario> logriskListarUsuarios() { 
        return userRepo.findAll(); 
    }
    
    @PostMapping("/logrisk/usuarios")
    public ResponseEntity<Usuario> logriskSalvarUsuario(@RequestBody Usuario dados) {
        if (dados.getId() != null) {
            return userRepo.findById(dados.getId()).map(usuarioExistente -> {
                if (dados.getNome() != null) usuarioExistente.setNome(dados.getNome());
                if (dados.getPlacaCaminhao() != null) usuarioExistente.setPlacaCaminhao(dados.getPlacaCaminhao());
                
                usuarioExistente.setAtivo(dados.isAtivo());
                
                return ResponseEntity.ok(userRepo.save(usuarioExistente));
            }).orElse(ResponseEntity.notFound().build());
        }
        return ResponseEntity.ok(userRepo.save(dados));
    }

    @DeleteMapping("/logrisk/usuarios/{id}")
    public void logriskDeletarUsuario(@PathVariable Long id) { 
        userRepo.deleteById(id); 
    }

    @PostMapping("/cargill/rotas")
    public ResponseEntity<?> cargillCriarRota(@RequestBody Rota r) { 
        if (r.getOrigem() == null || r.getOrigem().trim().isEmpty() || 
            r.getDestino() == null || r.getDestino().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Origem e Destino são obrigatórios!");
        }
        return ResponseEntity.ok(rotaRepo.save(r)); 
    }

    @GetMapping("/cargill/rotas")
    public List<Rota> cargillListarRotas() { 
        return rotaRepo.findAll(); 
    }

    @PatchMapping("/cargill/rotas/{id}/atribuir/{motoristaId}")
    public ResponseEntity<Rota> atribuirMotorista(@PathVariable Long id, @PathVariable Long motoristaId) {
        return rotaRepo.findById(id).map(rota -> {
            return userRepo.findById(motoristaId).map(motorista -> {
                rota.setMotorista(motorista);
                return ResponseEntity.ok(rotaRepo.save(rota));
            }).orElse(ResponseEntity.notFound().build());
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cargill/rotas/exportar")
    public ResponseEntity<String> exportarRelatorio() {
        List<Rota> rotas = rotaRepo.findAll();
        StringBuilder csv = new StringBuilder();
        csv.append("ID;Origem;Destino;Status;Motorista;Placa;Foto Chegada;Foto Saida\n");
        for (Rota r : rotas) {
            csv.append(r.getId()).append(";")
               .append(r.getOrigem() != null ? r.getOrigem() : "-").append(";")
               .append(r.getDestino() != null ? r.getDestino() : "-").append(";")
               .append(r.getStatus()).append(";")
               .append(r.getMotorista() != null ? r.getMotorista().getNome() : "Nao Atribuido").append(";")
               .append(r.getMotorista() != null ? r.getMotorista().getPlacaCaminhao() : "-").append(";")
               .append(r.getFotoChegada() != null ? r.getFotoChegada() : "-").append(";")
               .append(r.getFotoSaida() != null ? r.getFotoSaida() : "-").append("\n");
        }
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=relatorio_logistica.csv")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .body(csv.toString());
    }

    @DeleteMapping("/cargill/rotas/{id}")
    public ResponseEntity<?> deletarRota(@PathVariable Long id) {
        return rotaRepo.findById(id).map(rota -> {
            rotaRepo.delete(rota);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/motorista/rotas/{motoristaId}")
    public List<Rota> listarMinhasRotas(@PathVariable Long motoristaId) {
        Usuario motorista = new Usuario();
        motorista.setId(motoristaId);
        return rotaRepo.findByMotorista(motorista);
    }

    @PatchMapping("/motorista/rotas/{id}/fotos")
    public ResponseEntity<Rota> atualizarFotos(@PathVariable Long id, 
                        @RequestParam(required = false) String fotoChegada, 
                        @RequestParam(required = false) String fotoSaida) {
        return rotaRepo.findById(id).map(r -> {
            if (fotoChegada != null) r.setFotoChegada(fotoChegada);
            if (fotoSaida != null) r.setFotoSaida(fotoSaida);
            r.setStatus("EM_ANDAMENTO");
            return ResponseEntity.ok(rotaRepo.save(r));
        }).orElse(ResponseEntity.notFound().build());
    }
}