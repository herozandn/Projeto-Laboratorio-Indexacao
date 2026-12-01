package experimentos;

import estruturas.arvores.ArvoreAVL;
import estruturas.arvores.ArvoreBST;
import estruturas.hash.ListaEncadeada;
import estruturas.hash.TabelaHash;
import modelo.GeradorDados;
import modelo.Registro;
import java.util.Random;

public class ExecutadorExperimentos {

    public static class ResultadoBusca{
        public int totalBuscas;
        public int tamanhoBase;
        public double mediaHash;
        public int maxHash;
        public double mediaBst;
        public int maxBst;
        public double mediaAvl;
        public int maxAvl;
        public int colisoesHash;
        public double fatorCargaHash;
        public int alturaBst;
        public int alturaAvl;

        public ResultadoBusca(int tamanhoBase,
                       double mediaHash, int maxHash,
                       double mediaBst, int maxBst,
                       double mediaAvl, int maxAvl,
                       int colisoesHash, double fatorCargaHash,
                       int alturaBst, int alturaAvl){
            this.totalBuscas = 1000;
            this.tamanhoBase = tamanhoBase;
            this.mediaHash = mediaHash;
            this.maxHash = maxHash;
            this.mediaBst = mediaBst;
            this.maxBst = maxBst;
            this.mediaAvl = mediaAvl;
            this.maxAvl = maxAvl;
            this.colisoesHash = colisoesHash;
            this.fatorCargaHash = fatorCargaHash;
            this.alturaBst = alturaBst;
            this.alturaAvl = alturaAvl;
        }
    }

    public static class ResultadoExperimento2 {
        public String ordem;
        public int alturaBst;
        public int comparacoesBst;
        public int alturaAvl;
        public int comparacoesAvl;
        public int rotacoesAvl;

        public ResultadoExperimento2(String ordem,
                                     int alturaBst, int comparacoesBst,
                                     int alturaAvl, int comparacoesAvl, int rotacoesAvl) {
            this.ordem = ordem;
            this.alturaBst = alturaBst;
            this.comparacoesBst = comparacoesBst;
            this.alturaAvl = alturaAvl;
            this.comparacoesAvl = comparacoesAvl;
            this.rotacoesAvl = rotacoesAvl;
        }
    }

    public static class ResultadoExperimento3 {
        public int tamanhoHash;
        public int tamanhoBst;
        public int tamanhoAvl;
        public int inspecaoHash;
        public int nosVisitadosBst;
        public int nosVisitadosAvl;
        public boolean ordemCrescenteHash;
        public boolean ordemCrescenteBst;
        public boolean ordemCrescenteAvl;

        public ResultadoExperimento3(int tamanhoHash,
                                     int tamanhoBst,
                                     int tamanhoAvl,
                                     int inspecaoHash,
                                     int nosVisitadosBst,
                                     int nosVisitadosAvl,
                                     boolean ordemCrescenteHash,
                                     boolean ordemCrescenteBst,
                                     boolean ordemCrescenteAvl) {
            this.tamanhoHash = tamanhoHash;
            this.tamanhoBst = tamanhoBst;
            this.tamanhoAvl = tamanhoAvl;
            this.inspecaoHash = inspecaoHash;
            this.nosVisitadosBst = nosVisitadosBst;
            this.nosVisitadosAvl = nosVisitadosAvl;
            this.ordemCrescenteHash = ordemCrescenteHash;
            this.ordemCrescenteBst = ordemCrescenteBst;
            this.ordemCrescenteAvl = ordemCrescenteAvl;
        }
    }

    public ResultadoBusca executarBateria(int tamanhoBase){
        // Gerar n dados aleatórios
        Registro[] dados = GeradorDados.gerarAleatorio(tamanhoBase);

        // Instanciar e carregar as três estruturas
        TabelaHash hash = new TabelaHash(5003);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();

        for (Registro dado : dados) {
            hash.inserir(dado);
            bst.inserir(dado);
            avl.inserir(dado);
        }

        int colisoesHash = hash.getTotalColisoes();
        double fatorCargaHash = hash.getFatorCarga();
        int alturaBst = bst.getAltura();
        int alturaAvl = avl.getAltura();

        hash.resetarContadores();
        bst.resetarContadores();
        avl.resetarContadores();

        // Gerar bateria de busca
        int[] chaves = gerarChavesBusca(dados, 800, 200, 45L);

        // Rastreados pior caso
        int maxHash = 0, maxAvl = 0, maxBst = 0;

        // Laço das buscas
        for(int id : chaves){
            hash.buscar(id);
            int buscas = hash.getInspecoesUltimaBusca();
            maxHash = Math.max(buscas, maxHash);

            bst.buscar(id);
            int buscasBst = bst.getNosVisitados();
            maxBst = Math.max(buscasBst, maxBst);

            avl.buscar(id);
            int buscasAvl = avl.getNosVisitados();
            maxAvl = Math.max(buscasAvl, maxAvl);
        }

        // Custo médio
        double mediaHash = (double) hash.getTotalInspecoes() / chaves.length;
        double mediaBst = (double) bst.getTotalNosVisitados() / chaves.length;
        double mediaAvl = (double) avl.getTotalNosVisitados() / chaves.length;

        return new ResultadoBusca(tamanhoBase,
                mediaHash, maxHash,
                mediaBst, maxBst,
                mediaAvl, maxAvl,
                colisoesHash, fatorCargaHash,
                alturaBst, alturaAvl);
    }

    public ResultadoExperimento2 executarCenarioExp2(String ordem, Registro[] dados){
        // Carregar árvores
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();

        // Inserir dados
        for (Registro dado : dados) {
            bst.inserir(dado);
            avl.inserir(dado);
        }

        return new ResultadoExperimento2(
                ordem,
                bst.getAltura(),
                bst.getComparacoesInsercao(),
                avl.getAltura(),
                avl.getComparacoesInsercao(),
                avl.getTotalRotacoes()
        );
    }

    public ResultadoExperimento3 executarCenarioExp3(int min, int max) {
        // Instanciar estruturas e dados
        Registro[] dados = GeradorDados.gerarAleatorio(10000);
        TabelaHash hash = new TabelaHash(5003);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        carregarEstruturas(dados, hash, bst, avl);

        // Busca por intervalo
        ListaEncadeada buscaHash = hash.buscarIntervalo(min, max);
        ListaEncadeada buscaBst = bst.buscarIntervalo(min, max);
        ListaEncadeada buscaAvl = avl.buscarIntervalo(min, max);

        return new ResultadoExperimento3(
                buscaHash.getTamanho(),
                buscaBst.getTamanho(),
                buscaAvl.getTamanho(),
                hash.getInspecoesUltimaBusca(),
                bst.getNosVisitados(),
                avl.getNosVisitados(),
                buscaHash.estaEmOrdemCrescente(),
                buscaBst.estaEmOrdemCrescente(),
                buscaAvl.estaEmOrdemCrescente()
        );
    }

    public void executarExperimento1(){
        ResultadoBusca r = executarBateria(10000);
        exibirTabelaResultados(r);
    }

    public void executarExperimento2(){
        ResultadoExperimento2 aleatorio = executarCenarioExp2("Aleatoria", GeradorDados.gerarAleatorio(1000));
        ResultadoExperimento2 crescente = executarCenarioExp2("Crescente", GeradorDados.gerarCrescente(1000));
        ResultadoExperimento2 decrescente = executarCenarioExp2("Decrescente", GeradorDados.gerarDecrescente(1000));

        exibirTabelaExperimento2(aleatorio, crescente, decrescente);
    }

    public void executarExperimento3(){
        ResultadoExperimento3 r = executarCenarioExp3(4000, 6000);
        exibirTabelaExperimento3(r);
    }

    public void executarExperimento4(){
        ResultadoBusca r1k = executarBateria(1000);
        ResultadoBusca r5k = executarBateria(5000);
        ResultadoBusca r10k = executarBateria(10000);
        exibirTabelaCrescimento(r1k, r5k, r10k);
    }

    public int[] gerarChavesBusca(Registro[] dados, int qtdExistentes, int qtdInexistentes, long semente){
        // Gerar semente aleatoriamente
        Random random = new Random(semente);

        // Tamanho do vetor
        int total = qtdExistentes+qtdInexistentes;

        // Vetor onde serão guardados os ids dos registros
        int[] vetorBusca = new int[total];

        // Sorteio de ids existentes
        for(int i=0; i<qtdExistentes; i++){
            int sorteados = random.nextInt(dados.length);
            vetorBusca[i] = dados[sorteados].getId();
        }

        // Sorteio de ids inexistentes
        for(int i=0; i<qtdInexistentes; i++){
            int sorteados = dados.length+1+random.nextInt(10000);
            vetorBusca[i+qtdExistentes] = sorteados;
        }

        // Embaralhamento de Fisher-Yates
        for (int i = total - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);

            int temp = vetorBusca[i];
            vetorBusca[i] = vetorBusca[j];
            vetorBusca[j] = temp;
        }

        return vetorBusca;
    }

    public void carregarEstruturas(Registro[] dados, TabelaHash hash, ArvoreBST bst, ArvoreAVL avl){
        for (Registro dado : dados) {
            hash.inserir(dado);
            bst.inserir(dado);
            avl.inserir(dado);
        }

        hash.resetarContadores();
        bst.resetarContadores();
        avl.resetarContadores();
    }

    private void exibirTabelaResultados(ResultadoBusca r) {
        System.out.println("\n======================================================================");
        System.out.println("            EXPERIMENTO 1: Busca Exata (10.000 registros)");
        System.out.println("======================================================================");
        System.out.println("Metricas Estruturais da Carga:");
        System.out.printf("  * Tabela Hash: Fator de Carga = %.2f | Colisoes = %d%n", r.fatorCargaHash, r.colisoesHash);
        System.out.printf("  * Arvore BST : Altura = %d%n", r.alturaBst);
        System.out.printf("  * Arvore AVL : Altura = %d%n", r.alturaAvl);
        System.out.println("----------------------------------------------------------------------");
        System.out.printf("Bateria: %d buscas realizadas (800 existentes + 200 inexistentes)%n", r.totalBuscas);
        System.out.println("----------------------------------------------------------------------");
        System.out.printf("%-18s %-35s %-12s%n", "Estrutura", "Custo Medio (visitas/inspecoes)", "Pior Caso");
        System.out.println("----------------------------------------------------------------------");
        System.out.printf("%-18s %-35.2f %-12d%n", "Tabela Hash", r.mediaHash, r.maxHash);
        System.out.printf("%-18s %-35.2f %-12d%n", "Arvore BST",  r.mediaBst,  r.maxBst);
        System.out.printf("%-18s %-35.2f %-12d%n", "Arvore AVL",  r.mediaAvl,  r.maxAvl);
        System.out.println("======================================================================\n");
    }
    private void exibirTabelaCrescimento(ResultadoBusca r1k,
                                         ResultadoBusca r5k,
                                         ResultadoBusca r10k){
        System.out.println("\n========================================================================================");
        System.out.println("                 EXPERIMENTO 4: Crescimento da Entrada (1k, 5k e 10k)");
        System.out.println("              Bateria: 1.000 buscas (800 existentes + 200 inexistentes)");
        System.out.println("========================================================================================");
        System.out.println("Metricas Estruturais da Carga:");
        System.out.printf("  %-26s %-10s %-10s %-10s%n", "Metrica", "N=1.000", "N=5.000", "N=10.000");
        System.out.println("  ----------------------------------------------------------");
        System.out.printf("  %-26s %-10.2f %-10.2f %-10.2f%n",
                "Hash - Fator de Carga", r1k.fatorCargaHash, r5k.fatorCargaHash, r10k.fatorCargaHash);
        System.out.printf("  %-26s %-10d %-10d %-10d%n",
                "Hash - Colisoes", r1k.colisoesHash, r5k.colisoesHash, r10k.colisoesHash);
        System.out.printf("  %-26s %-10d %-10d %-10d%n",
                "Arvore BST - Altura", r1k.alturaBst, r5k.alturaBst, r10k.alturaBst);
        System.out.printf("  %-26s %-10d %-10d %-10d%n",
                "Arvore AVL - Altura", r1k.alturaAvl, r5k.alturaAvl, r10k.alturaAvl);
        System.out.println("----------------------------------------------------------------------------------------");
        System.out.printf("%-14s %-32s   %-30s%n", "", "CUSTO MEDIO (visitas/inspecoes)", "PIOR CASO (maximo)");
        System.out.printf("%-14s %-10s %-10s %-10s   %-10s %-10s %-10s%n",
                "Estrutura", "N=1.000", "N=5.000", "N=10.000", "N=1.000", "N=5.000", "N=10.000");
        System.out.println("----------------------------------------------------------------------------------------");

        System.out.printf("%-14s %-10.2f %-10.2f %-10.2f   %-10d %-10d %-10d%n",
                "Tabela Hash",
                r1k.mediaHash, r5k.mediaHash, r10k.mediaHash,
                r1k.maxHash,   r5k.maxHash,   r10k.maxHash);

        System.out.printf("%-14s %-10.2f %-10.2f %-10.2f   %-10d %-10d %-10d%n",
                "Arvore BST",
                r1k.mediaBst, r5k.mediaBst, r10k.mediaBst,
                r1k.maxBst,   r5k.maxBst,   r10k.maxBst);

        System.out.printf("%-14s %-10.2f %-10.2f %-10.2f   %-10d %-10d %-10d%n",
                "Arvore AVL",
                r1k.mediaAvl, r5k.mediaAvl, r10k.mediaAvl,
                r1k.maxAvl,   r5k.maxAvl,   r10k.maxAvl);

        System.out.println("========================================================================================\n");
    }

    private void exibirTabelaExperimento2(ResultadoExperimento2 rAleatorio,
                                          ResultadoExperimento2 rCrescente,
                                          ResultadoExperimento2 rDecrescente) {

        System.out.println("\n====================================================================================================");
        System.out.println("                    EXPERIMENTO 2: Efeito da Ordem de Insercao (1.000 registros)");
        System.out.println("====================================================================================================");
        System.out.printf("%-16s %-12s %-12s %-18s %-18s %-14s%n",
                "Ordem Insercao", "Altura BST", "Altura AVL", "Comparacoes BST", "Comparacoes AVL", "Rotacoes AVL");
        System.out.println("----------------------------------------------------------------------------------------------------");

        exibirLinhaExp2(rAleatorio);
        exibirLinhaExp2(rCrescente);
        exibirLinhaExp2(rDecrescente);

        System.out.println("====================================================================================================\n");
    }

    private void exibirLinhaExp2(ResultadoExperimento2 r) {
        System.out.printf("%-16s %-12d %-12d %-18d %-18d %-14d%n",
                r.ordem, r.alturaBst, r.alturaAvl, r.comparacoesBst, r.comparacoesAvl, r.rotacoesAvl);

    }

    private void exibirTabelaExperimento3(ResultadoExperimento3 r) {
        System.out.println("\n===========================================================================================");
        System.out.println("            EXPERIMENTO 3: Consulta por Intervalo [4.000 a 6.000]");
        System.out.println("               Base: 10.000 registros (GeradorDados.gerarAleatorio)");
        System.out.println("===========================================================================================");
        System.out.printf("%-18s %-25s %-30s %-18s%n", "Estrutura", "Registros Encontrados", "Esforco (visitas/inspecoes)", "Ordem Crescente?");
        System.out.println("-------------------------------------------------------------------------------------------");
        System.out.printf("%-18s %-25d %-30d %-18s%n", "Tabela Hash", r.tamanhoHash, r.inspecaoHash, r.ordemCrescenteHash ? "Sim" : "Nao");
        System.out.printf("%-18s %-25d %-30d %-18s%n", "Arvore BST",  r.tamanhoBst,  r.nosVisitadosBst, r.ordemCrescenteBst ? "Sim" : "Nao");
        System.out.printf("%-18s %-25d %-30d %-18s%n", "Arvore AVL",  r.tamanhoAvl,  r.nosVisitadosAvl, r.ordemCrescenteAvl ? "Sim" : "Nao");
        System.out.println("===========================================================================================\n");
    }
}