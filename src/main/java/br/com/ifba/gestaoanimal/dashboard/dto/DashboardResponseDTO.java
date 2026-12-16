package br.com.ifba.gestaoanimal.dashboard.dto;

import java.math.BigDecimal;
import lombok.Data;

// Números da tela inicial. Os campos que o usuário não tem permissão para ver vão como null
// (ex: o voluntário não vê adoções nem doações).
@Data
public class DashboardResponseDTO {

    private Long totalAnimais;            // animais ativos
    private Long animaisDisponiveis;
    private Long animaisAdotados;
    private Long adocoesPendentes;
    private Long totalDoacoes;            // quantidade de doações recebidas
    private Long doacoesAguardando;       // avisadas pelo site, esperando a equipe confirmar
    private BigDecimal valorDoacoesFinanceiras;
    private Long ocorrenciasAbertas;
    private Long solicitacoesPendentes;
}
