package erp.impressao;

import erp.model.Imprimivel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ImpressoraSimulada implements Impressora {

    @Override
    public String getNome() {
        return "Impressora térmica (simulada)";
    }

    @Override
    public String imprimir(Imprimivel documento) throws ImpressaoException {
        File pasta = new File("impressoes");
        pasta.mkdirs();

        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String titulo = documento.getTituloImpressao().replace(" ", "_");
        File arquivo = new File(pasta, titulo + "_" + dataHora + ".txt");

        try (FileWriter escritor = new FileWriter(arquivo, StandardCharsets.UTF_8)) {
            escritor.write(documento.gerarTextoImpressao());
        } catch (IOException e) {
            throw new ImpressaoException("Falha ao enviar para a impressora: " + e.getMessage(), e);
        }
        return arquivo.getAbsolutePath();
    }
}
