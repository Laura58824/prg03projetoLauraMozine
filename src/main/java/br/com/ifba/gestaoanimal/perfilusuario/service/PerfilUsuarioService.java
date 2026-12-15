package br.com.ifba.gestaoanimal.perfilusuario.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.perfilusuario.repository.PerfilUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilUsuarioService implements PerfilUsuarioIService {

    @Autowired
    private PerfilUsuarioRepository perfilUsuarioRepository;

    @Override
    @Transactional
    public PerfilUsuario save(PerfilUsuario perfil) {
        if (perfil == null || perfil.getDescricao() == null || perfil.getDescricao().isBlank())
            throw new IllegalArgumentException("Descricao do perfil e obrigatoria.");
        if (perfilUsuarioRepository.findByDescricao(perfil.getDescricao()).isPresent())
            throw new IllegalStateException("Ja existe um perfil com essa descricao.");
        return perfilUsuarioRepository.save(perfil);
    }

    @Override
    @Transactional
    public PerfilUsuario update(PerfilUsuario perfil) {
        if (perfil == null || perfil.getDescricao() == null || perfil.getDescricao().isBlank())
            throw new IllegalArgumentException("Descricao do perfil e obrigatoria.");
        PerfilUsuario original = findById(perfil.getId()); // 404 se não existir
        original.setDescricao(perfil.getDescricao());
        original.setPermissoes(perfil.getPermissoes());
        return perfilUsuarioRepository.save(original);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id); // 404 se não existir
        perfilUsuarioRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilUsuario> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return perfilUsuarioRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilUsuario findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return perfilUsuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Perfil nao encontrado com id: " + id));
    }
}
