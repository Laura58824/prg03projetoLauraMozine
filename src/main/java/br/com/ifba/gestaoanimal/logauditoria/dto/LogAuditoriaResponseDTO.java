package br.com.ifba.gestaoanimal.logauditoria.dto;

import br.com.ifba.gestaoanimal.logauditoria.entity.LogAuditoria;
import java.time.LocalDateTime;
import lombok.Data;

// Dados de um log devolvidos pela API (usuário só com id e login, sem senha)
@Data
public class LogAuditoriaResponseDTO {

    private Long id;
    private String acao;
    private LocalDateTime dataHora;
    private String ip;
    private Long usuarioId;
    private String usuarioLogin;

    public static LogAuditoriaResponseDTO fromEntity(LogAuditoria log) {
        LogAuditoriaResponseDTO dto = new LogAuditoriaResponseDTO();
        dto.setId(log.getId());
        dto.setAcao(log.getAcao());
        dto.setDataHora(log.getDataHora());
        dto.setIp(log.getIp());
        if (log.getUsuario() != null) {
            dto.setUsuarioId(log.getUsuario().getId());
            dto.setUsuarioLogin(log.getUsuario().getLogin());
        }
        return dto;
    }
}
