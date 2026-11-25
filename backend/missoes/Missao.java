package backend.missoes;

import backend.classesabstratas.Habitante;
import backend.responsaveis.GestorColonia;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Missão (em desenvolvimento).
 */
public class Missao {

    private static int contadorId = 1;
    private int id;
    private String designacao;
    private String objetivo;
    private List<Habitante> equipa;
    private GestorColonia gestor;
    private String estado; // Planeada, Em curso, Concluída

    public Missao(String designacao, String objetivo, GestorColonia gestor) {
        this.id = contadorId++;
        this.designacao = designacao;
        this.objetivo = objetivo;
        this.gestor = gestor;
        this.equipa = new ArrayList<>();
        this.estado = "Planeada";
    }

    public int getId() {
        return id;
    }

    public String getDesignacao() {
        return designacao;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // TODO: Implementar métodos para adicionar e remover participantes da equipa
}
