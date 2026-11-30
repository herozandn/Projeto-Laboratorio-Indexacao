import estruturas.arvores.ArvoreAVL;
import estruturas.arvores.ArvoreBST;
import estruturas.hash.ListaEncadeada;
import estruturas.hash.TabelaHash;
import experimentos.ExecutadorExperimentos;
import modelo.GeradorDados;
import modelo.Registro;
import java.util.Scanner;

import static java.lang.System.out;

public class Main {
    private static TabelaHash hash;
    private static ArvoreBST bst;
    private static ArvoreAVL avl;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int opcao = 0;

        do {
            // Imprime o menu na tela
            exibirMenu();

            // Lê a opção do usuário de forma segura
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    carregarEstruturas();
                    break;

                case 2:
                    inserirRegistro();
                    break;

                case 3:
                    buscarRegistro();
                    break;

                case 4:
                    removerRegistro();
                    break;

                case 5:
                    mostrarPercursoEmOrdem();
                    break;

                case 6:
                    consultarIntervalo();
                    break;

                case 7:
                    executarExperimentos();
                    break;

                case 8:
                    mostrarMetricas();
                    break;

                case 9:
                    out.println("Encerrando o programa. Até mais!");
                    break;

                default:
                    out.println("Opção inválida! Digite um número de 1 a 9\n");
                    break;
            }

        } while (opcao != 9);
    }

    private static void exibirMenu(){
        out.println("[1] - Carregar estruturas");
        out.println("[2] - Inserir registro");
        out.println("[3] - Busca por id");
        out.println("[4] - Remover por id");
        out.println("[5] - Mostrar percurso em ordem");
        out.println("[6] - Mostrar por intervalo");
        out.println("[7] - Executar os experimentos");
        out.println("[8] - Exibir métricas coletadas");
        out.println("[9] - Sair");
    }

    private static void carregarEstruturas(){
        out.println("\n--- Carregar Estruturas ---");
        int qtd = lerInteiroMinimo("Informe a quantidade de registros: ", 1);

        int ordem = 0;
        do {
            out.println("Escolha a ordem: ");
            out.println("[1] - Aleatória");
            out.println("[2] - Crescente");
            out.println("[3] - Decrescente");
            ordem = lerInteiro("Opção: ");

            if (ordem < 1 || ordem > 3) {
                out.println(">> Opção inválida! Por favor, digite 1, 2 ou 3");
            }
        } while (ordem < 1 || ordem > 3);

        Registro[] dados = switch (ordem) {
            case 1 -> GeradorDados.gerarAleatorio(qtd);
            case 2 -> GeradorDados.gerarCrescente(qtd);
            default -> GeradorDados.gerarDecrescente(qtd);
        };

        // Instanciar e carregar as três estruturas
        hash = new TabelaHash(5003);
        bst = new ArvoreBST();
        avl = new ArvoreAVL();

        // Popular as estruturas
        for (Registro dado : dados) {
            hash.inserir(dado);
            bst.inserir(dado);
            avl.inserir(dado);
        }

        out.println(">>> " + qtd + " registros carregados com sucesso nas três estruturas!\n");
    }

    private static void inserirRegistro(){
        garantirEstruturasInicializadas();

        out.println("\n--- Inserir Registro ---");
        int id = lerInteiroMinimo("Informe o id: ", 0);
        String nome = lerTextoNaoVazio("Informe o nome: ");
        String categoria = lerTextoNaoVazio("Informe a categoria: ");
        int pontuacao = lerInteiro("Informe a pontuação: ");

        Registro novo = new Registro(id, nome, categoria, pontuacao);

        boolean inseridoNovo = hash.inserir(novo);
        bst.inserir(novo);
        avl.inserir(novo);

        if (inseridoNovo) {
            out.println(">>> Registro inserido com sucesso nas três estruturas!\n");
        } else {
            out.println(">>> Registro com id " + id + " já existia: dados atualizados com sucesso nas três estruturas!\n");
        }
    }

    private static void buscarRegistro(){
        garantirEstruturasInicializadas();

        out.println("\n--- Busca por ID ---");
        int id = lerInteiroMinimo("Informe o ID a ser buscado: ", 0);

        Registro rHash = hash.buscar(id);
        int buscasHash = hash.getInspecoesUltimaBusca();

        Registro rBst = bst.buscar(id);
        int buscasBst = bst.getNosVisitados();

        Registro rAvl = avl.buscar(id);
        int buscasAvl = avl.getNosVisitados();

        if (rHash != null || rBst != null || rAvl != null) {
            out.println("\n>>> Registro encontrado: " + rHash);
            out.println("\n>>> Registro encontrado: " + rBst);
            out.println("\n>>> Registro encontrado: " + rAvl);
        } else {
            out.println("\n>>> Registro com ID " + id + " não encontrado");
        }

        out.println("\n--- Quantidade de visitas/inspeções ---");
        out.println("Tabela Hash : " + buscasHash + " inspeção(ões)");
        out.println("Árvore BST  : " + buscasBst + " nó(s) visitado(s)");
        out.println("Árvore AVL  : " + buscasAvl + " nó(s) visitado(s)\n");
    }

    private static void removerRegistro(){
        garantirEstruturasInicializadas();

        out.println("\n--- Remoção por ID ---");
        int id = lerInteiroMinimo("Informe o ID a ser removido: ", 0);

        boolean remHash = hash.remover(id);
        boolean remBst = bst.remover(id);
        boolean remAvl = avl.remover(id);

        if (remHash || remBst || remAvl) {
            out.println("\n>>> Registro com ID " + id + " removido com sucesso!");
        } else {
            out.println("\n>>> Registro com ID " + id + " não encontrado");
        }
    }

    private static void mostrarPercursoEmOrdem(){
        garantirEstruturasInicializadas();

        // Verificar árvores vazias
        if(bst.getTamanho()==0 || avl.getTamanho()==0){
            out.println("\n>>> Árvores vazias");
            return;
        }

        // Proteção contra inundação de valores no terminal
        if(bst.getTamanho()>20 || avl.getTamanho()>20){
            out.println("\n>>> Atenção! As árvores têm " + bst.getTamanho() + " registros");
            int opcao = lerInteiro(">>> Deseja imprimir todos? [1 - Sim / 2 - Não]: ");
            if(opcao!=1){
                out.println(">>> Retornando ao menu");
                return;
            }
        }
        out.println("\n--- Percurso em Ordem (BST) ---");
        bst.imprimirEmOrdem();
        out.println("\n--- Percurso em Ordem (AVL) ---");
        avl.imprimirEmOrdem();
    }

    private static void consultarIntervalo(){

        out.println("\n--- Busca por intervalo ---");
        garantirEstruturasInicializadas();
        int min = lerInteiro("Intervalo mínimo: ");
        int max = lerInteiroMinimo("Intervalo máximo: ", min);

        ListaEncadeada lHash = hash.buscarIntervalo(min, max);
        ListaEncadeada lBst = bst.buscarIntervalo(min, max);
        ListaEncadeada lAvl = avl.buscarIntervalo(min, max);

        out.println("\n--- Quantidade de visitas/inspeções ---");
        out.println("Tabela Hash : " + hash.getInspecoesUltimaBusca() + " inspeção(ões)");
        out.println("Árvore BST  : " + bst.getNosVisitados() + " nó(s) visitado(s)");
        out.println("Árvore AVL  : " + avl.getNosVisitados() + " nó(s) visitado(s)\n");

        // Proteção contra inundação de valores no terminal
        out.println("\n>>> Total de registros encontrados: " + lHash.getTamanho());
        if(lHash.getTamanho()==0){
            out.println("Nenhum registro encontrado no intervalo [" + min + " a " + max + "]");
            return;
        }
        if(lHash.getTamanho()>20){
            int opcao = lerInteiro(">>> Deseja imprimir todos? [1 - Sim / 2 - Não]: ");
            if(opcao!=1){
                out.println(">>> Retornando ao menu");
                return;
            }
        }
        out.println("\n--- Lista Tabela Hash ---");
        out.println(lHash);
        out.println("\n--- Lista BST ---");
        out.println(lBst);
        out.println("\n--- Lista AVL ---");
        out.println(lAvl);
    }

    private static void executarExperimentos(){
        // Instanciar executador
        ExecutadorExperimentos executador = new ExecutadorExperimentos();

        int opcao = 0;
        do {
            // Menu interno
            out.println("[1] - Executar experimento 1");
            out.println("[2] - Executar experimento 2");
            out.println("[3] - Executar experimento 3");
            out.println("[4] - Executar experimento 4");
            out.println("[5] - Executar todos os experimentos em sequência");
            out.println("[6] - Voltar");

            // Lê a opção do usuário de forma segura
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    executador.executarExperimento1();
                    break;

                case 2:
                    executador.executarExperimento2();
                    break;

                case 3:
                    executador.executarExperimento3();
                    break;

                case 4:
                    executador.executarExperimento4();
                    break;

                case 5:
                    executador.executarExperimento1();
                    executador.executarExperimento2();
                    executador.executarExperimento3();
                    executador.executarExperimento4();
                    break;

                case 6:
                    out.println("Retornando ao menu principal...");
                    break;

                default:
                    out.println("Opção inválida! Digite um número de 1 a 6\n");
                    break;
            }
        } while (opcao!=6);
    }

    private static void mostrarMetricas(){
        garantirEstruturasInicializadas();

        out.println("\n=========================================================================================");
        out.println("                         MÉTRICAS ESTRUTURAIS DO ESTADO ATUAL");
        out.println("=========================================================================================");
        out.printf("%-16s %-10s %-10s %-12s %-16s %-10s%n",
                "Estrutura", "Tamanho", "Altura", "Colisões", "Fator Carga", "Rotações");
        out.println("-----------------------------------------------------------------------------------------");
        out.printf("%-16s %-10d %-10s %-12d %-16.2f %-10s%n",
                "Tabela Hash", hash.getTamanho(), "-", hash.getTotalColisoes(), hash.getFatorCarga(), "-");
        out.printf("%-16s %-10d %-10d %-12s %-16s %-10s%n",
                "Árvore BST", bst.getTamanho(), bst.getAltura(), "-", "-", "-");
        out.printf("%-16s %-10d %-10d %-12s %-16s %-10d%n",
                "Árvore AVL", avl.getTamanho(), avl.getAltura(), "-", "-", avl.getTotalRotacoes());
        out.println("=========================================================================================");
        out.println("* Capacidade fixa da Tabela Hash: " + hash.getCapacidade() + " buckets");
        if (hash.getTamanho() == 0 && bst.getTamanho() == 0 && avl.getTamanho() == 0) {
            out.println(">> Nota: As estruturas estão vazias no momento. Carregue dados na Opção 1 ou insira na Opção 2.");
        }
        out.println();
    }

    // Métodos auxiliares de validação e leitura
    private static int lerInteiro(String mensagem) {
        while (true) {
            out.print(mensagem);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                out.println(">> Entrada inválida! Por favor, digite um número inteiro");
            }
        }
    }

    private static int lerInteiroMinimo(String mensagem, int minimo) {
        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor >= minimo) {
                return valor;
            }
            out.println(">> Valor inválido! O número deve ser maior ou igual a " + minimo);
        }
    }

    private static String lerTextoNaoVazio(String mensagem) {
        while (true) {
            out.print(mensagem);
            String linha = scanner.nextLine().trim();
            if (!linha.isEmpty()) {
                return linha;
            }
            out.println(">> Entrada inválida! O texto não pode ser vazio");
        }
    }

    // Método auxiliar
    private static void garantirEstruturasInicializadas(){
        if (hash == null || bst == null || avl == null) {
            hash = new TabelaHash(5003);
            bst = new ArvoreBST();
            avl = new ArvoreAVL();
        }
    }
}
