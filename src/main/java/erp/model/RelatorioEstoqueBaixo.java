package erp.model;

import erp.util.Empresa;
import erp.util.Formatador;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Relatório de produtos com estoque baixo, agrupado por categoria.
 * Também é Imprimivel: vai para a mesma impressora da nota fiscal.
 */
public class RelatorioEstoqueBaixo implements Imprimivel {

    private final Map<Categoria, List<Produto>> produtosPorCategoria;
    private final LocalDateTime geradoEm = LocalDateTime.now();

    public RelatorioEstoqueBaixo(Map<Categoria, List<Produto>> produtosPorCategoria) {
        this.produtosPorCategoria = produtosPorCategoria;
    }

    public Map<Categoria, List<Produto>> getProdutosPorCategoria() {
        return produtosPorCategoria;
    }

    public int getTotalProdutos() {
        int total = 0;
        for (List<Produto> lista : produtosPorCategoria.values()) {
            total += lista.size();
        }
        return total;
    }

    @Override
    public String getTituloImpressao() {
        return "Relatorio estoque baixo";
    }

    @Override
    public String gerarTextoImpressao() {
        StringBuilder sb = new StringBuilder();
        sb.append(Formatador.centralizar(Empresa.NOME_LOJA)).append('\n');
        sb.append(Formatador.centralizar("RELATÓRIO DE ESTOQUE BAIXO")).append('\n');
        sb.append(Formatador.centralizar(Formatador.dataHora(geradoEm))).append('\n');
        sb.append(Formatador.linha()).append('\n');
        for (Map.Entry<Categoria, List<Produto>> grupo : produtosPorCategoria.entrySet()) {
            sb.append(grupo.getKey().getDescricao().toUpperCase()).append('\n');
            for (Produto p : grupo.getValue()) {
                String desc = p.getCodigo() + " " + p.getDescricao();
                if (desc.length() > 30) {
                    desc = desc.substring(0, 30);
                }
                sb.append(Formatador.colunas("  " + desc, Formatador.quantidade(p.getEstoque()) + " / "
                        + Formatador.quantidade(p.getEstoqueMinimo()))).append('\n');
            }
        }
        sb.append(Formatador.linha()).append('\n');
        sb.append(Formatador.colunas("Produtos para repor", String.valueOf(getTotalProdutos()))).append('\n');
        sb.append("(estoque atual / estoque mínimo)").append('\n');
        return sb.toString();
    }
}
