package backend.profissoes;

import backend.classesabstratas.Habitante;

/**
 * Representa um habitante do tipo Cientista.
 */
public class Cientista extends Habitante {

    private String areaCientifica;

    public Cientista() {
        super();
        setProfissao("Cientista");
        this.areaCientifica = "";
    }

    public Cientista(String nome, String email, String password, String areaCientifica) {
        super(nome, email, password, "Cientista");
        this.areaCientifica = areaCientifica;
    }

    public String getAreaCientifica() {
        return areaCientifica;
    }

    public void setAreaCientifica(String areaCientifica) {
        this.areaCientifica = areaCientifica;
    }

    @Override
    public String toString() {
        return super.toString() + " | Área Científica: " + areaCientifica;
    }
}
