package lk.jiat.medicom.gui;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.BorderLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentListener;
import lk.jiat.medicom.dialog.Suppliers;
import lk.jiat.medicom.panels.CategoryBrand;
import lk.jiat.medicom.panels.Customer;
import lk.jiat.medicom.panels.Dashboard;
import lk.jiat.medicom.panels.Employee;
import lk.jiat.medicom.panels.Invoice;
import lk.jiat.medicom.panels.ManageStock;
import lk.jiat.medicom.panels.Products;
import lk.jiat.medicom.panels.Purchase;
import lk.jiat.medicom.panels.Supplier;
import lk.jiat.medicom.panels.Users;

/**
 *
 * @author Vinudhi
 */
public class AdminDashboard extends javax.swing.JFrame {

    private String fname;
    private String lname;
    private String userType;

    public AdminDashboard(String userType, String fname, String lname) {
        this.userType = userType;  
        this.fname = fname;        
        this.lname = lname;        

        initComponents();
        setExtendedState(MAXIMIZED_BOTH);
        name.setText(fname + " " + lname);
        usertype.setText(userType);
        loadPanel(new Dashboard(userType, fname, lname));

        searchText.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search Panel Here..");
configureAccess();
    }
    
     private void configureAccess() {
        if ("EMPLOYEE".equalsIgnoreCase(userType)) {
            product.setEnabled(false);
            Supplier.setEnabled(false);
            category.setEnabled(false);
            GRN.setEnabled(false);
            Stock.setEnabled(false);
            user.setEnabled(false);
        }
    }
    
    public AdminDashboard(){
     initComponents();
        setExtendedState(MAXIMIZED_BOTH);
        searchText.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search Panel Here..");
    }

    private void loadPanel(JPanel panel) {
        contentLoader.removeAll();
        if (!panel.isShowing()) {
            contentLoader.add(panel, BorderLayout.CENTER);
            SwingUtilities.updateComponentTreeUI(contentLoader);
            FlatLaf.updateUI();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        dashboard = new javax.swing.JButton();
        customer = new javax.swing.JButton();
        Supplier = new javax.swing.JButton();
        category = new javax.swing.JButton();
        product = new javax.swing.JButton();
        GRN = new javax.swing.JButton();
        Invoice = new javax.swing.JButton();
        Stock = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        user = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        sMSearch2 = new lk.jiat.medicom.component.SMSearch();
        jLabel2 = new javax.swing.JLabel();
        sMSearch1 = new lk.jiat.medicom.component.SMSearch();
        searchText = new javax.swing.JTextField();
        jButton10 = new javax.swing.JButton();
        usertype = new javax.swing.JLabel();
        name = new javax.swing.JLabel();
        contentLoader = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(240, 250, 242));
        jPanel1.setPreferredSize(new java.awt.Dimension(200, 696));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/images/logo2.png"))); // NOI18N

        dashboard.setBackground(new java.awt.Color(240, 250, 242));
        dashboard.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        dashboard.setForeground(new java.awt.Color(104, 172, 155));
        dashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/home (3) - Copy.png"))); // NOI18N
        dashboard.setText("    Dashboard");
        dashboard.setBorderPainted(false);
        dashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        dashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dashboardActionPerformed(evt);
            }
        });

        customer.setBackground(new java.awt.Color(240, 250, 242));
        customer.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        customer.setForeground(new java.awt.Color(104, 172, 155));
        customer.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/rating (3).png"))); // NOI18N
        customer.setText("    Customer Management");
        customer.setBorderPainted(false);
        customer.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        customer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                customerActionPerformed(evt);
            }
        });

        Supplier.setBackground(new java.awt.Color(240, 250, 242));
        Supplier.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        Supplier.setForeground(new java.awt.Color(104, 172, 155));
        Supplier.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/customer-service.png"))); // NOI18N
        Supplier.setText("    Supplier Management");
        Supplier.setBorderPainted(false);
        Supplier.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Supplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SupplierActionPerformed(evt);
            }
        });

        category.setBackground(new java.awt.Color(240, 250, 242));
        category.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        category.setForeground(new java.awt.Color(104, 172, 155));
        category.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/product.png"))); // NOI18N
        category.setText("    Category And Brand");
        category.setBorderPainted(false);
        category.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        category.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                categoryActionPerformed(evt);
            }
        });

        product.setBackground(new java.awt.Color(240, 250, 242));
        product.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        product.setForeground(new java.awt.Color(104, 172, 155));
        product.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/packages.png"))); // NOI18N
        product.setText("    Product Management");
        product.setBorderPainted(false);
        product.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        product.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                productActionPerformed(evt);
            }
        });

        GRN.setBackground(new java.awt.Color(240, 250, 242));
        GRN.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        GRN.setForeground(new java.awt.Color(104, 172, 155));
        GRN.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/save-money.png"))); // NOI18N
        GRN.setText("    Good Recieve Notes");
        GRN.setBorderPainted(false);
        GRN.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        GRN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                GRNActionPerformed(evt);
            }
        });

        Invoice.setBackground(new java.awt.Color(240, 250, 242));
        Invoice.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        Invoice.setForeground(new java.awt.Color(104, 172, 155));
        Invoice.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/bill.png"))); // NOI18N
        Invoice.setText("    Invoice Management");
        Invoice.setBorderPainted(false);
        Invoice.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Invoice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                InvoiceActionPerformed(evt);
            }
        });

        Stock.setBackground(new java.awt.Color(240, 250, 242));
        Stock.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        Stock.setForeground(new java.awt.Color(104, 172, 155));
        Stock.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/stock-market.png"))); // NOI18N
        Stock.setText("    Stock Management");
        Stock.setBorderPainted(false);
        Stock.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Stock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                StockActionPerformed(evt);
            }
        });

        jButton9.setBackground(new java.awt.Color(124, 195, 171));
        jButton9.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton9.setForeground(new java.awt.Color(255, 255, 255));
        jButton9.setText("<-] Logout ");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        user.setBackground(new java.awt.Color(240, 250, 242));
        user.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        user.setForeground(new java.awt.Color(104, 172, 155));
        user.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/settings (1).png"))); // NOI18N
        user.setText("    User Management");
        user.setBorderPainted(false);
        user.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        user.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                userActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Stock, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Invoice, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(GRN, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(product, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Supplier, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(category, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(customer, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(8, 8, 8)
                                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(user, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(jLabel1)
                .addGap(39, 39, 39)
                .addComponent(dashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(customer, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Supplier, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(category, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(product, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(GRN, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(Invoice, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Stock, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(user, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, 41, Short.MAX_VALUE)
                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.LINE_START);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setPreferredSize(new java.awt.Dimension(1094, 60));

        sMSearch2.setBackground(new java.awt.Color(152, 202, 172));

        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/user (1).png"))); // NOI18N

        javax.swing.GroupLayout sMSearch2Layout = new javax.swing.GroupLayout(sMSearch2);
        sMSearch2.setLayout(sMSearch2Layout);
        sMSearch2Layout.setHorizontalGroup(
            sMSearch2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                .addContainerGap())
        );
        sMSearch2Layout.setVerticalGroup(
            sMSearch2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        sMSearch1.setBackground(new java.awt.Color(224, 240, 233));

        searchText.setBackground(new java.awt.Color(224, 240, 233));
        searchText.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        searchText.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(224, 240, 233)));
        searchText.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                searchTextKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchTextKeyReleased(evt);
            }
        });

        jButton10.setBackground(new java.awt.Color(224, 240, 233));
        jButton10.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jButton10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/search (1).png"))); // NOI18N
        jButton10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(224, 240, 233)));
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout sMSearch1Layout = new javax.swing.GroupLayout(sMSearch1);
        sMSearch1.setLayout(sMSearch1Layout);
        sMSearch1Layout.setHorizontalGroup(
            sMSearch1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(searchText, javax.swing.GroupLayout.DEFAULT_SIZE, 476, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        sMSearch1Layout.setVerticalGroup(
            sMSearch1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(searchText, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        usertype.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        usertype.setForeground(new java.awt.Color(0, 204, 153));
        usertype.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        usertype.setText("Admin");

        name.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        name.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        name.setText("Vinudhi Wahalathanthri");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(sMSearch1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 321, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(name, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(usertype, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sMSearch2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sMSearch2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(sMSearch1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(name)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(usertype)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel3, java.awt.BorderLayout.PAGE_START);

        contentLoader.setBackground(new java.awt.Color(255, 255, 255));
        contentLoader.setLayout(new java.awt.BorderLayout());
        jPanel2.add(contentLoader, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void dashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashboardActionPerformed
        loadPanel(new Dashboard(userType, fname, lname));
    }//GEN-LAST:event_dashboardActionPerformed

    private void customerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_customerActionPerformed
        loadPanel(new Customer(this));
    }//GEN-LAST:event_customerActionPerformed

    private void SupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SupplierActionPerformed
        loadPanel(new Supplier(this));
    }//GEN-LAST:event_SupplierActionPerformed

    private void categoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_categoryActionPerformed
        loadPanel(new CategoryBrand());
    }//GEN-LAST:event_categoryActionPerformed

    private void productActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_productActionPerformed
        loadPanel(new Products());
    }//GEN-LAST:event_productActionPerformed

    private void GRNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_GRNActionPerformed
        loadPanel(new Purchase(this));
    }//GEN-LAST:event_GRNActionPerformed

    private void InvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_InvoiceActionPerformed
        loadPanel(new Invoice(this));
    }//GEN-LAST:event_InvoiceActionPerformed

    private void StockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_StockActionPerformed
        loadPanel(new ManageStock(this));
    }//GEN-LAST:event_StockActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        this.dispose();
        Login login = new Login();
        login.setVisible(true);
    }//GEN-LAST:event_jButton9ActionPerformed

    private void searchTextKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchTextKeyPressed

    }//GEN-LAST:event_searchTextKeyPressed

    private void searchTextKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchTextKeyReleased

    }//GEN-LAST:event_searchTextKeyReleased

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed

        String searchQuery = searchText.getText().trim().toLowerCase();

        switch (searchQuery) {
            case "dashboard":
                loadPanel(new Dashboard(userType, fname, lname));
                break;
            case "customer":
                loadPanel(new Customer(this));
                break;
            case "supplier":
                loadPanel(new Supplier(this));
                break;
            case "categorybrand":
            case "category brand":
                loadPanel(new CategoryBrand());
                break;
            case "products":
                loadPanel(new Products());
                break;
            case "purchase":
                loadPanel(new Purchase(this));
                break;
            case "invoice":
                loadPanel(new Invoice(this));
                break;
            case "managestock":
            case "manage stock":
                loadPanel(new ManageStock(this));
                break;
            default:
                JOptionPane.showMessageDialog(this, "This Panel is Not Available ", "ERROr", JOptionPane.ERROR_MESSAGE);
                break;
        }

    }//GEN-LAST:event_jButton10ActionPerformed

    private void userActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_userActionPerformed
        loadPanel(new Users());
    }//GEN-LAST:event_userActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        FlatMacLightLaf.setup();
        /* Create and display the form */
//        java.awt.EventQueue.invokeLater(new Runnable() {
//            public void run() {
//                new AdminDashboard().setVisible(true);
//            }
//        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton GRN;
    private javax.swing.JButton Invoice;
    private javax.swing.JButton Stock;
    private javax.swing.JButton Supplier;
    private javax.swing.JButton category;
    private javax.swing.JPanel contentLoader;
    private javax.swing.JButton customer;
    private javax.swing.JButton dashboard;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel name;
    private javax.swing.JButton product;
    private lk.jiat.medicom.component.SMSearch sMSearch1;
    private lk.jiat.medicom.component.SMSearch sMSearch2;
    private javax.swing.JTextField searchText;
    private javax.swing.JButton user;
    private javax.swing.JLabel usertype;
    // End of variables declaration//GEN-END:variables
}
