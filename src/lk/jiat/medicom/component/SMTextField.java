package lk.jiat.medicom.component;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JTextField;
import java.awt.Color;

public class SMTextField extends JTextField {

    public SMTextField() {
        init();
    }

    private void init() {
        this.putClientProperty(FlatClientProperties.STYLE, "arc:25; margin:5,10,5,10");
    }
}
