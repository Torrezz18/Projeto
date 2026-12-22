package backend;

import java.util.Objects;

/**
 * Classe abstrata que representa um Habitante humano das colónias.
 * Serve de superclasse para os três tipos previstos no enunciado:
 * Cientista, Engenheiro e Explorador.
 */
public abstract class Habitante extends Utilizador {
    private static final long serialVersionUID = 1L;

    private static int proximoId = 1;

    private String profissao;

    /**
     * Construtor por omissão/defeito.
     */
    public Habitante() {
        super();
        this.profissao = "";
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     *
     * @param nome      Nome completo do habitante
     * @param email     Email institucional
     * @param password  Password de acesso
     * @param profissao Profissão principal
     */
    public Habitante(String nome, String email, String password, String profissao) {
        super(proximoId++, nome, email, password);
        this.profissao = (profissao != null) ? profissao.trim() : "";
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Habitante a copiar
     */
    public Habitante(Habitante outro) {
        super(outro);
        this.profissao = outro.profissao;
    }

    public static int getProximoId() {
        return proximoId;
    }

    public static void setProximoId(int novoProximoId) {
        if (novoProximoId >= 1) {
            proximoId = novoProximoId;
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
        return String.format("ID: %d | Nome: %s | Email: %s | Profissão: %s | %s",
                getId(), getNome(), getEmail(), profissao, getCaracteristicaEspecifica());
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
