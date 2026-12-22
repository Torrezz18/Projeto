package backend;

/**
 * Representa um Habitante do tipo Explorador.
 * O enunciado não define atributo extra próprio para Explorador, mantendo-se
 * como especialização concreta de Habitante com função de exploração planetária.
 */
public class Explorador extends Habitante {
    private static final long serialVersionUID = 1L;

    /**
     * Construtor por omissão/defeito.
     */
    public Explorador() {
        super();
        setProfissao("Explorador");
    }

    /**
     * Construtor parametrizado.
     *
     * @param nome     Nome completo
     * @param email    Email institucional
     * @param password Password de acesso
     * @param colonia  Colónia a que pertence
     */
    public Explorador(String nome, String email, String password, Colonia colonia) {
        super(nome, email, password, "Explorador", colonia);
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Explorador a copiar
     */
    public Explorador(Explorador outro) {
        super(outro);
    }

    @Override
    public String getCaracteristicaEspecifica() {
        return "Função: Exploração e Reconhecimento Planetário";
    }

    @Override
    public Explorador clone() {
        return new Explorador(this);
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
