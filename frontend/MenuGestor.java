package frontend;

import backend.Colonia;
import backend.Descoberta;
import backend.EstadoMissao;
import backend.GestorColonia;
import backend.Habitante;
import backend.Missao;
import backend.Sistema;
import backend.TipoDescoberta;
import java.util.List;

/**
 * Menu de interação em modo texto para o perfil Gestor de Colónia.
 */
public class MenuGestor {

    private final Sistema sistema;
    private final Consola consola;
    private final GestorColonia gestorAutenticado;

    public MenuGestor(Sistema sistema, Consola consola, GestorColonia gestorAutenticado) {
        this.sistema = sistema;
        this.consola = consola;
        this.gestorAutenticado = gestorAutenticado;
    }

    public void executar() {
        int opcao;
        do {
            sistema.sincronizarContadoresMissoes();
            consola.imprimirCabecalho("MENU DO GESTOR DE COLÓNIA - " + gestorAutenticado.getNome()
                    + " (Supervisiona " + gestorAutenticado.getNumeroMissoesSupervisionadas() + " missões)");
            consola.escreverLinha("  1. Criar nova missão");
            consola.escreverLinha("  2. Gerir equipa de missão (Adicionar / Remover participantes)");
            consola.escreverLinha("  3. Acompanhar o progresso e estado das missões");
            consola.escreverLinha("  4. Ver dados do Gestor");
            consola.escreverLinha("  5. Registar descoberta numa missão");
            consola.escreverLinha("  6. Consultar descobertas das minhas missões");
            consola.escreverLinha("  0. Terminar sessão");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Escolha uma opção: ", 0, 6);

            switch (opcao) {
                case 1:
                    criarNovaMissao();
                    break;
                case 2:
                    gerirEquipaMissao();
                    break;
                case 3:
                    acompanharProgressoMissoes();
                    break;
                case 4:
                    verDadosGestor();
                    break;
                case 5:
                    registarDescoberta();
                    break;
                case 6:
                    consultarDescobertas();
                    break;
                case 0:
                    consola.escreverLinha("Sessão de gestor terminada.");
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void registarDescoberta() {
        consola.imprimirSubcabecalho("REGISTAR DESCOBERTA");
        List<Missao> missoes = sistema.listarMissoesPorGestor(gestorAutenticado.getId());
        if (missoes.isEmpty()) {
            consola.escreverErro("Não supervisiona nenhuma missão.");
            consola.pausar();
            return;
        }
        for (Missao m : missoes) {
            consola.escreverLinha("  " + m.toString());
        }
        int idMissao = consola.lerInteiro("ID da Missão: ");
        Missao missao = sistema.obterMissao(idMissao);
        if (missao == null || missao.getGestorResponsavel().getId() != gestorAutenticado.getId()) {
            consola.escreverErro("Missão inválida ou não supervisionada por si.");
            consola.pausar();
            return;
        }
        if (missao.getEstado() == EstadoMissao.PLANEADA || missao.getEquipaParticipante().isEmpty()) {
            consola.escreverErro("A missão tem de estar em curso ou concluída e ter participantes.");
            consola.pausar();
            return;
        }
        for (Habitante h : missao.getEquipaParticipante()) {
            consola.escreverLinha("  - " + h.toString());
        }
        int idHabitante = consola.lerInteiro("ID do Participante autor da descoberta: ");
        if (!missao.temParticipante(idHabitante)) {
            consola.escreverErro("Esse habitante não pertence à equipa.");
            consola.pausar();
            return;
        }
        TipoDescoberta[] tipos = TipoDescoberta.values();
        for (int i = 0; i < tipos.length; i++) {
            consola.escreverLinha("  " + (i + 1) + ". " + tipos[i].getDescricao());
        }
        TipoDescoberta tipo = tipos[consola.lerInteiro("Tipo de Descoberta: ", 1, tipos.length) - 1];
        String descricao = consola.lerStringNaoVazia("Descrição: ");
        String data = consola.lerStringNaoVazia("Data (dd/mm/aaaa): ");
        while (Descoberta.validarData(data) == null) {
            consola.escreverErro("Data inválida ou futura.");
            data = consola.lerStringNaoVazia("Data (dd/mm/aaaa): ");
        }
        Descoberta nova = sistema.registarDescoberta(tipo, descricao, data, idMissao, idHabitante);
        if (nova == null) {
            consola.escreverErro("Não foi possível registar a descoberta.");
        } else {
            consola.escreverSucesso("Descoberta registada com ID " + nova.getId() + ".");
        }
        consola.pausar();
    }

    private void consultarDescobertas() {
        consola.imprimirSubcabecalho("DESCOBERTAS DAS MINHAS MISSÕES");
        int total = 0;
        for (Missao m : sistema.listarMissoesPorGestor(gestorAutenticado.getId())) {
            for (Descoberta d : sistema.listarDescobertasPorMissao(m.getId())) {
                consola.escreverLinha("  " + d.toString());
                total++;
            }
        }
        if (total == 0) {
            consola.escreverLinha("Ainda não existem descobertas registadas.");
        }
        consola.pausar();
    }

    private void criarNovaMissao() {
        consola.imprimirSubcabecalho("CRIAR NOVA MISSÃO DE EXPLORAÇÃO");
        List<Colonia> colonias = sistema.listarColonias();
        if (colonias.isEmpty()) {
            consola.escreverErro("Não existem colónias registadas.");
            consola.pausar();
            return;
        }

        for (Colonia c : colonias) {
            consola.escreverLinha("  " + c.toString());
        }
        int idColonia = consola.lerInteiro("ID da Colónia organizadora: ");
        Colonia colonia = sistema.obterColonia(idColonia);
        if (colonia == null) {
            consola.escreverErro("Colónia não encontrada.");
            consola.pausar();
            return;
        }

        String designacao = consola.lerStringNaoVazia("Designação da Missão: ");
        String objetivo = consola.lerStringNaoVazia("Objetivo da Missão: ");

        Missao nova = sistema.criarMissao(designacao, objetivo, idColonia, gestorAutenticado.getId());
        if (nova == null) {
            consola.escreverErro("Não foi possível criar a missão (verifique se já existe essa designação na colónia).");
            consola.pausar();
            return;
        }

        consola.escreverSucesso("Missão criada com ID " + nova.getId() + ".");
        if (!colonia.getHabitantes().isEmpty()
                && consola.lerConfirmacao("Deseja adicionar um participante à equipa agora?")) {
            adicionarParticipanteInterativo(nova);
        }
        consola.pausar();
    }

    private void gerirEquipaMissao() {
        consola.imprimirSubcabecalho("GERIR EQUIPA DE MISSÃO");
        List<Missao> missoes = sistema.listarMissoesPorGestor(gestorAutenticado.getId());
        if (missoes.isEmpty()) {
            consola.escreverLinha("Não supervisiona nenhuma missão.");
            consola.pausar();
            return;
        }
        for (Missao m : missoes) {
            consola.escreverLinha("  " + m.toString());
        }
        int idMissao = consola.lerInteiro("ID da Missão a gerir: ");
        Missao missao = sistema.obterMissao(idMissao);
        if (missao == null || missao.getGestorResponsavel().getId() != gestorAutenticado.getId()) {
            consola.escreverErro("Missão não encontrada ou não supervisionada por si.");
            consola.pausar();
            return;
        }
        if (missao.getEstado() == EstadoMissao.CONCLUIDA) {
            consola.escreverErro("Não é possível alterar a equipa de uma missão já concluída.");
            consola.pausar();
            return;
        }

        int op;
        do {
            consola.imprimirSubcabecalho("EQUIPA DA MISSÃO #" + missao.getId() + " - " + missao.getDesignacao());
            List<Habitante> equipa = missao.getEquipaParticipante();
            if (equipa.isEmpty()) {
                consola.escreverLinha("Equipa atual: (Sem participantes)");
            } else {
                for (Habitante h : equipa) {
                    consola.escreverLinha("  - " + h.toString());
                }
            }
            consola.imprimirSeparador();
            consola.escreverLinha("  1. Adicionar participante da colónia");
            consola.escreverLinha("  2. Remover participante da equipa");
            consola.escreverLinha("  0. Voltar");

            op = consola.lerInteiro("Opção: ", 0, 2);
            if (op == 1) {
                adicionarParticipanteInterativo(missao);
            } else if (op == 2) {
                if (missao.getEquipaParticipante().isEmpty()) {
                    consola.escreverErro("A equipa está vazia.");
                } else {
                    int idHab = consola.lerInteiro("ID do Habitante a remover: ");
                    if (sistema.removerParticipanteMissao(missao.getId(), idHab)) {
                        consola.escreverSucesso("Participante removido da equipa.");
                    } else {
                        consola.escreverErro("Esse habitante não pertence à equipa.");
                    }
                }
            }
        } while (op != 0);
    }

    private void adicionarParticipanteInterativo(Missao missao) {
        Colonia colonia = missao.getColonia();
        List<Habitante> habitantesColonia = colonia.getHabitantes();
        if (habitantesColonia.isEmpty()) {
            consola.escreverErro("A colónia " + colonia.getNome() + " não possui habitantes.");
            return;
        }

        consola.escreverLinha("Habitantes da colónia " + colonia.getNome() + ":");
        for (Habitante h : habitantesColonia) {
            String tag = missao.temParticipante(h.getId()) ? " [JÁ NA EQUIPA]" : "";
            consola.escreverLinha("  " + h.toString() + tag);
        }

        int idHab = consola.lerInteiro("ID do Habitante a adicionar (0 para cancelar): ");
        if (idHab == 0) {
            return;
        }
        if (sistema.adicionarParticipanteMissao(missao.getId(), idHab)) {
            consola.escreverSucesso("Habitante adicionado à equipa.");
        } else {
            consola.escreverErro("Não foi possível adicionar (verifique se pertence à colónia ou se já está na equipa).");
        }
    }

    private void acompanharProgressoMissoes() {
        int op;
        do {
            consola.imprimirSubcabecalho("PROGRESSO E ESTADO DAS MISSÕES");
            consola.escreverLinha("  1. Ver missões que supervisiono e respetivas equipas");
            consola.escreverLinha("  2. Alterar estado de uma missão (Planeada / Em curso / Concluída)");
            consola.escreverLinha("  3. Editar designação ou objetivo de uma missão");
            consola.escreverLinha("  0. Voltar");
            consola.imprimirSeparador();

            op = consola.lerInteiro("Escolha uma opção: ", 0, 3);
            if (op == 1) {
                listarMissoesDetalhadas();
            } else if (op == 2) {
                alterarEstadoDeMissao();
            } else if (op == 3) {
                editarDadosMissao();
            }
        } while (op != 0);
    }

    private void listarMissoesDetalhadas() {
        consola.imprimirSubcabecalho("MISSÕES SUPERVISIONADAS");
        List<Missao> missoes = sistema.listarMissoesPorGestor(gestorAutenticado.getId());
        if (missoes.isEmpty()) {
            consola.escreverLinha("Não existem missões sob a sua supervisão.");
            consola.pausar();
            return;
        }
        for (Missao m : missoes) {
            consola.escreverLinha(m.toString());
            List<Habitante> equipa = m.getEquipaParticipante();
            consola.escreverLinha("   Participantes (" + equipa.size() + "):");
            for (Habitante h : equipa) {
                consola.escreverLinha("     - [ID " + h.getId() + "] " + h.getNome()
                        + " (" + h.getProfissao() + ")");
            }
            consola.imprimirSeparador();
        }
        consola.pausar();
    }

    private void alterarEstadoDeMissao() {
        List<Missao> missoes = sistema.listarMissoesPorGestor(gestorAutenticado.getId());
        if (missoes.isEmpty()) {
            consola.escreverErro("Não supervisiona nenhuma missão.");
            consola.pausar();
            return;
        }
        for (Missao m : missoes) {
            consola.escreverLinha("  " + m.toString());
        }
        int idMissao = consola.lerInteiro("ID da Missão cujo estado pretende alterar: ");
        Missao missao = sistema.obterMissao(idMissao);
        if (missao == null || missao.getGestorResponsavel().getId() != gestorAutenticado.getId()) {
            consola.escreverErro("Missão inválida ou não supervisionada por si.");
            consola.pausar();
            return;
        }

        if (missao.getEstado() == EstadoMissao.CONCLUIDA) {
            consola.escreverErro("Uma missão concluída não pode ser reaberta.");
            consola.pausar();
            return;
        }

        consola.escreverLinha("Estado atual: " + missao.getEstado().getDescricao());
        consola.escreverLinha("1. Planeada | 2. Em curso | 3. Concluída");
        int opEstado = consola.lerInteiro("Novo estado (1-3): ", 1, 3);

        EstadoMissao novoEstado;
        if (opEstado == 1) {
            novoEstado = EstadoMissao.PLANEADA;
        } else if (opEstado == 2) {
            novoEstado = EstadoMissao.EM_CURSO;
        } else {
            novoEstado = EstadoMissao.CONCLUIDA;
        }

        if (sistema.alterarEstadoMissao(idMissao, novoEstado)) {
            consola.escreverSucesso("Estado atualizado para '" + novoEstado.getDescricao() + "'.");
        } else if (novoEstado == EstadoMissao.PLANEADA && !sistema.listarDescobertasPorMissao(idMissao).isEmpty()) {
            consola.escreverErro("Não é possível voltar ao estado 'Planeada' porque a missão já tem descobertas registadas.");
        } else {
            consola.escreverErro("Não foi possível atualizar o estado.");
        }
        consola.pausar();
    }

    private void editarDadosMissao() {
        List<Missao> missoes = sistema.listarMissoesPorGestor(gestorAutenticado.getId());
        if (missoes.isEmpty()) {
            consola.escreverErro("Não supervisiona nenhuma missão.");
            consola.pausar();
            return;
        }
        for (Missao m : missoes) {
            consola.escreverLinha("  " + m.toString());
        }
        int idMissao = consola.lerInteiro("ID da Missão a editar: ");
        Missao missao = sistema.obterMissao(idMissao);
        if (missao == null || missao.getGestorResponsavel().getId() != gestorAutenticado.getId()) {
            consola.escreverErro("Missão inválida ou não supervisionada por si.");
            consola.pausar();
            return;
        }

        boolean designacaoAlterada = false;
        boolean designacaoRecusada = false;
        boolean objetivoAlterado = false;

        String novaDesig = consola.lerStringOpcional("Nova Designação [" + missao.getDesignacao() + "]: ");
        if (!novaDesig.isEmpty()) {
            if (sistema.existeDesignacaoNaColonia(novaDesig, missao)) {
                consola.escreverErro("Já existe uma missão com essa designação na colónia. Designação recusada.");
                designacaoRecusada = true;
            } else if (!novaDesig.equals(missao.getDesignacao())) {
                missao.setDesignacao(novaDesig);
                designacaoAlterada = true;
            }
        }
        String novoObj = consola.lerStringOpcional("Novo Objetivo [" + missao.getObjetivo() + "]: ");
        if (!novoObj.isEmpty() && !novoObj.equals(missao.getObjetivo())) {
            missao.setObjetivo(novoObj);
            objetivoAlterado = true;
        }

        if (designacaoRecusada && objetivoAlterado) {
            consola.escreverSucesso("Objetivo atualizado. A designação foi recusada por já existir na colónia.");
        } else if (designacaoAlterada && objetivoAlterado) {
            consola.escreverSucesso("Designação e objetivo da missão atualizados.");
        } else if (designacaoAlterada) {
            consola.escreverSucesso("Designação da missão atualizada.");
        } else if (objetivoAlterado) {
            consola.escreverSucesso("Objetivo da missão atualizado.");
        } else if (designacaoRecusada) {
            consola.escreverLinha("Os dados da missão mantiveram-se inalterados.");
        } else {
            consola.escreverLinha("Nenhuma alteração efetuada. Os dados mantiveram-se.");
        }
        consola.pausar();
    }

    private void verDadosGestor() {
        sistema.sincronizarContadoresMissoes();
        consola.imprimirSubcabecalho("DADOS DO GESTOR DE COLÓNIA");
        consola.escreverLinha("ID do Gestor                      : " + gestorAutenticado.getId());
        consola.escreverLinha("Nome Completo                     : " + gestorAutenticado.getNome());
        consola.escreverLinha("Email                             : " + gestorAutenticado.getEmail());
        consola.escreverLinha("Nº de Missões que Supervisiona    : " + gestorAutenticado.getNumeroMissoesSupervisionadas());
        consola.pausar();
    }
}
