package estruturas.arvores;
import estruturas.hash.ListaEncadeada;
import modelo.Registro;
import static java.lang.System.out;

public class ArvoreAVL {

    private static class No {
        Registro registro;
        No esquerdo;
        No direito;
        int altura;

        No(Registro registro) {
            this.registro = registro;
            this.esquerdo = null;
            this.direito = null;
            this.altura = 0;
        }
    }

    private No raiz;
    private int tamanho;
    private int rotacoes;
    private int totalRotacoes;
    private boolean elementoRemovido;
    private int nosVisitados;
    private int totalNosVisitados;
    private int comparacoesInsercao;

    public ArvoreAVL(){
        this.raiz = null;
        this.tamanho = 0;
        this.rotacoes = 0;
        this.totalRotacoes = 0;
        this.elementoRemovido = false;
        this.nosVisitados = 0;
        this.totalNosVisitados = 0;
        this.comparacoesInsercao = 0;
    }

    /**
     * Getter da altura contra valores nulos
     * @param no a ser pesquisado
     * @return altura do nó (-1 para nulo)
     */
    private int altura(No no){
        if(no==null){
            return -1;
        }
        return no.altura;
    }

    /**
     * Cálculo do fator de balanceamento
     * Altura da esquerda menos a da direita
     * @param no a ser calculado fator de balanceamento
     * @return fator de balanceamento do nó
     */
    private int fatorBalancemento(No no){
        if(no==null){
            return 0;
        }
        return altura(no.esquerdo) - altura(no.direito);
    }

    /**
     * Rotação simples à direita (Caso LL)
     * @param y nó pivô
     * @return nova raiz da subárvore
     */
    private No rotacaoDireita(No y){
        this.rotacoes++;
        this.totalRotacoes++;

        No x = y.esquerdo;
        No t2 = x.direito;

        // x passa a ser a nova raiz da subárvore
        x.direito = y;
        y.esquerdo = t2;

        // atualiza as alturas (filho primeiro, depois nova raiz)
        atualizarAltura(y);
        atualizarAltura(x);

        return x;
    }

    /**
     * Rotação simples à esquerda (Caso RR)
     * @param y nó pivô
     * @return nova raiz da subárvore
     */
    private No rotacaoEsquerda(No y){
        this.rotacoes++;
        this.totalRotacoes++;

        No x = y.direito;
        No t2 = x.esquerdo;

        // x passa a ser a nova raiz da subárvore
        x.esquerdo = y;
        y.direito = t2;

        // atualiza as alturas (filho primeiro, depois nova raiz)
        atualizarAltura(y);
        atualizarAltura(x);

        return x;
    }

    /**
     * Rotação dupla Esquerda-Direita (Caso LR)
     * Conta como 2 rotações elementares.
     */
    private No rotacaoEsquerdaDireita(No no){
        no.esquerdo = rotacaoEsquerda(no.esquerdo);
        return rotacaoDireita(no);
    }

    /**
     * Rotação dupla Direita-Esquerda (Caso RL)
     * Conta como 2 rotações elementares.
     */
    private No rotacaoDireitaEsquerda(No no){
        no.direito = rotacaoDireita(no.direito);
        return rotacaoEsquerda(no);
    }

    /**
     * Rebalanceia o nó se o fator de balanceamento estiver fora do intervalo [-1, 1].
     */
    private No rebalancear(No no){
        if(no == null){
            return null;
        }

        atualizarAltura(no);
        int fb = fatorBalancemento(no);

        // Caso LL: peso à esquerda com filho esquerdo equilibrado ou pendendo à esquerda
        if(fb > 1 && fatorBalancemento(no.esquerdo) >= 0){
            return rotacaoDireita(no);
        }

        // Caso LR: peso à esquerda com filho esquerdo pendendo à direita
        if(fb > 1 && fatorBalancemento(no.esquerdo) < 0){
            return rotacaoEsquerdaDireita(no);
        }

        // Caso RR: peso à direita com filho direito equilibrado ou pendendo à direita
        if(fb < -1 && fatorBalancemento(no.direito) <= 0){
            return rotacaoEsquerda(no);
        }

        // Caso RL: peso à direita com filho direito pendendo à esquerda
        if(fb < -1 && fatorBalancemento(no.direito) > 0){
            return rotacaoDireitaEsquerda(no);
        }

        return no;
    }

    /**
     * Função pública de inserção de nó
     * @param registro a ser inserido
     */
    public boolean inserir(Registro registro){
        if(registro == null){
            return false;
        }
        this.rotacoes = 0;
        this.raiz = inserirRec(this.raiz, registro);
        return true;
    }

    /**
     * Função recursiva de inserção
     * Ela cobre os 3 tipos de caso e rebalanceia no retorno
     */
    private No inserirRec(No no, Registro registro){
        if(no == null){
            this.tamanho++;
            No novoNo = new No(registro);
            atualizarAltura(novoNo);
            return novoNo;
        }

        this.comparacoesInsercao++;

        // Procura a posição de inserção
        if(registro.getId() < no.registro.getId()){
            no.esquerdo = inserirRec(no.esquerdo, registro);
        }
        else if(registro.getId() > no.registro.getId()){
            no.direito = inserirRec(no.direito, registro);
        }
        else{
            // ID duplicado atualiza in-place e tamanho não muda
            no.registro = registro;
            return no;
        }

        return rebalancear(no);
    }

    /**
     * Função pública de remoção de nó
     * @param id a ser removido
     * @return true se removeu, false se não encontrou
     */
    public boolean remover(int id){
        this.rotacoes = 0;
        this.elementoRemovido = false;
        this.raiz = removerRec(this.raiz, id);

        if(this.elementoRemovido){
            this.tamanho--;
            return true;
        }
        return false;
    }

    private No removerRec(No no, int id){
        if(no == null){
            return null;
        }

        if(id < no.registro.getId()){
            no.esquerdo = removerRec(no.esquerdo, id);
        }
        else if(id > no.registro.getId()){
            no.direito = removerRec(no.direito, id);
        }
        else{
            this.elementoRemovido = true;

            // Casos com 0 ou 1 filho
            if(no.esquerdo == null){
                return no.direito;
            }
            else if(no.direito == null){
                return no.esquerdo;
            }
            else{
                // Caso com 2 filhos: substituição pelo sucessor em-ordem
                No sucessor = menorValorNo(no.direito);
                no.registro = sucessor.registro;
                no.direito = removerRec(no.direito, sucessor.registro.getId());
            }
        }

        return rebalancear(no);
    }

    private No menorValorNo(No noAtual) {
        while(noAtual.esquerdo != null) {
            noAtual = noAtual.esquerdo;
        }
        return noAtual;
    }

    /**
     * Função de busca de nó
     * @param id do nó a ser buscado
     * @return registro com id correspondente
     */
    public Registro buscar(int id) {
        this.nosVisitados = 0;
        No atual = this.raiz;

        while(atual!=null){
            this.nosVisitados++;
            if(atual.registro.getId()>id){
                atual = atual.esquerdo;
            }
            else if(atual.registro.getId()<id){
                atual = atual.direito;
            }
            else{
                this.totalNosVisitados += getNosVisitados();
                return atual.registro;
            }
        }

        this.totalNosVisitados += getNosVisitados();
        return null;
    }


    /**
     * Função de percurso em ordem
     */
    public void imprimirEmOrdem(){
        emOrdem(this.raiz);
        out.println();
    }

    // =========================
    // Esquerda > Raiz > Direita
    // =========================
    private void emOrdem(No no){
        if(no==null){
            return;
        }
        emOrdem(no.esquerdo);
        out.println(no.registro);
        emOrdem(no.direito);
    }

    public ListaEncadeada buscarIntervalo(int min, int max){
        ListaEncadeada nos = new ListaEncadeada();
        if(min>max) return nos;
        this.nosVisitados = 0;
        consultarIntervalo(this.raiz, min, max, nos);
        this.totalNosVisitados += this.nosVisitados;
        return nos;

    }

    private void consultarIntervalo(No atual, final int min, final int max, ListaEncadeada nos){
        if(atual==null) return;
        this.nosVisitados++;

        if(atual.registro.getId() < max){
            consultarIntervalo(atual.direito, min, max, nos);
        }
        if(atual.registro.getId()>=min && atual.registro.getId()<=max){
            nos.inserir(atual.registro);
        }
        if(atual.registro.getId() > min){
            consultarIntervalo(atual.esquerdo, min, max, nos);
        }
    }

    /**
     * Método auxiliar de atualizar altura
     */
    private void atualizarAltura(No no) {
        if (no != null) {
            no.altura = Math.max(altura(no.esquerdo), altura(no.direito)) + 1;
        }
    }

    public Registro getRaiz() {
        return this.raiz != null ? this.raiz.registro : null;
    }

    /**
     * Valida recursivamente as propriedades e invariantes fundamentais da árvore AVL:
     * 1. Propriedade de busca binária (BST): subárvore esquerda < nó < subárvore direita.
     * 2. Recálculo correto da altura em cada nó: no.altura == max(altEsq, altDir) + 1.
     * 3. Invariante de balanceamento AVL: fator de balanceamento em [-1, 1].
     *
     * @return true se todos os nós respeitarem os invariantes; false caso contrário.
     */
    public boolean validarEstruturaAVL() {
        return validarEstruturaRec(this.raiz, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private boolean validarEstruturaRec(No no, long min, long max) {
        if (no == null) {
            return true;
        }

        long id = no.registro.getId();
        if (id <= min || id >= max) {
            return false;
        }

        int altEsq = altura(no.esquerdo);
        int altDir = altura(no.direito);
        int altEsperada = Math.max(altEsq, altDir) + 1;

        if (no.altura != altEsperada) {
            return false;
        }

        int fb = altEsq - altDir;
        if (fb < -1 || fb > 1) {
            return false;
        }

        return validarEstruturaRec(no.esquerdo, min, id) &&
               validarEstruturaRec(no.direito, id, max);
    }

    public int getTamanho(){
        return this.tamanho;
    }

    public int getAltura(){
        return altura(this.raiz);
    }

    public int getRotacoes(){
        return this.rotacoes;
    }

    public int getTotalRotacoes(){
        return this.totalRotacoes;
    }

    public int getNosVisitados(){ return this.nosVisitados;}

    public int getTotalNosVisitados(){ return this.totalNosVisitados;}

    public int getComparacoesInsercao(){ return this.comparacoesInsercao;}

    public void resetarContadores(){
        this.rotacoes = 0;
        this.totalRotacoes = 0;
        this.nosVisitados = 0;
        this.totalNosVisitados = 0;
        this.comparacoesInsercao = 0;
    }

}
