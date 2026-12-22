package backend;

/**
 * Representa um Administrador do sistema, responsável por gerir
 * colónias, habitantes, gestores e monitorizar missões.
 */
public class Administrador extends Utilizador {
    private static final long serialVersionUID = 1L;

    private static int proximoId = 1;

    /**
     * Construtor por omissão/defeito.
     */
    public Administrador() {
        super();
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     *
     * @param nome     Nome completo do administrador
     * @param email    Email do administrador
     * @param password Password de acesso
     */
    public Administrador(String nome, String email, String password) {
        super(proximoId++, nome, email, password);
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Administrador a copiar
     */
    public Administrador(Administrador outro) {
        super(outro);
    }

    public static int getProximoId() {
        return proximoId;
    }

    public static void setProximoId(int novoProximoId) {
        if (novoProximoId >= 1) {
            proximoId = novoProximoId;
        }
    }

    @Override
    public String getTipoUtilizador() {
        return "Administrador";
    }

    @Override
    public Administrador clone() {
        return new Administrador(this);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Nome: %s | Email: %s | Perfil: Administrador",
                getId(), getNome(), getEmail());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
