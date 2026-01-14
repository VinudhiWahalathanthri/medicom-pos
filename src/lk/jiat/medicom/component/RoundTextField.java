/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lk.jiat.medicom.component;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 *
 * @author SinuraWahalathanthri
 */
public class RoundTextField extends JPanel {
    
    public RoundTextField() {
        init();
    }
    
    private void init() {
        this.putClientProperty(FlatClientProperties.STYLE, "arc:999; margin:5,10,5,10");
    }
    
}
