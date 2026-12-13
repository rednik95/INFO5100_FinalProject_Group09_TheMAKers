/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.employee.Employee;
import business.enterprise.Enterprise;
import business.organization.Organization;
import business.role.Role;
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
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * @desc Enterprise Administrator panel for managing UserAccounts (View, Search,
 * Create, Update Username/Role/Password, Reset Password, and Delete) scoped to
 * Organizations inside the active Enterprise.
 *
 * @author mayu
 */
public class ManageUserAccountJPanel extends javax.swing.JPanel {

    private final JPanel container;
    private final Enterprise enterprise;
    private final EcoSystem system;

    private final List<Organization> orgChoices = new ArrayList<>();
    private final List<UserAccount> shown = new ArrayList<>();
    private final List<Employee> employeeChoices = new ArrayList<>();
    private final List<Role> roleChoices = new ArrayList<>();

    private JTextField txtSearch;
    private JPasswordField pwdField;
    private JPasswordField pwdConfirmField;
    private JLabel lblModeHint;

    /**
     * Creates new form ManageUserAccountJPanel
     */
    public ManageUserAccountJPanel(JPanel container, Enterprise enterprise, EcoSystem system) {
        this.container = container;
        this.enterprise = enterprise;
        this.system = system;

        initComponents();
        setupUI();
        populateOrganizations();
        refreshForOrganization();
    }

    /**
     * @desc Upgrades the panel with a full-width layout, masked JPasswordFields,
     * live search, row-click editing, and Role reassignment without modifying
     * NetBeans's guarded initComponents() block.
     */
    private void setupUI() {
        jTable1.setModel(new DefaultTableModel(
                new String[]{"Username", "Employee", "Email", "Role", "Work Requests"}, 0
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

        pwdField = new JPasswordField(18);
        pwdConfirmField = new JPasswordField(18);

        this.removeAll();
        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(new EmptyBorder(14, 16, 14, 16));
        this.setBackground(new Color(248, 250, 252));

        // --- Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout(10, 4));
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Manage User Accounts");
        lblTitle.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        lblTitle.setForeground(new Color(15, 23, 42));

        String entName = (enterprise != null) ? enterprise.getName() : "Enterprise";
        JLabel lblSubtitle = new JLabel(entName + " — Provision credentials, reassign roles, reset passwords, and remove accounts");
        lblSubtitle.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(71, 85, 105));

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        titleStack.add(lblTitle, BorderLayout.NORTH);
        titleStack.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshForOrganization());
        headerActions.add(btnRefresh);
        headerActions.add(btnBack);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);

        // --- Center Panel (Org Filter + Search + Table) ---
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterBar.setOpaque(false);
        jLabel1.setText("Organization:");
        jLabel1.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        filterBar.add(jLabel1);
        jComboBox1.setPreferredSize(new Dimension(250, 28));
        filterBar.add(jComboBox1);

        filterBar.add(new JLabel("Search:"));
        txtSearch = new JTextField(18);
        txtSearch.setToolTipText("Filter by username, employee name, email, or role");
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

        jScrollPane1.setPreferredSize(new Dimension(700, 195));
        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(jScrollPane1, BorderLayout.CENTER);

        // --- Bottom Form Panel ---
        JPanel formContainer = new JPanel(new BorderLayout(8, 6));
        formContainer.setBorder(BorderFactory.createTitledBorder("Account Credentials & Role (Select a row above to Update/Reset/Delete, or fill fields to Create)"));

        lblModeHint = new JLabel("Mode: Ready to Create New Account");
        lblModeHint.setFont(new Font("Helvetica Neue", Font.ITALIC, 11));
        lblModeHint.setForeground(new Color(15, 118, 110));
        lblModeHint.setBorder(new EmptyBorder(2, 6, 4, 6));

        JPanel formGrid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        jLabel2.setText("Employee (for New):");
        jLabel3.setText("Role:");
        jLabel4.setText("Username:");
        jLabel5.setText("Password:");
        jLabel6.setText("Confirm Password:");
        txtUsername.setColumns(16);

        // Row 0: Employee & Role
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(jLabel2, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.5;
        formGrid.add(comboEmployee, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(jLabel3, gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.5;
        formGrid.add(comboRole, gbc);

        // Row 1: Username
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(jLabel4, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formGrid.add(txtUsername, gbc);

        // Row 2: Masked Password & Confirm Password
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(jLabel5, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.5;
        pwdField.setToolTipText("Min 8 chars: uppercase, lowercase, number, and special character");
        formGrid.add(pwdField, gbc);

        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(jLabel6, gbc);
        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 0.5;
        formGrid.add(pwdConfirmField, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnClear = new JButton("Clear Form");
        btnClear.addActionListener(e -> clearForm());

        btnCreate.setText("Create Account");
        JButton btnUpdateAccount = new JButton("Update Selected");
        btnUpdateAccount.addActionListener(e -> updateAccount());
        btnResetpassword.setText("Reset Password");
        btnDelete.setText("Delete Selected");

        btnBar.add(btnClear);
        btnBar.add(btnCreate);
        btnBar.add(btnUpdateAccount);
        btnBar.add(btnResetpassword);
        btnBar.add(btnDelete);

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
            refreshForOrganization();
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

        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JTextField();
        txtComfirmpassword = new javax.swing.JTextField();
        comboEmployee = new javax.swing.JComboBox<>();
        comboRole = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnCreate = new javax.swing.JButton();
        btnResetpassword = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel1.setText("Organization");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "UserName", "Employee", "Role", "Work Request"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        txtUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsernameActionPerformed(evt);
            }
        });

        comboEmployee.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comboEmployee.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboEmployeeActionPerformed(evt);
            }
        });

        comboRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel2.setText("Employee");

        jLabel3.setText("Role");

        jLabel4.setText("Username");

        jLabel5.setText("Password");

        jLabel6.setText("Confirm password");

        btnCreate.setText("Create");
        btnCreate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateActionPerformed(evt);
            }
        });

        btnResetpassword.setText("Reset Password");
        btnResetpassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetpasswordActionPerformed(evt);
            }
        });

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 298, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 552, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addGap(141, 141, 141)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(comboEmployee, 0, 233, Short.MAX_VALUE)
                            .addComponent(comboRole, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtPassword)
                            .addComponent(txtComfirmpassword)
                            .addComponent(txtUsername))))
                .addContainerGap(39, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnBack)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCreate)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnResetpassword)
                .addGap(18, 18, 18)
                .addComponent(btnDelete)
                .addGap(57, 57, 57))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(comboEmployee, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(comboRole, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtComfirmpassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCreate)
                    .addComponent(btnResetpassword)
                    .addComponent(btnDelete)
                    .addComponent(btnBack))
                .addContainerGap(17, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void comboEmployeeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboEmployeeActionPerformed
        // No-op on selection change
    }//GEN-LAST:event_comboEmployeeActionPerformed

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        // No-op on enter
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
        createAccount();
    }//GEN-LAST:event_btnCreateActionPerformed

    private void btnResetpasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetpasswordActionPerformed
        resetPassword();
    }//GEN-LAST:event_btnResetpasswordActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        deleteAccount();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        backAction();
    }//GEN-LAST:event_btnBackActionPerformed

    private Organization currentOrg() {
        int idx = jComboBox1.getSelectedIndex();
        return (idx < 0 || idx >= orgChoices.size()) ? null : orgChoices.get(idx);
    }

    private String readPassword() {
        String masked = (pwdField != null) ? new String(pwdField.getPassword()) : "";
        return masked.isEmpty() ? txtPassword.getText() : masked;
    }

    private String readConfirmPassword() {
        String masked = (pwdConfirmField != null) ? new String(pwdConfirmField.getPassword()) : "";
        return masked.isEmpty() ? txtComfirmpassword.getText() : masked;
    }

    private void refreshForOrganization() {
        populateTable();
        populateDropdowns();
    }

    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        shown.clear();

        Organization org = currentOrg();
        if (org == null) {
            return;
        }

        String keyword = (txtSearch != null) ? txtSearch.getText().trim().toLowerCase() : "";

        for (UserAccount ua : org.getUserAccountDirectory().getUserAccountList()) {
            String un = ua.getUsername() == null ? "" : ua.getUsername();
            String empName = ua.getEmployee() == null || ua.getEmployee().getName() == null ? "" : ua.getEmployee().getName();
            String email = ua.getEmployee() == null || ua.getEmployee().getEmail() == null ? "" : ua.getEmployee().getEmail();
            String roleStr = ua.getRole() == null ? "" : ua.getRole().toString();

            if (!keyword.isEmpty()) {
                String haystack = (un + " " + empName + " " + email + " " + roleStr).toLowerCase();
                if (!haystack.contains(keyword)) {
                    continue;
                }
            }

            shown.add(ua);
            model.addRow(new Object[]{
                un, empName, email, roleStr, ua.getWorkQueue().getWorkRequestList().size()
            });
        }
    }

    private void populateDropdowns() {
        employeeChoices.clear();
        roleChoices.clear();

        Organization org = currentOrg();
        if (org == null) {
            comboEmployee.setModel(new DefaultComboBoxModel<>(new String[]{"(no organization)"}));
            comboRole.setModel(new DefaultComboBoxModel<>(new String[]{"(no organization)"}));
            return;
        }

        // Collect employees without an existing account
        List<UserAccount> existingAccounts = org.getUserAccountDirectory().getUserAccountList();
        for (Employee e : org.getEmployeeDirectory().getEmployeeList()) {
            boolean has = false;
            for (UserAccount ua : existingAccounts) {
                if (ua.getEmployee() == e) {
                    has = true;
                    break;
                }
            }
            if (!has) {
                employeeChoices.add(e);
            }
        }

        // Always append "+ Create New Employee..." so admins are never blocked here
        String[] emps = new String[employeeChoices.size() + 1];
        for (int i = 0; i < employeeChoices.size(); i++) {
            emps[i] = employeeChoices.get(i).getName() + " (" + employeeChoices.get(i).getEmail() + ")";
        }
        emps[employeeChoices.size()] = "+ Create New Employee...";
        comboEmployee.setModel(new DefaultComboBoxModel<>(emps));

        if (org.getSupportedRole() != null) {
            roleChoices.addAll(org.getSupportedRole());
        }
        if (roleChoices.isEmpty()) {
            comboRole.setModel(new DefaultComboBoxModel<>(new String[]{"(no roles)"}));
        } else {
            String[] roles = new String[roleChoices.size()];
            for (int i = 0; i < roles.length; i++) {
                roles[i] = roleChoices.get(i).toString();
            }
            comboRole.setModel(new DefaultComboBoxModel<>(roles));
        }
    }

    private void fillFormFromSelection() {
        UserAccount ua = selectedAccount();
        if (ua == null) {
            return;
        }
        txtUsername.setText(ua.getUsername() == null ? "" : ua.getUsername());
        pwdField.setText("");
        pwdConfirmField.setText("");
        txtPassword.setText("");
        txtComfirmpassword.setText("");

        if (ua.getRole() != null) {
            for (int i = 0; i < roleChoices.size(); i++) {
                if (roleChoices.get(i).toString().equals(ua.getRole().toString())) {
                    comboRole.setSelectedIndex(i);
                    break;
                }
            }
        }

        String empName = (ua.getEmployee() != null) ? ua.getEmployee().getName() : "Unassigned";
        lblModeHint.setText("Editing '" + ua.getUsername() + "' (" + empName
                + ") — leave Password blank when clicking Update Selected to keep current password");
    }

    private void clearForm() {
        jTable1.clearSelection();
        txtUsername.setText("");
        txtPassword.setText("");
        txtComfirmpassword.setText("");
        if (pwdField != null) {
            pwdField.setText("");
        }
        if (pwdConfirmField != null) {
            pwdConfirmField.setText("");
        }
        if (lblModeHint != null) {
            lblModeHint.setText("Mode: Ready to Create New Account");
        }
    }

    private UserAccount selectedAccount() {
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelIdx = jTable1.convertRowIndexToModel(row);
        return (modelIdx < 0 || modelIdx >= shown.size()) ? null : shown.get(modelIdx);
    }

    /** True if password + confirm pass the rules; otherwise shows why. */
    private boolean passwordsOk() {
        String pw = readPassword();
        String confirm = readConfirmPassword();
        if (!AppValidator.isStrongPassword(pw)) {
            showMessage(AppValidator.PASSWORD_RULES, JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!pw.equals(confirm)) {
            showMessage("The password and confirmation do not match.", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    void createAccount() {
        Organization org = currentOrg();
        if (org == null) {
            showMessage("Create an organization first.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ri = comboRole.getSelectedIndex();
        if (ri < 0 || ri >= roleChoices.size()) {
            showMessage("Select a role.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = txtUsername.getText().trim();
        if (!AppValidator.isValidUsername(username)) {
            showMessage("Username must be 3 to 30 characters using letters, digits, '.', '_', or '-'.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!system.checkIfUserIsUnique(username)) {
            showMessage("The username \"" + username + "\" is already taken across the ecosystem.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!passwordsOk()) {
            return;
        }

        // Resolve either an unassigned employee or create a new employee inline
        int ei = comboEmployee.getSelectedIndex();
        Employee targetEmployee;

        if (ei >= 0 && ei < employeeChoices.size()) {
            targetEmployee = employeeChoices.get(ei);
        } else if (ei == employeeChoices.size()) {
            String empName = JOptionPane.showInputDialog(this, "Enter new employee full name:");
            if (empName == null) {
                return;
            }
            if (!AppValidator.isValidName(empName)) {
                showMessage("Enter a valid name (2 to 50 letters; spaces, . ' - allowed).",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String empEmail = JOptionPane.showInputDialog(this, "Enter new employee email:");
            if (empEmail == null) {
                return;
            }
            if (!AppValidator.isValidEmail(empEmail)) {
                showMessage("Enter a valid email address (e.g., staff@goodlife.ca).",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            for (Employee other : org.getEmployeeDirectory().getEmployeeList()) {
                if (other.getEmail() != null && other.getEmail().equalsIgnoreCase(empEmail.trim())) {
                    showMessage("Another employee in this organization already uses " + empEmail.trim() + ".",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            String ageText = (String) JOptionPane.showInputDialog(
                    this, "Enter new employee age (16-100):", "New Employee",
                    JOptionPane.QUESTION_MESSAGE, null, null, "30"
            );
            if (ageText == null) {
                return;
            }
            int age;
            try {
                age = Integer.parseInt(ageText.trim());
                if (!AppValidator.isValidAge(age)) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                showMessage("Age must be a whole number between 16 and 100.", JOptionPane.WARNING_MESSAGE);
                return;
            }

            targetEmployee = org.getEmployeeDirectory().createEmployee(empName.trim(), empEmail.trim(), age);
        } else {
            showMessage("Select an employee.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        org.getUserAccountDirectory().createUserAccount(
                username, readPassword(), targetEmployee, roleChoices.get(ri)
        );
        clearForm();
        refreshForOrganization();
        showMessage("Account \"" + username + "\" created for " + targetEmployee.getName() + ".",
                JOptionPane.INFORMATION_MESSAGE);
    }

    void updateAccount() {
        UserAccount ua = selectedAccount();
        if (ua == null) {
            showMessage("Select an account from the table to update.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ri = comboRole.getSelectedIndex();
        if (ri < 0 || ri >= roleChoices.size()) {
            showMessage("Select a valid role.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String newUsername = txtUsername.getText().trim();
        if (!AppValidator.isValidUsername(newUsername)) {
            showMessage("Username must be 3 to 30 characters using letters, digits, '.', '_', or '-'.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newUsername.equalsIgnoreCase(ua.getUsername()) && !system.checkIfUserIsUnique(newUsername)) {
            showMessage("The username \"" + newUsername + "\" is already taken across the ecosystem.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String newPw = readPassword();
        String newConfirm = readConfirmPassword();
        if (!newPw.isEmpty() || !newConfirm.isEmpty()) {
            if (!passwordsOk()) {
                return;
            }
            ua.setPassword(newPw);
        }

        ua.setUsername(newUsername);
        ua.setRole(roleChoices.get(ri));

        clearForm();
        refreshForOrganization();
        showMessage("Account \"" + newUsername + "\" updated (" + roleChoices.get(ri).toString() + ").",
                JOptionPane.INFORMATION_MESSAGE);
    }

    void resetPassword() {
        UserAccount ua = selectedAccount();
        if (ua == null) {
            showMessage("Select an account first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!passwordsOk()) {
            return;
        }
        ua.setPassword(readPassword());
        clearForm();
        showMessage("Password reset for \"" + ua.getUsername() + "\".", JOptionPane.INFORMATION_MESSAGE);
    }

    void deleteAccount() {
        Organization org = currentOrg();
        UserAccount ua = selectedAccount();
        if (org == null || ua == null) {
            showMessage("Select an account first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int reqs = ua.getWorkQueue().getWorkRequestList().size();
        if (reqs > 0) {
            showMessage("Can't delete \"" + ua.getUsername() + "\": it has " + reqs + " work request(s).",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!confirm("Delete account \"" + ua.getUsername() + "\"?")) {
            return;
        }
        org.getUserAccountDirectory().getUserAccountList().remove(ua);
        clearForm();
        refreshForOrganization();
        showMessage("Account \"" + ua.getUsername() + "\" deleted.", JOptionPane.INFORMATION_MESSAGE);
    }

    void backAction() {
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.remove(this);
            ((CardLayout) container.getLayout()).previous(container);
        }
    }

    /** Overridable so the panel can be exercised without a display. */
    protected void showMessage(String msg, int type) {
        JOptionPane.showMessageDialog(this, msg, "Manage User Accounts", type);
    }

    protected boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnResetpassword;
    private javax.swing.JComboBox<String> comboEmployee;
    private javax.swing.JComboBox<String> comboRole;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtComfirmpassword;
    private javax.swing.JTextField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}