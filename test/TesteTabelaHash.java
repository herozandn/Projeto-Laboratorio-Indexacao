package test;

import estruturas.hash.TabelaHash;
import modelo.GeradorDados;
import modelo.Registro;

public class TesteTabelaHash {

    private static int totalTestes = 0;
    private static int testesPassados = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   INICIANDO TESTES DA TABELA HASH      ");
        System.out.println("========================================");

        testarTabelaVaziaEInexistente();
        testarInsercoesDuplicadas();
        testarColisoes();
        testarColisoesComGeradorDados();
        testarInspecoes();
        testarResetarContadores();

        System.out.println("========================================");
        System.out.printf("RESULTADO FINAL: %d/%d testes passaram.%n", testesPassados, totalTestes);
        System.out.println("========================================");

        if (testesPassados != totalTestes) {
            System.exit(1);
        }
    }

    private static void afirme(boolean condicao, String nomeTeste) {
        totalTestes++;
        if (condicao) {
            testesPassados++;
            System.out.println("  [OK] " + nomeTeste);
        } else {
            System.err.println("  [FALHA] " + nomeTeste);
        }
    }

    private static void testarTabelaVaziaEInexistente() {
        System.out.println("\n--- 1. Testes de Tabela Vazia e Chaves Inexistentes ---");
        TabelaHash tabela = new TabelaHash(5003);

        afirme(tabela.getTamanho() == 0, "Tamanho inicial deve ser 0");
        afirme(tabela.getFatorCarga() == 0.0, "Fator de carga inicial deve ser 0.0");
        afirme(tabela.buscar(100) == null, "Buscar em tabela vazia deve retornar null");
        afirme(tabela.getTotalInspecoes() == 0, "Buscar em bucket vazio nao deve gerar inspecoes");
        afirme(!tabela.remover(100), "Remover de tabela vazia deve retornar false");
        afirme(tabela.buscar(-1) == null, "Buscar id negativo deve retornar null");
        afirme(!tabela.remover(-1), "Remover id negativo deve retornar false");

        // Inserir um registro e testar inexistente em outro bucket e no mesmo bucket
        tabela.inserir(new Registro(10, "Sensor 10", "Ambiente", 50));
        afirme(tabela.buscar(20) == null, "Buscar chave inexistente (bucket vazio) deve retornar null");
        afirme(!tabela.remover(20), "Remover chave inexistente (bucket vazio) deve retornar false");

        // Chave inexistente que cairia no mesmo bucket (10 + 5003 = 5013)
        afirme(tabela.buscar(5013) == null, "Buscar chave inexistente no mesmo bucket ocupado deve retornar null");
        afirme(!tabela.remover(5013), "Remover chave inexistente no mesmo bucket ocupado deve retornar false");
        afirme(tabela.getTamanho() == 1, "Tamanho deve permanecer 1 apos tentativas falhas de remocao");
    }

    private static void testarInsercoesDuplicadas() {
        System.out.println("\n--- 2. Testes de Insercoes Duplicadas ---");
        TabelaHash tabela = new TabelaHash(5003);

        Registro r1 = new Registro(42, "Sensor Original", "Controle", 100);
        Registro r2 = new Registro(42, "Sensor Atualizado", "Controle", 999);

        afirme(tabela.inserir(r1), "Primeira insercao do ID 42 deve retornar true");
        afirme(tabela.getTamanho() == 1, "Tamanho deve ser 1 apos primeira insercao");
        afirme(tabela.getTotalColisoes() == 0, "Nao deve haver colisao na primeira insercao");

        // Insercao duplicada (mesmo ID, dados alterados)
        afirme(tabela.inserir(r2), "Insercao com ID duplicado deve retornar true (atualizou)");
        afirme(tabela.getTamanho() == 1, "Tamanho NAO deve mudar ao inserir chave duplicada");
        afirme(tabela.getTotalColisoes() == 0, "Atualizacao de duplicado NAO e colisao (colisoes continua 0)");

        Registro buscado = tabela.buscar(42);
        afirme(buscado != null && buscado.getPontuacao() == 999 && "Sensor Atualizado".equals(buscado.getNome()),
                "Busca deve retornar o registro atualizado in-place");
    }

    private static void testarColisoes() {
        System.out.println("\n--- 3. Testes Manuais de Colisao ---");
        // Usando capacidade pequena (ex: 5) para forcar colisao controlada
        TabelaHash tabela = new TabelaHash(5);

        // IDs: 1, 6, 11 (todos mapeiam para 1 mod 5 = 1)
        Registro r1 = new Registro(1, "A", "G1", 10);
        Registro r2 = new Registro(6, "B", "G1", 20);
        Registro r3 = new Registro(11, "C", "G1", 30);

        tabela.inserir(r1);
        afirme(tabela.getTotalColisoes() == 0, "Inserir primeiro elemento no bucket nao conta colisao");

        tabela.inserir(r2);
        afirme(tabela.getTotalColisoes() == 1, "Inserir segundo elemento no mesmo bucket conta 1 colisao");

        tabela.inserir(r3);
        afirme(tabela.getTotalColisoes() == 2, "Inserir terceiro elemento no mesmo bucket conta 2 colisao total");
        afirme(tabela.getTamanho() == 3, "Tamanho deve ser 3");

        // Atualizar r2 (nao deve incrementar colisao)
        Registro r2Novo = new Registro(6, "B Atualizado", "G1", 25);
        tabela.inserir(r2Novo);
        afirme(tabela.getTotalColisoes() == 2, "Atualizacao de elemento colidido nao deve alterar total de colisao");
        afirme(tabela.getTamanho() == 3, "Tamanho deve permanecer 3");
    }

    private static void testarColisoesComGeradorDados() {
        System.out.println("\n--- 4. Testes de Colisao com GeradorDados (Requisitos da Sprint) ---");
        final int CAPACIDADE = 5003;

        // Caso A: 1.000 registros (IDs 1 a 1000 com cap 5003 -> 0 colisões)
        TabelaHash hash1k = new TabelaHash(CAPACIDADE);
        Registro[] dados1k = GeradorDados.gerarAleatorio(1000);
        for (Registro reg : dados1k) {
            hash1k.inserir(reg);
        }
        afirme(hash1k.getTotalColisoes() == 0,
                String.format("1.000 registros: esperava 0 colisoes, obteve %d", hash1k.getTotalColisoes()));
        afirme(hash1k.getTamanho() == 1000, "1.000 registros inseridos no tamanho");

        // Caso B: 5.000 registros (IDs 1 a 5000 com cap 5003 -> 0 colisões)
        TabelaHash hash5k = new TabelaHash(CAPACIDADE);
        Registro[] dados5k = GeradorDados.gerarAleatorio(5000);
        for (Registro reg : dados5k) {
            hash5k.inserir(reg);
        }
        afirme(hash5k.getTotalColisoes() == 0,
                String.format("5.000 registros: esperava 0 colisoes, obteve %d", hash5k.getTotalColisoes()));
        afirme(hash5k.getTamanho() == 5000, "5.000 registros inseridos no tamanho");

        // Caso C: 10.000 registros (IDs 1 a 10000 com cap 5003 -> 10000 - 5003 = 4.997 colisões)
        TabelaHash hash10k = new TabelaHash(CAPACIDADE);
        Registro[] dados10k = GeradorDados.gerarAleatorio(10000);
        for (Registro reg : dados10k) {
            hash10k.inserir(reg);
        }
        afirme(hash10k.getTotalColisoes() == 4997,
                String.format("10.000 registros: esperava 4.997 colisoes, obteve %d", hash10k.getTotalColisoes()));
        afirme(hash10k.getTamanho() == 10000, "10.000 registros inseridos no tamanho");
    }

    private static void testarInspecoes() {
        System.out.println("\n--- 5. Testes de Inspecao nas Buscas ---");
        TabelaHash tabela = new TabelaHash(5003);

        // Inserir três elementos no mesmo bucket (id 10, 5013, 10016)
        // Como a insercao na lista e na cabeca (O(1)):
        // Apos inserir 10: [10]
        // Apos inserir 5013: [5013, 10]
        // Apos inserir 10016: [10016, 5013, 10]
        tabela.inserir(new Registro(10, "R1", "Cat", 1));
        tabela.inserir(new Registro(5013, "R2", "Cat", 2));
        tabela.inserir(new Registro(10016, "R3", "Cat", 3));

        afirme(tabela.getTotalInspecoes() == 0, "Insercoes nao devem afetar o contador de inspecoes de busca");

        // Busca 1: buscar R3 (10016) -> primeiro nó examinado -> 1 inspeção
        tabela.buscar(10016);
        afirme(tabela.getTotalInspecoes() == 1,
                "Busca do primeiro elemento do bucket deve somar 1 inspecao (total: 1)");

        // Busca 2: buscar R2 (5013) -> examina 10016, depois 5013 -> 2 inspeções
        tabela.buscar(5013);
        afirme(tabela.getTotalInspecoes() == 3,
                "Busca do segundo elemento deve somar 2 inspecoes (acumulado: 1 + 2 = 3)");

        // Busca 3: buscar R1 (10) -> examina 10016, 5013, 10 -> 3 inspeções
        tabela.buscar(10);
        afirme(tabela.getTotalInspecoes() == 6,
                "Busca do terceiro elemento deve somar 3 inspecoes (acumulado: 3 + 3 = 6)");

        // Busca 4: buscar ID inexistente que cai no mesmo bucket (15019) -> examina todos os 3 nós -> 3 inspeções
        tabela.buscar(15019);
        afirme(tabela.getTotalInspecoes() == 9,
                "Busca de inexistente no mesmo bucket deve somar 3 inspecoes (acumulado: 6 + 3 = 9)");

        // Busca 5: buscar em bucket vazio (ex: id 20) -> 0 inspeções
        tabela.buscar(20);
        afirme(tabela.getTotalInspecoes() == 9,
                "Busca em bucket vazio nao deve somar nenhuma inspecao (acumulado mantem 9)");
    }

    private static void testarResetarContadores() {
        System.out.println("\n--- 6. Testes de Resetar Contadores ---");
        TabelaHash tabela = new TabelaHash(5);
        tabela.inserir(new Registro(1, "A", "Cat", 10));
        tabela.inserir(new Registro(6, "B", "Cat", 20)); // colisão
        tabela.buscar(1); // inspeção

        afirme(tabela.getTotalColisoes() > 0, "Antes de resetar, deve haver colisoes registradas");
        afirme(tabela.getTotalInspecoes() > 0, "Antes de resetar, deve haver inspecoes registradas");

        tabela.resetarContadores();
        afirme(tabela.getTotalColisoes() == 0, "Apos resetarContadores(), totalColisoes deve ser 0");
        afirme(tabela.getTotalInspecoes() == 0, "Apos resetarContadores(), totalInspecoes deve ser 0");
    }
}
