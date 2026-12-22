package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Representa uma Colónia humana estabelecida num planeta.
 * Acolhe habitantes (sem duplicados) e contabiliza as missões concluídas.
 */
public class Colonia implements Serializable, Comparable<Colonia> {
    private static final long serialVersionUID = 1L;

    private static int proximoId = 1;

    private int id;
    private String nome;
    private String planeta;
    private List<Habitante> habitantes;
    private int numeroMissoesConcluidas;

    /**
     * Construtor por omissão/defeito.
     */
    public Colonia() {
        this.id = 0;
        this.nome = "";
        this.planeta = "";
        this.habitantes = new ArrayList<>();
        this.numeroMissoesConcluidas = 0;
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     *
     * @param nome    Nome da colónia
     * @param planeta Planeta onde está estabelecida
     */
    public Colonia(String nome, String planeta) {
        this.id = proximoId++;
        this.nome = (nome != null) ? nome.trim() : "";
        this.planeta = (planeta != null) ? planeta.trim() : "";
        this.habitantes = new ArrayList<>();
        this.numeroMissoesConcluidas = 0;
    }

    /**
     * Construtor de cópia.
     *
     * @param outra Colónia a copiar
     */
    public Colonia(Colonia outra) {
        this.id = outra.id;
        this.nome = outra.nome;
        this.planeta = outra.planeta;
        this.habitantes = new ArrayList<>(outra.habitantes);
        this.numeroMissoesConcluidas = outra.numeroMissoesConcluidas;
    }

    public static int getProximoId() {
        return proximoId;
    }

    public static void setProximoId(int novoProximoId) {
        if (novoProximoId >= 1) {
            proximoId = novoProximoId;
        }
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome != null && !nome.trim().isEmpty()) {
            this.nome = nome.trim();
        }
    }

    public String getPlaneta() {
        return planeta;
    }

    public void setPlaneta(String planeta) {
        if (planeta != null && !planeta.trim().isEmpty()) {
            this.planeta = planeta.trim();
        }
    }

    public List<Habitante> getHabitantes() {
        return new ArrayList<>(habitantes);
    }

    public int getNumeroMissoesConcluidas() {
        return numeroMissoesConcluidas;
    }

    public void setNumeroMissoesConcluidas(int numeroMissoesConcluidas) {
        if (numeroMissoesConcluidas >= 0) {
            this.numeroMissoesConcluidas = numeroMissoesConcluidas;
        }
    }

    /**
     * Adiciona um habitante à colónia, garantindo que não existem duplicados por ID ou email.
     *
     * @param habitante Habitante a acolher na colónia
     * @return true se foi adicionado com sucesso, false caso contrário
     */
    public boolean adicionarHabitante(Habitante habitante) {
        if (habitante == null || contemHabitante(habitante.getId())) {
            return false;
        }
        for (Habitante existente : habitantes) {
            if (existente.getEmail().equalsIgnoreCase(habitante.getEmail())) {
                return false;
            }
        }
        habitantes.add(habitante);
        habitante.setColonia(this);
        return true;
    }

    /**
     * Remove um habitante da colónia recorrendo a Iterator (Aula 9).
     *
     * @param idHabitante ID do habitante a remover
     * @return true se foi removido, false se não existir na colónia
     */
    public boolean removerHabitante(int idHabitante) {
        Iterator<Habitante> it = habitantes.iterator();
        while (it.hasNext()) {
            Habitante h = it.next();
            if (h.getId() == idHabitante) {
                h.setColonia(null);
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean contemHabitante(int idHabitante) {
        for (Habitante h : habitantes) {
            if (h.getId() == idHabitante) {
                return true;
            }
        }
        return false;
    }

    public Habitante procurarHabitante(int idHabitante) {
        for (Habitante h : habitantes) {
            if (h.getId() == idHabitante) {
                return h;
            }
        }
        return null;
    }

    public int getTotalHabitantes() {
        return habitantes.size();
    }

    @Override
    public int compareTo(Colonia outra) {
        return Integer.compare(this.id, outra.id);
    }

    @Override
    public Colonia clone() {
        return new Colonia(this);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Colónia: %s | Planeta: %s | Habitantes: %d | Missões Concluídas: %d",
                id, nome, planeta, habitantes.size(), numeroMissoesConcluidas);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        Colonia outra = (Colonia) obj;
        return this.id == outra.id
                && Objects.equals(this.nome, outra.nome)
                && Objects.equals(this.planeta, outra.planeta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome, planeta);
    }
}
