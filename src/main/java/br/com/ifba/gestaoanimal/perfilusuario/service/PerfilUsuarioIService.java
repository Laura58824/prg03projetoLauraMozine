package br.com.ifba.gestaoanimal.perfilusuario.service;

import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PerfilUsuarioIService {
    PerfilUsuario save(PerfilUsuario perfil);
    PerfilUsuario update(PerfilUsuario perfil);
    void delete(Long id);
    Page<PerfilUsuario> findAll(Pageable pageable);
    PerfilUsuario findById(Long id);
}