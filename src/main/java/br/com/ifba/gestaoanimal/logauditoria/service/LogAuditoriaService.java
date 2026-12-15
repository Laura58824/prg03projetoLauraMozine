package br.com.ifba.gestaoanimal.logauditoria.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.logauditoria.entity.LogAuditoria;
import br.com.ifba.gestaoanimal.logauditoria.repository.LogAuditoriaRepository;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogAuditoriaService implements LogAuditoriaIService {

    @Autowired
    private LogAuditoriaRepository logAuditoriaRepository;

    @Override
    @Transactional
    public LogAuditoria registrar(Usuario usuario, String acao) {
        return registrar(usuario, acao, null);
    }

    @Override
    @Transactional
    public LogAuditoria registrar(Usuario usuario, String acao, String ip) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuario e obrigatorio para registrar log de auditoria.");
        if (acao == null || acao.isBlank())
            throw new IllegalArgumentException("Acao e obrigatoria para registrar log de auditoria.");

        LogAuditoria log = new LogAuditoria();
        log.setUsuario(usuario);
        log.setAcao(acao);
        log.setIp(ip);
        log.setDataHora(LocalDateTime.now());

        return logAuditoriaRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LogAuditoria> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return logAuditoriaRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public LogAuditoria findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return logAuditoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Log de auditoria nao encontrado com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LogAuditoria> findByUsuario(Long usuarioId) {
        if (usuarioId == null)
            throw new IllegalArgumentException("ID do usuario nao pode ser nulo.");
        return logAuditoriaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LogAuditoria> findByAcao(String acao) {
        if (acao == null || acao.isBlank())
            throw new IllegalArgumentException("Acao nao pode ser vazia.");
        return logAuditoriaRepository.findByAcaoContainingIgnoreCase(acao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LogAuditoria> findByPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null)
            throw new IllegalArgumentException("Periodo (inicio e fim) e obrigatorio.");
        if (fim.isBefore(inicio))
            throw new IllegalArgumentException("Data final nao pode ser anterior a data inicial.");
        return logAuditoriaRepository.findByDataHoraBetween(inicio, fim);
    }
}