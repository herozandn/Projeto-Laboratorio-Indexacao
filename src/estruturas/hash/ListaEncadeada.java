package estruturas.hash;

import modelo.Registro;

public class ListaEncadeada{

    /**
     * Acessa o próprio nó sem getters e setters
     * Só a lista enxerga os nós, mais seguro
     */
    private static class No {
        Registro registro;
        No proximo;

        No(Registro registro) {
            this.registro = registro;
        }
    }

    private No inicio;
    private int tamanho;

    public ListaEncadeada(){
        this.inicio=null;
        this.tamanho = 0;
    }

    /**
     * Verificar se a lista está vazia
     * return true inicio nulo
     */
    public boolean estaVazio(){
        return inicio==null;
    }

    /**
     * Insere um elemento em qualquer posição
     * @return true
     */
    public boolean inserir(Registro registro) {}

    /**
     * Remove o último elemento
     * @return remover
     */
    public boolean remover(int id){}

    public Registro busca(int id){}

    public int getTamanho(){
        return tamanho;
    }
}
