package backend;

import java.util.Objects;

/**
 * Representa um Habitante do tipo Engenheiro, com especialidade técnica
 * definida no momento da criação.
 */
public class Engenheiro extends Habitante {
    private static final long serialVersionUID = 1L;

    private String especialidadeTecnica;

    /**
     * Construtor por omissão/defeito.
     */
    public Engenheiro() {
        super();
        setProfissao("Engenheiro");
        this.especialidadeTecnica = "";
    }

    /**
     * Construtor parametrizado.
     *
     * @param nome                 Nome completo
     * @param email                Email institucional
     * @param password             Password de acesso
     * @param colonia              Colónia a que pertence
     * @param especialidadeTecnica Especialidade técnica principal
     */
    public Engenheiro(String nome, String email, String password, Colonia colonia, String especialidadeTecnica) {
        super(nome, email, password, "Engenheiro", colonia);
        this.especialidadeTecnica = (especialidadeTecnica != null) ? especialidadeTecnica.trim() : "";
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Engenheiro a copiar
     */
    public Engenheiro(Engenheiro outro) {
        super(outro);
        this.especialidadeTecnica = outro.especialidadeTecnica;
    }

    public String getEspecialidadeTecnica() {
        return especialidadeTecnica;
    }

    public void setEspecialidadeTecnica(String especialidadeTecnica) {
        if (especialidadeTecnica != null && !especialidadeTecnica.trim().isEmpty()) {
            this.especialidadeTecnica = especialidadeTecnica.trim();
        }
    }

    @Override
    public String getCaracteristicaEspecifica() {
        return "Especialidade Técnica: " + especialidadeTecnica;
    }

    @Override
    public Engenheiro clone() {
        return new Engenheiro(this);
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
        Engenheiro outro = (Engenheiro) obj;
        return Objects.equals(this.especialidadeTecnica, outro.especialidadeTecnica);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), especialidadeTecnica);
    }
}
