package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Representa uma Missão de exploração organizada por uma colónia,
 * com equipa participante de habitantes e supervisão de um Gestor de Colónia.
 */
public class Missao implements Serializable, Comparable<Missao> {
    private static final long serialVersionUID = 1L;

    private static int proximoId = 1;

    private int id;
    private String designacao;
    private String objetivo;
    private Colonia colonia;
    private List<Habitante> equipaParticipante;
    private GestorColonia gestorResponsavel;
    private EstadoMissao estado;

    /**
     * Construtor por omissão/defeito.
     */
    public Missao() {
        this.id = 0;
        this.designacao = "";
        this.objetivo = "";
        this.colonia = null;
        this.equipaParticipante = new ArrayList<>();
        this.gestorResponsavel = null;
        this.estado = EstadoMissao.PLANEADA;
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     *
     * @param designacao        Designação da missão
     * @param objetivo          Objetivo definido para a missão
     * @param colonia           Colónia organizadora
     * @param gestorResponsavel Gestor responsável pela supervisão
     */
    public Missao(String designacao, String objetivo, Colonia colonia, GestorColonia gestorResponsavel) {
        this.id = proximoId++;
        this.designacao = (designacao != null) ? designacao.trim() : "";
        this.objetivo = (objetivo != null) ? objetivo.trim() : "";
        this.colonia = colonia;
        this.equipaParticipante = new ArrayList<>();
        this.gestorResponsavel = gestorResponsavel;
        this.estado = EstadoMissao.PLANEADA;
    }

    /**
     * Construtor de cópia.
     *
     * @param outra Missão a copiar
     */
    public Missao(Missao outra) {
        this.id = outra.id;
        this.designacao = outra.designacao;
        this.objetivo = outra.objetivo;
        this.colonia = outra.colonia;
        this.equipaParticipante = new ArrayList<>(outra.equipaParticipante);
        this.gestorResponsavel = outra.gestorResponsavel;
        this.estado = outra.estado;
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

    public String getDesignacao() {
        return designacao;
    }

    public void setDesignacao(String designacao) {
        if (designacao != null && !designacao.trim().isEmpty()) {
            this.designacao = designacao.trim();
        }
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        if (objetivo != null && !objetivo.trim().isEmpty()) {
            this.objetivo = objetivo.trim();
        }
    }

    public Colonia getColonia() {
        return colonia;
    }

    public void setColonia(Colonia colonia) {
        this.colonia = colonia;
    }

    public List<Habitante> getEquipaParticipante() {
        return new ArrayList<>(equipaParticipante);
    }

    public GestorColonia getGestorResponsavel() {
        return gestorResponsavel;
    }

    public void setGestorResponsavel(GestorColonia gestorResponsavel) {
        this.gestorResponsavel = gestorResponsavel;
    }

    public EstadoMissao getEstado() {
        return estado;
    }

    public void setEstado(EstadoMissao estado) {
        if (estado != null) {
            this.estado = estado;
        }
    }

    /**
     * Adiciona um habitante à equipa da missão, garantindo que a missão
     * não está concluída, o habitante pertence à colónia e não é duplicado.
     */
    public boolean adicionarParticipante(Habitante habitante) {
        if (habitante == null || estado == EstadoMissao.CONCLUIDA || temParticipante(habitante.getId())) {
            return false;
        }
        if (colonia != null && (habitante.getColonia() == null
                || habitante.getColonia().getId() != colonia.getId())) {
            return false;
        }
        equipaParticipante.add(habitante);
        return true;
    }

    /**
     * Remove um habitante da equipa participante recorrendo a Iterator (Aula 9).
     */
    public boolean removerParticipante(int idHabitante) {
        if (estado == EstadoMissao.CONCLUIDA) {
            return false;
        }
        Iterator<Habitante> it = equipaParticipante.iterator();
        while (it.hasNext()) {
            Habitante h = it.next();
            if (h.getId() == idHabitante) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean temParticipante(int idHabitante) {
        for (Habitante h : equipaParticipante) {
            if (h.getId() == idHabitante) {
                return true;
            }
        }
        return false;
    }

    public int getTamanhoEquipa() {
        return equipaParticipante.size();
    }

    @Override
    public int compareTo(Missao outra) {
        return Integer.compare(this.id, outra.id);
    }

    @Override
    public Missao clone() {
        return new Missao(this);
    }

    @Override
    public String toString() {
        String nomeColonia = (colonia != null) ? colonia.getNome() + " (" + colonia.getPlaneta() + ")" : "N/A";
        String nomeGestor = (gestorResponsavel != null) ? gestorResponsavel.getNome() : "N/A";
        return String.format(
                "ID: %d | Designação: %s | Estado: %s | Colónia: %s | Gestor: %s | Equipa: %d elem. | Objetivo: %s",
                id, designacao, estado.getDescricao(), nomeColonia, nomeGestor, equipaParticipante.size(), objetivo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        Missao outra = (Missao) obj;
        return this.id == outra.id && Objects.equals(this.designacao, outra.designacao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, designacao);
    }
}
