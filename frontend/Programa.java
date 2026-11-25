package frontend;

import backend.classesabstratas.Habitante;
import backend.colonias.Colonia;
import backend.profissoes.Cientista;
import backend.profissoes.Engenheiro;
import backend.profissoes.Explorador;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Versão inicial do front-end (em desenvolvimento) para testar a criação
 * de colónias e a hierarquia de habitantes.
 */
public class Programa {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<Colonia> colonias = new ArrayList<>();

        // Dados de teste iniciais
        Colonia c1 = new Colonia("Olympus Base", "Marte");
        c1.adicionarHabitante(new Cientista("Ana Silva", "ana@colonias.pt", "1234", "Astrobiologia"));
        c1.adicionarHabitante(new Engenheiro("Pedro Costa", "pedro@colonias.pt", "1234", "Energia Solar"));
        c1.adicionarHabitante(new Explorador("Rui Oliveira", "rui@colonias.pt", "1234"));
        colonias.add(c1);

        int opcao = -1;
        do {
            System.out.println("\n=== GESTÃO DE COLÓNIAS (Protótipo Inicial) ===");
            System.out.println("1. Listar colónias e habitantes");
            System.out.println("2. Criar nova colónia");
            System.out.println("3. Menu de Missões (Em desenvolvimento)");
            System.out.println("0. Sair");
            System.out.print("Opção: ");

            if (sc.hasNextInt()) {
                opcao = sc.nextInt();
                sc.nextLine();
            } else {
                sc.nextLine();
                continue;
            }

            switch (opcao) {
                case 1:
                    for (Colonia c : colonias) {
                        System.out.println("\n" + c.toString());
                        for (Habitante h : c.getHabitantes()) {
                            System.out.println("   - " + h.toString());
                        }
                    }
                    break;
                case 2:
                    System.out.print("Nome da colónia: ");
                    String nome = sc.nextLine();
                    System.out.print("Planeta: ");
                    String planeta = sc.nextLine();
                    colonias.add(new Colonia(nome, planeta));
                    System.out.println("Colónia adicionada!");
                    break;
                case 3:
                    // TODO: Implementar menus de Gestor, Habitante e Administrador
                    System.out.println("[TODO] Funcionalidade ainda em desenvolvimento.");
                    break;
                case 0:
                    System.out.println("A sair...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }
}
