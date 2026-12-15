package br.com.ifba.gestaoanimal.infrastructure.util;

import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

// Confere se a ordenação pedida (?sort=campo,asc) usa só campos liberados para aquela listagem.
// Evita ordenar por campos internos ou por relacionamentos.
public class PaginacaoUtil {

    private PaginacaoUtil() {
    }

    public static void validarOrdenacao(Pageable pageable, Set<String> camposPermitidos) {
        for (Sort.Order ordem : pageable.getSort()) {
            if (!camposPermitidos.contains(ordem.getProperty())) {
                // vira 400 Bad Request no GlobalExceptionHandler
                throw new IllegalArgumentException("Não é possível ordenar por '" + ordem.getProperty()
                        + "'. Campos permitidos: " + String.join(", ", camposPermitidos));
            }
        }
    }
}
