package estruturas.hash;

import modelo.Registro;

public class TabelaHash {
    private final ListaEncadeada[] buckets;
    private double capacidade; // total de registros na tabela
    private double tamanho;

    public TabelaHash(double capacidade) {
        this.buckets = new ListaEncadeada[(int) capacidade];
        for (int i = 0; i < capacidade; i++) {
            buckets[i] = new ListaEncadeada();
        }
        this.capacidade=capacidade;
        this.tamanho = 0;
    }

    public boolean inserir(Registro registro){}

    public Registro busca(int id){}

    public boolean remover(int id){}

    private static int funcaoHash(int id){}

    private double getCapacidade(){
        return capacidade;
    }

    private double getTamanho(){
        return tamanho;
    }

    private double getFatorCarga(){
        return tamanho/capacidade;
    }

    private boolean resetarContadores(){:x:}
}
