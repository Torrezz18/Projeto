package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe central do back-end que agrega os contentores das entidades do sistema
 * e assegura a autenticação, validação de unicidade (emails e colónias) e gestão
 * de colónias, habitantes, gestores e administradores.
 */
public class Sistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<Integer, Colonia> colonias;
    private Map<Integer, Habitante> habitantes;
    private Map<Integer, GestorColonia> gestores;
    private Map<Integer, Administrador> administradores;

    /**
     * Construtor por omissão/defeito que inicializa os contentores.
     */
    public Sistema() {
        this.colonias = new HashMap<>();
        this.habitantes = new HashMap<>();
        this.gestores = new HashMap<>();
        this.administradores = new HashMap<>();
    }

    // =========================================================================
    // 1. AUTENTICAÇÃO E UNICIDADE DE EMAILS
    // =========================================================================

    /**
     * Verifica se um email já está registado em qualquer perfil do sistema.
     */
    public boolean emailJaRegistado(String email) {
        return emailJaRegistadoExceto(email, null);
    }

    /**
     * Verifica se um email já está registado noutro utilizador que não o próprio.
     */
    public boolean emailJaRegistadoExceto(String email, Utilizador proprio) {
        if (email == null) {
            return false;
        }
        String emailLimpo = email.trim().toLowerCase();

        for (Habitante h : habitantes.values()) {
            if (proprio != h && h.getEmail().equalsIgnoreCase(emailLimpo)) {
                return true;
            }
        }
        for (GestorColonia g : gestores.values()) {
            if (proprio != g && g.getEmail().equalsIgnoreCase(emailLimpo)) {
                return true;
            }
        }
        for (Administrador a : administradores.values()) {
            if (proprio != a && a.getEmail().equalsIgnoreCase(emailLimpo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Autentica um Habitante por email institucional ou ID e password.
     */
    public Habitante autenticarHabitante(String identificador, String password) {
        if (identificador == null || password == null) {
            return null;
        }
        String idLimpo = identificador.trim();
        try {
            int idNum = Integer.parseInt(idLimpo);
            Habitante h = habitantes.get(idNum);
            if (h != null && h.autenticar(password)) {
                return h;
            }
        } catch (NumberFormatException ignored) {
        }
        for (Habitante h : habitantes.values()) {
            if (h.getEmail().equalsIgnoreCase(idLimpo) && h.autenticar(password)) {
                return h;
            }
        }
        return null;
    }

    /**
     * Autentica um Gestor de Colónia por email ou ID e password.
     */
    public GestorColonia autenticarGestor(String identificador, String password) {
        if (identificador == null || password == null) {
            return null;
        }
        String idLimpo = identificador.trim();
        try {
            int idNum = Integer.parseInt(idLimpo);
            GestorColonia g = gestores.get(idNum);
            if (g != null && g.autenticar(password)) {
                return g;
            }
        } catch (NumberFormatException ignored) {
        }
        for (GestorColonia g : gestores.values()) {
            if (g.getEmail().equalsIgnoreCase(idLimpo) && g.autenticar(password)) {
                return g;
            }
        }
        return null;
    }

    /**
     * Autentica um Administrador por email ou ID e password.
     */
    public Administrador autenticarAdministrador(String identificador, String password) {
        if (identificador == null || password == null) {
            return null;
        }
        String idLimpo = identificador.trim();
        try {
            int idNum = Integer.parseInt(idLimpo);
            Administrador a = administradores.get(idNum);
            if (a != null && a.autenticar(password)) {
                return a;
            }
        } catch (NumberFormatException ignored) {
        }
        for (Administrador a : administradores.values()) {
            if (a.getEmail().equalsIgnoreCase(idLimpo) && a.autenticar(password)) {
                return a;
            }
        }
        return null;
    }

    // =========================================================================
    // 2. GESTÃO DE COLÓNIAS
    // =========================================================================

    public boolean existeColoniaComNome(String nome) {
        if (nome == null) {
            return false;
        }
        for (Colonia c : colonias.values()) {
            if (c.getNome().equalsIgnoreCase(nome.trim())) {
                return true;
            }
        }
        return false;
    }

    public Colonia criarColonia(String nome, String planeta) {
        if (nome == null || nome.trim().isEmpty() || planeta == null || planeta.trim().isEmpty()) {
            return null;
        }
        if (existeColoniaComNome(nome)) {
            return null;
        }
        Colonia nova = new Colonia(nome.trim(), planeta.trim());
        colonias.put(nova.getId(), nova);
        return nova;
    }

    public Colonia obterColonia(int idColonia) {
        return colonias.get(idColonia);
    }

    public List<Colonia> listarColonias() {
        List<Colonia> lista = new ArrayList<>(colonias.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * Remove uma colónia apenas se não tiver habitantes associados.
     */
    public boolean removerColonia(int idColonia) {
        Colonia c = colonias.get(idColonia);
        if (c == null || !c.getHabitantes().isEmpty()) {
            return false;
        }
        colonias.remove(idColonia);
        return true;
    }

    // =========================================================================
    // 3. GESTÃO DE HABITANTES
    // =========================================================================

    public Cientista registarCientista(String nome, String email, String password,
                                       int idColonia, String areaCientifica) {
        Colonia colonia = colonias.get(idColonia);
        if (colonia == null || !Utilizador.validarFormatoEmail(email) || emailJaRegistado(email)) {
            return null;
        }
        if (nome == null || nome.trim().isEmpty() || areaCientifica == null || areaCientifica.trim().isEmpty()) {
            return null;
        }
        Cientista c = new Cientista(nome, email, password, colonia, areaCientifica);
        colonia.adicionarHabitante(c);
        habitantes.put(c.getId(), c);
        return c;
    }

    public Engenheiro registarEngenheiro(String nome, String email, String password,
                                         int idColonia, String especialidadeTecnica) {
        Colonia colonia = colonias.get(idColonia);
        if (colonia == null || !Utilizador.validarFormatoEmail(email) || emailJaRegistado(email)) {
            return null;
        }
        if (nome == null || nome.trim().isEmpty() || especialidadeTecnica == null || especialidadeTecnica.trim().isEmpty()) {
            return null;
        }
        Engenheiro e = new Engenheiro(nome, email, password, colonia, especialidadeTecnica);
        colonia.adicionarHabitante(e);
        habitantes.put(e.getId(), e);
        return e;
    }

    public Explorador registarExplorador(String nome, String email, String password, int idColonia) {
        Colonia colonia = colonias.get(idColonia);
        if (colonia == null || !Utilizador.validarFormatoEmail(email) || emailJaRegistado(email)) {
            return null;
        }
        if (nome == null || nome.trim().isEmpty()) {
            return null;
        }
        Explorador ex = new Explorador(nome, email, password, colonia);
        colonia.adicionarHabitante(ex);
        habitantes.put(ex.getId(), ex);
        return ex;
    }

    public Habitante obterHabitante(int idHabitante) {
        return habitantes.get(idHabitante);
    }

    public List<Habitante> listarHabitantes() {
        List<Habitante> lista = new ArrayList<>(habitantes.values());
        Collections.sort(lista);
        return lista;
    }

    public List<Habitante> listarHabitantesPorColonia(int idColonia) {
        Colonia c = colonias.get(idColonia);
        if (c == null) {
            return new ArrayList<>();
        }
        List<Habitante> lista = c.getHabitantes();
        Collections.sort(lista);
        return lista;
    }

    public boolean removerHabitante(int idHabitante) {
        Habitante h = habitantes.get(idHabitante);
        if (h == null) {
            return false;
        }
        if (h.getColonia() != null) {
            h.getColonia().removerHabitante(idHabitante);
        }
        habitantes.remove(idHabitante);
        return true;
    }

    // =========================================================================
    // 4. GESTÃO DE GESTORES DE COLÓNIA E ADMINISTRADORES
    // =========================================================================

    public GestorColonia registarGestor(String nome, String email, String password) {
        if (nome == null || nome.trim().isEmpty()
                || !Utilizador.validarFormatoEmail(email)
                || emailJaRegistado(email)) {
            return null;
        }
        GestorColonia g = new GestorColonia(nome.trim(), email.trim(), password);
        gestores.put(g.getId(), g);
        return g;
    }

    public GestorColonia obterGestor(int idGestor) {
        return gestores.get(idGestor);
    }

    public List<GestorColonia> listarGestores() {
        List<GestorColonia> lista = new ArrayList<>(gestores.values());
        Collections.sort(lista);
        return lista;
    }

    public boolean removerGestor(int idGestor) {
        if (!gestores.containsKey(idGestor)) {
            return false;
        }
        gestores.remove(idGestor);
        return true;
    }

    public Administrador registarAdministrador(String nome, String email, String password) {
        if (nome == null || nome.trim().isEmpty()
                || !Utilizador.validarFormatoEmail(email)
                || emailJaRegistado(email)) {
            return null;
        }
        Administrador a = new Administrador(nome.trim(), email.trim(), password);
        administradores.put(a.getId(), a);
        return a;
    }

    public Administrador obterAdministrador(int idAdmin) {
        return administradores.get(idAdmin);
    }

    public List<Administrador> listarAdministradores() {
        List<Administrador> lista = new ArrayList<>(administradores.values());
        Collections.sort(lista);
        return lista;
    }

    // =========================================================================
    // 5. DADOS INICIAIS BASE (PRIMEIRO ARRANQUE)
    // =========================================================================

    /**
     * Popula o sistema com uma conta de Administrador padrão e entidades iniciais
     * para facilitar os testes do sistema.
     */
    public void carregarDadosBaseIniciais() {
        colonias.clear();
        habitantes.clear();
        gestores.clear();
        administradores.clear();

        Colonia.setProximoId(1);
        Habitante.setProximoId(1);
        GestorColonia.setProximoId(1);
        Administrador.setProximoId(1);

        registarAdministrador("Administrador Principal", "admin@colonias.pt", "admin123");

        Colonia cMarte = criarColonia("Olympus Base", "Marte");
        Colonia cEuropa = criarColonia("Galileo Station", "Europa (Júpiter)");

        registarGestor("Comandante Sofia Martins", "sofia.gestor@colonias.pt", "1234");
        registarGestor("Diretor Carlos Ferreira", "carlos.gestor@colonias.pt", "1234");

        registarCientista("Dra. Ana Silva", "ana.silva@colonias.pt", "1234",
                cMarte.getId(), "Astrobiologia e Geologia Planetária");
        registarEngenheiro("Eng. Pedro Costa", "pedro.costa@colonias.pt", "1234",
                cMarte.getId(), "Sistemas de Suporte de Vida e Energia Solar");
        registarExplorador("Rui Oliveira", "rui.oliveira@colonias.pt", "1234",
                cMarte.getId());
        registarCientista("Dr. Miguel Santos", "miguel.santos@colonias.pt", "1234",
                cEuropa.getId(), "Oceanografia Subglacial");
    }
}
