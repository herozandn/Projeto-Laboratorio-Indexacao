package estruturas.arvores;
import estruturas.hash.ListaEncadeada;
import modelo.Registro;
import static java.lang.System.out;

/*
3. A ordem do resultado da consulta por intervalo. O percurso visita a direita primeiro, depois o nó,
depois a esquerda, então os ids chegam em ordem decrescente. O resultado final depende de a ListaEncadeada.inserir
colocar no início ou no fim da cadeia. O Exp. 3 pede que você registre se a estrutura fornece os resultados
naturalmente em ordem crescente, então escolha de propósito. Se a lista inserir no início, a saída fica
crescente. Outro detalhe: se a inserir da lista confere duplicados percorrendo a cadeia, cada inserção custa
o tamanho atual da lista, o que é lento para ~2.000 resultados, mas ainda aceitável.
*/
public class ArvoreBST {

    private static class No {
        Registro registro;
        No esquerdo;
        No direito;

        No(Registro registro) {
            this.registro = registro;
            this.esquerdo = null;
            this.direito = null;
        }
    }

    private No raiz;
    private int tamanho;
    private int totalNosVisitados;
    private int nosVisitados;
    private boolean elementoRemovido;
    private int comparacoesInsercao;

    public ArvoreBST() {
        this.raiz = null;
        this.tamanho = 0;
        this.nosVisitados = 0;
        this.totalNosVisitados = 0;
        this.elementoRemovido = false;
        this.comparacoesInsercao = 0;
    }

    public void inserir(Registro registro) {
        if(registro==null){
            return;
        }
        this.raiz = inserirRec(this.raiz, registro);
    }

    private No inserirRec(No atual, Registro registro){

        if(atual==null){
            this.tamanho++;
            return new No(registro);
        }

        this.comparacoesInsercao++;

        if(registro.getId()<atual.registro.getId()){
            atual.esquerdo = inserirRec(atual.esquerdo, registro);
        }
        else if(registro.getId()>atual.registro.getId()){
            atual.direito = inserirRec(atual.direito, registro);
        }
        else{
            atual.registro = registro;
        }

        return atual;
    }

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

    public int altura(){
        return alturaRec(this.raiz);
    }

    public int getAltura(){ return altura();}

    private int alturaRec(No atual){
        if(atual==null){
            return -1;
        }

       int altEsq = alturaRec(atual.esquerdo);
       int altDir = alturaRec(atual.direito);
       return 1 + Math.max(altDir, altEsq);

    }

    public boolean remover(final int id){
        this.elementoRemovido = false;
        this.raiz = removerRec(this.raiz, id);

        if(elementoRemovido) {
            this.tamanho--;
            return true;
        }
        return false;
    }

    private No removerRec(No atual, final int id) {

        if(atual==null){
            return null;
        }

        if(id<atual.registro.getId()){
            atual.esquerdo = removerRec(atual.esquerdo, id);
            return atual;
        }
        else if(id>atual.registro.getId()){
            atual.direito = removerRec(atual.direito, id);
            return atual;
        }

        else{
            this.elementoRemovido = true;
            if(atual.esquerdo==null){
                return atual.direito;
            }
            else if(atual.direito==null) {
                return atual.esquerdo;
            }
            else{
                No aux = atual.direito;
                while(aux.esquerdo!=null){
                    aux = aux.esquerdo;
                }

                atual.registro = aux.registro;
                atual.direito = removerRec(atual.direito, aux.registro.getId());
            }
        }
        return atual;
    }

    public void resetarContadores(){
        this.nosVisitados = 0;
        this.totalNosVisitados = 0;
        this.comparacoesInsercao = 0;
    }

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

    public int getTotalNosVisitados(){
        return this.totalNosVisitados;
    }

    public int getNosVisitados(){
        return this.nosVisitados;
    }

    public int getTamanho(){
        return this.tamanho;
    }

    public int getComparacoesInsercao(){ return this.comparacoesInsercao;}
}