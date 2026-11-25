package backend.responsaveis;

import backend.classesabstratas.Utilizador;

/**
 * Representa um Gestor de Colónia.
 */
public class GestorColonia extends Utilizador {

    private static int contadorId = 1;
    private int numeroMissoes;

    public GestorColonia() {
        super();
        this.numeroMissoes = 0;
    }

    public GestorColonia(String nome, String email, String password) {
        super(contadorId++, nome, email, password);
        this.numeroMissoes = 0;
    }

    public int getNumeroMissoes() {
        return numeroMissoes;
    }

    public void setNumeroMissoes(int numeroMissoes) {
        this.numeroMissoes = numeroMissoes;
    }
}
