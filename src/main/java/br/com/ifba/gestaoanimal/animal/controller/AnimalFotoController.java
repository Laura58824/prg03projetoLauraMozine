package br.com.ifba.gestaoanimal.animal.controller;

import br.com.ifba.gestaoanimal.animal.entity.AnimalFoto;
import br.com.ifba.gestaoanimal.animal.service.AnimalFotoService;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

// Foto do animal. O upload usa multipart/form-data com o campo "arquivo".
@RestController
@RequestMapping("/api/animais/{id}/foto")
public class AnimalFotoController {

    @Autowired
    private AnimalFotoService fotoService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    // PUT /api/animais/5/foto  (envia ou troca a foto)
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('CADASTRAR_ANIMAL', 'EDITAR_ANIMAL')")
    public ResponseEntity<Void> enviar(@PathVariable Long id, @RequestParam("arquivo") MultipartFile arquivo) {
        fotoService.salvar(id, arquivo);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Enviou foto do animal (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }

    // GET /api/animais/5/foto  (devolve a imagem; qualquer usuário logado pode ver)
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> ver(@PathVariable Long id) {
        AnimalFoto foto = fotoService.buscar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(foto.getTipo()))
                .cacheControl(CacheControl.noCache())
                .body(foto.getDados());
    }

    @DeleteMapping
    @PreAuthorize("hasAuthority('EDITAR_ANIMAL')")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        fotoService.remover(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Removeu a foto do animal (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }
}
