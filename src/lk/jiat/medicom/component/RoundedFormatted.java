package lk.jiat.medicom.component;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JTextField;
import java.awt.Color;
import javax.swing.JFormattedTextField;

public class RoundedFormatted extends JFormattedTextField {

    public RoundedFormatted() {
        init();
    }

    private void init() {
        this.putClientProperty(FlatClientProperties.STYLE, "arc:15; margin:5,10,5,10");
    }
}
