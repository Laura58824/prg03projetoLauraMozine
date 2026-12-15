package br.com.ifba.gestaoanimal.cep.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

// Formato do JSON devolvido pelo ViaCEP (https://viacep.com.br/ws/01001000/json/).
// Uso interno: não é devolvido pela nossa API. Campos que não usamos são ignorados.
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ViaCepResponse {

    private String cep;
    private String logradouro;
    private String complemento;
    private String bairro;
    private String localidade;
    private String uf;

    // Quando o CEP não existe o ViaCEP responde 200 com {"erro": "true"}.
    // Fica como Object porque versões antigas mandavam true (booleano) e as novas mandam "true" (texto).
    private Object erro;
}
