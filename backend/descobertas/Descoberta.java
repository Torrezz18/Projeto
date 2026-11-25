package backend.descobertas;

import backend.classesabstratas.Habitante;
import backend.missoes.Missao;

/**
 * Classe Descoberta (esqueleto inicial em desenvolvimento).
 */
public class Descoberta {

    private static int contadorId = 1;
    private int id;
    private Missao missaoAssociada;
    private Habitante habitanteResponsavel;
    private String tipoDescoberta;
    private String data;
    private String descricao;

    public Descoberta(Missao missaoAssociada, Habitante habitanteResponsavel,
                      String tipoDescoberta, String data, String descricao) {
        this.id = contadorId++;
        this.missaoAssociada = missaoAssociada;
        this.habitanteResponsavel = habitanteResponsavel;
        this.tipoDescoberta = tipoDescoberta;
        this.data = data;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    // TODO: Completar getters, setters e toString()
}
