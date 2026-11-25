package backend.classesabstratas;

/**
 * Classe abstrata base para os utilizadores do sistema.
 */
public abstract class Utilizador {

    private int id;
    private String nome;
    private String email;
    private String password;

    public Utilizador() {
        this.id = 0;
        this.nome = "";
        this.email = "";
        this.password = "";
    }

    public Utilizador(int id, String nome, String email, String password) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Nome: " + nome + " | Email: " + email;
    }
}
