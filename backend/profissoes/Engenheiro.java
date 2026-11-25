package backend.profissoes;

import backend.classesabstratas.Habitante;

/**
 * Representa um habitante do tipo Engenheiro.
 */
public class Engenheiro extends Habitante {

    private String especialidadeTecnica;

    public Engenheiro() {
        super();
        setProfissao("Engenheiro");
        this.especialidadeTecnica = "";
    }

    public Engenheiro(String nome, String email, String password, String especialidadeTecnica) {
        super(nome, email, password, "Engenheiro");
        this.especialidadeTecnica = especialidadeTecnica;
    }

    public String getEspecialidadeTecnica() {
        return especialidadeTecnica;
    }

    public void setEspecialidadeTecnica(String especialidadeTecnica) {
        this.especialidadeTecnica = especialidadeTecnica;
    }

    @Override
    public String toString() {
        return super.toString() + " | Especialidade Técnica: " + especialidadeTecnica;
    }
}
