package backend;

/**
 * Enumeração dos tipos de descoberta que uma missão pode produzir.
 */
public enum TipoDescoberta {
    CIENTIFICA("Informação científica"),
    RECURSO("Recurso"),
    CONDICOES_PLANETA("Condições do planeta"),
    OUTRA("Outra");

    private final String descricao;

    TipoDescoberta(String descricao) {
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
