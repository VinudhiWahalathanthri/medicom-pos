/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package lk.jiat.medicom.panels;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import lk.jiat.medicom.dialog.AddProduct;
import lk.jiat.medicom.gui.AdminDashboard;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import lk.jiat.medicom.connection.MySQL;
import static lk.jiat.medicom.panels.CategoryBrand.generateUniqueId;

/**
 *
 * @author Vinudhi
 */
public class Products extends javax.swing.JPanel {

    private final Map<String, String> categoriesMap;
    private final Map<String, String> subcategoryMap;

    public static String generateUniqueId() {
        long timestamp = System.currentTimeMillis();
        return "Product_" + timestamp;
    }

    private void reset() {
        pname.setText("");
        String uniqueId = generateUniqueId();
        pid.setText(uniqueId);
        save.setEnabled(true);
        pcategory.setSelectedIndex(0);
        psubcategory.setSelectedIndex(0);
    }

    private void loadCategories() {
        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `category` WHERE `status`='1'");
            Vector<String> categories = new Vector<>();
            categories.add("Select Category");

            while (resultset.next()) {
                categories.add(resultset.getString("category"));
                this.categoriesMap.put(resultset.getString("category"), resultset.getString("id"));
            }

            DefaultComboBoxModel modal = new DefaultComboBoxModel(categories);
            pcategory.setModel(modal);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadSubCategories(String categoryId) {
        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `sub_category` WHERE `category_id` = '" + categoryId + "'");
            Vector<String> subcategories = new Vector<>();

            while (resultset.next()) {
                subcategories.add(resultset.getString("sub_category"));
                this.subcategoryMap.put(resultset.getString("sub_category"), resultset.getString("id"));
            }

            DefaultComboBoxModel modal = new DefaultComboBoxModel(subcategories);
            psubcategory.setModel(modal);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Products() {
        initComponents();
        updateTable();
        reset();
        this.categoriesMap = new HashMap<>();
        loadCategories();
        this.subcategoryMap = new HashMap<>();
        update.setEnabled(false);
        activate.setEnabled(false);
        loadProducts();
        seachProduct.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search Product Here..");
        pname.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Type product name here ..");
    }

    private void loadProducts() {

        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `products` INNER JOIN `category` ON `products`.`category_id`=`category`.`id` "
                    + "INNER JOIN `sub_category` ON `products`.`sub_category_id`=`sub_category`.`id`");
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy, h:mm a");

            DefaultTableModel modal = (DefaultTableModel) productTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {
                Vector<Object> productList = new Vector<>();

                productList.add(resultset.getString("id"));
                productList.add(resultset.getString("product"));
                productList.add(resultset.getString("category"));
                productList.add(resultset.getString("sub_category"));
                String registeredDate = resultset.getString("registered_date");
                String formattedDate = outputFormat.format(inputFormat.parse(registeredDate));
                productList.add(formattedDate);
                int status = resultset.getInt("status");

                if (status == 1) {
                    productList.add("Active");
                } else if (status == 2) {
                    productList.add("De-active");
                }

                modal.addRow(productList);
            }

            productTable.setModel(modal);

        } catch (SQLException | ParseException e) {
            throw new RuntimeException(e);
        }

    }

    private void searchProduct(String searchSub) {
        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `products` "
                    + "INNER JOIN `category` ON `products`.`category_id` = `category`.`id` "
                    + "INNER JOIN `sub_category` ON `products`.`sub_category_id` = `sub_category`.`id` "
                    + "WHERE `category`.`category` LIKE '%" + searchSub + "%' "
                    + "OR `sub_category`.`sub_category` LIKE '%" + searchSub + "%' "
                    + "OR `products`.`product` LIKE '%" + searchSub + "%'");

            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy, h:mm a");

            DefaultTableModel modal = (DefaultTableModel) productTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {
                Vector<Object> productList = new Vector<>();

                productList.add(resultset.getString("id"));
                productList.add(resultset.getString("product"));
                productList.add(resultset.getString("category"));
                productList.add(resultset.getString("sub_category"));
                String registeredDate = resultset.getString("registered_date");
                String formattedDate = outputFormat.format(inputFormat.parse(registeredDate));
                productList.add(formattedDate);
                int status = resultset.getInt("status");

                if (status == 1) {
                    productList.add("Active");
                } else if (status == 2) {
                    productList.add("De-active");
                }

                modal.addRow(productList);
            }

            productTable.setModel(modal);

        } catch (SQLException | ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateTable() {

        JTableHeader tableHeader = productTable.getTableHeader();
        tableHeader.setFont(new Font("Fredoka", Font.PLAIN, 12));
        tableHeader.setBackground(new Color(131, 198, 148));

        tableHeader.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(new Font("Fredoka", Font.BOLD, 13));
                c.setBackground(new Color(131, 198, 148));
                c.setForeground(Color.WHITE);
                return c;
            }
        });

        SwingUtilities.updateComponentTreeUI(productTable);
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        sMSearch4 = new lk.jiat.medicom.component.SMSearch();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        sMSearch1 = new lk.jiat.medicom.component.SMSearch();
        jLabel1 = new javax.swing.JLabel();
        seachProduct = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        productTable = new javax.swing.JTable();
        background1 = new lk.jiat.medicom.component.Background();
        update = new javax.swing.JToggleButton();
        pid = new javax.swing.JTextField();
        pname = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        pcategory = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        psubcategory = new javax.swing.JComboBox<>();
        save = new javax.swing.JToggleButton();
        activate = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel10.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("Product Management");

        sMSearch4.setPreferredSize(new java.awt.Dimension(45, 45));

        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/bell.png"))); // NOI18N

        javax.swing.GroupLayout sMSearch4Layout = new javax.swing.GroupLayout(sMSearch4);
        sMSearch4.setLayout(sMSearch4Layout);
        sMSearch4Layout.setHorizontalGroup(
            sMSearch4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                .addContainerGap())
        );
        sMSearch4Layout.setVerticalGroup(
            sMSearch4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel5.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(153, 153, 153));
        jLabel5.setText("Dashboard / Product Management");

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/search (1).png"))); // NOI18N

        seachProduct.setBackground(new java.awt.Color(246, 246, 246));
        seachProduct.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        seachProduct.setForeground(new java.awt.Color(102, 102, 102));
        seachProduct.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(246, 246, 246)));
        seachProduct.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                seachProductActionPerformed(evt);
            }
        });
        seachProduct.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                seachProductKeyPressed(evt);
            }
        });

        javax.swing.GroupLayout sMSearch1Layout = new javax.swing.GroupLayout(sMSearch1);
        sMSearch1.setLayout(sMSearch1Layout);
        sMSearch1Layout.setHorizontalGroup(
            sMSearch1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(seachProduct)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        sMSearch1Layout.setVerticalGroup(
            sMSearch1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch1Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(seachProduct)
        );

        productTable.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        productTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Product Code", "Product Name", "Category", "Sub Category", "Registered Date", "Status"
            }
        ));
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                productTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(productTable);

        update.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        update.setForeground(new java.awt.Color(0, 204, 102));
        update.setText("Update");
        update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateActionPerformed(evt);
            }
        });

        pid.setEditable(false);
        pid.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        pid.setText("Product ID");

        pname.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setText("Product Name");

        jLabel3.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 102, 102));
        jLabel3.setText("Select Category");

        jLabel12.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(153, 153, 153));
        jLabel12.setText("* To Register a product please fill out the above form and click SAVE to Register it ");

        pcategory.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        pcategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Category" }));
        pcategory.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 224, 224)));
        pcategory.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                pcategoryItemStateChanged(evt);
            }
        });

        jLabel15.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(102, 102, 102));
        jLabel15.setText("Select Sub Category");

        psubcategory.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        psubcategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Category" }));
        psubcategory.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 224, 224)));

        save.setBackground(new java.awt.Color(131, 198, 148));
        save.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        save.setForeground(new java.awt.Color(255, 255, 255));
        save.setText("Save Product");
        save.setBorderPainted(false);
        save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveActionPerformed(evt);
            }
        });

        activate.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        activate.setForeground(new java.awt.Color(0, 102, 153));
        activate.setText("De-Activate");
        activate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                activateActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout background1Layout = new javax.swing.GroupLayout(background1);
        background1.setLayout(background1Layout);
        background1Layout.setHorizontalGroup(
            background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background1Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addGroup(background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 322, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(psubcategory, javax.swing.GroupLayout.Alignment.LEADING, 0, 322, Short.MAX_VALUE)
                            .addComponent(pcategory, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(pname, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pid, javax.swing.GroupLayout.Alignment.LEADING)))
                    .addComponent(save, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(update, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(activate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(21, 21, 21))
        );
        background1Layout.setVerticalGroup(
            background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(pid, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pname, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pcategory, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(psubcategory, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                .addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(update, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(activate, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(sMSearch4, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(background1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 861, Short.MAX_VALUE)
                    .addComponent(sMSearch1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(sMSearch4, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel5))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(sMSearch1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)))
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(background1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void pcategoryItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_pcategoryItemStateChanged
        String selectedCategory = (String) pcategory.getSelectedItem();
        if (!"Select Category".equals(selectedCategory)) {
            String categoryId = categoriesMap.get(selectedCategory);
            loadSubCategories(categoryId);
        } else {
            psubcategory.setModel(new DefaultComboBoxModel(new String[]{"Select Sub Category"}));
        }
    }//GEN-LAST:event_pcategoryItemStateChanged

    private void saveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveActionPerformed
        String pid = this.pid.getText().trim();
        String pname = this.pname.getText().trim();
        String selectedCategory = (String) pcategory.getSelectedItem();
        String selectedSubCategory = (String) psubcategory.getSelectedItem();

        if (pid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Valid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (pname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Product Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if ("Select Category".equals(selectedCategory)) {
            JOptionPane.showMessageDialog(this, "Please Select a Category", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if ("Select Sub Category".equals(selectedSubCategory)) {
            JOptionPane.showMessageDialog(this, "Please Select a Sub Category", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `products` WHERE `product`='" + pname + "'");
                if (resultSet.next()) {
                    JOptionPane.showMessageDialog(this, "This Product Already Exists", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String formattedDate = sdf.format(new Date());

                    MySQL.iud("INSERT INTO `products` (`id`, `product`, `category_id`, `sub_category_id`, `registered_date`, `status`)"
                            + "VALUES ('" + pid + "','" + pname + "','" + categoriesMap.get(selectedCategory) + "','" + subcategoryMap.get(selectedSubCategory) + "','" + formattedDate + "','1')");

                    JOptionPane.showMessageDialog(this, "Product Added Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts();
                    reset();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error Adding Product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

    }//GEN-LAST:event_saveActionPerformed

    private void productTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_productTableMouseClicked
        int row = productTable.getSelectedRow();
        pid.setText(String.valueOf(productTable.getValueAt(row, 0)));
        pname.setText(String.valueOf(productTable.getValueAt(row, 1)));
        pcategory.setSelectedItem(String.valueOf(productTable.getValueAt(row, 2)));
        psubcategory.setSelectedItem(String.valueOf(productTable.getValueAt(row, 3)));
        save.setEnabled(false);
        update.setEnabled(true);
        activate.setEnabled(true);
    }//GEN-LAST:event_productTableMouseClicked

    private void updateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateActionPerformed
        String pid = this.pid.getText();
        String pname = this.pname.getText();
        String selectedCategory = (String) pcategory.getSelectedItem();
        String selectedSubCategory = (String) psubcategory.getSelectedItem();

        if (pid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Valid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (pname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Product Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if ("Select Category".equals(selectedCategory)) {
            JOptionPane.showMessageDialog(this, "Please Select a Category", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if ("Select Sub Category".equals(selectedSubCategory)) {
            JOptionPane.showMessageDialog(this, "Please Select a Sub Category", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `products` WHERE `product`='" + pname + "' AND `id` != '" + pid + "'");
                if (resultSet.next()) {
                    JOptionPane.showMessageDialog(this, "This Product Already Exists", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    MySQL.iud("UPDATE `products` SET `product` = '" + pname + "', `category_id` = '" + categoriesMap.get(selectedCategory) + "', `sub_category_id` = '" + subcategoryMap.get(selectedSubCategory) + "' WHERE `id` = '" + pid + "'");

                    JOptionPane.showMessageDialog(this, "Product Updated Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts();
                    reset();
                    save.setEnabled(true);
                    activate.setEnabled(false);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error Updating Product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

    }//GEN-LAST:event_updateActionPerformed

    private void activateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_activateActionPerformed
        String pid = this.pid.getText().trim();
        String pname = this.pname.getText().trim();
        if (pid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (pname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Product Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `products` WHERE `id`='" + pid + "' AND `product`='" + pname + "'");
                if (resultSet.next()) {
                    int currentStatus = resultSet.getInt("status");
                    int newStatus = (currentStatus == 1) ? 2 : 1;
                    MySQL.iud("UPDATE `products` SET `status` = '" + newStatus + "' WHERE `id` = '" + pid + "'");
                    String statusMessage = (newStatus == 1) ? "Activated" : "De-activated";
                    JOptionPane.showMessageDialog(this, "Product " + statusMessage + " Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    reset();
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(this, "Product Not Found", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error Updating Product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_activateActionPerformed

    private void seachProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_seachProductActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_seachProductActionPerformed

    private void seachProductKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_seachProductKeyPressed
        String searchProduct = seachProduct.getText();
        searchProduct(searchProduct);
    }//GEN-LAST:event_seachProductKeyPressed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton activate;
    private lk.jiat.medicom.component.Background background1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<String> pcategory;
    private javax.swing.JTextField pid;
    private javax.swing.JTextField pname;
    private javax.swing.JTable productTable;
    private javax.swing.JComboBox<String> psubcategory;
    private lk.jiat.medicom.component.SMSearch sMSearch1;
    private lk.jiat.medicom.component.SMSearch sMSearch4;
    private javax.swing.JToggleButton save;
    private javax.swing.JTextField seachProduct;
    private javax.swing.JToggleButton update;
    // End of variables declaration//GEN-END:variables
}
