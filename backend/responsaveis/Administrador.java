package backend.responsaveis;

import backend.classesabstratas.Utilizador;

/**
 * Representa um Administrador do sistema.
 */
public class Administrador extends Utilizador {

    private static int contadorId = 1;

    public Administrador() {
        super();
    }

    public Administrador(String nome, String email, String password) {
        super(contadorId++, nome, email, password);
    }

    // TODO: Adicionar métodos de gestão de colónias e habitantes
}
