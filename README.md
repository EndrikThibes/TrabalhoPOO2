# E.D.E Sistema — ERP da JC Materiais de Construção

<img src="src/main/resources/imagens/logo.png" width="96" alt="Logo E.D.E Sistema">

Trabalho de Desenvolvimento Orientado a Objetos II (DOO2).
Sistema de gestão para a loja **JC Materiais de Construção** (cliente: Clodoaldo Vitorino Pereira):
controle de estoque, cadastro de clientes e fornecedores, pedidos de venda e emissão de nota fiscal simulada.

Grupo: Endrik Thibes de Moraes Marschner, Domenik Thibes de Moraes Marschner e Eduardo de Macedo Vitorino Pereira.

## Tecnologias

- Java 21+ e Swing (telas feitas no editor visual do NetBeans)
- Projeto Maven (abre direto no NetBeans: *File > Open Project* e escolha a pasta)
- MySQL 8 via JDBC (`mysql-connector-j`)

## Como rodar

1. Instale e ligue o MySQL (MySQL Server ou XAMPP).
2. Execute o script [`banco/script.sql`](banco/script.sql) no MySQL Workbench ou phpMyAdmin.
   Ele cria o banco `erp_jc` com dados de exemplo (31 produtos, 10 clientes, 5 fornecedores, 4 pedidos e 3 notas).
3. Confira usuário e senha do MySQL em [`src/main/resources/db.properties`](src/main/resources/db.properties)
   (o padrão é `root` sem senha, igual ao XAMPP).
4. No NetBeans, abra o projeto e clique em *Run* (F6). A classe principal é `erp.Main`.

Usuários de exemplo: `admin` / `admin` e `vendedor` / `1234`.

## Telas e divisão do grupo

Todas as telas foram feitas no formato do editor visual do NetBeans (`.form` + `initComponents`, com AbsoluteLayout):
abra o arquivo e use a aba *Design* para arrastar componentes. A lógica fica nos métodos fora dos blocos gerados.

| Aluno | Telas (contam para a nota, usam banco) | Diagramas de sequência |
| --- | --- | --- |
| Endrik | `TelaPedido` (pedido de venda), `TelaNotaFiscal` (emissão simulada) | gravar pedido, emitir nota |
| Domenik | `ConsultaProdutos`, `CadastroProduto`, `TelaEntradaMercadoria` | cadastrar produto, entrada de mercadoria |
| Eduardo | `ConsultaClientes`, `CadastroCliente`, `TelaFornecedores` | cadastrar cliente, pesquisar clientes |
| Extras | `TelaLogin`, `TelaPrincipal`, `TelaEstoqueBaixo`, `TelaContasReceber` (simulada) | |

A divisão é só uma sugestão; troquem à vontade.

Os diagramas estão em [`docs/diagramas`](docs/diagramas) no formato PlantUML (`.puml`). Para gerar a imagem,
cole o conteúdo em <https://www.plantuml.com/plantuml> ou use o plugin PlantUML do NetBeans/VS Code.

## Onde está cada requisito técnico

| Requisito | Onde |
| --- | --- |
| MVC | pacotes `erp.view`, `erp.controller`, `erp.model` |
| DAO | `GenericDAO<T>`, `AbstractDAO<T>`, `ProdutoDAO`, `ClienteDAO`... |
| Pacotes | `erp.model`, `erp.dao`, `erp.controller`, `erp.view`, `erp.exception`, `erp.impressao`, `erp.util` |
| Modificador de escopo | `static`/`final` em `ConnectionFactory`, `Empresa`, `Sessao`, constantes |
| Modificador de visibilidade | atributos `private`, `protected` em `Pessoa` e `AbstractDAO`, `public` nos controllers |
| Interface | `GenericDAO`, `Imprimivel`, `Impressora` |
| Classe abstrata | `Pessoa`, `AbstractDAO`, `PessoaController` |
| Herança | `Cliente`/`Fornecedor` → `Pessoa`; DAOs → `AbstractDAO`; `ClienteController`/`FornecedorController` → `PessoaController` |
| Polimorfismo | `validarDocumento()` (CPF/CNPJ no cliente, só CNPJ no fornecedor); `Impressora.imprimir(Imprimivel)` recebe `Pedido`, `NotaFiscal` ou `RelatorioEstoqueBaixo` |
| List | itens do pedido, resultados das consultas |
| Map | ordenações (`Map<String, Comparator>`), cache de produtos no pedido, notas por pedido, relatório por categoria (`EnumMap`), total por cliente (`TreeMap`) |
| Set | produtos já no pedido (`HashSet`), cidades do filtro (`TreeSet`) |
| Swing / JTable | todas as telas; JTable nas consultas, pedido, nota, relatórios |
| Listeners | `ActionListener`, `KeyListener`, `MouseListener`, `FocusListener`, `ItemListener`, `ChangeListener` (abas) |
| Exceções | `ValidacaoException`, `EstoqueInsuficienteException`, `DAOException`, `ImpressaoException` |
| Classe anônima / lambda | renderers das tabelas (classe anônima), listeners gerados pelo NetBeans, lambdas nos filtros, atalhos e `Timer` |
| Comparable / Comparator | `Produto`, `Cliente`, `Fornecedor`, `Parcela` implementam `Comparable`; Comparators nos combos "Ordenar por" |
| Banco (JDBC) | `ConnectionFactory` + `PreparedStatement`; transações em pedido, nota e entrada |

## Organização (MVC + DAO)

| Pacote | Conteúdo |
| --- | --- |
| `erp.model` | Entidades (`Pessoa` abstrata, `Cliente`, `Fornecedor`, `Produto`, `Pedido`, `ItemPedido`, `NotaFiscal`, `EntradaEstoque`, `Usuario`) e enums |
| `erp.dao` | `GenericDAO<T>` (interface), `AbstractDAO<T>` (classe abstrata com JDBC) e um DAO por tabela |
| `erp.controller` | Regras de negócio e validações chamadas pelas telas |
| `erp.view` | Telas (JFrame/JDialog Form do NetBeans) |
| `erp.exception` | `ValidacaoException`, `EstoqueInsuficienteException`, `DAOException` |
| `erp.impressao` | `Impressora` (interface) e `ImpressoraSimulada`, que "imprime" a nota num .txt |
| `erp.util` | `ConnectionFactory`, formatação, validação de CPF/CNPJ, dados da loja |

## Banco de dados

8 tabelas: `usuario`, `cliente`, `fornecedor`, `produto`, `pedido`, `pedido_item`, `nota_fiscal`, `entrada_estoque`.
Categoria, unidade e forma de pagamento são enums no Java, gravados como texto.

Gravar um pedido (pedido + itens + baixa de estoque), emitir nota (número + status do pedido) e dar entrada
de mercadoria (entrada + estoque + custo) são feitos em **transação**: ou grava tudo, ou nada.

## O que é simulado

- **Contas a receber**: as parcelas (3x de 30 dias) são geradas em memória a partir dos pedidos no crediário; pagamento não é gravado.
- **Nota fiscal**: ver abaixo.

## Nota fiscal

A loja é física, então a nota é **simulada**: o sistema monta o cupom em texto (48 colunas),
mostra a prévia e "envia para a impressora", que na verdade grava um arquivo em `impressoes/`.
