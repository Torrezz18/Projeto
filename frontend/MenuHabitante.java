package frontend;

import backend.Descoberta;
import backend.Habitante;
import backend.Missao;
import backend.Sistema;

import java.util.List;

/**
 * Menu do Habitante: dados pessoais, missões e estatísticas pessoais.
 */
public class MenuHabitante {

    private final Sistema sistema;
    private final Consola consola;
    private final Habitante habitanteAutenticado;

    public MenuHabitante(Sistema sistema, Consola consola, Habitante habitanteAutenticado) {
        this.sistema = sistema;
        this.consola = consola;
        this.habitanteAutenticado = habitanteAutenticado;
    }

    public void executar() {
        int opcao;
        do {
            consola.imprimirCabecalho("MENU DO HABITANTE - " + habitanteAutenticado.getNome());
            consola.escreverLinha("  1. Ver dados pessoais");
            consola.escreverLinha("  2. Editar dados pessoais");
            consola.escreverLinha("  3. Ver as minhas missões");
            consola.escreverLinha("  4. Consultar estatísticas pessoais");
            consola.escreverLinha("  0. Terminar sessão");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Escolha uma opção: ", 0, 4);

            switch (opcao) {
                case 1:
                    verDadosPessoais();
                    break;
                case 2:
                    editarDadosPessoais();
                    break;
                case 3:
                    verMissoes();
                    break;
                case 4:
                    consultarEstatisticas();
                    break;
                case 0:
                    consola.escreverLinha("Sessão de habitante terminada.");
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void verDadosPessoais() {
        consola.imprimirSubcabecalho("DADOS PESSOAIS");
        consola.escreverLinha(habitanteAutenticado.toString());
        consola.pausar();
    }

    private void editarDadosPessoais() {
        consola.imprimirSubcabecalho("EDITAR DADOS PESSOAIS");
        consola.escreverLinha("(Deixe em branco para manter o valor atual)");
        String nome = consola.lerStringOpcional("Novo nome: ");
        String email = consola.lerStringOpcional("Novo email: ");
        String password = consola.lerStringOpcional("Nova password: ");

        if (sistema.atualizarDadosHabitante(habitanteAutenticado.getId(), nome, email, password)) {
            consola.escreverSucesso("Dados atualizados.");
        } else {
            consola.escreverErro("Email inválido ou já registado. Nenhum dado foi alterado.");
        }
        consola.pausar();
    }

    private void verMissoes() {
        consola.imprimirSubcabecalho("AS MINHAS MISSÕES");
        List<Missao> missoes = sistema.listarMissoesPorHabitante(habitanteAutenticado.getId());
        if (missoes.isEmpty()) {
            consola.escreverLinha("Não participa em nenhuma missão.");
        }
        for (Missao m : missoes) {
            consola.escreverLinha("  " + m.toString());
        }
        consola.pausar();
    }

    private void consultarEstatisticas() {
        sistema.sincronizarContadoresMissoes();
        consola.imprimirSubcabecalho("ESTATÍSTICAS PESSOAIS");
        consola.escreverLinha("Nº de Missões Realizadas : " + habitanteAutenticado.getNumeroMissoesRealizadas());
        consola.escreverLinha("Nº de Descobertas        : " + habitanteAutenticado.getNumeroDescobertas());
        for (Descoberta d : sistema.listarDescobertasPorHabitante(habitanteAutenticado.getId())) {
            consola.escreverLinha("  " + d.toString());
        }
        consola.pausar();
    }
}
