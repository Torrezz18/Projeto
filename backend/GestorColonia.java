package backend;

import java.util.Objects;

/**
 * Representa um Gestor de Colónia, responsável pela gestão e supervisão das missões.
 */
public class GestorColonia extends Utilizador {
    private static final long serialVersionUID = 1L;

    private static int proximoId = 1;

    private int numeroMissoesSupervisionadas;

    /**
     * Construtor por omissão/defeito.
     */
    public GestorColonia() {
        super();
        this.numeroMissoesSupervisionadas = 0;
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     *
     * @param nome     Nome completo do gestor
     * @param email    Email do gestor
     * @param password Password de acesso
     */
    public GestorColonia(String nome, String email, String password) {
        super(proximoId++, nome, email, password);
        this.numeroMissoesSupervisionadas = 0;
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Gestor a copiar
     */
    public GestorColonia(GestorColonia outro) {
        super(outro);
        this.numeroMissoesSupervisionadas = outro.numeroMissoesSupervisionadas;
    }

    public static int getProximoId() {
        return proximoId;
    }

    public static void setProximoId(int novoProximoId) {
        if (novoProximoId >= 1) {
            proximoId = novoProximoId;
        }
    }

    public int getNumeroMissoesSupervisionadas() {
        return numeroMissoesSupervisionadas;
    }

    public void setNumeroMissoesSupervisionadas(int numeroMissoesSupervisionadas) {
        if (numeroMissoesSupervisionadas >= 0) {
            this.numeroMissoesSupervisionadas = numeroMissoesSupervisionadas;
        }
    }

    @Override
    public String getTipoUtilizador() {
        return "Gestor de Colónia";
    }

    @Override
    public GestorColonia clone() {
        return new GestorColonia(this);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Nome: %s | Email: %s | Missões Supervisionadas: %d",
                getId(), getNome(), getEmail(), numeroMissoesSupervisionadas);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }
        GestorColonia outro = (GestorColonia) obj;
        return this.numeroMissoesSupervisionadas == outro.numeroMissoesSupervisionadas;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), numeroMissoesSupervisionadas);
    }
}
