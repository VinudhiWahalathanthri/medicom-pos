/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package lk.jiat.medicom.panels;

import com.mysql.cj.protocol.x.ReusableOutputStream;
import com.mysql.cj.xdevapi.Result;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import lk.jiat.medicom.gui.AdminDashboard;
import lk.jiat.medicom.modal.invoiceItem;
import java.sql.SQLException;
import java.sql.ResultSet;
import javax.swing.DefaultComboBoxModel;
import lk.jiat.medicom.connection.MySQL;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRTableModelDataSource;
import net.sf.jasperreports.view.JasperViewer;

public class Invoice extends javax.swing.JPanel {

    private final Map<String, Integer> paymentMethodMap;

    private final AdminDashboard adminDashboard;
    HashMap<String, invoiceItem> invoiceMap = new HashMap<>();

    public Invoice(AdminDashboard adminDashboard) {
        initComponents();
        updateTable();
        this.adminDashboard = adminDashboard;
        generateInvoiceNumber();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = sdf.format(new Date());
        invoice_date.setText(formattedDate);
        this.paymentMethodMap = new HashMap<>();

        loadPaymentMethod();
        loadAllorders();
        updateTable();
        updateTable2();
    }

    private void generateInvoiceNumber() {
        long id = System.currentTimeMillis();
        invoice_id.setText("INVOICE_" + String.valueOf(id));
    }

    private void loadPaymentMethod() {
        try {

            ResultSet result = MySQL.search("SELECT * FROM `payment_method`");
            Vector<String> paymentList = new Vector<>();

            while (result.next()) {
                paymentList.add(result.getString("name"));
                this.paymentMethodMap.put(result.getString("name"), result.getInt("id"));
            }
            DefaultComboBoxModel modal = new DefaultComboBoxModel(paymentList);
            payment_method.setModel(modal);
        } catch (SQLException e) {
            throw new RuntimeException();
        }
    }

    private String productId;
    private String stockId;
    private String customerEmail;

    public void setProductId(String productId) {
        this.productId = productId;
        pid.setText(productId);
    }

    public void setProductName(String productName) {
        this.pname.setText(productName);
    }

    public void setProductCategory(String productCategory) {
        this.pcat.setText(productCategory);
    }

    public void setQty(String qty) {
        this.av_qty.setText(qty);
    }

    public void setPrice(String price) {
        this.selling_p.setText(price);
    }

    public void setStockId(String stockId) {
        this.stockId = stockId;
        stock_id.setText(stockId);
    }

    public void mobileGrabFocus() {
        ordered_qty.grabFocus();
    }

    /////////////Customer
    private String customerFname;
    private String customerLname;

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
        customer_email.setText(customerEmail);
    }

    public void setCustomerFname(String customerFname) {
        this.customerFname = customerFname;
        updateCustomerName();
    }

    public void setCustomerLname(String customerLname) {
        this.customerLname = customerLname;
        updateCustomerName();
    }

    private void updateCustomerName() {

        customer_name.setText(customerFname + " " + customerLname);
    }

    private void searchInvoicesByDate() {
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

                String query = "SELECT invoice.id AS invoice_id, products.id AS product_id, products.product AS product_name, "
                        + "stock.id AS stock_id, category.category AS category_name, invoice_item.qty AS quantity, "
                        + "invoice.date_time AS ordered_date, customers.first_name AS customer_first_name, "
                        + "customers.last_name AS customer_last_name "
                        + "FROM invoice_item "
                        + "INNER JOIN stock ON invoice_item.stock_id = stock.id "
                        + "INNER JOIN products ON stock.products_id = products.id "
                        + "INNER JOIN category ON products.category_id = category.id "
                        + "INNER JOIN invoice ON invoice_item.invoice_id = invoice.id "
                        + "INNER JOIN customers ON invoice.customers_email = customers.email "
                        + "WHERE invoice.date_time BETWEEN '" + formattedDate1 + "' AND '" + formattedDate2 + "' "
                        + "ORDER BY invoice.date_time ASC";

                ResultSet resultSet = MySQL.search(query);

                DefaultTableModel model = (DefaultTableModel) ordersTable.getModel();
                model.setRowCount(0);

                while (resultSet.next()) {
                    Vector<String> orderList = new Vector<>();
                    orderList.add(resultSet.getString("invoice_id"));
                    orderList.add(resultSet.getString("product_id"));
                    orderList.add(resultSet.getString("product_name"));
                    orderList.add(resultSet.getString("stock_id"));
                    orderList.add(resultSet.getString("category_name"));
                    orderList.add(resultSet.getString("quantity"));
                    String fullName = resultSet.getString("customer_first_name") + " " + resultSet.getString("customer_last_name");
                    orderList.add(fullName);
                    orderList.add(resultSet.getString("ordered_date"));
                    model.addRow(orderList);
                }

                ordersTable.setModel(model);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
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

    private void updateTable2() {
        JTableHeader tableHeader = ordersTable.getTableHeader();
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

        SwingUtilities.updateComponentTreeUI(ordersTable);
    }

    private void loadAllorders() {
        try {
            ResultSet resultset = MySQL.search("SELECT invoice.id AS invoice_id, products.id AS product_id, products.product AS product_name, "
                    + "stock.id AS stock_id, category.category AS category_name, invoice_item.qty AS quantity,invoice.date_time AS ordered_date, "
                    + "customers.first_name AS customer_first_name ,"
                    + "customers.last_name AS customer_last_name "
                    + "FROM invoice_item "
                    + "INNER JOIN stock ON invoice_item.stock_id = stock.id "
                    + "INNER JOIN products ON stock.products_id = products.id "
                    + "INNER JOIN category ON products.category_id = category.id "
                    + "INNER JOIN invoice ON invoice_item.invoice_id = invoice.id "
                    + "INNER JOIN customers ON invoice.customers_email = customers.email;");

            DefaultTableModel modal = (DefaultTableModel) ordersTable.getModel();
            modal.setRowCount(0);

            while (resultset.next()) {

                Vector<String> orderList = new Vector<>();

                orderList.add(resultset.getString("invoice_id"));
                orderList.add(resultset.getString("product_id"));
                orderList.add(resultset.getString("product_name"));
                orderList.add(resultset.getString("stock_id"));
                orderList.add(resultset.getString("category_name"));
                orderList.add(resultset.getString("quantity"));
                orderList.add(resultset.getString("customer_first_name") + "" + resultset.getString("customer_last_name"));
                orderList.add(resultset.getString("ordered_date"));
                modal.addRow(orderList);
            }

            ordersTable.setModel(modal);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double total = 0;
    private double discountAmount = 0;
    private double payment = 0;
    private double balance = 0;
    private String paymentMethod = "Cash";

    private void calculate() {

        if (discount.getText().isEmpty()) {
            discountAmount = 0;
        } else {
            try {
                discountAmount = Double.parseDouble(discount.getText()) / 100;
            } catch (NumberFormatException e) {
                discountAmount = 0;
                discount.setText("0");
            }
        }

        try {
            payment = paid.getText().isEmpty() ? 0 : Double.parseDouble(paid.getText());
        } catch (NumberFormatException e) {
            payment = 0;
            paid.setText("0");
        }

        try {
            total = Double.parseDouble(Total.getText());
        } catch (NumberFormatException e) {
            total = 0;
            Total.setText("0");
        }

        paymentMethod = String.valueOf(payment_method.getSelectedItem());

        double discountAmountValue = total * discountAmount;
        total -= discountAmountValue;

        if (paymentMethod.equals("Cash")) {
            balance = payment - total;
            paid.setEditable(true);

            save.setEnabled(balance >= 0);

        } else {
            payment = total;
            balance = 0;
            paid.setText(String.valueOf(payment));
            paid.setEditable(false);
            save.setEnabled(balance >= 0);
        }

        balance_amount.setText(String.valueOf(balance));

        if (balance < 0) {
            balance_amount.setForeground(Color.RED);
        } else {
            balance_amount.setForeground(Color.BLUE);
        }
    }

    private void loadInvoice() {

        DefaultTableModel dtm = (DefaultTableModel) jTable2.getModel();
        dtm.setRowCount(0);

        double total = 0;

        for (invoiceItem item : invoiceMap.values()) {

            Vector<Object> v = new Vector<>();
            v.add(item.getStockId());
            v.add(item.getProductId());
            v.add(item.getProductName());
            v.add(item.getCategory());
            v.add(String.valueOf(item.getQuantity()));
            v.add(String.valueOf(item.getSellingPrice()));

            double itemTotal = item.getQuantity() * item.getSellingPrice();
            total += itemTotal;
            v.add(String.valueOf(itemTotal));

            dtm.addRow(v);
        }

        Total.setText(String.valueOf(total));
        reset();
        calculate();
    }

    private void reset() {

        pid.setText("");
        pname.setText("");
        pcat.setText("");
        stock_id.setText("");
        av_qty.setText("");
        selling_p.setText("");
        ordered_qty.setText("");
        add.setEnabled(true);
    }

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
        jLabel2 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jButton1 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        ordersTable = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        jPanel5 = new javax.swing.JPanel();
        invoice_id = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        invoice_date = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        sMPanel2 = new lk.jiat.medicom.component.SMPanel();
        jLabel20 = new javax.swing.JLabel();
        pid = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        pname = new javax.swing.JTextField();
        add = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel29 = new javax.swing.JLabel();
        pcat = new javax.swing.JTextField();
        stock_id = new javax.swing.JTextField();
        jLabel36 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        av_qty = new javax.swing.JTextField();
        jSeparator2 = new javax.swing.JSeparator();
        selling_p = new javax.swing.JTextField();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        balance_amount = new javax.swing.JLabel();
        Total = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        payment_method = new javax.swing.JComboBox<>();
        ordered_qty = new javax.swing.JFormattedTextField();
        jLabel30 = new javax.swing.JLabel();
        paid = new javax.swing.JFormattedTextField();
        discount = new javax.swing.JTextField();
        save = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        customer_email = new javax.swing.JTextField();
        customer_name = new javax.swing.JTextField();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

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

        jLabel10.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("New Invoice Registration");

        jLabel5.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(153, 153, 153));
        jLabel5.setText("Dashboard / Customer Management");

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel2.setText("By Invoice Date :");

        jButton1.setBackground(new java.awt.Color(131, 198, 148));
        jButton1.setFont(new java.awt.Font("Fredoka Medium", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Search");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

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

        ordersTable.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        ordersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "# Invoice Id", "Product Id", "Product Name", "Stock Id", "Category", "Ordered Qty", "Customer", "Ordered Date"
            }
        ));
        jScrollPane1.setViewportView(ordersTable);

        jLabel3.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(153, 153, 153));
        jLabel3.setText("To");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1300, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGap(18, 18, 18)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(jLabel2))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jLabel3))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(27, 27, 27)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 480, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(13, Short.MAX_VALUE))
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

        jTabbedPane1.addTab("View All Invoices", jPanel3);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        invoice_id.setFont(new java.awt.Font("Inter SemiBold", 0, 20)); // NOI18N
        invoice_id.setForeground(new java.awt.Color(51, 51, 51));
        invoice_id.setText("Invoice ");

        jLabel31.setFont(new java.awt.Font("Inter SemiBold", 0, 12)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(51, 51, 51));
        jLabel31.setText("Order Date :");

        invoice_date.setFont(new java.awt.Font("Inter SemiBold", 0, 12)); // NOI18N
        invoice_date.setForeground(new java.awt.Color(153, 153, 153));

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Stock Id", "Product_id", "Product Name", "Category", "Ordered qty", "Selling Price", "Total"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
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
        }

        sMPanel2.setBackground(new java.awt.Color(243, 253, 240));

        jLabel20.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel20.setText("Product Id");

        pid.setEditable(false);

        jLabel21.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel21.setText("Product");

        pname.setEditable(false);

        add.setBackground(new java.awt.Color(155, 206, 159));
        add.setFont(new java.awt.Font("Fredoka Medium", 0, 14)); // NOI18N
        add.setForeground(new java.awt.Color(255, 255, 255));
        add.setText("Add");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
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

        jLabel29.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel29.setText("Category");

        pcat.setEditable(false);

        stock_id.setEditable(false);

        jLabel36.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel36.setText("Stock Id");

        jLabel38.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel38.setText("Available Qty");

        av_qty.setEditable(false);

        selling_p.setEditable(false);
        selling_p.setForeground(new java.awt.Color(0, 102, 153));

        jLabel39.setFont(new java.awt.Font("Fredoka", 0, 12)); // NOI18N
        jLabel39.setText("Selling Price");

        jLabel40.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel40.setText("Ordered Qty");

        jLabel22.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(0, 0, 0));
        jLabel22.setText("Subtotal");

        balance_amount.setFont(new java.awt.Font("Inter Medium", 0, 14)); // NOI18N
        balance_amount.setForeground(new java.awt.Color(0, 114, 250));
        balance_amount.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        balance_amount.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        Total.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        Total.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        Total.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        jLabel27.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(0, 0, 0));
        jLabel27.setText("Balance");

        jLabel28.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(0, 0, 0));
        jLabel28.setText("Discount");

        jLabel32.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel32.setText("2");
        jLabel32.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        jLabel33.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(0, 0, 0));
        jLabel33.setText("Payment Method");

        payment_method.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        payment_method.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                payment_methodItemStateChanged(evt);
            }
        });
        payment_method.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                payment_methodActionPerformed(evt);
            }
        });

        jLabel30.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(0, 0, 0));
        jLabel30.setText("Paid Amount");

        paid.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                paidKeyPressed(evt);
            }
        });

        discount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                discountActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout sMPanel2Layout = new javax.swing.GroupLayout(sMPanel2);
        sMPanel2.setLayout(sMPanel2Layout);
        sMPanel2Layout.setHorizontalGroup(
            sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(add, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel2Layout.createSequentialGroup()
                            .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel20)
                                .addComponent(jLabel21)
                                .addComponent(jLabel29)
                                .addComponent(jLabel36)
                                .addComponent(jLabel38)
                                .addComponent(jLabel39)
                                .addComponent(jLabel40))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                            .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMPanel2Layout.createSequentialGroup()
                                        .addComponent(pid, javax.swing.GroupLayout.DEFAULT_SIZE, 158, Short.MAX_VALUE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(pname)
                                    .addComponent(pcat)
                                    .addComponent(stock_id)
                                    .addComponent(av_qty)
                                    .addComponent(selling_p))
                                .addComponent(ordered_qty, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.TRAILING))
                    .addGroup(sMPanel2Layout.createSequentialGroup()
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel22)
                            .addComponent(jLabel33)
                            .addComponent(jLabel28)
                            .addComponent(jLabel30)
                            .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(38, 38, 38)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(Total, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(balance_amount, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(payment_method, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(discount)
                            .addComponent(paid))))
                .addGap(62, 62, 62)
                .addComponent(jLabel32)
                .addContainerGap())
        );
        sMPanel2Layout.setVerticalGroup(
            sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(pid, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(pname, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel29)
                    .addComponent(pcat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel36)
                    .addComponent(stock_id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel38)
                    .addComponent(av_qty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel39)
                    .addComponent(selling_p, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel40)
                    .addComponent(ordered_qty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(add)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sMPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel32)
                        .addGap(133, 133, 133))
                    .addGroup(sMPanel2Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel22)
                            .addComponent(Total, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(payment_method, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel28)
                            .addComponent(discount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel30)
                            .addComponent(paid, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel27)
                            .addComponent(balance_amount, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        save.setBackground(new java.awt.Color(51, 51, 51));
        save.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        save.setForeground(new java.awt.Color(255, 255, 255));
        save.setText("Save Invoice");
        save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveActionPerformed(evt);
            }
        });

        jButton6.setBackground(new java.awt.Color(0, 153, 153));
        jButton6.setFont(new java.awt.Font("Fredoka Medium", 0, 12)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 255, 255));
        jButton6.setText("Customer");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        customer_email.setEditable(false);

        customer_name.setEditable(false);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel31)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(invoice_date, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(invoice_id)
                    .addComponent(sMPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 347, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jButton6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(customer_email, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(customer_name, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addComponent(save, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 924, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(invoice_id)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel31, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(invoice_date, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(customer_email, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(customer_name, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sMPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane3)))
        );

        jTabbedPane1.addTab("Create New Invoice", jPanel5);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(sMSearch3, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(35, 35, 35))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(sMSearch3, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)))
                .addGap(22, 22, 22)
                .addComponent(jTabbedPane1)
                .addGap(29, 29, 29))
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

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        SelectStockProducts productDialogue = new SelectStockProducts(adminDashboard, true, this);
        productDialogue.setLocationRelativeTo(adminDashboard);
        productDialogue.setVisible(true);

    }//GEN-LAST:event_jButton2ActionPerformed

    private void addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addActionPerformed
        
        String customer = customer_email.getText();
        String stockid = stock_id.getText();
        String qty = ordered_qty.getText();
        String product = pname.getText();
        
        if (customer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select A Customer", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else if (stockid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select A Product", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else if (qty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add Quantity", "WARNING", JOptionPane.WARNING_MESSAGE);
        } else {

            int quantity = Integer.parseInt(qty);
            int avgquantity = Integer.parseInt(av_qty.getText());

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0", "WARNING", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (quantity > avgquantity) {
                JOptionPane.showMessageDialog(this, "Not enough quantity in stock. Available: " + avgquantity, "ERROR", JOptionPane.ERROR_MESSAGE);
                return;
            }
            invoiceItem item = new invoiceItem();
            item.setProductId(pid.getText());
            item.setStockId(stockid);
            item.setProductName(product);
            item.setCategory(pcat.getText());

            item.setQuantity(quantity);
            double sellingPrice = Double.parseDouble(selling_p.getText());
            item.setSellingPrice(sellingPrice);
            double total = quantity * sellingPrice;
            item.setTotal(String.valueOf(total));

            if (invoiceMap.get(stockid) == null) {
                invoiceMap.put(stockid, item);
            } else {
                invoiceItem found = invoiceMap.get(stockid);

                int option = JOptionPane.showConfirmDialog(this, "Do you want to update the Quantity of Product: " + product, "Message",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (option == JOptionPane.YES_OPTION) {
                    found.setQuantity(found.getQuantity() + quantity);

                    double updatedTotal = found.getQuantity() * sellingPrice;
                    found.setTotal(String.valueOf(updatedTotal));
                }
            }
            loadInvoice();
        }
    }//GEN-LAST:event_addActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
SelectCustomer selectCustomer = new SelectCustomer(adminDashboard, true, this);
        selectCustomer.setLocationRelativeTo(adminDashboard);
        selectCustomer.setVisible(true);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void payment_methodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_payment_methodActionPerformed

    }//GEN-LAST:event_payment_methodActionPerformed

    private void payment_methodItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_payment_methodItemStateChanged
        calculate();
    }//GEN-LAST:event_payment_methodItemStateChanged

    private void paidKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_paidKeyPressed
        calculate();
    }//GEN-LAST:event_paidKeyPressed

    private void discountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_discountActionPerformed
        calculate();
    }//GEN-LAST:event_discountActionPerformed

    private void saveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveActionPerformed

        try {
            String invoiceId = this.invoice_id.getText();
            String customerEmail = this.customer_email.getText();
            String customerName = this.customer_name.getText();
            String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

            String total = Total.getText();
            String payment = paid.getText();
            String method = String.valueOf(payment_method.getSelectedItem());
            String discount = this.discount.getText();
            String balance = this.balance_amount.getText();

            String invoiceQuery = "INSERT INTO `invoice` VALUES ('" + invoiceId + "','" + customerEmail + "','" + date + "','" + total + "','" + payment + "','" + paymentMethodMap.get(method) + "','" + discount + "','" + balance + "')";
            MySQL.iud(invoiceQuery);
            for (invoiceItem item : invoiceMap.values()) {
                String invoiceItemQuery = "INSERT INTO `invoice_item`(`stock_id`,`qty`,`total`,`invoice_id`) VALUES ('" + item.getStockId() + "','" + item.getQuantity() + "','" + item.getTotal() + "','" + invoiceId + "')";
                MySQL.iud(invoiceItemQuery);

                String stockUpdateQuery = "UPDATE `stock` SET `qty` = `qty` - '" + item.getQuantity() + "' WHERE `id` = '" + item.getStockId() + "'";
                MySQL.iud(stockUpdateQuery);
            }

            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("Parameter1", customerName);
            parameters.put("Parameter2", customerEmail);
            parameters.put("Parameter3", invoiceId);
            parameters.put("Parameter4", date);
            parameters.put("Parameter5", method);
            parameters.put("Parameter6", total);
            parameters.put("Parameter7", payment);
            parameters.put("Parameter8", discount);
            parameters.put("Parameter9", balance);

            String filePath = "src\\lk\\jiat\\medicom\\reports\\MedicomInvoice.jasper";
            JRTableModelDataSource dataSource = new JRTableModelDataSource(jTable2.getModel());
            try {
                JasperPrint fillReport = JasperFillManager.fillReport(filePath, parameters, dataSource);
                JasperViewer.viewReport(fillReport, false);
            } catch (JRException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error processing the invoice: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_saveActionPerformed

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
            searchInvoicesByDate();
        }


    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        jDateChooser1.setDate(null);
        jDateChooser2.setDate(null);
        loadAllorders();
    }//GEN-LAST:event_jButton4ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Total;
    private javax.swing.JButton add;
    private javax.swing.JTextField av_qty;
    private javax.swing.JLabel balance_amount;
    private javax.swing.JTextField customer_email;
    private javax.swing.JTextField customer_name;
    private javax.swing.JTextField discount;
    private javax.swing.JLabel invoice_date;
    private javax.swing.JLabel invoice_id;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton6;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable2;
    private javax.swing.JFormattedTextField ordered_qty;
    private javax.swing.JTable ordersTable;
    private javax.swing.JFormattedTextField paid;
    private javax.swing.JComboBox<String> payment_method;
    private javax.swing.JTextField pcat;
    private javax.swing.JTextField pid;
    private javax.swing.JTextField pname;
    private lk.jiat.medicom.component.SMPanel sMPanel2;
    private lk.jiat.medicom.component.SMSearch sMSearch3;
    private javax.swing.JButton save;
    private javax.swing.JTextField selling_p;
    private javax.swing.JTextField stock_id;
    // End of variables declaration//GEN-END:variables

}
