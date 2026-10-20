# Laboratório Experimental de Indexação: Hash × BST × AVL

Projeto da disciplina de **Estrutura de Dados 2**, feito em Java, de forma individual.

## 1. O que é o projeto

A ideia é guardar o **mesmo conjunto de registros** em três estruturas diferentes e ver como cada uma se comporta:

- **Tabela Hash** (com encadeamento separado)
- **Árvore Binária de Busca (BST)**
- **Árvore AVL**

Todas foram implementadas por mim, sem usar `HashMap`, `TreeMap`, `TreeSet` etc. Os registros (`Registro`) e o gerador de dados (`GeradorDados`) foram fornecidos pelo professor e **não foram alterados**. A chave usada nas três estruturas é o `id`.

Além de implementar, o programa mede o que acontece em cada operação (inspeções, colisões, altura, rotações) para dar para comparar as estruturas nos experimentos.

**Importante:** o objetivo não é declarar uma estrutura como “a melhor”. A conclusão esperada é compreender que a escolha depende das operações predominantes, da forma de entrada dos dados e das garantias necessárias ao sistema.

## 2. Objetivos do Projeto

• implementar uma Tabela Hash, uma Árvore Binária de Busca e uma Árvore AVL;
• armazenar os mesmos objetos nas três estruturas;
• instrumentar as implementações para coletar métricas de comportamento;
• analisar o efeito da ordem de inserção sobre BST e AVL;
• comparar o comportamento das estruturas em busca exata e consulta por intervalo;
• observar e explicar os resultados produzidos pelas diferentes formas de organização dos dados;
• selecionar e defender uma estrutura adequada para diferentes padrões de uso.

## 3. Dados Usados no Projeto

### 3.1 Classe Registro
Cada objeto armazenado será uma instância da classe Registro contendo os seguintes atributos:

	• int *id* – identificador único e chave utilizada nos experimentos oficiais;
	• String *nome* – nome sintético gerado automaticamente;
	• String *categoria* – categoria sintética do registro;
	• int *pontuacao* – valor numérico adicional pertencente ao registro.
	
Nos experimentos obrigatórios, Hash, BST e AVL utilizam o atributo *id* como chave. *Nome*, *categoria* e *pontuacao* fazem parte do objeto armazenado e tornam os registros mais próximos de dados reais, mas não alteram a regra de indexação das três estruturas.

### 3.2 Classe GeradorDados
Para uma mesma quantidade, os métodos dessa classe produzem exatamente os mesmos objetos Registro; o que muda é somente a ordem em que esses objetos aparecem no vetor devolvido. Serão utilizados os seguintes métodos:

	• **GeradorDados.gerarCrescente(int quantidade)** – devolve os registros em ordem crescente de id;
	• **GeradorDados.gerarDecrescente(int quantidade)** – devolve os mesmos registros em ordem decrescente de id;
	• **GeradorDados.gerarAleatorio(int quantidade)** – devolve os mesmos registros em uma ordem pseudoaleatória.

O gerador utiliza sementes fixas. Isso permite reproduzir os experimentos e comparar resultados obtidos em implementações diferentes. Exemplo conceitual: se o registro de id 3 possuir determinado nome, categoria e pontuação, esses mesmos valores aparecerão nos três métodos. Apenas a posição desse objeto no vetor poderá mudar.

### 3.3 Classe MainExemplo
Também é fornecida uma classe MainExemplo apenas para demonstrar como obter e percorrer os vetores produzidos pelo GeradorDados. Essa classe não implementa **Hash**, **BST** ou **AVL** e não representa a solução do projeto.

## 4. Estruturas Obrigatórias

As três estruturas armazenam objetos `Registro` e utilizar o atributo *id* como chave nos experimentos oficiais.

### 4.1 Tabela Hash
A Tabela Hash permite acesso aos registros por *id* e trata corretamente colisões. 

**Operações mínimas**

	• inserir registro;
	• buscar registro por id;
	• remover registro por id;
	• verificar quantidade de registros armazenados;
	• informar capacidade e fator de carga;
	• contabilizar colisões;
	• contabilizar quantas chaves foram inspecionadas durante uma busca.

### 4.2 Árvore Binária de Busca – BST
A BST organiza os registros de acordo com o *id*, respeitando a propriedade de árvore binária de busca.

**Operações mínimas**

	• inserir registro;
	• buscar registro por id;
	• remover registro por id;
	• percorrer a árvore em ordem;
	• calcular a altura da árvore;
	• realizar consulta por intervalo de ids;
	• contabilizar os nós visitados ou as comparações realizadas nas operações avaliadas.

### 4.3 Árvore AVL
A AVL oferece as mesmas operações fundamentais da BST, acrescentando o controle de altura e o rebalanceamento após inserções e remoções.

**Operações mínimas**

	• inserir registro;
	• buscar registro por id;
	• remover registro por id;
	• percorrer a árvore em ordem;
	• calcular a altura da árvore;
	• realizar consulta por intervalo de ids;
	• calcular ou consultar o fator de balanceamento quando necessário;
	• executar corretamente rotações simples e duplas;
	• contabilizar nós visitados/comparações e rotações realizadas.

## 5. Instrumentação e Métricas

Além de executar as operações, as estruturas registram informações que permitem analisar seu comportamento. Esses contadores fazem parte da implementação do projeto.

### 5.1 Inspeções em operações de acesso
Para tornar a comparação compreensível, é contabilizada a quantidade de chaves
efetivamente examinadas durante uma busca ou consulta. Nas árvores, cada nó visitado conta como uma inspeção. Na Hash, cada entrada ou nó de cadeia cuja chave precise ser comparada conta como uma inspeção.

### 5.2 Métricas específicas
| Estrutura | Métricas                                      |
| --------- | --------------------------------------------- |
| Hash      | colisões, fator de carga, inspeções por busca |
| BST       | altura, nós visitados / comparações           |
| AVL       | altura, nós visitados / comparações, rotações |
Os contadores são **zerados antes de cada execução** de experimento, para um não interferir no outro.

### 5.3 Contagem das rotações
Para padronização, cada rotação elementar à esquerda ou à direita contará como uma rotação. Portanto, uma rotação dupla será contabilizada como duas rotações elementares.

## 6. Como compilar e executar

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

- Função hash: `Math.floorMod(id, capacidade)`
- Capacidade: **2003**
- Colisões: tratadas com **encadeamento**, usando uma lista encadeada que eu mesmo implementei.
- Fator de carga: 1000 registros: 0,5; 5000 registros: 2,5; 10000 registros: 5.
- Colisão contada quando: ao inserir em um bucket que já tinha elemento.

**BST**

- Inserção, busca, remoção (0, 1 e 2 filhos, inclusive a raiz), percurso em ordem, altura e consulta por intervalo (com poda, sem visitar o que não pode estar no intervalo)
- Cada nó visitado conta como uma inspeção

**AVL**

- Tudo o que a BST faz, mais altura guardada em cada nó, fator de balanceamento e rebalanceamento após inserção e remoção
- Rotações simples e duplas. Cada rotação elementar conta como 1, então uma rotação dupla conta como 2

**Id duplicado**

- Política usada nas três estruturas: serão sobrescritos.

## Experimentos

Todos usam o `GeradorDados` e dão os mesmos registros para as três estruturas.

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
- Não tem interface gráfica nem leitura/gravação de arquivos.
