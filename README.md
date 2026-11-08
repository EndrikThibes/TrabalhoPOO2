# E.D.E Sistema — ERP da JC Materiais de Construção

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
   Ele cria o banco `erp_jc` com dados de exemplo (31 produtos, 10 clientes, 5 fornecedores, 2 pedidos).
3. Confira usuário e senha do MySQL em [`src/main/resources/db.properties`](src/main/resources/db.properties)
   (o padrão é `root` sem senha, igual ao XAMPP).
4. No NetBeans, abra o projeto e clique em *Run* (F6). A classe principal é `erp.Main`.

Usuários de exemplo: `admin` / `admin` e `vendedor` / `1234`.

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

## Nota fiscal

A loja é física, então a nota é **simulada**: o sistema monta o cupom em texto (48 colunas),
mostra a prévia e "envia para a impressora", que na verdade grava um arquivo em `impressoes/`.
