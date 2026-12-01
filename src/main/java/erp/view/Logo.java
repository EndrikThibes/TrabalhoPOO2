package erp.view;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

public class Logo {

    private static final String CAMINHO = "/imagens/logo.png";

    public static ImageIcon icone(int tamanho) {
        URL url = Logo.class.getResource(CAMINHO);
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    public static void aplicarIconeJanela(java.awt.Window janela) {
        ImageIcon icone = icone(64);
        if (icone != null) {
            janela.setIconImage(icone.getImage());
        }
    }

    public static void aplicar(JLabel label, int tamanho) {
        ImageIcon icone = icone(tamanho);
        if (icone != null) {
            label.setIcon(icone);
        }
    }
}
