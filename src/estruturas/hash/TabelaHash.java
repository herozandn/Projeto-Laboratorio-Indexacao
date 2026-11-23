package estruturas.hash;
import modelo.Registro;

public class TabelaHash {
    private final ListaEncadeada[] buckets;
    private int capacidade; // qtd de buckets
    private int tamanho; // tamanho real
    private int totalColisoes;
    private int totalInspecoes;
    private int inspecoesUltimaBusca;


    public TabelaHash(int capacidade) {
        validarCapacidade(capacidade);
        this.buckets = new ListaEncadeada[capacidade];
        for (int i = 0; i < capacidade; i++) {
            buckets[i] = new ListaEncadeada();
        }
        this.tamanho = 0;
        this.totalColisoes = 0;
        this.totalInspecoes = 0;
        this.inspecoesUltimaBusca = 0;
    }

    /**
     *
     * @param registro
     * @return true para chave nova, false para duplicada ou null
     */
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
            return true;
        }

        return false;
    }

    public Registro buscar(int id){

        // Calcula o índice
        int indice = funcaoHash(id);
        // Acessa a posição em O(1)
        ListaEncadeada pos = this.buckets[indice];

        // Índice vazio
        if(pos.estaVazio()){
            // Retorna nada
            this.inspecoesUltimaBusca=0;
            return null;
        }

        Registro res = pos.buscar(id);

        this.totalInspecoes+=pos.getInspecoes();
        this.inspecoesUltimaBusca = pos.getInspecoes();

        return res;
    }

    public boolean remover(int id){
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

    public int getInspecoesUltimaBusca(){
    return inspecoesUltimaBusca;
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
        this.inspecoesUltimaBusca=0;
    }

    public int getTotalColisoes() {
        return this.totalColisoes;
    }

    public int getTotalInspecoes(){
        return this.totalInspecoes;
    }

    private void validarCapacidade(int capacidade){
        if(capacidade<=0){
            throw new IllegalArgumentException("Capacidade inválida");
        }
        this.capacidade = capacidade;
    }

    public ListaEncadeada buscarIntervalo(int min, int max){
        ListaEncadeada destino = new ListaEncadeada();
        if(min>max) {
            this.inspecoesUltimaBusca = 0;
            return destino;
        }
        int inspecoesDestaBusca = 0;
        for(int i=0; i<capacidade; i++) {
            if(buckets[i]!=null) {
                inspecoesDestaBusca += buckets[i].consultarIntervalo(destino, min, max);
            }
        }
        this.inspecoesUltimaBusca = inspecoesDestaBusca;
        this.totalInspecoes += inspecoesDestaBusca;
        return destino;
    }

}
