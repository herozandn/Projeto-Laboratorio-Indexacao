# Laboratório Experimental de Indexação: Hash × BST × AVL

Projeto da disciplina de **Estrutura de Dados 2**, feito em Java, de forma individual.

## O que é o projeto

A ideia é guardar o **mesmo conjunto de registros** em três estruturas diferentes e ver como cada uma se comporta:

- **Tabela Hash** (com encadeamento)
- **Árvore Binária de Busca (BST)**
- **Árvore AVL**

Todas foram implementadas por mim, sem usar `HashMap`, `TreeMap`, `TreeSet` etc. Os registros (`Registro`) e o gerador de dados (`GeradorDados`) foram fornecidos pelo professor e **não foram alterados**. A chave usada nas três estruturas é o `id`.

Além de implementar, o programa mede o que acontece em cada operação (inspeções, colisões, altura, rotações) para dar para comparar as estruturas nos experimentos.

## Como compilar e executar

Precisa do **JDK 25** instalado.

Na pasta raiz do projeto (a que tem a pasta `src`):

**Linux / macOS**

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out Main
```

**Windows (PowerShell)**

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp out Main
```

> Se a classe `Main` estiver dentro de um pacote, troque `Main` pelo nome completo (ex.: `java -cp out app.Main`).

Também dá para abrir a pasta em uma IDE (IntelliJ, Eclipse, VS Code) e rodar a classe `Main`.

## Organização das pastas

> [!warning] Atenção!
> Ajuste essa árvore para ficar igual à organização real do seu projeto.

```
src/
├── modelo/          Registro.java, GeradorDados.java, MainExemplo.java  (do professor)
├── estruturas/      TabelaHash.java, ArvoreBST.java, ArvoreAVL.java
├── experimentos/    ExecutadorExperimentos.java
└── Main.java        menu em console
```

As estruturas ficam separadas do código dos experimentos: as classes de estrutura não sabem nada sobre os testes, e o `ExecutadorExperimentos` só usa os métodos públicos delas. Os atributos internos são privados e as métricas são lidas por métodos (getters).

## Como usar o menu

Ao executar o `Main`, aparece um menu no console com as opções:

> [!warning] Atenção!
> Confira se os números batem com o menu que você realmente implementou.

1. Gerar dados (crescente, decrescente ou aleatório) e construir Hash, BST e AVL com os mesmos registros
2. Inserir um registro
3. Buscar por id
4. Remover por id
5. Mostrar percurso em ordem (BST e AVL)
6. Consulta por intervalo de ids
7. Executar os experimentos (1, 2, 3 e 4)
8. Mostrar as métricas coletadas
9. Sair

## Decisões de implementação

**Tabela Hash**

- Função hash: [descrever, ex.: `id % capacidade`]
- Capacidade: [valor e por que escolhi]
- Colisões: tratadas com **encadeamento**, usando uma lista encadeada que eu mesmo implementei
- Fator de carga: `quantidade de registros / capacidade`
- Colisão contada quando: [descrever, ex.: ao inserir em um bucket que já tinha elemento]

**BST**

- Inserção, busca, remoção (0, 1 e 2 filhos, inclusive a raiz), percurso em ordem, altura e consulta por intervalo (com poda, sem visitar o que não pode estar no intervalo)
- Cada nó visitado conta como uma inspeção

**AVL**

- Tudo o que a BST faz, mais altura guardada em cada nó, fator de balanceamento e rebalanceamento após inserção e remoção
- Rotações simples e duplas. Cada rotação elementar conta como 1, então uma rotação dupla conta como 2

**Id duplicado**

- Política usada nas três estruturas: [rejeitar a inserção / atualizar o registro]

## Métricas coletadas

|Estrutura|Métricas|
|---|---|
|Hash|colisões, fator de carga, inspeções por busca|
|BST|altura, nós visitados / comparações|
|AVL|altura, nós visitados / comparações, rotações|

Os contadores são **zerados antes de cada execução** de experimento, para um não interferir no outro.

## Experimentos

Todos usam o `GeradorDados` do professor e dão os mesmos registros para as três estruturas.

|#|O que testa|Dados|
|---|---|---|
|1|Busca exata por id: 1.000 buscas (800 existentes e 200 inexistentes)|`gerarAleatorio(10000)`|
|2|Efeito da ordem de inserção em BST e AVL|`gerarAleatorio`, `gerarCrescente` e `gerarDecrescente` com 1.000 registros|
|3|Consulta por intervalo de ids (4.000 a 6.000, inclusive)|`gerarAleatorio(10000)`|
|4|Crescimento da entrada: repete o Exp. 1|`gerarAleatorio` com 1.000, 5.000 e 10.000|

As chaves das buscas são geradas de forma reproduzível: [explicar, ex.: `Random` com semente fixa `42`], então dá para rodar de novo e obter os mesmos números.

Os resultados, as tabelas e a análise completa estão no **relatório técnico**: [nome do arquivo do relatório].

## Casos especiais tratados

- Estrutura vazia
- Busca e remoção de chave inexistente
- Tentativa de inserir id duplicado
- Remoção da raiz e de nós com 0, 1 e 2 filhos
- Rotações e rebalanceamento da AVL
- Colisões na Hash
- Consulta por intervalo sem resultados

## Limitações

- A Hash não mantém os dados ordenados. Por isso, na consulta por intervalo ela precisa olhar todas as entradas, e o resultado não sai em ordem crescente (não usei `Arrays.sort` para esconder isso).
- [Algum bug ou limitação que você conhece]
- Não tem interface gráfica nem leitura/gravação de arquivos, porque o projeto não pedia.
