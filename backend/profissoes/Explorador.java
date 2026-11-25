package backend.profissoes;

import backend.classesabstratas.Habitante;

/**
 * Representa um habitante do tipo Explorador.
 */
public class Explorador extends Habitante {

    public Explorador() {
        super();
        setProfissao("Explorador");
    }

    public Explorador(String nome, String email, String password) {
        super(nome, email, password, "Explorador");
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
