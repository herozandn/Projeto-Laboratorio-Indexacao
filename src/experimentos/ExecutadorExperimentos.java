package experimentos;

import estruturas.arvores.ArvoreAVL;
import estruturas.arvores.ArvoreBST;
import estruturas.hash.TabelaHash;
import modelo.Registro;
import java.util.Random;

public class ExecutadorExperimentos {

    public void executarExperimento1(){}
    public void executarExperimento2(){}
    public void executarExperimento3(){}
    public void executarExperimento4(){}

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

        // Embaralhamento de Fisher-Yates.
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

    private void exibirTabelaResultados(){}
}
