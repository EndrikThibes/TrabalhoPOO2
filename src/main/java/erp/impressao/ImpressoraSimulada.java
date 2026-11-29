package erp.impressao;

import erp.model.Imprimivel;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Finge enviar o documento para uma impressora de cupom: grava o texto em
 * um arquivo .txt na pasta "impressoes" do projeto. A tela mostra a prévia
 * e uma barra de progresso enquanto isso acontece.
 */
public class ImpressoraSimulada implements Impressora {

    private static final DateTimeFormatter CARIMBO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private final Path pasta;

    public ImpressoraSimulada() {
        this(Path.of("impressoes"));
    }

    public ImpressoraSimulada(Path pasta) {
        this.pasta = pasta;
    }

    @Override
    public String getNome() {
        return "Impressora térmica (simulada)";
    }

    @Override
    public String imprimir(Imprimivel documento) throws ImpressaoException {
        String nome = documento.getTituloImpressao().replaceAll("[^A-Za-z0-9-]+", "_")
                + "_" + CARIMBO.format(LocalDateTime.now()) + ".txt";
        try {
            Files.createDirectories(pasta);
            Path arquivo = pasta.resolve(nome);
            Files.writeString(arquivo, documento.gerarTextoImpressao(), StandardCharsets.UTF_8);
            return arquivo.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new ImpressaoException("Falha ao enviar para a impressora: " + e.getMessage(), e);
        }
    }
}
