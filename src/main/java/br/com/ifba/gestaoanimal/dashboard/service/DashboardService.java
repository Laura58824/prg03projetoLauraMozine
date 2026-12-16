package br.com.ifba.gestaoanimal.dashboard.service;

import br.com.ifba.gestaoanimal.adocao.repository.AdocaoRepository;
import br.com.ifba.gestaoanimal.animal.repository.AnimalRepository;
import br.com.ifba.gestaoanimal.dashboard.dto.DashboardResponseDTO;
import br.com.ifba.gestaoanimal.doacao.repository.DoacaoRepository;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum;
import br.com.ifba.gestaoanimal.enums.StatusOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.StatusSolicitacaoEnum;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.ocorrencia.repository.OcorrenciaIRepository;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.repository.SolicitacaoVoluntarioRepository;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Monta os indicadores da tela inicial com contagens feitas no banco (COUNT/SUM).
// Cada indicador só é calculado se o perfil do usuário tiver permissão para ver aquele módulo.
@Service
public class DashboardService {

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private AdocaoRepository adocaoRepository;

    @Autowired
    private DoacaoRepository doacaoRepository;

    @Autowired
    private OcorrenciaIRepository ocorrenciaRepository;

    @Autowired
    private SolicitacaoVoluntarioRepository solicitacaoRepository;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @Transactional(readOnly = true)
    public DashboardResponseDTO gerarResumo() {
        DashboardResponseDTO dto = new DashboardResponseDTO();

        if (sessaoUsuario.temPermissao("VISUALIZAR_ANIMAL")) {
            dto.setTotalAnimais(animalRepository.countByAtivoTrue());
            dto.setAnimaisDisponiveis(animalRepository.countByStatusAndAtivoTrue(StatusAnimalEnum.DISPONIVEL));
            dto.setAnimaisAdotados(animalRepository.countByStatusAndAtivoTrue(StatusAnimalEnum.ADOTADO));
        } else if (sessaoUsuario.temPermissao("VISUALIZAR_ANIMAL_DISPONIVEL")) {
            // a pessoa comum só vê quantos animais estão esperando um lar
            dto.setAnimaisDisponiveis(animalRepository.countByStatusAndAtivoTrue(StatusAnimalEnum.DISPONIVEL));
        }
        if (sessaoUsuario.temPermissao("VISUALIZAR_ADOCAO")) {
            dto.setAdocoesPendentes(adocaoRepository.countByStatus(StatusAdocaoEnum.PENDENTE));
        }
        if (sessaoUsuario.temPermissao("GERENCIAR_DOACAO")) {
            dto.setTotalDoacoes(doacaoRepository.contarRecebidas());
            dto.setDoacoesAguardando(doacaoRepository.countByStatus(StatusDoacaoEnum.AGUARDANDO));
            dto.setValorDoacoesFinanceiras(doacaoRepository.somarValorPorTipo(TipoDoacaoEnum.FINANCEIRA));
        }
        if (sessaoUsuario.temPermissao("VISUALIZAR_OCORRENCIA")) {
            dto.setOcorrenciasAbertas(ocorrenciaRepository.countByStatus(StatusOcorrenciaEnum.ABERTA));
        }
        if (sessaoUsuario.temPermissao("APROVAR_VOLUNTARIO")) {
            dto.setSolicitacoesPendentes(solicitacaoRepository.countByStatus(StatusSolicitacaoEnum.PENDENTE));
        }
        return dto;
    }
}
