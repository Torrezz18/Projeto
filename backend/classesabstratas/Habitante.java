package backend.classesabstratas;

/**
 * Classe abstrata que representa um Habitante de uma colónia.
 */
public abstract class Habitante extends Utilizador {

    private static int contadorId = 1;
    private String profissao;

    public Habitante() {
        super();
        this.profissao = "";
    }

    public Habitante(String nome, String email, String password, String profissao) {
        super(contadorId++, nome, email, password);
        this.profissao = profissao;
    }

    public String getProfissao() {
        return profissao;
    }

    public void setProfissao(String profissao) {
        this.profissao = profissao;
    }

    // TODO: Adicionar cálculo automático do número de missões e descobertas

    @Override
    public String toString() {
        return super.toString() + " | Profissão: " + profissao;
    }
}
