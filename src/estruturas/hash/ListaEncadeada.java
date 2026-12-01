package estruturas.hash;

import modelo.Registro;

/**
 * Lista simplesmente encadeada para armazenamento de registros.
 * Responsável apenas pelas operações básicas de uma lista encadeada:
 * inserção, remoção, busca e controle de tamanho.
 */
public class ListaEncadeada {

    /**
     * Nó interno da lista encadeada.
     */
    private static class No {
        Registro registro;
        No proximo;

        No(Registro registro) {
            this.registro = registro;
            this.proximo = null;
        }
    }

    private No inicio;
    private int tamanho;
    private int inspecoes;

    public ListaEncadeada() {
        this.inicio = null;
        this.tamanho = 0;
        this.inspecoes = 0;
    }

    /**
     * Verifica se a lista está vazia.
     *
     * @return true se a lista não contiver elementos; false caso contrário.
     */
    public boolean estaVazio() {
        return inicio == null;
    }

    /**
     * Insere um registro no início da lista (operação O(1)).
     *
     * @param registro Objeto Registro a ser inserido.
     * @return true se inserido com sucesso; false se o registro for nulo.
     */
    public boolean inserir(Registro registro) {
        if (registro == null) {
            return false;
        }

        No novoNo = new No(registro);
        novoNo.proximo = inicio;
        inicio = novoNo;
        tamanho++;

        return true;
    }

    /**
     * Busca um registro na lista pelo id.
     * Tratamento inspeções
     *
     * @param id Identificador do registro procurado.
     * @return O Registro encontrado, ou null se não estiver presente na lista.
     */
    public Registro buscar(int id) {
        No atual = inicio;

        // Reinicia o contador
        resetarInspecoes();
        while (atual != null) {
            inspecoes++;
            if (atual.registro.getId() == id) {
                return atual.registro;
            }
            atual = atual.proximo;
        }

        return null;
    }

    /**
     * Atualiza o registro cujo ID já exista na lista em uma única passada.
     * Substitui a referência para o novo registro, sem alterar o tamanho da lista.
     *
     * @param registro Registro contendo o mesmo ID e os novos dados.
     * @return true se o registro foi encontrado e atualizado; false se não existia na lista.
     */
    public boolean atualizar(Registro registro) {
        if (registro == null) {
            return false;
        }

        No atual = inicio;
        while (atual != null) {
            if (atual.registro.getId() == registro.getId()) {
                atual.registro = registro;
                return true;
            }
            atual = atual.proximo;
        }

        return false;
    }

    /**
     * Remove o nó associado ao id informado.
     *
     * @param id Identificador do registro a ser removido.
     * @return true se o elemento foi encontrado e removido; false caso contrário.
     */
    public boolean remover(int id) {
        if (estaVazio()) {
            return false;
        }

        // Caso 1: O elemento a remover é a cabeça (início)
        if (inicio.registro.getId() == id) {
            inicio = inicio.proximo;
            tamanho--;
            return true;
        }

        // Caso 2: O elemento está no meio ou no fim
        No anterior = inicio;
        No atual = inicio.proximo;

        while (atual != null) {
            if (atual.registro.getId() == id) {
                anterior.proximo = atual.proximo;
                tamanho--;
                return true;
            }
            anterior = atual;
            atual = atual.proximo;
        }

        return false;
    }

    /**
     * Retorna a quantidade de elementos presentes na lista.
     *
     * @return Tamanho atual da lista.
     */
    public int getTamanho() {
        return this.tamanho;
    }

    /**
     *
     * @return a quantidade de inspeções
     */
    public int getInspecoes(){ return this.inspecoes;}

    /**
     * Reseta o contador das inspeções
     */
    private void resetarInspecoes(){
        this.inspecoes=0;
    }

    public int consultarIntervalo(ListaEncadeada destino, final int min, final int max){
        resetarInspecoes();
        No atual = inicio;
        while(atual!=null){
            if(atual.registro.getId()>=min && atual.registro.getId()<=max){
                destino.inserir(atual.registro);
            }
            this.inspecoes += 1;
            atual = atual.proximo;
        }
        return getInspecoes();
    }

    /**
     * Verifica se os registros da lista estao em ordem estritamente crescente de ID.
     *
     * @return true se a lista tiver 0 ou 1 elemento, ou se cada ID for maior que o anterior.
     */
    public boolean estaEmOrdemCrescente() {
        if (inicio == null || inicio.proximo == null) {
            return true;
        }
        No atual = inicio;
        while (atual.proximo != null) {
            if (atual.proximo.registro.getId() <= atual.registro.getId()) {
                return false;
            }
            atual = atual.proximo;
        }
        return true;
    }

    @Override
    public String toString() {
        if (estaVazio()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        No atual = inicio;
        while (atual != null) {
            sb.append(atual.registro.toString());
            if (atual.proximo != null) {
                sb.append("\n");
            }
            atual = atual.proximo;
        }
        return sb.toString();
    }
}
