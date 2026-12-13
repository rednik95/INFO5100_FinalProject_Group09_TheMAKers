/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.enterprise.Enterprise;
import business.organization.Organization;
import business.role.Role;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * @desc Enterprise Administrator WorkArea hub for managing internal
 * Organizations, Employees, and UserAccounts with live KPI summary cards and
 * an organization directory overview.
 *
 * @author Mayu
 */
public class EnterpriseAdminWorkAreaJPanel extends javax.swing.JPanel {

    private final JPanel container;
    private final Enterprise enterprise;
    private final EcoSystem system;

    // @desc Live KPI card value readouts and overview table
    private JLabel lblSubtitle;
    private JLabel lblOrgCountVal;
    private JLabel lblEmpCountVal;
    private JLabel lblAccCountVal;
    private JLabel lblReqCountVal;
    private DefaultTableModel overviewTableModel;

    public EnterpriseAdminWorkAreaJPanel(JPanel container, Enterprise enterprise, EcoSystem system) {
        this.container = container;
        this.enterprise = enterprise;
        this.system = system;
        initComponents();
        setupUI();
        refreshAll();
    }

    /**
     * @desc Builds the styled Enterprise Admin dashboard programmatically
     * without modifying NetBeans's guarded initComponents() block.
     */
    private void setupUI() {
        btnBack.setVisible(false);

        this.removeAll();
        this.setLayout(new BorderLayout(12, 12));
        this.setBorder(new EmptyBorder(14, 16, 14, 16));
        this.setBackground(new Color(248, 250, 252));

        // --- Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout(10, 4));
        headerPanel.setOpaque(false);

        jLabel1.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        jLabel1.setForeground(new Color(15, 23, 42));

        lblSubtitle = new JLabel("Manage internal departments, staff profiles, and role-based login credentials");
        lblSubtitle.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(71, 85, 105));

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        titleStack.add(jLabel1, BorderLayout.NORTH);
        titleStack.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());
        headerActions.add(btnRefresh);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);

        // --- Top KPI Summary Cards ---
        JPanel kpiStrip = new JPanel(new GridLayout(1, 4, 10, 10));
        kpiStrip.setOpaque(false);
        kpiStrip.setBorder(new EmptyBorder(6, 0, 2, 0));

        lblOrgCountVal = new JLabel("0");
        lblEmpCountVal = new JLabel("0");
        lblAccCountVal = new JLabel("0");
        lblReqCountVal = new JLabel("0");

        kpiStrip.add(createKpiCard("Organizations", lblOrgCountVal, new Color(15, 118, 110)));
        kpiStrip.add(createKpiCard("Total Employees", lblEmpCountVal, new Color(30, 58, 138)));
        kpiStrip.add(createKpiCard("User Accounts", lblAccCountVal, new Color(180, 83, 9)));
        kpiStrip.add(createKpiCard("Queued Work Requests", lblReqCountVal, new Color(153, 27, 27)));

        JPanel topWrapper = new JPanel(new BorderLayout(0, 6));
        topWrapper.setOpaque(false);
        topWrapper.add(headerPanel, BorderLayout.NORTH);
        topWrapper.add(kpiStrip, BorderLayout.SOUTH);

        // --- Center Live Enterprise Directory Overview ---
        overviewTableModel = new DefaultTableModel(
                new String[]{"ID", "Organization", "Supported Roles", "Employees", "Accounts", "Work Requests"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblOverview = new JTable(overviewTableModel);
        tblOverview.setRowHeight(24);
        tblOverview.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane overviewScroll = new JScrollPane(tblOverview);
        overviewScroll.setBorder(BorderFactory.createTitledBorder("Enterprise Organization Directory (Live Preview)"));
        overviewScroll.setPreferredSize(new Dimension(700, 195));

        // --- Bottom Management Action Hub ---
        JPanel actionsWrapper = new JPanel(new GridLayout(1, 3, 12, 0));
        actionsWrapper.setOpaque(false);
        actionsWrapper.setBorder(BorderFactory.createTitledBorder("Enterprise Management Modules"));

        btnManageOrganization.setText("Manage Organizations");
        btnManageEmployee.setText("Manage Employees");
        btnManageUserAccount.setText("Manage User Accounts");

        actionsWrapper.add(createActionCard(
                "Organizations",
                "Create, rename, or remove departments allowed for this enterprise.",
                btnManageOrganization
        ));
        actionsWrapper.add(createActionCard(
                "Employees",
                "Add, search, update, or remove staff profiles per organization.",
                btnManageEmployee
        ));
        actionsWrapper.add(createActionCard(
                "User Accounts",
                "Provision logins, assign roles, reset passwords, or remove accounts.",
                btnManageUserAccount
        ));

        this.add(topWrapper, BorderLayout.NORTH);
        this.add(overviewScroll, BorderLayout.CENTER);
        this.add(actionsWrapper, BorderLayout.SOUTH);

        // @desc Auto-refresh counts and table whenever returning via Back from a child CRUD panel
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refreshAll();
            }
        });

        this.revalidate();
        this.repaint();
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblHeading = new JLabel(title);
        lblHeading.setFont(new Font("Helvetica Neue", Font.PLAIN, 11));
        lblHeading.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 16));
        valueLabel.setForeground(accentColor);

        card.add(lblHeading, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createActionCard(String heading, String description, JButton actionButton) {
        JPanel card = new JPanel(new BorderLayout(6, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblTitle = new JLabel(heading);
        lblTitle.setFont(new Font("Helvetica Neue", Font.BOLD, 13));
        lblTitle.setForeground(new Color(15, 23, 42));

        JLabel lblDesc = new JLabel("<html><body style='width:170px;'>" + description + "</body></html>");
        lblDesc.setFont(new Font("Helvetica Neue", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(71, 85, 105));

        actionButton.setPreferredSize(new Dimension(180, 32));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);
        card.add(actionButton, BorderLayout.SOUTH);
        return card;
    }

    private void open(JPanel panel, String name) {
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.add(name, panel);
            ((CardLayout) container.getLayout()).next(container);
        }
    }

    private String formatRoles(Organization org) {
        if (org == null || org.getSupportedRole() == null || org.getSupportedRole().isEmpty()) {
            return "None";
        }
        StringBuilder sb = new StringBuilder();
        for (Role r : org.getSupportedRole()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(r.toString().replace("Role", ""));
        }
        return sb.toString();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        btnManageOrganization = new javax.swing.JButton();
        btnManageEmployee = new javax.swing.JButton();
        btnManageUserAccount = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel1.setText("Enterprise Administrator: ");

        btnManageOrganization.setText("Manage Organization");
        btnManageOrganization.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageOrganizationActionPerformed(evt);
            }
        });

        btnManageEmployee.setText("Manage Employee");
        btnManageEmployee.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageEmployeeActionPerformed(evt);
            }
        });

        btnManageUserAccount.setText("Manage User Account");
        btnManageUserAccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageUserAccountActionPerformed(evt);
            }
        });

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnManageUserAccount)
                    .addComponent(btnManageOrganization)
                    .addComponent(jLabel1)
                    .addComponent(btnManageEmployee))
                .addContainerGap(192, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBack)
                .addGap(28, 28, 28))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(jLabel1)
                .addGap(53, 53, 53)
                .addComponent(btnManageOrganization)
                .addGap(32, 32, 32)
                .addComponent(btnManageEmployee)
                .addGap(37, 37, 37)
                .addComponent(btnManageUserAccount)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 33, Short.MAX_VALUE)
                .addComponent(btnBack)
                .addGap(27, 27, 27))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnManageOrganizationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageOrganizationActionPerformed
        open(new ManageOrganizationsJPanel(container, enterprise, system), "manageOrganizationsJPanel");
    }//GEN-LAST:event_btnManageOrganizationActionPerformed

    private void btnManageEmployeeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageEmployeeActionPerformed
        open(new ManageEmployeeJPanel(container, enterprise, system), "manageEmployeeJPanel");
    }//GEN-LAST:event_btnManageEmployeeActionPerformed

    private void btnManageUserAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageUserAccountActionPerformed
        open(new ManageUserAccountJPanel(container, enterprise, system), "manageUserAccountJPanel");
    }//GEN-LAST:event_btnManageUserAccountActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.remove(this);
            ((CardLayout) container.getLayout()).previous(container);
        }
    }//GEN-LAST:event_btnBackActionPerformed

    /**
     * @desc Recomputes the 4 KPI summary cards and reloads the enterprise's
     * organization directory table.
     */
    private void refreshAll() {
        if (enterprise == null) {
            jLabel1.setText("Enterprise Administrator Console");
            return;
        }

        jLabel1.setText("Enterprise Administrator Console");
        String typeText = (enterprise.getEnterpriseType() != null)
                ? enterprise.getEnterpriseType().getValue() : "";
        lblSubtitle.setText(enterprise.getName() + (typeText.isEmpty() ? "" : "  •  " + typeText));

        overviewTableModel.setRowCount(0);
        int orgCount = 0;
        int empCount = 0;
        int accCount = 0;
        int reqCount = 0;

        if (enterprise.getOrganizationDirectory() != null) {
            for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
                int emps = org.getEmployeeDirectory().getEmployeeList().size();
                int accs = org.getUserAccountDirectory().getUserAccountList().size();
                int reqs = org.getWorkQueue().getWorkRequestList().size();

                orgCount++;
                empCount += emps;
                accCount += accs;
                reqCount += reqs;

                overviewTableModel.addRow(new Object[]{
                    org.getOrganizationID(),
                    org.getName(),
                    formatRoles(org),
                    emps,
                    accs,
                    reqs
                });
            }
        }

        lblOrgCountVal.setText(String.valueOf(orgCount));
        lblEmpCountVal.setText(String.valueOf(empCount));
        lblAccCountVal.setText(String.valueOf(accCount));
        lblReqCountVal.setText(String.valueOf(reqCount));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnManageEmployee;
    private javax.swing.JButton btnManageOrganization;
    private javax.swing.JButton btnManageUserAccount;
    private javax.swing.JLabel jLabel1;
    // End of variables declaration//GEN-END:variables
}