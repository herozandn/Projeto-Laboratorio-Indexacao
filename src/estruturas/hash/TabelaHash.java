package estruturas.hash;

import modelo.Registro;

public class TabelaHash {
    private final ListaEncadeada[] buckets;
    private final int capacidade; // total de registros na tabela
    private int tamanho;
    private int totalColisoes;
    private int totalInspecoes;

    public TabelaHash(int capacidade) {
        this.buckets = new ListaEncadeada[capacidade];
        for (int i = 0; i < capacidade; i++) {
            buckets[i] = new ListaEncadeada();
        }
        this.capacidade=capacidade;
        this.tamanho = 0;
        this.totalColisoes = 0;
        this.totalInspecoes = 0;
    }

    public boolean inserir(Registro registro){
        if(registro==null) return false;

        // Calcula o índice
        int indice = funcaoHash(registro.getId());

        // Acessa a posição em O(1)
        ListaEncadeada pos = this.buckets[indice];

        if(pos.estaVazio()){
            pos.inserir(registro);
            this.tamanho++;
            return true;
        }

        boolean atualizou = pos.atualizar(registro);

        if(!atualizou){
            pos.inserir(registro);

            //Colisão ocorre quando dados com ids diferentes caem no mesmo bucket
            this.totalColisoes++;
            this.tamanho++;
        }

        return true;
    }

    public Registro buscar(int id){
        if(id<0) return null;

        // Calcula o índice
        int indice = funcaoHash(id);
        // Acessa a posição em O(1)
        ListaEncadeada pos = this.buckets[indice];

        // Índice vazio
        if(pos.estaVazio()){
            // Retorna nada
            return null;
        }

        Registro res = pos.buscar(id);

        this.totalInspecoes+=pos.getInspecoes();

        return res;
    }

    public boolean remover(int id){

        if(id<0) return false;

        // Calcula o índice
        int indice = funcaoHash(id);
        // Acessa a posição em O(1)
        ListaEncadeada pos = this.buckets[indice];

        // Índice vazio
        if(pos.estaVazio()){
            // Retorna nada
            return false;
        }

        if(pos.remover(id)) {
            tamanho--;
            return true;
        }

        return false;
    }

    private int funcaoHash(int id){
        return Math.floorMod(id, this.capacidade);
    }

    public int getCapacidade(){
        return capacidade;
    }

    public int getTamanho(){
        return tamanho;
    }

    public double getFatorCarga(){
        return (double)this.tamanho/this.capacidade;
    }

    public void resetarContadores(){
        this.totalColisoes=0;
        this.totalInspecoes=0;
    }

    public int getTotalColisoes() {
        return this.totalColisoes;
    }

    public int getTotalInspecoes(){
        return this.totalInspecoes;
    }
}
