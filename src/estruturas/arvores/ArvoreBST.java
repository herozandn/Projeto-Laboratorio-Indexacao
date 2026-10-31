package estruturas.arvores;
import modelo.Registro;

import static java.lang.System.out;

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

    public ArvoreBST() {
        this.raiz = null;
        this.tamanho = 0;
        this.nosVisitados = 0;
        this.totalNosVisitados = 0;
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

        if(id<0){
            return null;
        }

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

    private int alturaRec(No atual){
        if(atual==null){
            return -1;
        }

       int altEsq = alturaRec(atual.esquerdo);
       int altDir = alturaRec(atual.direito);
       return 1 + Math.max(altDir, altEsq);

    }

    public int altura(){
        return alturaRec(this.raiz);
    }

    public boolean remover(int id) {
        // Sprint 3
        return false;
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

    public void resetarContadores(){
        this.nosVisitados = 0;
        this.totalNosVisitados = 0;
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

    public void imprimirEmOrdem(){
        emOrdem(this.raiz);
        out.println();
    }
}