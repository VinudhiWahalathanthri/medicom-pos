/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package lk.jiat.medicom.panels;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import lk.jiat.medicom.connection.MySQL;
import lk.jiat.medicom.dialog.Company;
import lk.jiat.medicom.dialog.Suppliers;
import lk.jiat.medicom.gui.AdminDashboard;
import lk.jiat.medicom.modal.GRNitem;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRTableModelDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author Vinudhi
 */
public class Purchase extends javax.swing.JPanel {

    private final AdminDashboard adminDashboard;
    HashMap<String, GRNitem> grnitems = new HashMap<>();

    private String supplierId;
    private String productId;

    public Purchase(AdminDashboard adminDashboard) {
        initComponents();
        this.adminDashboard = adminDashboard;
        loadGRN();
        updateTable();
        updateTable2();
        generateGRNNumber();
        loadGRNHistory();
        jButton5.setEnabled(false);
    }

    private void resetFields() {
        sid.setText("-");
        sname.setText("-");
        semail.setText("-");
        smobile.setText("-");
        scompany.setText("-");
        pname.setText("");
        pid.setText("");
        pcat.setText("");
        quantity.setText("");
        bp.setText("");
        sp.setText("");
        mfd.setDate(null);
        exp.setDate(null);
        generateGRNNumber();
    }

    private void generateGRNNumber() {
        long id = System.currentTimeMillis();
        grn_id.setText("GRN_" + String.valueOf(id));
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
        sid.setText(supplierId);
    }

    public void setSupplierName(String name) {
        this.sname.setText(name);
    }

    public void setMobile(String mobile) {
        this.smobile.setText(mobile);
    }

    public void setEmail(String email) {
        this.semail.setText(email);
    }

    public void setCompany(String company) {
        this.scompany.setText(company);
    }

    public void mobileGrabFocus() {
        mobile.grabFocus();
    }

    // Products Data
    public void setProductId(String productId) {
        this.productId = productId;
        pid.setText(productId);
    }

    public void setProductName(String name) {
        this.pname.setText(name);
    }

    public void setProductCategory(String category) {
        this.pcat.setText(category);
    }

    private void updateTable2() {
        JTableHeader tableHeader = GrnHistory.getTableHeader();
        tableHeader.setFont(new Font("Fredoka", Font.PLAIN, 12));
        tableHeader.setBackground(new Color(131, 198, 148));

        tableHeader.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(new Font("Fredoka", Font.PLAIN, 13));
                c.setBackground(new Color(131, 198, 148));
                c.setForeground(Color.WHITE);
                return c;
            }
        });

        SwingUtilities.updateComponentTreeUI(GrnHistory);
    }

    private void updateTable() {
        JTableHeader tableHeader = jTable2.getTableHeader();
        tableHeader.setFont(new Font("Fredoka", Font.PLAIN, 12));
        tableHeader.setBackground(new Color(131, 198, 148));

        tableHeader.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(new Font("Fredoka", Font.PLAIN, 13));
                c.setBackground(new Color(131, 198, 148));
                c.setForeground(Color.WHITE);
                return c;
            }
        });

        SwingUtilities.updateComponentTreeUI(jTable2);
    }

    private void loadGRNHistory() {
        try {
            String query = "SELECT grn.id AS grn_id, products.id AS product_id, products.product AS product_name, "
                    + "grn_item.id AS grn_item_id, category.category AS category_name, grn_item.buying_price AS buying_price, "
                    + "grn_item.qty AS quantity, grn.date_time AS datetime, "
                    + "grn_item.stock_id AS stockId,"
                    + "CONCAT(suppliers.first_name, ' ', suppliers.last_name) AS supplier_name "
                    + "FROM grn_item "
                    + "INNER JOIN stock ON grn_item.stock_id = stock.id "
                    + "INNER JOIN products ON stock.products_id = products.id "
                    + "INNER JOIN category ON products.category_id = category.id "
                    + "INNER JOIN grn ON grn_item.grn_id = grn.id "
                    + "INNER JOIN suppliers ON grn.suppliers_id = suppliers.id";

            ResultSet resultSet = MySQL.search(query);

            DefaultTableModel model = (DefaultTableModel) GrnHistory.getModel();
            model.setRowCount(0);

            while (resultSet.next()) {
                Vector<String> row = new Vector<>();

                row.add(resultSet.getString("grn_id"));
                row.add(resultSet.getString("supplier_name"));
                row.add(resultSet.getString("grn_item_id"));
                row.add(resultSet.getString("stockId"));
                row.add(resultSet.getString("product_name"));
                row.add(resultSet.getString("category_name"));
                row.add(resultSet.getString("buying_price"));
                row.add(resultSet.getString("quantity"));
                double buyingPrice = resultSet.getDouble("buying_price");
                int quantity = resultSet.getInt("quantity");
                double total = buyingPrice * quantity;
                row.add(String.valueOf(total));

                row.add(resultSet.getString("datetime"));
                model.addRow(row);
            }

            GrnHistory.setModel(model);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void searchGRNHistoryByDate() {
        Date date1 = jDateChooser1.getDate();
        Date date2 = jDateChooser2.getDate();

        if (date1 == null) {
            JOptionPane.showMessageDialog(this, "Please select a starting date", "Date", JOptionPane.INFORMATION_MESSAGE);
        } else if (date2 == null) {
            JOptionPane.showMessageDialog(this, "Please select an ending date", "Date", JOptionPane.INFORMATION_MESSAGE);
        } else if (date1.after(date2)) {
            JOptionPane.showMessageDialog(this, "Starting date is greater than the ending date", "Warning", JOptionPane.INFORMATION_MESSAGE);
        } else {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                String formattedDate1 = dateFormat.format(date1);
                String formattedDate2 = dateFormat.format(date2);

                String query = "SELECT grn.id AS grn_id, products.id AS product_id, products.product AS product_name, "
                        + "grn_item.id AS grn_item_id, category.category AS category_name, grn_item.buying_price AS buying_price, "
                        + "grn_item.qty AS quantity, grn.date_time AS datetime, "
                        + "grn_item.stock_id AS stockId, "
                        + "CONCAT(suppliers.first_name, ' ', suppliers.last_name) AS supplier_name "
                        + "FROM grn_item "
                        + "INNER JOIN stock ON grn_item.stock_id = stock.id "
                        + "INNER JOIN products ON stock.products_id = products.id "
                        + "INNER JOIN category ON products.category_id = category.id "
                        + "INNER JOIN grn ON grn_item.grn_id = grn.id "
                        + "INNER JOIN suppliers ON grn.suppliers_id = suppliers.id "
                        + "WHERE grn.date_time BETWEEN '" + formattedDate1 + "' AND '" + formattedDate2 + "' "
                        + "ORDER BY grn.date_time ASC";

                System.out.println("Executing Query: " + query);

                ResultSet resultSet = MySQL.search(query);

                DefaultTableModel model = (DefaultTableModel) GrnHistory.getModel();
                model.setRowCount(0);

                while (resultSet.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(resultSet.getString("grn_id"));
                    row.add(resultSet.getString("supplier_name"));
                    row.add(resultSet.getString("grn_item_id"));
                    row.add(resultSet.getString("stockId"));
                    row.add(resultSet.getString("product_name"));
                    row.add(resultSet.getString("category_name"));
                    row.add(resultSet.getString("buying_price"));
                    row.add(resultSet.getString("quantity"));

                    double buyingPrice = resultSet.getDouble("buying_price");
                    int quantity = resultSet.getInt("quantity");
                    double total = buyingPrice * quantity;
                    row.add(String.valueOf(total));

                    row.add(resultSet.getString("datetime"));
                    model.addRow(row);
                }

                GrnHistory.setModel(model);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error executing query: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadGRN() {

        DefaultTableModel dtm = (DefaultTableModel) jTable2.getModel();
        dtm.setRowCount(0);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        double total = 0;

        for (GRNitem item : grnitems.values()) {
            System.out.println("Loading item: " + item.getProductid());

            Vector<String> v = new Vector<>();
            v.add(item.getProductid());
            v.add(String.valueOf(item.getProductName()));
            v.add(String.valueOf(item.getCategory()));
            v.add(String.valueOf(item.getQty()));
            v.add(String.valueOf(item.getBuyingprice()));
            v.add(String.valueOf(item.getSellingprice()));
            v.add(sdf.format(item.getMfg()));
            v.add(sdf.format(item.getExp()));

            double itemTotal = item.getQty() * item.getBuyingprice();
            total += itemTotal;
            v.add(String.valueOf(itemTotal));

            dtm.addRow(v);
        }

        this.total.setText(String.valueOf(total));
        System.out.println("Total: " + total);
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
        sMSearch3 = new lk.jiat.medicom.component.SMSearch();
        jLabel6 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        GrnHistory = new javax.swing.JTable();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        jLabel2 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jButton4 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        grn_id = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        sMPanel1 = new lk.jiat.medicom.component.SMPanel();
        jLabel15 = new javax.swing.JLabel();
        name = new javax.swing.JLabel();
        something = new javax.swing.JLabel();
        email = new javax.swing.JLabel();
        jButton6 = new javax.swing.JButton();
        mobile = new javax.swing.JLabel();
        id = new javax.swing.JLabel();
        id1 = new javax.swing.JLabel();
        sid = new javax.swing.JLabel();
        sname = new javax.swing.JLabel();
        semail = new javax.swing.JLabel();
        smobile = new javax.swing.JLabel();
        scompany = new javax.swing.JLabel();
        sMPanel2 = new lk.jiat.medicom.component.SMPanel();
        jLabel20 = new javax.swing.JLabel();
        pid = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        pname = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel29 = new javax.swing.JLabel();
        pcat = new javax.swing.JTextField();
        mfd = new com.toedter.calendar.JDateChooser();
        exp = new com.toedter.calendar.JDateChooser();
        quantity = new javax.swing.JFormattedTextField();
        bp = new javax.swing.JFormattedTextField();
        sp = new javax.swing.JFormattedTextField();
        jPanel6 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        total = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        balance = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        payment_1 = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(1183, 800));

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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel10.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Good Recieve Notes");

        jLabel5.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 51, 51));
        jLabel5.setText("Dashboard / Purchase Management");

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        GrnHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "#GRN ID", "Supplier Name", "GRN Item Id", "Stock Id", "Product", "Category", "Buying Price", "Quantity", "Total", "Date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(GrnHistory);
        if (GrnHistory.getColumnModel().getColumnCount() > 0) {
            GrnHistory.getColumnModel().getColumn(0).setResizable(false);
            GrnHistory.getColumnModel().getColumn(1).setResizable(false);
            GrnHistory.getColumnModel().getColumn(2).setResizable(false);
            GrnHistory.getColumnModel().getColumn(3).setResizable(false);
            GrnHistory.getColumnModel().getColumn(4).setResizable(false);
            GrnHistory.getColumnModel().getColumn(5).setResizable(false);
            GrnHistory.getColumnModel().getColumn(6).setResizable(false);
            GrnHistory.getColumnModel().getColumn(7).setResizable(false);
            GrnHistory.getColumnModel().getColumn(8).setResizable(false);
            GrnHistory.getColumnModel().getColumn(9).setResizable(false);
        }

        jLabel2.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel2.setText("By GRN Issued Date :");

        jButton4.setBackground(new java.awt.Color(238, 238, 238));
        jButton4.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 51, 51));
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/reload (2).png"))); // NOI18N
        jButton4.setBorderPainted(false);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(153, 153, 153));
        jLabel8.setText("To");

        jButton1.setBackground(new java.awt.Color(131, 198, 148));
        jButton1.setFont(new java.awt.Font("Fredoka Medium", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Search");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1289, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 1, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel4Layout.createSequentialGroup()
                                    .addGap(9, 9, 9)
                                    .addComponent(jLabel8))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 1, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 604, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("View All GRNs", jPanel3);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel3.setFont(new java.awt.Font("Fredoka", 0, 16)); // NOI18N
        jLabel3.setText("Add New GRN");

        grn_id.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        grn_id.setForeground(new java.awt.Color(0, 153, 102));
        grn_id.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        grn_id.setText("# INVOICE_384758784783");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(153, 153, 153));
        jLabel4.setText("Add New Purchases from Suppliers from this page");

        jTable2.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Product id", "Product Name", "Category", "Qty", "Buying Price", "Selling Price", "MFD", "EXP", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(jTable2);
        if (jTable2.getColumnModel().getColumnCount() > 0) {
            jTable2.getColumnModel().getColumn(0).setResizable(false);
            jTable2.getColumnModel().getColumn(1).setResizable(false);
            jTable2.getColumnModel().getColumn(2).setResizable(false);
            jTable2.getColumnModel().getColumn(3).setResizable(false);
            jTable2.getColumnModel().getColumn(4).setResizable(false);
            jTable2.getColumnModel().getColumn(5).setResizable(false);
            jTable2.getColumnModel().getColumn(6).setResizable(false);
            jTable2.getColumnModel().getColumn(7).setResizable(false);
            jTable2.getColumnModel().getColumn(8).setResizable(false);
        }

        sMPanel1.setBackground(new java.awt.Color(255, 249, 235));

        name.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        name.setText("Id");

        something.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        something.setText("Name");

        jButton6.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 153, 153));
        jButton6.setText("Select Supplier");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        mobile.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        mobile.setText("Email");

        id.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        id.setText("Mobile ");

        id1.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        id1.setText("Company");

        sid.setFont(new java.awt.Font("Poppins Medium", 2, 10)); // NOI18N
        sid.setText("-");

        sname.setFont(new java.awt.Font("Poppins Medium", 2, 10)); // NOI18N
        sname.setText("-");

        semail.setFont(new java.awt.Font("Poppins Medium", 2, 10)); // NOI18N
        semail.setText("-");

        smobile.setFont(new java.awt.Font("Poppins Medium", 2, 10)); // NOI18N
        smobile.setText("-");

        scompany.setFont(new java.awt.Font("Poppins Medium", 2, 10)); // NOI18N
        scompany.setText("-");

        javax.swing.GroupLayout sMPanel1Layout = new javax.swing.GroupLayout(sMPanel1);
        sMPanel1.setLayout(sMPanel1Layout);
        sMPanel1Layout.setHorizontalGroup(
            sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(email)
                    .addGroup(sMPanel1Layout.createSequentialGroup()
                        .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(sMPanel1Layout.createSequentialGroup()
                                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(sMPanel1Layout.createSequentialGroup()
                                            .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(id1, javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(name, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGap(59, 59, 59))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel1Layout.createSequentialGroup()
                                            .addComponent(mobile)
                                            .addGap(77, 77, 77)))
                                    .addGroup(sMPanel1Layout.createSequentialGroup()
                                        .addComponent(something)
                                        .addGap(77, 77, 77))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, sMPanel1Layout.createSequentialGroup()
                                        .addComponent(id)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(sid, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(sname, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(semail, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(smobile, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(scompany, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(277, 277, 277)
                        .addComponent(jLabel15)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sMPanel1Layout.setVerticalGroup(
            sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sMPanel1Layout.createSequentialGroup()
                        .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(name)
                            .addComponent(sid))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(something)
                        .addGap(0, 9, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel1Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addComponent(sname)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(email)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(mobile)
                    .addComponent(semail))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(id, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(smobile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(id1)
                    .addComponent(scompany))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        sMPanel2.setBackground(new java.awt.Color(243, 253, 240));

        jLabel20.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel20.setText("Product Id");

        pid.setEditable(false);

        jLabel21.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel21.setText("Product");

        pname.setEditable(false);

        jLabel23.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel23.setText("MFD Date");

        jLabel24.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel24.setText("Exp Date");

        jLabel25.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel25.setText("Selling Price");

        jButton3.setBackground(new java.awt.Color(155, 206, 159));
        jButton3.setFont(new java.awt.Font("Fredoka Medium", 0, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Add");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(105, 197, 136));
        jButton2.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("+");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel27.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel27.setText("Buying Price");

        jLabel28.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel28.setText("Qty");

        jLabel29.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel29.setText("Category");

        pcat.setEditable(false);

        mfd.setBackground(new java.awt.Color(243, 253, 240));

        quantity.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quantityActionPerformed(evt);
            }
        });

        bp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bpActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout sMPanel2Layout = new javax.swing.GroupLayout(sMPanel2);
        sMPanel2.setLayout(sMPanel2Layout);
        sMPanel2Layout.setHorizontalGroup(
            sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel2Layout.createSequentialGroup()
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, sMPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator1))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, sMPanel2Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(sMPanel2Layout.createSequentialGroup()
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel20)
                                    .addComponent(jLabel21)
                                    .addComponent(jLabel29))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 68, Short.MAX_VALUE)
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(pcat, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(pname, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel2Layout.createSequentialGroup()
                                        .addComponent(pid, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(sMPanel2Layout.createSequentialGroup()
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel27)
                                    .addComponent(jLabel28))
                                .addGap(57, 57, 57)
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(quantity, javax.swing.GroupLayout.DEFAULT_SIZE, 178, Short.MAX_VALUE)
                                    .addComponent(bp)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel2Layout.createSequentialGroup()
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel2Layout.createSequentialGroup()
                                            .addComponent(jLabel25)
                                            .addGap(57, 57, 57))
                                        .addGroup(sMPanel2Layout.createSequentialGroup()
                                            .addComponent(jLabel23)
                                            .addGap(68, 68, 68)))
                                    .addGroup(sMPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel24)
                                        .addGap(74, 74, 74)))
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(mfd, javax.swing.GroupLayout.DEFAULT_SIZE, 178, Short.MAX_VALUE)
                                    .addComponent(exp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(sp)))))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, sMPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(11, Short.MAX_VALUE))
        );
        sMPanel2Layout.setVerticalGroup(
            sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(pid, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(pname, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel29)
                    .addComponent(pcat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel23)
                    .addComponent(mfd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel24)
                    .addComponent(exp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(sp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel27)
                    .addComponent(bp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(quantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(244, 244, 244));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(236, 236, 236), 2));

        jLabel7.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel7.setText("Total Payments");

        total.setText("-");

        jLabel12.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel12.setText("Payment");

        jLabel13.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel13.setText("Balance");

        balance.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        balance.setText("-");

        jButton5.setBackground(new java.awt.Color(51, 51, 51));
        jButton5.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton5.setForeground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Save GRN");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        payment_1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                payment_1KeyPressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(total, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(balance, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(payment_1, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 283, Short.MAX_VALUE)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(total))
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(payment_1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13)
                            .addComponent(balance))
                        .addContainerGap(15, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15))))
        );

        jLabel22.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(102, 102, 102));
        jLabel22.setText("GRN ID");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(grn_id, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(sMPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sMPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 326, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(1, 1, 1))))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel22)))
                .addGap(84, 84, 84))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel22))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel3)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(grn_id, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(sMPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(sMPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 14, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 52, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Add New GRN", jPanel2);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(sMSearch3, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 1075, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(sMSearch3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 727, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 1310, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 780, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        SelectSupplier companyDialogue = new SelectSupplier(adminDashboard, true, this);
        companyDialogue.setLocationRelativeTo(adminDashboard);
        companyDialogue.setVisible(true);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        SelectProduct productDialogue = new SelectProduct(adminDashboard, true, this);
        productDialogue.setLocationRelativeTo(adminDashboard);
        productDialogue.setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        String pid = this.pid.getText();
        String product = pname.getText();
        String category = pcat.getText();
        String qtyString = quantity.getText();
        String buyingprice = bp.getText();
        String sellingprice = sp.getText();
        Date mfg = mfd.getDate();
        Date exp = this.exp.getDate();

        int qty = 0;
        try {
            qty = Integer.parseInt(qtyString);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Quantity", "WARNING", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (product.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select Product", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add Category", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Invalid Quantity", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else if (buyingprice.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add Buying Price", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else if (sellingprice.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add Selling Price", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else {
            double buyingPrice = 0;
            double sellingPrice = 0;
            try {
                buyingPrice = Double.parseDouble(buyingprice);
                sellingPrice = Double.parseDouble(sellingprice);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid Price Format", "WARNING", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!sellingprice.matches("[0-9]{1,13}(\\.[0-9]*)?")) {
                JOptionPane.showMessageDialog(this, "Invalid Selling Price", "WARNING", JOptionPane.WARNING_MESSAGE);
                return;
            } else if (!buyingprice.matches("[0-9]{1,13}(\\.[0-9]*)?")) {
                JOptionPane.showMessageDialog(this, "Invalid Buying Price", "WARNING", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (mfg == null) {
                JOptionPane.showMessageDialog(this, "Add Manufactured Date", "WARNING", JOptionPane.WARNING_MESSAGE);
            } else if (exp == null) {
                JOptionPane.showMessageDialog(this, "Add Expiration Date", "WARNING", JOptionPane.WARNING_MESSAGE);
            } else if (mfg.after(exp)) {
                JOptionPane.showMessageDialog(this, "Manufacturing date cannot be after expiration date", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            } else {
                GRNitem grnItem = new GRNitem();
                grnItem.setCategory(category);
                grnItem.setBuyingprice(buyingPrice);
                grnItem.setExp(exp);
                grnItem.setMfg(mfg);
                grnItem.setProductid(pid);
                grnItem.setQty(qty);
                grnItem.setSellingprice(sellingPrice);
                grnItem.setProductName(product);

                if (grnitems.get(product) == null) {
                    grnitems.put(product, grnItem);
                } else {
                    GRNitem found = grnitems.get(product);

                    if (found.getExp().equals(exp)
                            && found.getMfg().equals(mfg)
                            && Math.abs(found.getBuyingprice() - buyingPrice) < 1e-10
                            && Math.abs(found.getSellingprice() - sellingPrice) < 1e-10) {
                        found.setQty(found.getQty() + qty);
                    } else {
                        JOptionPane.showMessageDialog(this, "GRN Item Already Exists With Different Dates and Prices", "ERROR", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                loadGRN();
                this.pid.setText("");
                pname.setText("");
                pcat.setText("");
                this.quantity.setText("");
                bp.setText("");
                sp.setText("");
                mfd.setDate(null);
                this.exp.setDate(null);
            }
        }

    }//GEN-LAST:event_jButton3ActionPerformed

    private void bpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bpActionPerformed

    }//GEN-LAST:event_bpActionPerformed

    private void quantityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_quantityActionPerformed

    }//GEN-LAST:event_quantityActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        DefaultTableModel dt = (DefaultTableModel) GrnHistory.getModel();
        int row = dt.getRowCount();

        String supplier_id = sid.getText();
        String paid = payment_1.getText();

        if (supplier_id.equals("-")) {
            JOptionPane.showMessageDialog(this, "Please enter a Supplier ID", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        } else if (row <= 0) {
            JOptionPane.showMessageDialog(this, "Add Products to GRN before Saving", "Error", JOptionPane.WARNING_MESSAGE);
            jButton2.grabFocus();
            return;
        } else if (paid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add Paid Amount", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        } else {
            
           
        double paidAmount = 0.0;

        try {
            paidAmount = Double.parseDouble(paid);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format for paid amount", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

            try {

                String grnNumber = grn_id.getText();
                String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                double payment = Double.parseDouble(paid);

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

                MySQL.iud("INSERT INTO `grn` (`id`, `suppliers_id`, `date_time`, `paid_amount`) "
                        + "VALUES ('" + grnNumber + "','" + supplier_id + "','" + dateTime + "'," + payment + ")");

                for (GRNitem grnItem : grnitems.values()) {
                    ResultSet r = MySQL.search("SELECT * FROM `stock` WHERE "
                            + "`selling_price` = " + grnItem.getSellingprice() + " AND "
                            + "`mfd` = '" + sdf.format(grnItem.getMfg()) + "' AND "
                            + "`exp` = '" + sdf.format(grnItem.getExp()) + "' AND "
                            + "`products_id` = '" + grnItem.getProductid() + "'");

                    String stock_id = "0";

                    if (r.next()) {
                        int qty = r.getInt("qty");
                        int updatedQty = qty + grnItem.getQty();

                        MySQL.iud("UPDATE `stock` "
                                + "SET `qty` = " + updatedQty + " "
                                + "WHERE `id` = " + r.getString("id"));

                        stock_id = r.getString("id");
                    } else {
                        int qty = grnItem.getQty();

                        MySQL.iud("INSERT INTO `stock` "
                                + "(`selling_price`,`buying_price`, `qty`, `mfd`, `exp`, `products_id`) "
                                + "VALUES (" + grnItem.getSellingprice() + ", " + grnItem.getBuyingprice() + ","
                                + qty + ", "
                                + "'" + sdf.format(grnItem.getMfg()) + "', "
                                + "'" + sdf.format(grnItem.getExp()) + "', "
                                + "'" + grnItem.getProductid() + "')");

                        ResultSet r2 = MySQL.search("SELECT * FROM `stock` WHERE "
                                + "`selling_price` = '" + grnItem.getSellingprice() + "' AND "
                                + "`buying_price`= '" + grnItem.getBuyingprice() + "' AND "
                                + "`mfd` = '" + sdf.format(grnItem.getMfg()) + "' AND "
                                + "`exp` = '" + sdf.format(grnItem.getExp()) + "' AND "
                                + "`products_id` = '" + grnItem.getProductid() + "'");

                        if (r2.next()) {
                            stock_id = r2.getString("id");
                        }
                    }

                    MySQL.iud("INSERT INTO `grn_item` "
                            + "(`stock_id`, `qty`, `buying_price`, `grn_id`) "
                            + "VALUES (" + stock_id + ", " + grnItem.getQty() + ", "
                            + grnItem.getBuyingprice() + ", '" + grnNumber + "')");
                }

                JOptionPane.showMessageDialog(this, "GRN Added", "Success", JOptionPane.INFORMATION_MESSAGE);

                Map<String, Object> parameters = new HashMap<>();
                String supplier = sname.getText();
                parameters.put("Parameter1", supplier);
                parameters.put("Parameter2", grnNumber);
                parameters.put("Parameter3", dateTime.split(" ")[0]);
                parameters.put("Parameter4", "Admin");
                double total = Double.parseDouble(this.total.getText());
                parameters.put("Parameter5", String.format("%.2f", total));
                parameters.put("Parameter6", paid);
                double balanceAmount = Double.parseDouble(balance.getText());
                parameters.put("Parameter7", String.format("%.2f", balanceAmount));
                String company = scompany.getText();
                parameters.put("Parameter8", company);

                String filePath = "src\\lk\\jiat\\medicom\\reports\\GRN.jasper";
                JRTableModelDataSource dataSource = new JRTableModelDataSource(jTable2.getModel());

                try {
                    JasperPrint fillReport = JasperFillManager.fillReport(filePath, parameters, dataSource);
                    JasperViewer.viewReport(fillReport, false);
                } catch (JRException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format for paid amount", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }

        }

        resetFields();

    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTable2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable2MouseClicked
        if (evt.getClickCount() == 2) {

            int row = jTable2.getSelectedRow();

            if (row >= 0) {

                int response = JOptionPane.showConfirmDialog(this, "Delete Selected Item?", "UPDATE", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

                if (response == JOptionPane.YES_OPTION) {

                    String id = String.valueOf(jTable2.getValueAt(row, 0));
                    DefaultTableModel dtm = (DefaultTableModel) jTable2.getModel();

                    if (grnitems.containsKey(id)) {
                        grnitems.remove(id);
                        System.out.println("Removed item with ID: " + id);
                    } else {
                        System.out.println("Item with ID " + id + " not found in grnitems.");
                    }

                    dtm.removeRow(row);

                }
            }
        }

    }//GEN-LAST:event_jTable2MouseClicked

    private void payment_1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_payment_1KeyPressed
        String totalText = this.total.getText();
        String paymentText = payment_1.getText();

        if (!paymentText.matches("[0-9]{1,13}(\\.[0-9]*)?")) {
            balance.setText("Invalid");
            balance.setForeground(Color.RED);
        } else {

            double totalAmount = Double.parseDouble(totalText);
            double paymentAmount = Double.parseDouble(paymentText);

            double balanceAmount = paymentAmount - totalAmount;

            balance.setText(String.format("%.2f", balanceAmount));

            if (balanceAmount < 0) {
                balance.setForeground(Color.RED);
                jButton5.setEnabled(false);
            } else {
                balance.setForeground(Color.GREEN);
                jButton5.setEnabled(true);
            }
        }
    }//GEN-LAST:event_payment_1KeyPressed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        jDateChooser1.setDate(null);
        jDateChooser2.setDate(null);
        loadGRNHistory();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Date date1 = jDateChooser1.getDate();
        Date date2 = jDateChooser2.getDate();

        if (date1 == null) {
            JOptionPane.showMessageDialog(this, "Please select starting date", "Date", JOptionPane.INFORMATION_MESSAGE);
        } else if (date2 == null) {
            JOptionPane.showMessageDialog(this, "Please select ending date", "Date", JOptionPane.INFORMATION_MESSAGE);
        } else if (date1.after(date2)) {
            JOptionPane.showMessageDialog(this, "Starting date is greater-than the Ending date", "Warning", JOptionPane.INFORMATION_MESSAGE);
        } else {
            searchGRNHistoryByDate();
        }

    }//GEN-LAST:event_jButton1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable GrnHistory;
    private javax.swing.JLabel balance;
    private javax.swing.JFormattedTextField bp;
    private javax.swing.JLabel email;
    private com.toedter.calendar.JDateChooser exp;
    private javax.swing.JLabel grn_id;
    private javax.swing.JLabel id;
    private javax.swing.JLabel id1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable2;
    private com.toedter.calendar.JDateChooser mfd;
    private javax.swing.JLabel mobile;
    private javax.swing.JLabel name;
    private javax.swing.JTextField payment_1;
    private javax.swing.JTextField pcat;
    private javax.swing.JTextField pid;
    private javax.swing.JTextField pname;
    private javax.swing.JFormattedTextField quantity;
    private lk.jiat.medicom.component.SMPanel sMPanel1;
    private lk.jiat.medicom.component.SMPanel sMPanel2;
    private lk.jiat.medicom.component.SMSearch sMSearch3;
    private javax.swing.JLabel scompany;
    private javax.swing.JLabel semail;
    private javax.swing.JLabel sid;
    private javax.swing.JLabel smobile;
    private javax.swing.JLabel sname;
    private javax.swing.JLabel something;
    private javax.swing.JFormattedTextField sp;
    private javax.swing.JLabel total;
    // End of variables declaration//GEN-END:variables

}
