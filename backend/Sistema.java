package backend;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe central do back-end que agrega os contentores das entidades do sistema
 * e assegura a autenticação, validação de unicidade (emails, colónias e missões)
 * e gestão de colónias, habitantes, gestores, administradores e missões.
 */
public class Sistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<Integer, Colonia> colonias;
    private Map<Integer, Habitante> habitantes;
    private Map<Integer, GestorColonia> gestores;
    private Map<Integer, Administrador> administradores;
    private Map<Integer, Missao> missoes;
    private Map<Integer, Descoberta> descobertas;

    // Os contadores de IDs são static e não são serializados: ficam guardados aqui.
    private int proximoIdColonia;
    private int proximoIdHabitante;
    private int proximoIdGestorColonia;
    private int proximoIdAdministrador;
    private int proximoIdMissao;
    private int proximoIdDescoberta;

    /**
     * Construtor por omissão/defeito que inicializa os contentores.
     */
    public Sistema() {
        this.colonias = new HashMap<>();
        this.habitantes = new HashMap<>();
        this.gestores = new HashMap<>();
        this.administradores = new HashMap<>();
        this.missoes = new HashMap<>();
        this.descobertas = new HashMap<>();
    }

    // =========================================================================
    // 1. AUTENTICAÇÃO E UNICIDADE DE EMAILS
    // =========================================================================

    public boolean emailJaRegistado(String email) {
        return emailJaRegistadoExceto(email, null);
    }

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
        sincronizarContadoresMissoes();
        List<Colonia> lista = new ArrayList<>(colonias.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * Remove uma colónia apenas se não tiver habitantes nem missões associadas.
     */
    public boolean removerColonia(int idColonia) {
        Colonia c = colonias.get(idColonia);
        if (c == null || !c.getHabitantes().isEmpty()) {
            return false;
        }
        for (Missao m : missoes.values()) {
            if (m.getColonia() != null && m.getColonia().getId() == idColonia) {
                return false;
            }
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
        for (Missao m : missoes.values()) {
            if (m.getEstado() != EstadoMissao.CONCLUIDA) {
                m.removerParticipante(idHabitante);
            }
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
        sincronizarContadoresMissoes();
        List<GestorColonia> lista = new ArrayList<>(gestores.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * Remove um gestor apenas se não estiver a supervisionar missões.
     */
    public boolean removerGestor(int idGestor) {
        if (!gestores.containsKey(idGestor)) {
            return false;
        }
        for (Missao m : missoes.values()) {
            if (m.getGestorResponsavel() != null && m.getGestorResponsavel().getId() == idGestor) {
                return false;
            }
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
    // 5. GESTÃO DE MISSÕES
    // =========================================================================

    public Missao criarMissao(String designacao, String objetivo, int idColonia, int idGestor) {
        Colonia colonia = colonias.get(idColonia);
        GestorColonia gestor = gestores.get(idGestor);
        if (colonia == null || gestor == null
                || designacao == null || designacao.trim().isEmpty()
                || objetivo == null || objetivo.trim().isEmpty()) {
            return null;
        }
        for (Missao m : missoes.values()) {
            if (m.getColonia() != null && m.getColonia().getId() == idColonia
                    && m.getDesignacao().equalsIgnoreCase(designacao.trim())) {
                return null;
            }
        }
        Missao nova = new Missao(designacao.trim(), objetivo.trim(), colonia, gestor);
        missoes.put(nova.getId(), nova);
        sincronizarContadoresMissoes();
        return nova;
    }

    /**
     * Indica se outra missão da mesma colónia já usa a designação.
     */
    public boolean existeDesignacaoNaColonia(String designacao, Missao propria) {
        for (Missao m : missoes.values()) {
            if (m != propria && m.getColonia() != null && propria.getColonia() != null
                    && m.getColonia().getId() == propria.getColonia().getId()
                    && m.getDesignacao().equalsIgnoreCase(designacao.trim())) {
                return true;
            }
        }
        return false;
    }

    public Missao obterMissao(int idMissao) {
        return missoes.get(idMissao);
    }

    public List<Missao> listarMissoes() {
        List<Missao> lista = new ArrayList<>(missoes.values());
        Collections.sort(lista);
        return lista;
    }

    public List<Missao> listarMissoesPorGestor(int idGestor) {
        List<Missao> lista = new ArrayList<>();
        for (Missao m : missoes.values()) {
            if (m.getGestorResponsavel() != null && m.getGestorResponsavel().getId() == idGestor) {
                lista.add(m);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public List<Missao> listarMissoesPorColonia(int idColonia) {
        List<Missao> lista = new ArrayList<>();
        for (Missao m : missoes.values()) {
            if (m.getColonia() != null && m.getColonia().getId() == idColonia) {
                lista.add(m);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public List<Missao> listarMissoesPorHabitante(int idHabitante) {
        List<Missao> lista = new ArrayList<>();
        for (Missao m : missoes.values()) {
            if (m.temParticipante(idHabitante)) {
                lista.add(m);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public boolean adicionarParticipanteMissao(int idMissao, int idHabitante) {
        Missao m = missoes.get(idMissao);
        Habitante h = habitantes.get(idHabitante);
        if (m == null || h == null) {
            return false;
        }
        return m.adicionarParticipante(h);
    }

    public boolean removerParticipanteMissao(int idMissao, int idHabitante) {
        Missao m = missoes.get(idMissao);
        if (m == null) {
            return false;
        }
        return m.removerParticipante(idHabitante);
    }

    public boolean alterarEstadoMissao(int idMissao, EstadoMissao novoEstado) {
        Missao m = missoes.get(idMissao);
        if (m == null || novoEstado == null || m.getEstado() == EstadoMissao.CONCLUIDA) {
            return false;
        }
        if (novoEstado == EstadoMissao.PLANEADA && !listarDescobertasPorMissao(idMissao).isEmpty()) {
            return false;
        }
        m.setEstado(novoEstado);
        sincronizarContadoresMissoes();
        return true;
    }

    public int contarMissoesConcluidasColonia(int idColonia) {
        int contador = 0;
        for (Missao m : missoes.values()) {
            if (m.getColonia() != null && m.getColonia().getId() == idColonia
                    && m.getEstado() == EstadoMissao.CONCLUIDA) {
                contador++;
            }
        }
        return contador;
    }

    public int contarMissoesSupervisionadasGestor(int idGestor) {
        int contador = 0;
        for (Missao m : missoes.values()) {
            if (m.getGestorResponsavel() != null && m.getGestorResponsavel().getId() == idGestor) {
                contador++;
            }
        }
        return contador;
    }

    public int contarMissoesPorEstado(EstadoMissao estado) {
        int contador = 0;
        for (Missao m : missoes.values()) {
            if (m.getEstado() == estado) {
                contador++;
            }
        }
        return contador;
    }

    public void sincronizarContadoresMissoes() {
        for (Colonia c : colonias.values()) {
            c.setNumeroMissoesConcluidas(contarMissoesConcluidasColonia(c.getId()));
        }
        for (GestorColonia g : gestores.values()) {
            g.setNumeroMissoesSupervisionadas(contarMissoesSupervisionadasGestor(g.getId()));
        }
        for (Habitante h : habitantes.values()) {
            h.setNumeroMissoesRealizadas(contarMissoesRealizadasHabitante(h.getId()));
            h.setNumeroDescobertas(listarDescobertasPorHabitante(h.getId()).size());
        }
    }

    // =========================================================================
    // 6. GESTÃO DE DESCOBERTAS E DADOS PESSOAIS
    // =========================================================================

    /**
     * Regista uma descoberta numa missão já iniciada, atribuída a um participante da equipa.
     */
    public Descoberta registarDescoberta(TipoDescoberta tipo, String descricao, String data,
                                         int idMissao, int idHabitante) {
        Missao m = missoes.get(idMissao);
        Habitante h = habitantes.get(idHabitante);
        LocalDate dataValida = Descoberta.validarData(data);
        if (m == null || h == null || dataValida == null
                || m.getEstado() == EstadoMissao.PLANEADA || !m.temParticipante(idHabitante)
                || tipo == null
                || descricao == null || descricao.trim().isEmpty()) {
            return null;
        }
        Descoberta nova = new Descoberta(tipo, descricao, dataValida, m, h);
        descobertas.put(nova.getId(), nova);
        sincronizarContadoresMissoes();
        return nova;
    }

    public List<Descoberta> listarDescobertas() {
        List<Descoberta> lista = new ArrayList<>(descobertas.values());
        Collections.sort(lista);
        return lista;
    }

    public List<Descoberta> listarDescobertasPorMissao(int idMissao) {
        List<Descoberta> lista = new ArrayList<>();
        for (Descoberta d : descobertas.values()) {
            if (d.getMissao().getId() == idMissao) {
                lista.add(d);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public List<Descoberta> listarDescobertasPorHabitante(int idHabitante) {
        List<Descoberta> lista = new ArrayList<>();
        for (Descoberta d : descobertas.values()) {
            if (d.getAutor().getId() == idHabitante) {
                lista.add(d);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public int contarMissoesRealizadasHabitante(int idHabitante) {
        int contador = 0;
        for (Missao m : missoes.values()) {
            if (m.getEstado() == EstadoMissao.CONCLUIDA && m.temParticipante(idHabitante)) {
                contador++;
            }
        }
        return contador;
    }

    /**
     * Atualiza os dados pessoais de um habitante. Campos vazios mantêm o valor atual.
     *
     * @return false se o email indicado for inválido ou já estiver em uso
     */
    public boolean atualizarDadosHabitante(int idHabitante, String nome, String email, String password) {
        Habitante h = habitantes.get(idHabitante);
        if (h == null) {
            return false;
        }
        if (email != null && !email.trim().isEmpty()) {
            if (!Utilizador.validarFormatoEmail(email) || emailJaRegistadoExceto(email, h)) {
                return false;
            }
            h.setEmail(email);
        }
        h.setNome(nome);
        h.setPassword(password);
        return true;
    }

    // =========================================================================
    // 7. PERSISTÊNCIA DE DADOS
    // =========================================================================

    /**
     * Grava o estado do sistema. Escreve primeiro num ficheiro temporário,
     * para que uma falha a meio não estrague a gravação anterior.
     *
     * @param ficheiro Caminho do ficheiro de dados
     * @throws IOException se não for possível gravar
     */
    public void guardarDados(String ficheiro) throws IOException {
        proximoIdColonia = Colonia.getProximoId();
        proximoIdHabitante = Habitante.getProximoId();
        proximoIdGestorColonia = GestorColonia.getProximoId();
        proximoIdAdministrador = Administrador.getProximoId();
        proximoIdMissao = Missao.getProximoId();
        proximoIdDescoberta = Descoberta.getProximoId();

        File destino = new File(ficheiro);
        File temporario = new File(ficheiro + ".tmp");
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(temporario))) {
            saida.writeObject(this);
        }
        try {
            Files.move(temporario.toPath(), destino.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Recupera o estado gravado numa sessão anterior e repõe os contadores de IDs.
     *
     * @param ficheiro Caminho do ficheiro de dados
     * @return o sistema recuperado
     * @throws IOException            se o ficheiro não puder ser lido ou estiver corrompido
     * @throws ClassNotFoundException se o ficheiro contiver classes desconhecidas
     */
    public static Sistema carregarDados(String ficheiro) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(ficheiro))) {
            Sistema sistema = (Sistema) entrada.readObject();
            Colonia.setProximoId(sistema.proximoIdColonia);
            Habitante.setProximoId(sistema.proximoIdHabitante);
            GestorColonia.setProximoId(sistema.proximoIdGestorColonia);
            Administrador.setProximoId(sistema.proximoIdAdministrador);
            Missao.setProximoId(sistema.proximoIdMissao);
            Descoberta.setProximoId(sistema.proximoIdDescoberta);
            return sistema;
        }
    }

    // =========================================================================
    // 8. DADOS INICIAIS BASE (PRIMEIRO ARRANQUE)
    // =========================================================================

    /**
     * Cria apenas a conta de administrador, para começar com o sistema vazio.
     */
    public void criarAdministradorInicial() {
        registarAdministrador("Administrador Principal", "admin@colonias.pt", "admin123");
    }

    public void carregarDadosBaseIniciais() {
        colonias.clear();
        habitantes.clear();
        gestores.clear();
        administradores.clear();
        missoes.clear();
        descobertas.clear();

        Colonia.setProximoId(1);
        Habitante.setProximoId(1);
        GestorColonia.setProximoId(1);
        Administrador.setProximoId(1);
        Missao.setProximoId(1);
        Descoberta.setProximoId(1);

        criarAdministradorInicial();

        Colonia cMarte = criarColonia("Olympus Base", "Marte");
        Colonia cEuropa = criarColonia("Galileo Station", "Europa (Júpiter)");

        GestorColonia g1 = registarGestor("Comandante Sofia Martins", "sofia.gestor@colonias.pt", "1234");
        GestorColonia g2 = registarGestor("Diretor Carlos Ferreira", "carlos.gestor@colonias.pt", "1234");

        Cientista h1 = registarCientista("Dra. Ana Silva", "ana.silva@colonias.pt", "1234",
                cMarte.getId(), "Astrobiologia e Geologia Planetária");
        Engenheiro h2 = registarEngenheiro("Eng. Pedro Costa", "pedro.costa@colonias.pt", "1234",
                cMarte.getId(), "Sistemas de Suporte de Vida e Energia Solar");
        Explorador h3 = registarExplorador("Rui Oliveira", "rui.oliveira@colonias.pt", "1234",
                cMarte.getId());
        Cientista h4 = registarCientista("Dr. Miguel Santos", "miguel.santos@colonias.pt", "1234",
                cEuropa.getId(), "Oceanografia Subglacial");

        Missao m1 = criarMissao("Exploração Valles Marineris",
                "Recolha de amostras sedimentares e pesquisa de gelo subterrâneo",
                cMarte.getId(), g1.getId());
        adicionarParticipanteMissao(m1.getId(), h1.getId());
        adicionarParticipanteMissao(m1.getId(), h2.getId());
        adicionarParticipanteMissao(m1.getId(), h3.getId());
        alterarEstadoMissao(m1.getId(), EstadoMissao.CONCLUIDA);

        Missao m2 = criarMissao("Manutenção Atmosférica Domo Norte",
                "Estudo das tempestades de poeira e reforço dos filtros de oxigénio",
                cMarte.getId(), g1.getId());
        adicionarParticipanteMissao(m2.getId(), h2.getId());
        adicionarParticipanteMissao(m2.getId(), h3.getId());
        alterarEstadoMissao(m2.getId(), EstadoMissao.EM_CURSO);

        Missao m3 = criarMissao("Sondagem Oceânica Subglacial",
                "Perfuração da crosta de gelo e análise química da água líquida",
                cEuropa.getId(), g2.getId());
        adicionarParticipanteMissao(m3.getId(), h4.getId());
        alterarEstadoMissao(m3.getId(), EstadoMissao.PLANEADA);

        registarDescoberta(TipoDescoberta.RECURSO,
                "Camada de gelo de água detetada a 3 metros de profundidade",
                "15/11/2026", m1.getId(), h1.getId());

        sincronizarContadoresMissoes();
    }
}
