package experimentos;

import estruturas.arvores.ArvoreAVL;
import estruturas.arvores.ArvoreBST;
import estruturas.hash.TabelaHash;
import modelo.GeradorDados;
import modelo.Registro;
import java.util.Random;

public class ExecutadorExperimentos {

    public static class ResultadoBusca{
        public int tamanhoBase;
        public double mediaHash;
        public int maxHash;
        public double mediaBst;
        public int maxBst;
        public double mediaAvl;
        public int maxAvl;

        public ResultadoBusca(int tamanhoBase,
                       double mediaHash, int maxHash,
                       double mediaBst, int maxBst,
                       double mediaAvl, int maxAvl){
            this.tamanhoBase = tamanhoBase;
            this.mediaHash = mediaHash;
            this.maxHash = maxHash;
            this.mediaBst = mediaBst;
            this.maxBst = maxBst;
            this.mediaAvl = mediaAvl;
            this.maxAvl = maxAvl;
        }
    }

    public ResultadoBusca executarBateria(int tamanhoBase){
        // Gerar n dados aleatórios
        Registro[] dados = GeradorDados.gerarAleatorio(tamanhoBase);

        // Instanciar e carregar as três estruturas
        TabelaHash hash = new TabelaHash(5003);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        carregarEstruturas(dados, hash, bst, avl);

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

        return new ResultadoBusca(tamanhoBase, mediaHash, maxHash, mediaBst, maxBst, mediaAvl, maxAvl);
    }

    public void executarExperimento1(){
        ResultadoBusca r = executarBateria(10000);
        exibirTabelaResultados(r);
    }

    public void executarExperimento2(){}
    public void executarExperimento3(){}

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
        System.out.println("     Bateria: 1.000 buscas (800 existentes + 200 inexistentes)");
        System.out.println("======================================================================");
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
}