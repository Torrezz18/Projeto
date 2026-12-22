package backend;

import java.util.Objects;

/**
 * Representa um Habitante do tipo Cientista, com área científica principal
 * definida no momento da criação.
 */
public class Cientista extends Habitante {
    private static final long serialVersionUID = 1L;

    private String areaCientifica;

    /**
     * Construtor por omissão/defeito.
     */
    public Cientista() {
        super();
        setProfissao("Cientista");
        this.areaCientifica = "";
    }

    /**
     * Construtor parametrizado.
     *
     * @param nome           Nome completo
     * @param email          Email institucional
     * @param password       Password de acesso
     * @param colonia        Colónia a que pertence
     * @param areaCientifica Área científica principal
     */
    public Cientista(String nome, String email, String password, Colonia colonia, String areaCientifica) {
        super(nome, email, password, "Cientista", colonia);
        this.areaCientifica = (areaCientifica != null) ? areaCientifica.trim() : "";
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Cientista a copiar
     */
    public Cientista(Cientista outro) {
        super(outro);
        this.areaCientifica = outro.areaCientifica;
    }

    public String getAreaCientifica() {
        return areaCientifica;
    }

    public void setAreaCientifica(String areaCientifica) {
        if (areaCientifica != null && !areaCientifica.trim().isEmpty()) {
            this.areaCientifica = areaCientifica.trim();
        }
    }

    @Override
    public String getCaracteristicaEspecifica() {
        return "Área Científica: " + areaCientifica;
    }

    @Override
    public Cientista clone() {
        return new Cientista(this);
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
        Cientista outro = (Cientista) obj;
        return Objects.equals(this.areaCientifica, outro.areaCientifica);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), areaCientifica);
    }
}
