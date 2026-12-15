package br.com.ifba.gestaoanimal.cep.dto;

import lombok.Data;

// Endereço devolvido pela nossa API para o frontend preencher o formulário automaticamente
@Data
public class EnderecoResponseDTO {

    private String cep;
    private String logradouro;
    private String complemento;
    private String bairro;
    private String cidade;
    private String uf;

    public static EnderecoResponseDTO fromViaCep(ViaCepResponse viaCep) {
        EnderecoResponseDTO dto = new EnderecoResponseDTO();
        dto.setCep(viaCep.getCep());
        dto.setLogradouro(viaCep.getLogradouro());
        dto.setComplemento(viaCep.getComplemento());
        dto.setBairro(viaCep.getBairro());
        dto.setCidade(viaCep.getLocalidade());
        dto.setUf(viaCep.getUf());
        return dto;
    }
}
