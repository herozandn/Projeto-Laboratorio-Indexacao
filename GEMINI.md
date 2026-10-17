# Projeto ED2: Hash x BST x AVL (Java)

## Regras do projeto
- Registro.java e GeradorDados.java NÃO podem ser alterados.
- Proibido usar HashMap, Hashtable, TreeMap, TreeSet, LinkedHashMap,
  Arrays.sort e Collections.sort. Tudo implementado à mão, inclusive a
  lista encadeada dos buckets.
- A chave nas três estruturas é o id.

## Decisões já tomadas
- Hash: encadeamento separado, capacidade fixa 5003, Math.floorMod(id, cap).
- Id duplicado: atualiza o registro; o tamanho não muda.
- Rotação dupla conta como 2 rotações elementares.
- Contadores zerados antes de cada experimento; acesso por getters.

## Estilo
- Atributos privados, classes de estrutura separadas dos experimentos.