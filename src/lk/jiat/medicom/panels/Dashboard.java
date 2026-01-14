/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package lk.jiat.medicom.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.title.TextTitle;
import org.jfree.ui.HorizontalAlignment;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import lk.jiat.medicom.connection.MySQL;
import org.jfree.data.category.DefaultCategoryDataset;

public class Dashboard extends javax.swing.JPanel {

    private static String userType;
    private static String fname;
    private static String lname;
    
    
    public Dashboard(String userType, String fname, String lname) {
        initComponents();
        loadBarChart();
        loadCustomerCount();
        loadCategoryCount();
        loadEmployeeCount();
        loadProductCount();
        this.userType = userType;
        this.fname = fname;
        this.lname = lname;
        Name.setText(fname + " " + lname);
        double monthTotalPayments = getTotalPaymentsReceivedThisMonth();
        salesRevenue.setText("LKR" + " " + String.valueOf(monthTotalPayments));
    }
    
  
    private void loadBarChart() {

        DefaultCategoryDataset cd = new DefaultCategoryDataset();

        String[] monthsInOrder = {
            "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL",
            "AUG", "SEP", "OCT", "NOV", "DEC"
        };

        Map<String, Integer> monthCounts = new HashMap<>();
        for (String month : monthsInOrder) {
            monthCounts.put(month, 0);
        }

        try {
            ResultSet resultSet = MySQL.search("SELECT date_time FROM invoice");

            while (resultSet.next()) {
                Timestamp timestamp = resultSet.getTimestamp("date_time");

                if (timestamp != null) {
                    LocalDateTime dateTime = timestamp.toLocalDateTime();
                    String monthName = dateTime.getMonth().name();
                    String monthAbbreviation = monthName.substring(0, 3);

                    monthCounts.put(monthAbbreviation, monthCounts.getOrDefault(monthAbbreviation, 0) + 1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (String month : monthsInOrder) {
            int count = monthCounts.get(month);
            cd.setValue(count, "Amount", month);
        }

        JFreeChart chart = ChartFactory.createBarChart("Monthly Sales", "", "", cd, PlotOrientation.HORIZONTAL.VERTICAL, false, false, false);
        chart.getTitle().setFont(new Font("Inter", Font.BOLD, 15));

        TextTitle title = chart.getTitle();
        title.setHorizontalAlignment(HorizontalAlignment.LEFT);
        title.setMargin(0, 5, 10, 0);

        CategoryPlot cp = chart.getCategoryPlot();
        cp.setBackgroundPaint(Color.WHITE);
        cp.setOutlineVisible(false);

        CategoryAxis xAxis = cp.getDomainAxis();
        xAxis.setTickLabelFont(new Font("Inter", Font.BOLD, 13));

        ValueAxis yAxis = cp.getRangeAxis();
        yAxis.setTickLabelFont(new Font("Inter", Font.PLAIN, 13));

        BarRenderer br = (BarRenderer) cp.getRenderer();
        Color c = new Color(131, 198, 148);
        br.setSeriesPaint(0, c);
        br.setBarPainter(new StandardBarPainter());

        ChartPanel panel = new ChartPanel(chart);
        barChart1.removeAll();
        barChart1.add(panel, BorderLayout.CENTER);
        barChart1.validate();

        panel.setMouseWheelEnabled(false);
        panel.setZoomAroundAnchor(false);
        panel.setDomainZoomable(false);
        panel.setRangeZoomable(false);
        panel.setPopupMenu(null);
        panel.setDisplayToolTips(false);

    }

    private void loadProductCount() {
        try {
            String query = "SELECT COUNT(*) AS productCount FROM products";
            ResultSet resultSet = MySQL.search(query);
            if (resultSet.next()) {
                String count = String.valueOf(resultSet.getInt("productCount"));
                products.setText(count);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadCategoryCount() {
        try {
            String query = "SELECT COUNT(*) AS productCount FROM category";
            ResultSet resultSet = MySQL.search(query);
            if (resultSet.next()) {
                String count = String.valueOf(resultSet.getInt("productCount"));
                categories.setText(count);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadCustomerCount() {
        try {
            String query = "SELECT COUNT(*) AS productCount FROM customers";
            ResultSet resultSet = MySQL.search(query);
            if (resultSet.next()) {
                String count = String.valueOf(resultSet.getInt("productCount"));
                customers.setText(count);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadEmployeeCount() {
        try {
            String query = "SELECT COUNT(*) AS productCount FROM user";
            ResultSet resultSet = MySQL.search(query);
            if (resultSet.next()) {
                String count = String.valueOf(resultSet.getInt("productCount"));
                users.setText(count);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static double getTotalPaymentsReceivedToday() {
        double totalPayments = 0.0;
        String sql = "SELECT SUM(paid_amount) AS total_amount FROM invoice WHERE DATE(date_time) = CURDATE()";

        try (ResultSet resultSet = MySQL.search(sql)) {
            if (resultSet.next()) {
                totalPayments = resultSet.getDouble("total_amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return totalPayments;
    }

    public static double getTotalPaymentsReceivedThisMonth() {
        double totalPayments = 0.0;
        String sql = "SELECT SUM(paid_amount) AS total_amount FROM invoice WHERE YEAR(date_time) = YEAR(CURDATE()) AND MONTH(date_time) = MONTH(CURDATE())";

        try (ResultSet resultSet = MySQL.search(sql)) {
            if (resultSet.next()) {
                totalPayments = resultSet.getDouble("total_amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return totalPayments;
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        sMPanel1 = new lk.jiat.medicom.component.SMPanel();
        sMPanel2 = new lk.jiat.medicom.component.SMPanel();
        customers = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        background3 = new lk.jiat.medicom.component.Background();
        jLabel13 = new javax.swing.JLabel();
        sMPanel3 = new lk.jiat.medicom.component.SMPanel();
        sMPanel4 = new lk.jiat.medicom.component.SMPanel();
        products = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        background4 = new lk.jiat.medicom.component.Background();
        jLabel16 = new javax.swing.JLabel();
        background1 = new lk.jiat.medicom.component.Background();
        jLabel1 = new javax.swing.JLabel();
        Name = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        sMPanel7 = new lk.jiat.medicom.component.SMPanel();
        sMPanel8 = new lk.jiat.medicom.component.SMPanel();
        categories = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        background6 = new lk.jiat.medicom.component.Background();
        jLabel22 = new javax.swing.JLabel();
        sMSearch3 = new lk.jiat.medicom.component.SMSearch();
        jLabel6 = new javax.swing.JLabel();
        background2 = new lk.jiat.medicom.component.Background();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        salesRevenue = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        sMPanel5 = new lk.jiat.medicom.component.SMPanel();
        sMPanel6 = new lk.jiat.medicom.component.SMPanel();
        users = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        background5 = new lk.jiat.medicom.component.Background();
        jLabel19 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        barChart1 = new javax.swing.JPanel();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        sMPanel1.setBackground(new java.awt.Color(0, 153, 153));

        sMPanel2.setBackground(new java.awt.Color(255, 255, 255));

        customers.setFont(new java.awt.Font("Fredoka SemiBold", 0, 36)); // NOI18N
        customers.setText("2000");

        jLabel12.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel12.setText("Total Customer");

        background3.setBackground(new java.awt.Color(0, 153, 153));

        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/rating (1).png"))); // NOI18N

        javax.swing.GroupLayout background3Layout = new javax.swing.GroupLayout(background3);
        background3.setLayout(background3Layout);
        background3Layout.setHorizontalGroup(
            background3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );
        background3Layout.setVerticalGroup(
            background3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, 41, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout sMPanel2Layout = new javax.swing.GroupLayout(sMPanel2);
        sMPanel2.setLayout(sMPanel2Layout);
        sMPanel2Layout.setHorizontalGroup(
            sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(customers)
                    .addComponent(jLabel12))
                .addGap(26, 26, 26)
                .addComponent(background3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        sMPanel2Layout.setVerticalGroup(
            sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel2Layout.createSequentialGroup()
                .addGroup(sMPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sMPanel2Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(customers))
                    .addGroup(sMPanel2Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(background3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout sMPanel1Layout = new javax.swing.GroupLayout(sMPanel1);
        sMPanel1.setLayout(sMPanel1Layout);
        sMPanel1Layout.setHorizontalGroup(
            sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sMPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sMPanel1Layout.setVerticalGroup(
            sMPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel1Layout.createSequentialGroup()
                .addComponent(sMPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 9, Short.MAX_VALUE))
        );

        sMPanel3.setBackground(new java.awt.Color(255, 153, 153));

        sMPanel4.setBackground(new java.awt.Color(255, 255, 255));

        products.setFont(new java.awt.Font("Fredoka SemiBold", 0, 36)); // NOI18N
        products.setText("2000");

        jLabel15.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel15.setText("Total Products");

        background4.setBackground(new java.awt.Color(255, 153, 153));

        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/stethoscope.png"))); // NOI18N

        javax.swing.GroupLayout background4Layout = new javax.swing.GroupLayout(background4);
        background4.setLayout(background4Layout);
        background4Layout.setHorizontalGroup(
            background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );
        background4Layout.setVerticalGroup(
            background4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, 41, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout sMPanel4Layout = new javax.swing.GroupLayout(sMPanel4);
        sMPanel4.setLayout(sMPanel4Layout);
        sMPanel4Layout.setHorizontalGroup(
            sMPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel4Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(sMPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(products)
                    .addComponent(jLabel15))
                .addGap(26, 26, 26)
                .addComponent(background4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        sMPanel4Layout.setVerticalGroup(
            sMPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel4Layout.createSequentialGroup()
                .addGroup(sMPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sMPanel4Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(products))
                    .addGroup(sMPanel4Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(background4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout sMPanel3Layout = new javax.swing.GroupLayout(sMPanel3);
        sMPanel3.setLayout(sMPanel3Layout);
        sMPanel3Layout.setHorizontalGroup(
            sMPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sMPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sMPanel3Layout.setVerticalGroup(
            sMPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel3Layout.createSequentialGroup()
                .addComponent(sMPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 9, Short.MAX_VALUE))
        );

        background1.setBackground(new java.awt.Color(242, 248, 247));

        jLabel1.setFont(new java.awt.Font("Fredoka Medium", 1, 18)); // NOI18N
        jLabel1.setText("Welcome Back,");

        Name.setFont(new java.awt.Font("Fredoka Medium", 0, 24)); // NOI18N
        Name.setForeground(new java.awt.Color(0, 153, 153));
        Name.setText("Vinudhi Wahalathanthri");

        jLabel3.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(153, 153, 153));
        jLabel3.setText("Welcome to the Admin Dashboard,dear Admin. Here you can get access to the entire pharmacy sysytem and mange it");

        jLabel4.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(153, 153, 153));
        jLabel4.setText("By Navigating to the other pages you can get access to the rest of the dashboard");

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/images/logo2.png"))); // NOI18N

        javax.swing.GroupLayout background1Layout = new javax.swing.GroupLayout(background1);
        background1.setLayout(background1Layout);
        background1Layout.setHorizontalGroup(
            background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(background1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(background1Layout.createSequentialGroup()
                        .addGroup(background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(Name)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 230, Short.MAX_VALUE)
                        .addComponent(jLabel9)
                        .addGap(29, 29, 29))))
        );
        background1Layout.setVerticalGroup(
            background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(background1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(background1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Name)
                        .addGap(25, 25, 25)
                        .addComponent(jLabel3))
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        jLabel5.setFont(new java.awt.Font("Fredoka", 0, 10)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(153, 153, 153));
        jLabel5.setText("Dashboard / Home Page");

        sMPanel7.setBackground(new java.awt.Color(123, 197, 174));

        sMPanel8.setBackground(new java.awt.Color(255, 255, 255));

        categories.setFont(new java.awt.Font("Fredoka SemiBold", 0, 36)); // NOI18N
        categories.setText("2000");

        jLabel21.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel21.setText("Total Categories");

        background6.setBackground(new java.awt.Color(123, 197, 174));

        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/hand.png"))); // NOI18N

        javax.swing.GroupLayout background6Layout = new javax.swing.GroupLayout(background6);
        background6.setLayout(background6Layout);
        background6Layout.setHorizontalGroup(
            background6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );
        background6Layout.setVerticalGroup(
            background6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 41, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout sMPanel8Layout = new javax.swing.GroupLayout(sMPanel8);
        sMPanel8.setLayout(sMPanel8Layout);
        sMPanel8Layout.setHorizontalGroup(
            sMPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel8Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(sMPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(categories)
                    .addComponent(jLabel21))
                .addGap(26, 26, 26)
                .addComponent(background6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        sMPanel8Layout.setVerticalGroup(
            sMPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel8Layout.createSequentialGroup()
                .addGroup(sMPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sMPanel8Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(categories))
                    .addGroup(sMPanel8Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(background6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(32, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout sMPanel7Layout = new javax.swing.GroupLayout(sMPanel7);
        sMPanel7.setLayout(sMPanel7Layout);
        sMPanel7Layout.setHorizontalGroup(
            sMPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sMPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sMPanel7Layout.setVerticalGroup(
            sMPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel7Layout.createSequentialGroup()
                .addComponent(sMPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 9, Short.MAX_VALUE))
        );

        sMSearch3.setPreferredSize(new java.awt.Dimension(45, 45));

        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/bell.png"))); // NOI18N

        javax.swing.GroupLayout sMSearch3Layout = new javax.swing.GroupLayout(sMSearch3);
        sMSearch3.setLayout(sMSearch3Layout);
        sMSearch3Layout.setHorizontalGroup(
            sMSearch3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                .addContainerGap())
        );
        sMSearch3Layout.setVerticalGroup(
            sMSearch3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sMSearch3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                .addContainerGap())
        );

        background2.setBackground(new java.awt.Color(131, 198, 148));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/images/analytic.png"))); // NOI18N

        jLabel8.setFont(new java.awt.Font("Fredoka Medium", 0, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Sales Revenue");

        jSeparator2.setForeground(new java.awt.Color(255, 255, 255));

        salesRevenue.setFont(new java.awt.Font("Inter Medium", 1, 24)); // NOI18N
        salesRevenue.setForeground(new java.awt.Color(255, 255, 255));
        salesRevenue.setText("jLabel23");

        jLabel24.setForeground(new java.awt.Color(255, 255, 255));
        jLabel24.setText("For this Month");

        javax.swing.GroupLayout background2Layout = new javax.swing.GroupLayout(background2);
        background2.setLayout(background2Layout);
        background2Layout.setHorizontalGroup(
            background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background2Layout.createSequentialGroup()
                .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(background2Layout.createSequentialGroup()
                        .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(background2Layout.createSequentialGroup()
                                .addGap(25, 25, 25)
                                .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(background2Layout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jLabel8))
                                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(background2Layout.createSequentialGroup()
                                .addGap(31, 31, 31)
                                .addComponent(jLabel24)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background2Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(salesRevenue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        background2Layout.setVerticalGroup(
            background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(background2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(background2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(salesRevenue, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel24)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        sMPanel5.setBackground(new java.awt.Color(172, 209, 157));

        sMPanel6.setBackground(new java.awt.Color(255, 255, 255));

        users.setFont(new java.awt.Font("Fredoka SemiBold", 0, 36)); // NOI18N
        users.setText("2000");

        jLabel18.setFont(new java.awt.Font("Fredoka", 0, 14)); // NOI18N
        jLabel18.setText("Total Users");

        background5.setBackground(new java.awt.Color(172, 209, 157));

        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lk/jiat/medicom/icons/training.png"))); // NOI18N

        javax.swing.GroupLayout background5Layout = new javax.swing.GroupLayout(background5);
        background5.setLayout(background5Layout);
        background5Layout.setHorizontalGroup(
            background5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );
        background5Layout.setVerticalGroup(
            background5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, background5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 41, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout sMPanel6Layout = new javax.swing.GroupLayout(sMPanel6);
        sMPanel6.setLayout(sMPanel6Layout);
        sMPanel6Layout.setHorizontalGroup(
            sMPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel6Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(sMPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(users)
                    .addComponent(jLabel18))
                .addGap(26, 26, 26)
                .addComponent(background5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        sMPanel6Layout.setVerticalGroup(
            sMPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel6Layout.createSequentialGroup()
                .addGroup(sMPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sMPanel6Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(users))
                    .addGroup(sMPanel6Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(background5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(32, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout sMPanel5Layout = new javax.swing.GroupLayout(sMPanel5);
        sMPanel5.setLayout(sMPanel5Layout);
        sMPanel5Layout.setHorizontalGroup(
            sMPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sMPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sMPanel5Layout.setVerticalGroup(
            sMPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sMPanel5Layout.createSequentialGroup()
                .addComponent(sMPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 9, Short.MAX_VALUE))
        );

        jLabel10.setFont(new java.awt.Font("Fredoka Medium", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("Medicom Dashboard");

        barChart1.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(sMSearch3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap())
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(background1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(12, 12, 12)
                                .addComponent(background2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(sMPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(29, 29, 29)
                                        .addComponent(sMPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(sMPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(30, 30, 30)
                                        .addComponent(sMPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(27, 27, 27)
                                .addComponent(barChart1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(24, 24, 24))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5))
                    .addComponent(sMSearch3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(background2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(background1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(sMPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(sMPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(sMPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(sMPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(barChart1, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(146, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel2);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Name;
    private lk.jiat.medicom.component.Background background1;
    private lk.jiat.medicom.component.Background background2;
    private lk.jiat.medicom.component.Background background3;
    private lk.jiat.medicom.component.Background background4;
    private lk.jiat.medicom.component.Background background5;
    private lk.jiat.medicom.component.Background background6;
    private javax.swing.JPanel barChart1;
    private javax.swing.JLabel categories;
    private javax.swing.JLabel customers;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel products;
    private lk.jiat.medicom.component.SMPanel sMPanel1;
    private lk.jiat.medicom.component.SMPanel sMPanel2;
    private lk.jiat.medicom.component.SMPanel sMPanel3;
    private lk.jiat.medicom.component.SMPanel sMPanel4;
    private lk.jiat.medicom.component.SMPanel sMPanel5;
    private lk.jiat.medicom.component.SMPanel sMPanel6;
    private lk.jiat.medicom.component.SMPanel sMPanel7;
    private lk.jiat.medicom.component.SMPanel sMPanel8;
    private lk.jiat.medicom.component.SMSearch sMSearch3;
    private javax.swing.JLabel salesRevenue;
    private javax.swing.JLabel users;
    // End of variables declaration//GEN-END:variables
}
