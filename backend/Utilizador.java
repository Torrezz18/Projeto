package backend;

import java.io.Serializable;
import java.util.Objects;

/**
 * Classe abstrata base que representa um utilizador genérico do sistema.
 * Centraliza a identificação, os dados de contacto, a autenticação
 * e o contrato comum às subclasses (Habitante, GestorColonia, Administrador).
 */
public abstract class Utilizador implements Serializable, Comparable<Utilizador> {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nome;
    private String email;
    private String password;

    /**
     * Construtor por omissão/defeito.
     */
    public Utilizador() {
        this.id = 0;
        this.nome = "";
        this.email = "";
        this.password = "1234";
    }

    /**
     * Construtor parametrizado.
     *
     * @param id       Identificador numérico único do utilizador
     * @param nome     Nome completo do utilizador
     * @param email    Email institucional do utilizador
     * @param password Senha de acesso ao sistema
     */
    public Utilizador(int id, String nome, String email, String password) {
        this.id = Math.max(0, id);
        this.nome = (nome != null) ? nome.trim() : "";
        this.email = (email != null) ? email.trim() : "";
        this.password = (password == null || password.trim().isEmpty()) ? "1234" : password.trim();
    }

    /**
     * Construtor de cópia.
     *
     * @param outro Utilizador a copiar
     */
    public Utilizador(Utilizador outro) {
        this.id = outro.id;
        this.nome = outro.nome;
        this.email = outro.email;
        this.password = outro.password;
    }

    /**
     * Valida o formato básico de um endereço de email.
     *
     * @param email Endereço de email a validar
     * @return true se o formato for válido, false caso contrário
     */
    public static boolean validarFormatoEmail(String email) {
        if (email == null) {
            return false;
        }
        String limpo = email.trim();
        int posArroba = limpo.indexOf('@');
        int posPonto = limpo.lastIndexOf('.');
        return posArroba > 0
                && posPonto > posArroba + 1
                && posPonto < limpo.length() - 1
                && !limpo.contains(" ");
    }

    public int getId() {
        return id;
    }

    protected void setId(int id) {
        if (id > 0) {
            this.id = id;
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome != null && !nome.trim().isEmpty()) {
            this.nome = nome.trim();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (validarFormatoEmail(email)) {
            this.email = email.trim();
        }
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password != null && !password.trim().isEmpty()) {
            this.password = password.trim();
        }
    }

    /**
     * Verifica se a password fornecida coincide com a do utilizador.
     *
     * @param senha Password a validar
     * @return true se a autenticação for válida, false caso contrário
     */
    public boolean autenticar(String senha) {
        return senha != null && this.password != null && this.password.equals(senha);
    }

    /**
     * Devolve a descrição do perfil do utilizador.
     *
     * @return Tipo de utilizador
     */
    public abstract String getTipoUtilizador();

    @Override
    public int compareTo(Utilizador outro) {
        return Integer.compare(this.id, outro.id);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Nome: %s | Email: %s | Perfil: %s",
                id, nome, email, getTipoUtilizador());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        Utilizador outro = (Utilizador) obj;
        return this.id == outro.id && Objects.equals(this.email, outro.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }
}
