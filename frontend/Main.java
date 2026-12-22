package frontend;

import backend.Administrador;
import backend.Cientista;
import backend.Colonia;
import backend.Engenheiro;
import backend.Explorador;
import backend.GestorColonia;
import backend.Habitante;
import backend.Utilizador;
import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada da Etapa 2: validação de Colónias, associação de Habitantes,
 * criação de Gestores/Administradores e prevenção de duplicados.
 */
public class Main {

    private final Consola consola;
    private final List<Colonia> colonias;
    private final List<GestorColonia> gestores;
    private final List<Administrador> administradores;

    public Main() {
        this.consola = new Consola();
        this.colonias = new ArrayList<>();
        this.gestores = new ArrayList<>();
        this.administradores = new ArrayList<>();
        carregarDadosBase();
    }

    private void carregarDadosBase() {
        administradores.add(new Administrador("Administrador Principal", "admin@colonias.pt", "admin123"));
        gestores.add(new GestorColonia("Sofia Martins", "sofia.gestor@colonias.pt", "1234"));

        Colonia cMarte = new Colonia("Olympus Base", "Marte");
        cMarte.adicionarHabitante(new Cientista("Dra. Ana Silva", "ana.silva@colonias.pt", "1234", cMarte, "Astrobiologia"));
        cMarte.adicionarHabitante(new Engenheiro("Eng. Pedro Costa", "pedro.costa@colonias.pt", "1234", cMarte, "Energia Solar"));
        cMarte.adicionarHabitante(new Explorador("Rui Oliveira", "rui.oliveira@colonias.pt", "1234", cMarte));
        colonias.add(cMarte);
    }

    private boolean emailJaExiste(String email) {
        List<Utilizador> todos = new ArrayList<>();
        todos.addAll(administradores);
        todos.addAll(gestores);
        for (Colonia c : colonias) {
            todos.addAll(c.getHabitantes());
        }
        for (Utilizador u : todos) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    private Colonia procurarColoniaPorId(int idColonia) {
        for (Colonia c : colonias) {
            if (c.getId() == idColonia) {
                return c;
            }
        }
        return null;
    }

    public void executar() {
        int opcao;
        do {
            consola.imprimirCabecalho("GESTÃO DE COLÓNIAS — ETAPA 2 (COLÓNIAS, GESTORES E ADMINISTRADORES)");
            consola.escreverLinha("  1. Listar colónias e respetivos habitantes");
            consola.escreverLinha("  2. Criar nova colónia");
            consola.escreverLinha("  3. Adicionar habitante a uma colónia");
            consola.escreverLinha("  4. Remover habitante de uma colónia");
            consola.escreverLinha("  5. Listar e registar Gestores / Administradores");
            consola.escreverLinha("  0. Sair");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Opção: ", 0, 5);

            switch (opcao) {
                case 1:
                    listarColoniasEHabitantes();
                    break;
                case 2:
                    criarColonia();
                    break;
                case 3:
                    adicionarHabitanteAColonia();
                    break;
                case 4:
                    removerHabitanteDeColonia();
                    break;
                case 5:
                    gerirResponsaveis();
                    break;
                case 0:
                    consola.escreverLinha("A encerrar...");
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void listarColoniasEHabitantes() {
        consola.imprimirSubcabecalho("COLÓNIAS E HABITANTES");
        for (Colonia c : colonias) {
            consola.escreverLinha(c.toString());
            for (Habitante h : c.getHabitantes()) {
                consola.escreverLinha("   - " + h.toString());
            }
        }
        consola.pausar();
    }

    private void criarColonia() {
        consola.imprimirSubcabecalho("CRIAR NOVA COLÓNIA");
        String nome = consola.lerStringNaoVazia("Nome da colónia: ");
        for (Colonia c : colonias) {
            if (c.getNome().equalsIgnoreCase(nome)) {
                consola.escreverErro("Já existe uma colónia com esse nome.");
                consola.pausar();
                return;
            }
        }
        String planeta = consola.lerStringNaoVazia("Planeta: ");
        Colonia nova = new Colonia(nome, planeta);
        colonias.add(nova);
        consola.escreverSucesso("Colónia criada com ID " + nova.getId() + ".");
        consola.pausar();
    }

    private void adicionarHabitanteAColonia() {
        consola.imprimirSubcabecalho("ADICIONAR HABITANTE A COLÓNIA");
        for (Colonia c : colonias) {
            consola.escreverLinha("  " + c.toString());
        }
        int idCol = consola.lerInteiro("ID da colónia de destino: ");
        Colonia colonia = procurarColoniaPorId(idCol);
        if (colonia == null) {
            consola.escreverErro("Colónia não encontrada.");
            consola.pausar();
            return;
        }

        String nome = consola.lerStringNaoVazia("Nome completo: ");
        String email = consola.lerEmail("Email institucional: ");
        if (emailJaExiste(email)) {
            consola.escreverErro("Esse email já está registado no sistema.");
            consola.pausar();
            return;
        }
        String password = consola.lerStringNaoVazia("Password: ");

        consola.escreverLinha("Tipo: 1. Cientista | 2. Engenheiro | 3. Explorador");
        int tipo = consola.lerInteiro("Escolha (1-3): ", 1, 3);

        Habitante novo;
        if (tipo == 1) {
            String area = consola.lerStringNaoVazia("Área científica principal: ");
            novo = new Cientista(nome, email, password, colonia, area);
        } else if (tipo == 2) {
            String esp = consola.lerStringNaoVazia("Especialidade técnica: ");
            novo = new Engenheiro(nome, email, password, colonia, esp);
        } else {
            novo = new Explorador(nome, email, password, colonia);
        }

        if (colonia.adicionarHabitante(novo)) {
            consola.escreverSucesso("Habitante (ID " + novo.getId() + ") adicionado à colónia " + colonia.getNome() + ".");
        } else {
            consola.escreverErro("Não foi possível adicionar o habitante (duplicado).");
        }
        consola.pausar();
    }

    private void removerHabitanteDeColonia() {
        consola.imprimirSubcabecalho("REMOVER HABITANTE DE COLÓNIA");
        for (Colonia c : colonias) {
            consola.escreverLinha("  " + c.toString());
        }
        int idCol = consola.lerInteiro("ID da colónia: ");
        Colonia colonia = procurarColoniaPorId(idCol);
        if (colonia == null || colonia.getHabitantes().isEmpty()) {
            consola.escreverErro("Colónia inválida ou sem habitantes.");
            consola.pausar();
            return;
        }
        for (Habitante h : colonia.getHabitantes()) {
            consola.escreverLinha("  " + h.toString());
        }
        int idHab = consola.lerInteiro("ID do habitante a remover: ");
        if (colonia.removerHabitante(idHab)) {
            consola.escreverSucesso("Habitante removido da colónia.");
        } else {
            consola.escreverErro("Habitante não encontrado nessa colónia.");
        }
        consola.pausar();
    }

    private void gerirResponsaveis() {
        consola.imprimirSubcabecalho("GESTORES E ADMINISTRADORES");
        consola.escreverLinha("Administradores:");
        for (Administrador a : administradores) {
            consola.escreverLinha("  " + a.toString());
        }
        consola.escreverLinha("Gestores de Colónia:");
        for (GestorColonia g : gestores) {
            consola.escreverLinha("  " + g.toString());
        }
        consola.imprimirSeparador();

        if (consola.lerConfirmacao("Pretende registar um novo Gestor de Colónia?")) {
            String nome = consola.lerStringNaoVazia("Nome completo: ");
            String email = consola.lerEmail("Email: ");
            if (emailJaExiste(email)) {
                consola.escreverErro("Esse email já está registado.");
            } else {
                String password = consola.lerStringNaoVazia("Password: ");
                GestorColonia g = new GestorColonia(nome, email, password);
                gestores.add(g);
                consola.escreverSucesso("Gestor registado com ID " + g.getId() + ".");
            }
        }
        consola.pausar();
    }

    public static void main(String[] args) {
        new Main().executar();
    }
}
