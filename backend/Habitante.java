package backend;

import java.util.Objects;

/**
 * Classe abstrata que representa um Habitante humano pertencente a uma colónia.
 * Serve de superclasse para os três tipos previstos no enunciado:
 * Cientista, Engenheiro e Explorador.
 */
public abstract class Habitante extends Utilizador {
    private static final long serialVersionUID = 1L;

    private static int proximoId = 1;

    private String profissao;
    private Colonia colonia;
    private int numeroMissoesRealizadas;
    private int numeroDescobertas;

    /**
     * Construtor por omissão/defeito.
     */
    public Habitante() {
        super();
        this.profissao = "";
        this.colonia = null;
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     *
     * @param nome      Nome completo do habitante
     * @param email     Email institucional
     * @param password  Password de acesso
     * @param profissao Profissão principal
     * @param colonia   Colónia a que pertence
     */
    public Habitante(String nome, String email, String password, String profissao, Colonia colonia) {
        super(proximoId++, nome, email, password);
        this.profissao = (profissao != null) ? profissao.trim() : "";
        this.colonia = colonia;
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Habitante a copiar
     */
    public Habitante(Habitante outro) {
        super(outro);
        this.profissao = outro.profissao;
        this.colonia = outro.colonia;
        this.numeroMissoesRealizadas = outro.numeroMissoesRealizadas;
        this.numeroDescobertas = outro.numeroDescobertas;
    }

    public static int getProximoId() {
        return proximoId;
    }

    public static void setProximoId(int novoProximoId) {
        if (novoProximoId >= 1) {
            proximoId = novoProximoId;
        }
    }

    public int getNumeroMissoesRealizadas() {
        return numeroMissoesRealizadas;
    }

    public void setNumeroMissoesRealizadas(int numeroMissoesRealizadas) {
        if (numeroMissoesRealizadas >= 0) {
            this.numeroMissoesRealizadas = numeroMissoesRealizadas;
        }
    }

    public int getNumeroDescobertas() {
        return numeroDescobertas;
    }

    public void setNumeroDescobertas(int numeroDescobertas) {
        if (numeroDescobertas >= 0) {
            this.numeroDescobertas = numeroDescobertas;
        }
    }

    public String getProfissao() {
        return profissao;
    }

    public void setProfissao(String profissao) {
        if (profissao != null && !profissao.trim().isEmpty()) {
            this.profissao = profissao.trim();
        }
    }

    public Colonia getColonia() {
        return colonia;
    }

    public void setColonia(Colonia colonia) {
        this.colonia = colonia;
    }

    /**
     * Devolve a característica específica do tipo de habitante.
     *
     * @return Descrição da especialidade/função
     */
    public abstract String getCaracteristicaEspecifica();

    @Override
    public String getTipoUtilizador() {
        return "Habitante (" + profissao + ")";
    }

    @Override
    public abstract Habitante clone();

    @Override
    public String toString() {
        String nomeColonia = (colonia != null)
                ? colonia.getNome() + " [" + colonia.getPlaneta() + "]"
                : "Sem colónia";
        return String.format("ID: %d | Nome: %s | Email: %s | Profissão: %s | %s | Colónia: %s",
                getId(), getNome(), getEmail(), profissao, getCaracteristicaEspecifica(), nomeColonia);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }
        Habitante outro = (Habitante) obj;
        return Objects.equals(this.profissao, outro.profissao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), profissao);
    }
}
