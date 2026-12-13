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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * @desc Enterprise Administrator panel for managing Organizations (View, Search,
 * Add, Rename, and Delete) scoped to the active Enterprise.
 *
 * @author mayu
 */
public class ManageOrganizationsJPanel extends javax.swing.JPanel {

    private final JPanel container;
    private final Enterprise enterprise;
    private final EcoSystem system;

    private final List<Organization> shown = new ArrayList<>();
    private final List<Organization.Type> addable = new ArrayList<>();

    private JTextField txtSearch;
    private JLabel lblStatusHint;

    /**
     * Creates new form ManageOrganizations
     */
    public ManageOrganizationsJPanel(JPanel container, Enterprise enterprise, EcoSystem system) {
        this.container = container;
        this.enterprise = enterprise;
        this.system = system;
        initComponents();
        setupUI();
        refreshAll();
    }

    /**
     * @desc Upgrades the panel to a clean, full-width layout with search and
     * full CRUD controls without altering NetBeans's guarded initComponents().
     */
    private void setupUI() {
        jTable1.setModel(new DefaultTableModel(
                new String[]{"ID", "Organization", "Supported Roles", "Employees", "Accounts", "Work Requests"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        });
        jTable1.setRowHeight(24);
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Organization org = selectedOrganization();
                if (org != null) {
                    lblStatusHint.setText("Selected: " + org.getName() + " (ID " + org.getOrganizationID() + ")");
                } else {
                    lblStatusHint.setText("Select an organization to Rename or Delete, or pick a type below to Add.");
                }
            }
        });

        this.removeAll();
        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(new EmptyBorder(14, 16, 14, 16));
        this.setBackground(new Color(248, 250, 252));

        // --- Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout(10, 4));
        headerPanel.setOpaque(false);

        lblManageOrganizations.setText("Manage Organizations");
        lblManageOrganizations.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        lblManageOrganizations.setForeground(new Color(15, 23, 42));

        String entName = (enterprise != null) ? enterprise.getName() : "Enterprise";
        JLabel lblSubtitle = new JLabel(entName + " — View, search, add, rename, and remove internal departments");
        lblSubtitle.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(71, 85, 105));

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        titleStack.add(lblManageOrganizations, BorderLayout.NORTH);
        titleStack.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());
        headerActions.add(btnRefresh);
        headerActions.add(addBack);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);

        // --- Center Panel (Search + Table) ---
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Search:"));
        txtSearch = new JTextField(22);
        txtSearch.setToolTipText("Filter by organization name or supported role");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                populateTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                populateTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                populateTable();
            }
        });
        filterBar.add(txtSearch);

        jScrollPane1.setPreferredSize(new Dimension(700, 220));
        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(jScrollPane1, BorderLayout.CENTER);

        // --- Bottom CRUD Controls ---
        JPanel formContainer = new JPanel(new BorderLayout(8, 6));
        formContainer.setBorder(BorderFactory.createTitledBorder("Organization Actions"));

        lblStatusHint = new JLabel("Select an organization to Rename or Delete, or pick a type below to Add.");
        lblStatusHint.setFont(new Font("Helvetica Neue", Font.ITALIC, 11));
        lblStatusHint.setForeground(new Color(15, 118, 110));
        lblStatusHint.setBorder(new EmptyBorder(2, 6, 4, 6));

        JPanel formRow = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblOrganizationtype.setText("Organization Type to Add:");
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formRow.add(lblOrganizationtype, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        formRow.add(jComboBox1, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnAdd.setText("Add Organization");
        JButton btnRename = new JButton("Rename Selected");
        btnRename.addActionListener(e -> renameOrganization());
        addDelete.setText("Delete Selected");

        btnBar.add(btnAdd);
        btnBar.add(btnRename);
        btnBar.add(addDelete);

        formContainer.add(lblStatusHint, BorderLayout.NORTH);
        formContainer.add(formRow, BorderLayout.CENTER);
        formContainer.add(btnBar, BorderLayout.SOUTH);

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(centerPanel, BorderLayout.CENTER);
        this.add(formContainer, BorderLayout.SOUTH);

        this.revalidate();
        this.repaint();
    }

    /** Which organization types each kind of enterprise is allowed to contain. */
    static List<Organization.Type> allowedTypes(Enterprise e) {
        List<Organization.Type> t = new ArrayList<>();
        if (e == null || e.getEnterpriseType() == null) {
            return t;
        }
        switch (e.getEnterpriseType()) {
            case GoodLifeFitness -> {
                t.add(Organization.Type.MemberSubscription);
                t.add(Organization.Type.ClubFloorOperations);
            }
            case FlexGearEquipment -> {
                t.add(Organization.Type.EquipmentCatalogAndRental);
                t.add(Organization.Type.EquipmentInspectionAndRepair);
            }
            case LogisticsAndInsurance -> {
                t.add(Organization.Type.RegionalDeliveryDispatch);
                t.add(Organization.Type.WellnessAndDamageClaims);
            }
            default -> {
            }
        }
        return t;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblManageOrganizations = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jComboBox1 = new javax.swing.JComboBox<>();
        btnAdd = new javax.swing.JButton();
        addDelete = new javax.swing.JButton();
        addBack = new javax.swing.JButton();
        lblOrganizationtype = new javax.swing.JLabel();

        lblManageOrganizations.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblManageOrganizations.setText("Manage Organizations");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Organization", "Employees", "Accounts", "Work Requests"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        addDelete.setText("Delete");
        addDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addDeleteActionPerformed(evt);
            }
        });

        addBack.setText("Back");
        addBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addBackActionPerformed(evt);
            }
        });

        lblOrganizationtype.setText("Organization type");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(58, 58, 58)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblOrganizationtype, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addBack)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAdd)
                        .addGap(53, 53, 53)
                        .addComponent(addDelete)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(45, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblManageOrganizations, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(275, 275, 275)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(38, 38, 38))
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(lblManageOrganizations, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jComboBox1)
                    .addComponent(lblOrganizationtype, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(addDelete))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 49, Short.MAX_VALUE)
                .addComponent(addBack)
                .addGap(19, 19, 19))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // Selection handled when Add Organization is clicked
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void addDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addDeleteActionPerformed
        deleteOrganization();
    }//GEN-LAST:event_addDeleteActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        addOrganization();
    }//GEN-LAST:event_btnAddActionPerformed

    private void addBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addBackActionPerformed
        backAction();
    }//GEN-LAST:event_addBackActionPerformed

    private void refreshAll() {
        populateTable();
        populateAddableCombo();
    }

    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        shown.clear();

        if (enterprise == null || enterprise.getOrganizationDirectory() == null) {
            return;
        }

        String keyword = (txtSearch != null) ? txtSearch.getText().trim().toLowerCase() : "";

        for (Organization o : enterprise.getOrganizationDirectory().getOrganizationList()) {
            String rolesSummary = formatRoles(o);
            if (!keyword.isEmpty()) {
                String haystack = (o.getOrganizationID() + " " + o.getName() + " " + rolesSummary).toLowerCase();
                if (!haystack.contains(keyword)) {
                    continue;
                }
            }
            shown.add(o);
            model.addRow(new Object[]{
                o.getOrganizationID(),
                o.getName(),
                rolesSummary,
                o.getEmployeeDirectory().getEmployeeList().size(),
                o.getUserAccountDirectory().getUserAccountList().size(),
                o.getWorkQueue().getWorkRequestList().size()
            });
        }
    }

    private void populateAddableCombo() {
        addable.clear();
        if (enterprise == null || enterprise.getOrganizationDirectory() == null) {
            jComboBox1.setModel(new DefaultComboBoxModel<>(new String[]{"(no enterprise)"}));
            return;
        }

        List<Organization> allOrgs = enterprise.getOrganizationDirectory().getOrganizationList();
        for (Organization.Type t : allowedTypes(enterprise)) {
            boolean exists = false;
            for (Organization o : allOrgs) {
                if (o.getName() != null && o.getName().equalsIgnoreCase(t.getValue())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                addable.add(t);
            }
        }

        if (addable.isEmpty()) {
            jComboBox1.setModel(new DefaultComboBoxModel<>(new String[]{"(all organization types already created)"}));
            btnAdd.setEnabled(false);
        } else {
            String[] names = new String[addable.size()];
            for (int i = 0; i < names.length; i++) {
                names[i] = addable.get(i).getValue();
            }
            jComboBox1.setModel(new DefaultComboBoxModel<>(names));
            btnAdd.setEnabled(true);
        }
    }

    private String formatRoles(Organization o) {
        if (o == null || o.getSupportedRole() == null || o.getSupportedRole().isEmpty()) {
            return "None";
        }
        StringBuilder sb = new StringBuilder();
        for (Role r : o.getSupportedRole()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(r.toString().replace("Role", ""));
        }
        return sb.toString();
    }

    private Organization selectedOrganization() {
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelIdx = jTable1.convertRowIndexToModel(row);
        return (modelIdx < 0 || modelIdx >= shown.size()) ? null : shown.get(modelIdx);
    }

    void addOrganization() {
        if (addable.isEmpty()) {
            showMessage("Every organization type for this enterprise has already been created.",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int idx = jComboBox1.getSelectedIndex();
        if (idx < 0 || idx >= addable.size()) {
            showMessage("Select an organization type.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Organization created = enterprise.getOrganizationDirectory().createOrganization(addable.get(idx));
        refreshAll();
        showMessage(created == null ? "Could not create the organization."
                : created.getName() + " created.", JOptionPane.INFORMATION_MESSAGE);
    }

    void renameOrganization() {
        Organization org = selectedOrganization();
        if (org == null) {
            showMessage("Select an organization first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String newName = (String) JOptionPane.showInputDialog(
                this,
                "Enter new organization name:",
                "Rename Organization",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                org.getName()
        );
        if (newName == null || newName.trim().isEmpty()) {
            return;
        }
        String trimmed = newName.trim();
        for (Organization other : enterprise.getOrganizationDirectory().getOrganizationList()) {
            if (other != org && other.getName().equalsIgnoreCase(trimmed)) {
                showMessage("Another organization already uses the name \"" + trimmed + "\".",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        org.setName(trimmed);
        refreshAll();
        showMessage("Organization renamed to \"" + trimmed + "\".", JOptionPane.INFORMATION_MESSAGE);
    }

    void deleteOrganization() {
        Organization org = selectedOrganization();
        if (org == null) {
            showMessage("Select an organization first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int emps = org.getEmployeeDirectory().getEmployeeList().size();
        int accts = org.getUserAccountDirectory().getUserAccountList().size();
        int reqs = org.getWorkQueue().getWorkRequestList().size();
        if (emps > 0 || accts > 0 || reqs > 0) {
            showMessage("Can't delete " + org.getName() + ": it still has " + emps + " employee(s), "
                    + accts + " account(s), and " + reqs + " work request(s).", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!confirm("Delete " + org.getName() + "?")) {
            return;
        }
        enterprise.getOrganizationDirectory().getOrganizationList().remove(org);
        refreshAll();
        showMessage(org.getName() + " deleted.", JOptionPane.INFORMATION_MESSAGE);
    }

    void backAction() {
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.remove(this);
            ((CardLayout) container.getLayout()).previous(container);
        }
    }

    /** Overridable so the panel can be exercised without a display. */
    protected void showMessage(String msg, int type) {
        JOptionPane.showMessageDialog(this, msg, "Manage Organizations", type);
    }

    protected boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBack;
    private javax.swing.JButton addDelete;
    private javax.swing.JButton btnAdd;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblManageOrganizations;
    private javax.swing.JLabel lblOrganizationtype;
    // End of variables declaration//GEN-END:variables
}