/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package lk.jiat.medicom.panels;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import lk.jiat.medicom.connection.MySQL;

/**
 *
 * @author Vinudhi
 */
public class CategoryBrand extends javax.swing.JPanel {

    private final Map<String, String> categoriesMap;

    public static String generateUniqueId() {
        long timestamp = System.currentTimeMillis();
        return "Cat_" + timestamp;
    }

    public static String generateUniqueIdSub() {
        long timestamp = System.currentTimeMillis();
        return "SubCat_" + timestamp;
    }

    public CategoryBrand() {
        initComponents();
        updateTable();
        updateTable2();
        loadCategories();
        loadSubCategories();
        searchCategory.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search Category Here..");
        reset();
        reset2();
        activate.setEnabled(false);
        update.setEnabled(false);
        this.categoriesMap = new HashMap<>();
        categoryCombo();
    }

    private void reset() {
        category_name.setText("");
        String uniqueId = generateUniqueId();
        categoryId.setText(uniqueId);
        add.setEnabled(true);
    }

    private void reset2() {
        sub_cat.setText("");
        String uniqueId = generateUniqueIdSub();
        subcat_id.setText(uniqueId);
        add.setEnabled(true);
    }

    private void categoryCombo() {
        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `category`");
            Vector<String> categories = new Vector<>();
            categories.add("Select Category");

            while (resultset.next()) {
                categories.add(resultset.getString("category"));
                this.categoriesMap.put(resultset.getString("category"), resultset.getString("id"));
            }
            DefaultComboBoxModel<String> modal = new DefaultComboBoxModel<>(categories);
            category_combo.setModel(modal);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void searchCategory(String searchCategory) {

        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `category` WHERE `category` LIKE '%" + searchCategory + "%' ");

            DefaultTableModel modal = (DefaultTableModel) CategoryTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {
                Vector<Object> categorylist = new Vector<>();
                categorylist.add(resultset.getString("id"));
                categorylist.add(resultset.getString("category"));
                categorylist.add(resultset.getString("registered_date"));

                int status = resultset.getInt("status");

                if (status == 1) {
                    categorylist.add("Active");
                } else if (status == 2) {
                    categorylist.add("De-active");
                }

                modal.addRow(categorylist);
            }

            CategoryTable.setModel(modal);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadCategories() {

        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `category`");
            DefaultTableModel modal = (DefaultTableModel) CategoryTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {
                Vector<Object> categorylist = new Vector<>();
                categorylist.add(resultset.getString("id"));
                categorylist.add(resultset.getString("category"));
                categorylist.add(resultset.getString("registered_date"));

                int status = resultset.getInt("status");

                if (status == 1) {
                    categorylist.add("Active");
                } else if (status == 2) {
                    categorylist.add("De-active");
                }

                modal.addRow(categorylist);
            }

            CategoryTable.setModel(modal);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private void loadSubCategories() {

        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `sub_category` INNER JOIN `category` ON `sub_category`.`category_id`=`category`.`id`");
            DefaultTableModel modal = (DefaultTableModel) BrandTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {
                Vector<Object> subcategorylist = new Vector<>();
                subcategorylist.add(resultset.getString("id"));
                subcategorylist.add(resultset.getString("sub_category"));
                subcategorylist.add(resultset.getString("category"));
                subcategorylist.add(resultset.getString("registered_date"));
                modal.addRow(subcategorylist);

            }

            BrandTable.setModel(modal);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private void searchSub(String searchSub) {

        try {
            ResultSet resultset = MySQL.search("SELECT * FROM `sub_category` INNER JOIN `category` ON `sub_category`.`category_id`=`category`.`id` WHERE "
                    + "`sub_category` LIKE '%" + searchSub + "%'"
                    + "OR `category` LIKE '%" + searchSub + "%' ");

            DefaultTableModel modal = (DefaultTableModel) BrandTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {
                Vector<Object> subcategorylist = new Vector<>();
                subcategorylist.add(resultset.getString("id"));
                subcategorylist.add(resultset.getString("sub_category"));
                subcategorylist.add(resultset.getString("category"));
                subcategorylist.add(resultset.getString("registered_date"));

                modal.addRow(subcategorylist);
            }

            BrandTable.setModel(modal);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private void updateTable() {
        JTableHeader tableHeader = CategoryTable.getTableHeader();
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

        SwingUtilities.updateComponentTreeUI(CategoryTable);
    }

    private void updateTable2() {
        JTableHeader tableHeader = BrandTable.getTableHeader();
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

        SwingUtilities.updateComponentTreeUI(BrandTable);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        sMSearch3 = new lk.jiat.medicom.component.SMSearch();
        jLabel6 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        CategoryTable = new javax.swing.JTable();
        sMSearch2 = new lk.jiat.medicom.component.SMSearch();
        jLabel2 = new javax.swing.JLabel();
        searchCategory = new javax.swing.JTextField();
        background4 = new lk.jiat.medicom.component.Background();
        jToggleButton7 = new javax.swing.JToggleButton();
        jLabel24 = new javax.swing.JLabel();
        categoryId = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        category_name = new javax.swing.JTextField();
        add = new javax.swing.JButton();
        update = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        activate = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        background2 = new lk.jiat.medicom.component.Background();
        jToggleButton5 = new javax.swing.JToggleButton();
        jLabel9 = new javax.swing.JLabel();
        subcat_id = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        sub_cat = new javax.swing.JTextField();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        category_combo = new javax.swing.JComboBox<>();
        jLabel29 = new javax.swing.JLabel();
        sMSearch4 = new lk.jiat.medicom.component.SMSearch();
        jLabel16 = new javax.swing.JLabel();
        searchSub = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        BrandTable = new javax.swing.JTable();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel10.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 102, 102));
        jLabel10.setText("Category And Sub Category Registration");

        jLabel5.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(153, 153, 153));
        jLabel5.setText("Dashboard / Category And Sub Category Registration");

        sMSearch3.setPreferredSize(new java.awt.Dimension(45, 45));

        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/bell.png"))); // NOI18N

        javax.swing.GroupLayout sMSearch3Layout = new javax.swing.GroupLayout(sMSearch3);
        sMSearch3.setLayout(sMSearch3Layout);
        sMSearch3Layout.setHorizontalGroup(
            sMSearch3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                .addContainerGap())
        );
        sMSearch3Layout.setVerticalGroup(
            sMSearch3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        CategoryTable.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        CategoryTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Id", "Category", "Registered Date", "Status"
            }
        ));
        CategoryTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                CategoryTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(CategoryTable);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/search (1).png"))); // NOI18N

        searchCategory.setBackground(new java.awt.Color(246, 246, 246));
        searchCategory.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(246, 246, 246)));
        searchCategory.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                searchCategoryKeyPressed(evt);
            }
        });

        javax.swing.GroupLayout sMSearch2Layout = new javax.swing.GroupLayout(sMSearch2);
        sMSearch2.setLayout(sMSearch2Layout);
        sMSearch2Layout.setHorizontalGroup(
            sMSearch2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(searchCategory)
                .addGap(18, 18, 18)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        sMSearch2Layout.setVerticalGroup(
            sMSearch2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch2Layout.createSequentialGroup()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(searchCategory)
        );

        background4.setPreferredSize(new java.awt.Dimension(340, 526));

        jToggleButton7.setBackground(new java.awt.Color(246, 246, 246));
        jToggleButton7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/trash.png"))); // NOI18N
        jToggleButton7.setBorder(null);
        jToggleButton7.setBorderPainted(false);

        jLabel24.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel24.setText("Category ID");

        categoryId.setEditable(false);
        categoryId.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        categoryId.setText("Category Id");

        jLabel25.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel25.setText("Category Name");

        category_name.setText("jTextField4");

        add.setBackground(new java.awt.Color(131, 198, 148));
        add.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        add.setForeground(new java.awt.Color(255, 255, 255));
        add.setText("Add Category");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
            }
        });

        update.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        update.setForeground(new java.awt.Color(0, 153, 102));
        update.setText("Update Category");
        update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateActionPerformed(evt);
            }
        });

        jLabel26.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(102, 102, 102));
        jLabel26.setText("* To Register a Category Fill out the Form");

        jLabel27.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(102, 102, 102));
        jLabel27.setText("* Click Add Category to Register it to System");

        jLabel28.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(102, 102, 102));

        activate.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        activate.setForeground(new java.awt.Color(0, 102, 153));
        activate.setText("De-Activate");
        activate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                activateActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout background4Layout = new javax.swing.GroupLayout(background4);
        background4.setLayout(background4Layout);
        background4Layout.setHorizontalGroup(
            background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel26)
                        .addComponent(jLabel25)
                        .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, background4Layout.createSequentialGroup()
                                .addComponent(jLabel24)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jToggleButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(add, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 294, Short.MAX_VALUE)
                            .addComponent(category_name, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(categoryId, javax.swing.GroupLayout.Alignment.LEADING)))
                    .addGroup(background4Layout.createSequentialGroup()
                        .addComponent(activate, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(update, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        background4Layout.setVerticalGroup(
            background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel24)
                    .addComponent(jToggleButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(categoryId, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(category_name, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(add, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(update, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(activate, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55)
                .addComponent(jLabel28)
                .addGap(99, 99, 99)
                .addComponent(jLabel26)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel27)
                .addContainerGap(58, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(background4, javax.swing.GroupLayout.PREFERRED_SIZE, 328, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 749, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(sMSearch2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(background4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(sMSearch2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 477, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Category Registration", jPanel3);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        background2.setPreferredSize(new java.awt.Dimension(340, 526));

        jToggleButton5.setBackground(new java.awt.Color(246, 246, 246));
        jToggleButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/trash.png"))); // NOI18N
        jToggleButton5.setBorder(null);
        jToggleButton5.setBorderPainted(false);

        jLabel9.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel9.setText("Sub Category Id");

        subcat_id.setEditable(false);
        subcat_id.setText("Category id");

        jLabel12.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel12.setText("Category");

        sub_cat.setText("jTextField4");

        jButton3.setBackground(new java.awt.Color(131, 198, 148));
        jButton3.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Add Sub Category");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jButton4.setForeground(new java.awt.Color(0, 153, 102));
        jButton4.setText("Update Sub Category");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel13.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(102, 102, 102));
        jLabel13.setText("* To Register a Brand Fill out the Form");

        jLabel14.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(102, 102, 102));
        jLabel14.setText("* Click Add Brand to Register it to System");

        jLabel15.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(102, 102, 102));

        jLabel17.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel17.setText("Sub Category Name");

        category_combo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel29.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(102, 102, 102));
        jLabel29.setText("* Double click on Row to Select Brand Details");

        javax.swing.GroupLayout background2Layout = new javax.swing.GroupLayout(background2);
        background2.setLayout(background2Layout);
        background2Layout.setHorizontalGroup(
            background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13)
                    .addComponent(jLabel12)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(background2Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(253, 253, 253)
                        .addComponent(jToggleButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(subcat_id, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(category_combo, javax.swing.GroupLayout.Alignment.LEADING, 0, 294, Short.MAX_VALUE))
                    .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 294, Short.MAX_VALUE)
                        .addComponent(jButton3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(sub_cat, javax.swing.GroupLayout.Alignment.LEADING)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        background2Layout.setVerticalGroup(
            background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel9)
                    .addComponent(jToggleButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(subcat_id, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(category_combo, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sub_cat, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel29)
                .addContainerGap(92, Short.MAX_VALUE))
        );

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/search (1).png"))); // NOI18N

        searchSub.setBackground(new java.awt.Color(246, 246, 246));
        searchSub.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(246, 246, 246)));
        searchSub.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                searchSubKeyPressed(evt);
            }
        });

        javax.swing.GroupLayout sMSearch4Layout = new javax.swing.GroupLayout(sMSearch4);
        sMSearch4.setLayout(sMSearch4Layout);
        sMSearch4Layout.setHorizontalGroup(
            sMSearch4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(searchSub)
                .addGap(18, 18, 18)
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        sMSearch4Layout.setVerticalGroup(
            sMSearch4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMSearch4Layout.createSequentialGroup()
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(searchSub)
        );

        BrandTable.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        BrandTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Id", "Sub Category", "Category", "Registered Date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        BrandTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BrandTableMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(BrandTable);
        if (BrandTable.getColumnModel().getColumnCount() > 0) {
            BrandTable.getColumnModel().getColumn(0).setResizable(false);
            BrandTable.getColumnModel().getColumn(1).setResizable(false);
            BrandTable.getColumnModel().getColumn(2).setResizable(false);
            BrandTable.getColumnModel().getColumn(3).setResizable(false);
        }

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(background2, javax.swing.GroupLayout.PREFERRED_SIZE, 328, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 753, Short.MAX_VALUE)
                    .addComponent(sMSearch4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(sMSearch4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2))
                    .addComponent(background2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Sub Category", jPanel2);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(sMSearch3, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel10))))
                .addGap(36, 36, 36))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5))
                    .addComponent(sMSearch3, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 617, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(7, Short.MAX_VALUE))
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

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed

        String subCatId = subcat_id.getText();
        String subCategoryName = sub_cat.getText();
        String category = String.valueOf(category_combo.getSelectedItem());

        if (subCatId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (subCategoryName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Sub Category Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (category.equals("Select Category")) {
            JOptionPane.showMessageDialog(this, "Please Select a Category", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {

                ResultSet resultSet = MySQL.search("SELECT * FROM `sub_category` WHERE `sub_category`='" + subCategoryName + "' AND `id` != '" + subCatId + "'");

                if (resultSet.next()) {
                    JOptionPane.showMessageDialog(this, "This Sub Category Already Exists", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {

                    MySQL.iud("UPDATE `sub_category` SET `sub_category` = '" + subCategoryName + "' WHERE `id` = '" + subCatId + "'");

                    JOptionPane.showMessageDialog(this, "Sub Category Updated Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    reset2();
                    jButton3.setEnabled(true);
                    category_combo.setEnabled(true);
                    loadSubCategories();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new RuntimeException("Error updating sub-category", e);
            }
        }


    }//GEN-LAST:event_jButton4ActionPerformed

    private void addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addActionPerformed
        // TODO add your handling code here:
        String catId = categoryId.getText();
        String category_name = this.category_name.getText();

        if (catId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (category_name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Category Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {

            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `category` WHERE `category`='" + category_name + "'");
                if (resultSet.next()) {
                    JOptionPane.showMessageDialog(this, "This Category Already Exists", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String formattedDate = sdf.format(new Date());

                    MySQL.iud("INSERT INTO `category` (`id`,`category`,`registered_date`,`status`)"
                            + "VALUES('" + catId + "','" + category_name + "','" + formattedDate + "','1')");

                    JOptionPane.showMessageDialog(this, "Category Added Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    reset();
                    loadCategories();
                }
            } catch (SQLException e) {
                throw new RuntimeException();
            }

        }

    }//GEN-LAST:event_addActionPerformed

    private void searchCategoryKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchCategoryKeyPressed
        String searchCategory = this.searchCategory.getText();
        searchCategory(searchCategory);
    }//GEN-LAST:event_searchCategoryKeyPressed

    private void CategoryTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_CategoryTableMouseClicked
        int row = CategoryTable.getSelectedRow();
        categoryId.setText(String.valueOf(CategoryTable.getValueAt(row, 0)));
        category_name.setText(String.valueOf(CategoryTable.getValueAt(row, 1)));
        add.setEnabled(false);
        activate.setEnabled(true);
        update.setEnabled(true);
    }//GEN-LAST:event_CategoryTableMouseClicked

    private void updateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateActionPerformed
        String catId = categoryId.getText();
        String category_name = this.category_name.getText();
        if (catId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (category_name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Category Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `category` WHERE `category`='" + category_name + "'");
                if (resultSet.next()) {
                    JOptionPane.showMessageDialog(this, "This Category Already Exists", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    MySQL.iud("UPDATE `category` SET `category` = '" + category_name + "' WHERE `id` = '" + catId + "'");
                    JOptionPane.showMessageDialog(this, "Category Updated Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    reset();
                    add.setEnabled(true);
                    activate.setEnabled(false);
                    loadCategories();
                }
            } catch (SQLException e) {
                throw new RuntimeException();
            }

        }
    }//GEN-LAST:event_updateActionPerformed

    private void activateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_activateActionPerformed
        String catId = categoryId.getText();
        String category_name = this.category_name.getText();

        if (catId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (category_name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Category Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `category` WHERE `id`='" + catId + "' AND `category`='" + category_name + "'");
                if (resultSet.next()) {
                    int currentStatus = resultSet.getInt("status");
                    int newStatus = (currentStatus == 1) ? 2 : 1;
                    MySQL.iud("UPDATE `category` SET `status` = '" + newStatus + "' WHERE `id` = '" + catId + "'");
                    String statusMessage = (newStatus == 1) ? "Activated" : "De-activated";
                    JOptionPane.showMessageDialog(this, "Category " + statusMessage + " Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    reset();
                    loadCategories();
                } else {
                    JOptionPane.showMessageDialog(this, "Category Not Found", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }//GEN-LAST:event_activateActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        String subCatId = subcat_id.getText().trim();
        String subCategoryName = sub_cat.getText().trim();
        String category = String.valueOf(category_combo.getSelectedItem());

        if (subCatId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Id", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (subCategoryName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please Enter Sub Category Name", "Warning", JOptionPane.WARNING_MESSAGE);
        } else if (category.equals("Select Category")) {
            JOptionPane.showMessageDialog(this, "Please Select a Category", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                ResultSet resultSet = MySQL.search("SELECT * FROM `sub_category` WHERE `sub_category`='" + subCategoryName + "'");
                if (resultSet.next()) {
                    JOptionPane.showMessageDialog(this, "This Sub Category Already Exists", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String formattedDate = sdf.format(new Date());

                    MySQL.iud("INSERT INTO `sub_category` (`id`, `sub_category`, `category_id`, `registered_date`)"
                            + "VALUES('" + subCatId + "', '" + subCategoryName + "', '" + categoriesMap.get(category) + "', '" + formattedDate + "')");

                    JOptionPane.showMessageDialog(this, "Sub Category Added Successfully", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                    reset2();
                    loadSubCategories();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void searchSubKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchSubKeyPressed
        String searchSub = this.searchSub.getText();
        searchSub(searchSub);
    }//GEN-LAST:event_searchSubKeyPressed

    private void BrandTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BrandTableMouseClicked
        int row = BrandTable.getSelectedRow();
        subcat_id.setText(String.valueOf(BrandTable.getValueAt(row, 0)));
        sub_cat.setText(String.valueOf(BrandTable.getValueAt(row, 1)));
        category_combo.setSelectedItem(String.valueOf(BrandTable.getValueAt(row, 2)));
        jButton3.setEnabled(false);
        category_combo.setEnabled(false);
    }//GEN-LAST:event_BrandTableMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable BrandTable;
    private javax.swing.JTable CategoryTable;
    private javax.swing.JButton activate;
    private javax.swing.JButton add;
    private lk.jiat.medicom.component.Background background2;
    private lk.jiat.medicom.component.Background background4;
    private javax.swing.JTextField categoryId;
    private javax.swing.JComboBox<String> category_combo;
    private javax.swing.JTextField category_name;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JToggleButton jToggleButton5;
    private javax.swing.JToggleButton jToggleButton7;
    private lk.jiat.medicom.component.SMSearch sMSearch2;
    private lk.jiat.medicom.component.SMSearch sMSearch3;
    private lk.jiat.medicom.component.SMSearch sMSearch4;
    private javax.swing.JTextField searchCategory;
    private javax.swing.JTextField searchSub;
    private javax.swing.JTextField sub_cat;
    private javax.swing.JTextField subcat_id;
    private javax.swing.JButton update;
    // End of variables declaration//GEN-END:variables
}
