/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.employee.Employee;
import business.enterprise.Enterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import business.util.AppValidator;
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
 * @desc Enterprise Administrator panel for managing Employees (View, Search,
 * Add, Update, and Delete) within each Organization of the active Enterprise.
 *
 * @author mayu
 */
public class ManageEmployeeJPanel extends javax.swing.JPanel {

    private final JPanel container;
    private final Enterprise enterprise;
    private final EcoSystem system;

    private final List<Organization> orgChoices = new ArrayList<>();
    private final List<Employee> shown = new ArrayList<>();

    private JTextField txtSearch;
    private JLabel lblModeHint;

    /**
     * Creates new form ManageEmployeeJPanel
     */
    public ManageEmployeeJPanel(JPanel container, Enterprise enterprise, EcoSystem system) {
        this.container = container;
        this.enterprise = enterprise;
        this.system = system;
        initComponents();
        setupUI();
        populateOrganizations();
        refreshTable();
    }

    /**
     * @desc Builds a clean, properly aligned CRUD layout with search and live
     * selection hints while keeping NetBeans's guarded initComponents() intact.
     */
    private void setupUI() {
        jTable1.setModel(new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Age", "Has Account"}, 0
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
                fillFormFromSelection();
            }
        });

        this.removeAll();
        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(new EmptyBorder(14, 16, 14, 16));
        this.setBackground(new Color(248, 250, 252));

        // --- Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout(10, 4));
        headerPanel.setOpaque(false);

        jLabel1.setText("Manage Employees");
        jLabel1.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        jLabel1.setForeground(new Color(15, 23, 42));

        String entName = (enterprise != null) ? enterprise.getName() : "Enterprise";
        JLabel lblSubtitle = new JLabel(entName + " — Add, search, update, and remove staff profiles by organization");
        lblSubtitle.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(71, 85, 105));

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        titleStack.add(jLabel1, BorderLayout.NORTH);
        titleStack.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshTable());
        headerActions.add(btnRefresh);
        headerActions.add(addBack);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);

        // --- Center Panel (Org Filter + Search + Table) ---
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Organization:"));
        jComboBox1.setPreferredSize(new Dimension(250, 28));
        filterBar.add(jComboBox1);

        filterBar.add(new JLabel("Search:"));
        txtSearch = new JTextField(18);
        txtSearch.setToolTipText("Filter by employee ID, name, or email");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });
        filterBar.add(txtSearch);

        jScrollPane1.setPreferredSize(new Dimension(700, 210));
        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(jScrollPane1, BorderLayout.CENTER);

        // --- Bottom Form Panel ---
        JPanel formContainer = new JPanel(new BorderLayout(8, 6));
        formContainer.setBorder(BorderFactory.createTitledBorder("Employee Profile Details (Select a row above to Edit/Delete, or fill fields to Add)"));

        lblModeHint = new JLabel("Mode: Ready to Add New Employee");
        lblModeHint.setFont(new Font("Helvetica Neue", Font.ITALIC, 11));
        lblModeHint.setForeground(new Color(15, 118, 110));
        lblModeHint.setBorder(new EmptyBorder(2, 6, 4, 6));

        JPanel formGrid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        jLabel3.setText("Full Name:");
        jLabel2.setText("Email:");
        jLabel4.setText("Age (16-100):");
        lblName.setColumns(18);
        lblEmail.setColumns(18);
        lblAge.setColumns(8);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(jLabel3, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.5;
        formGrid.add(lblName, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(jLabel4, gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.25;
        formGrid.add(lblAge, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(jLabel2, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formGrid.add(lblEmail, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnClear = new JButton("Clear Form");
        btnClear.addActionListener(e -> clearForm());
        btnAdd.setText("Add Employee");
        btnUpdate.setText("Update Selected");
        addDelete.setText("Delete Selected");

        btnBar.add(btnClear);
        btnBar.add(btnAdd);
        btnBar.add(btnUpdate);
        btnBar.add(addDelete);

        formContainer.add(lblModeHint, BorderLayout.NORTH);
        formContainer.add(formGrid, BorderLayout.CENTER);
        formContainer.add(btnBar, BorderLayout.SOUTH);

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(centerPanel, BorderLayout.CENTER);
        this.add(formContainer, BorderLayout.SOUTH);

        this.revalidate();
        this.repaint();
    }

    private void populateOrganizations() {
        orgChoices.clear();
        if (enterprise != null && enterprise.getOrganizationDirectory() != null) {
            orgChoices.addAll(enterprise.getOrganizationDirectory().getOrganizationList());
        }
        if (orgChoices.isEmpty()) {
            jComboBox1.setModel(new DefaultComboBoxModel<>(new String[]{"(no organizations yet)"}));
        } else {
            String[] names = new String[orgChoices.size()];
            for (int i = 0; i < names.length; i++) {
                names[i] = orgChoices.get(i).getName();
            }
            jComboBox1.setModel(new DefaultComboBoxModel<>(names));
        }
        jComboBox1.addActionListener(e -> {
            clearForm();
            refreshTable();
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        lblName = new javax.swing.JTextField();
        lblEmail = new javax.swing.JTextField();
        lblAge = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        addBack = new javax.swing.JButton();
        addDelete = new javax.swing.JButton();

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel1.setText("Manage Employees");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Email", "Age", "Has account"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        lblEmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                lblEmailActionPerformed(evt);
            }
        });

        jLabel2.setText("Email");

        jLabel3.setText("Name");

        jLabel4.setText("Age");

        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        addBack.setText("Back");
        addBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addBackActionPerformed(evt);
            }
        });

        addDelete.setText("Delete");
        addDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addDeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 598, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(77, 77, 77)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4))
                                .addGap(158, 158, 158)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(lblName)
                                        .addComponent(lblEmail, javax.swing.GroupLayout.DEFAULT_SIZE, 325, Short.MAX_VALUE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(lblAge, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(0, 0, Short.MAX_VALUE))
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                                .addGap(0, 126, Short.MAX_VALUE)
                                                .addComponent(btnAdd)))
                                        .addGap(18, 18, 18)
                                        .addComponent(btnUpdate)
                                        .addGap(18, 18, 18)
                                        .addComponent(addDelete)
                                        .addGap(22, 22, 22))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(addBack)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addGap(62, 62, 62))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(71, 71, 71))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAge, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(5, 5, 5)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnUpdate)
                    .addComponent(addDelete))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(addBack)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void lblEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lblEmailActionPerformed
        // No-op on enter
    }//GEN-LAST:event_lblEmailActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        addEmployee();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        updateEmployee();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void addDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addDeleteActionPerformed
        deleteEmployee();
    }//GEN-LAST:event_addDeleteActionPerformed

    private void addBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addBackActionPerformed
        backAction();
    }//GEN-LAST:event_addBackActionPerformed

    private Organization currentOrg() {
        int idx = jComboBox1.getSelectedIndex();
        return (idx < 0 || idx >= orgChoices.size()) ? null : orgChoices.get(idx);
    }

    private boolean hasAccount(Organization org, Employee emp) {
        if (org == null || emp == null) {
            return false;
        }
        for (UserAccount ua : org.getUserAccountDirectory().getUserAccountList()) {
            if (ua.getEmployee() == emp) {
                return true;
            }
        }
        return false;
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        shown.clear();
        Organization org = currentOrg();
        if (org == null) {
            return;
        }

        String keyword = (txtSearch != null) ? txtSearch.getText().trim().toLowerCase() : "";

        for (Employee e : org.getEmployeeDirectory().getEmployeeList()) {
            String name = e.getName() == null ? "" : e.getName();
            String email = e.getEmail() == null ? "" : e.getEmail();
            if (!keyword.isEmpty()) {
                String haystack = (e.getId() + " " + name + " " + email).toLowerCase();
                if (!haystack.contains(keyword)) {
                    continue;
                }
            }
            shown.add(e);
            model.addRow(new Object[]{
                e.getId(),
                name,
                email,
                e.getAge(),
                hasAccount(org, e) ? "Yes" : "No"
            });
        }
    }

    private Employee selectedEmployee() {
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelIdx = jTable1.convertRowIndexToModel(row);
        return (modelIdx < 0 || modelIdx >= shown.size()) ? null : shown.get(modelIdx);
    }

    private void fillFormFromSelection() {
        Employee e = selectedEmployee();
        if (e == null) {
            return;
        }
        lblName.setText(e.getName() == null ? "" : e.getName());
        lblEmail.setText(e.getEmail() == null ? "" : e.getEmail());
        lblAge.setText(String.valueOf(e.getAge()));
        lblModeHint.setText("Editing Employee ID " + e.getId() + " (" + e.getName() + ")");
    }

    private void clearForm() {
        jTable1.clearSelection();
        lblName.setText("");
        lblEmail.setText("");
        lblAge.setText("");
        if (lblModeHint != null) {
            lblModeHint.setText("Mode: Ready to Add New Employee");
        }
    }

    /**
     * Validates the form. Returns {name, email, age} or null after showing the problem.
     */
    private String[] readForm(Organization org, Employee self) {
        String name = lblName.getText().trim();
        String email = lblEmail.getText().trim();
        String ageText = lblAge.getText().trim();
        if (!AppValidator.isValidName(name)) {
            showMessage("Enter a valid name (2 to 50 letters; spaces, . ' - allowed).", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!AppValidator.isValidEmail(email)) {
            showMessage("Enter a valid email address (e.g., staff@goodlife.ca).", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            showMessage("Enter the age as a whole number.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!AppValidator.isValidAge(age)) {
            showMessage("Age must be between 16 and 100.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        for (Employee other : org.getEmployeeDirectory().getEmployeeList()) {
            if (other != self && other.getEmail() != null && other.getEmail().equalsIgnoreCase(email)) {
                showMessage("Another employee in this organization already uses " + email + ".",
                        JOptionPane.WARNING_MESSAGE);
                return null;
            }
        }
        return new String[]{name, email, String.valueOf(age)};
    }

    void addEmployee() {
        Organization org = currentOrg();
        if (org == null) {
            showMessage("Create an organization first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] f = readForm(org, null);
        if (f == null) {
            return;
        }
        org.getEmployeeDirectory().createEmployee(f[0], f[1], Integer.parseInt(f[2]));
        clearForm();
        refreshTable();
        showMessage("Employee \"" + f[0] + "\" added to " + org.getName() + ".", JOptionPane.INFORMATION_MESSAGE);
    }

    void updateEmployee() {
        Organization org = currentOrg();
        Employee emp = selectedEmployee();
        if (org == null || emp == null) {
            showMessage("Select an employee first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] f = readForm(org, emp);
        if (f == null) {
            return;
        }
        emp.setName(f[0]);
        emp.setEmail(f[1]);
        emp.setAge(Integer.parseInt(f[2]));
        refreshTable();
        int idx = shown.indexOf(emp);
        if (idx >= 0) {
            int view = jTable1.convertRowIndexToView(idx);
            jTable1.setRowSelectionInterval(view, view);
        }
        showMessage("Employee \"" + emp.getName() + "\" updated.", JOptionPane.INFORMATION_MESSAGE);
    }

    void deleteEmployee() {
        Organization org = currentOrg();
        Employee emp = selectedEmployee();
        if (org == null || emp == null) {
            showMessage("Select an employee first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (hasAccount(org, emp)) {
            showMessage(emp.getName() + " has a user account. Delete the account first.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!confirm("Delete employee " + emp.getName() + "?")) {
            return;
        }
        org.getEmployeeDirectory().getEmployeeList().remove(emp);
        clearForm();
        refreshTable();
        showMessage("Employee \"" + emp.getName() + "\" deleted.", JOptionPane.INFORMATION_MESSAGE);
    }

    void backAction() {
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.remove(this);
            ((CardLayout) container.getLayout()).previous(container);
        }
    }

    /** Overridable so the panel can be exercised without a display.
     * @param msg
     * @param type */
    protected void showMessage(String msg, int type) {
        JOptionPane.showMessageDialog(this, msg, "Manage Employees", type);
    }

    protected boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBack;
    private javax.swing.JButton addDelete;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField lblAge;
    private javax.swing.JTextField lblEmail;
    private javax.swing.JTextField lblName;
    // End of variables declaration//GEN-END:variables
}