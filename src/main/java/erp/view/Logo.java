package erp.view;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/** Carrega a logo do sistema (src/main/resources/imagens/logo.png) no tamanho pedido. */
public final class Logo {

    private static final String CAMINHO = "/imagens/logo.png";

    private Logo() {
    }

    /** @return a logo redimensionada, ou null se o arquivo não existir */
    public static ImageIcon icone(int tamanho) {
        URL url = Logo.class.getResource(CAMINHO);
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /** Usa a logo como ícone da janela (barra de tarefas). */
    public static void aplicarIconeJanela(java.awt.Window janela) {
        ImageIcon icone = icone(64);
        if (icone != null) {
            janela.setIconImage(icone.getImage());
        }
    }

    /** Coloca a logo no JLabel (se existir). */
    public static void aplicar(JLabel label, int tamanho) {
        ImageIcon icone = icone(tamanho);
        if (icone != null) {
            label.setIcon(icone);
        }
    }
}
