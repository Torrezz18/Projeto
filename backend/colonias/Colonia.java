package backend.colonias;

import backend.classesabstratas.Habitante;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma Colónia estabelecida num planeta.
 */
public class Colonia {

    private static int contadorId = 1;
    private int id;
    private String nome;
    private String planeta;
    private List<Habitante> habitantes;
    private int missoesConcluidas;

    public Colonia() {
        this.id = 0;
        this.nome = "";
        this.planeta = "";
        this.habitantes = new ArrayList<>();
        this.missoesConcluidas = 0;
    }

    public Colonia(String nome, String planeta) {
        this.id = contadorId++;
        this.nome = nome;
        this.planeta = planeta;
        this.habitantes = new ArrayList<>();
        this.missoesConcluidas = 0;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getPlaneta() {
        return planeta;
    }

    public void setPlaneta(String planeta) {
        this.planeta = planeta;
    }

    public List<Habitante> getHabitantes() {
        return habitantes;
    }

    public void adicionarHabitante(Habitante h) {
        habitantes.add(h);
    }

    @Override
    public String toString() {
        return "Colónia #" + id + ": " + nome + " (Planeta: " + planeta
                + ") | Nº Habitantes: " + habitantes.size();
    }
}
