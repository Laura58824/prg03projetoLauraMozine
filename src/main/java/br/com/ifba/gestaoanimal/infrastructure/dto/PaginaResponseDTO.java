package br.com.ifba.gestaoanimal.infrastructure.dto;

import java.util.List;
import lombok.Data;
import org.springframework.data.domain.Page;

// Formato padrão das listagens paginadas da API.
// Usamos um DTO próprio em vez de devolver o Page do Spring direto, para o JSON ter sempre o mesmo formato:
// { "content": [...], "totalElements": 50, "totalPages": 5, "size": 10, "number": 0, "first": true, "last": false }
@Data
public class PaginaResponseDTO<T> {

    private List<T> content;      // registros da página
    private long totalElements;   // total de registros no banco
    private int totalPages;       // total de páginas
    private int size;             // quantidade de registros por página
    private int number;           // número da página atual (começa em 0)
    private boolean first;        // é a primeira página?
    private boolean last;         // é a última página?

    public static <T> PaginaResponseDTO<T> of(Page<T> pagina) {
        PaginaResponseDTO<T> dto = new PaginaResponseDTO<>();
        dto.setContent(pagina.getContent());
        dto.setTotalElements(pagina.getTotalElements());
        dto.setTotalPages(pagina.getTotalPages());
        dto.setSize(pagina.getSize());
        dto.setNumber(pagina.getNumber());
        dto.setFirst(pagina.isFirst());
        dto.setLast(pagina.isLast());
        return dto;
    }
}
