package backend;

import java.io.Serializable;

/**
 * Enumeração dos possíveis estados de uma missão de exploração.
 */
public enum EstadoMissao implements Serializable {
    PLANEADA("Planeada"),
    EM_CURSO("Em curso"),
    CONCLUIDA("Concluída");

    private final String descricao;

    EstadoMissao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
