/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.employee.Employee;
import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.role.EnterpriseAdminRole;
import business.role.Role;
import business.role.SystemAdminRole;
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
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * @desc System Administrator WorkArea (Root EcoSystem level).
 * Provides live table previews and full CRUD (View, Search, Add, Modify, Delete)
 * for all Ecosystem UserAccounts, Enterprises, and Networks, plus direct access
 * to the Network-Level Reporting & KPI Analytics Dashboard.
 *
 * @author Kinder Izzo Celemin
 */
public class SystemAdminWorkAreaJPanel extends javax.swing.JPanel {

    // @desc Navigation container and EcoSystem singleton root
    private final JPanel container;
    private final EcoSystem system;

    // @desc Top-level tabs
    private JTabbedPane tabbedPane;

    // --- Tab 1: Accounts & Admins ---
    private JTable tblAccounts;
    private DefaultTableModel accountsTableModel;
    private JTextField txtAccountSearch;
    private JComboBox<String> cmbAccountFilter;
    private JComboBox<ScopeChoice> cmbTargetScope;
    private JTextField txtAccName;
    private JTextField txtAccEmail;
    private JTextField txtAccAge;
    private JTextField txtAccUsername;
    private JPasswordField txtAccPassword;
    private JLabel lblSelectedAccountHint;
    private final List<AccountRow> displayedAccounts = new ArrayList<>();

    // --- Tab 2: Enterprises ---
    private JTable tblEnterprises;
    private DefaultTableModel enterprisesTableModel;
    private final List<EnterpriseRow> displayedEnterprises = new ArrayList<>();

    // --- Tab 3: Networks ---
    private JTable tblNetworks;
    private DefaultTableModel networksTableModel;
    private final List<Network> displayedNetworks = new ArrayList<>();

    /**
     * @desc Internal row wrapper linking a displayed UserAccount to its owning Organization/Enterprise/EcoSystem.
     */
    private static class AccountRow {
        final UserAccount account;
        final Organization ownerOrg;
        final String enterpriseName;
        final String orgName;
        final String tierCategory;

        AccountRow(UserAccount account, Organization ownerOrg, String enterpriseName, String orgName, String tierCategory) {
            this.account = account;
            this.ownerOrg = ownerOrg;
            this.enterpriseName = enterpriseName;
            this.orgName = orgName;
            this.tierCategory = tierCategory;
        }
    }

    /**
     * @desc Internal row wrapper linking a displayed Enterprise to its parent Network.
     */
    private static class EnterpriseRow {
        final Network network;
        final Enterprise enterprise;

        EnterpriseRow(Network network, Enterprise enterprise) {
            this.network = network;
            this.enterprise = enterprise;
        }
    }

    /**
     * @desc Dropdown option representing where a newly created UserAccount will be stored and which Role it receives.
     */
    private static class ScopeChoice {
        final Organization targetOrg;
        final Role role;
        final String label;

        ScopeChoice(Organization targetOrg, Role role, String label) {
            this.targetOrg = targetOrg;
            this.role = role;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * @desc Initializes the System Admin dashboard with full live table previews and CRUD controls.
     * @param container Parent CardLayout panel
     * @param system Root EcoSystem singleton
     */
    public SystemAdminWorkAreaJPanel(JPanel container, EcoSystem system) {
        this.container = container;
        this.system = system;
        initComponents();
        buildSystemAdminUI();
        refreshAll();
    }

    /**
     * @desc Constructs the 3-tab CRUD interface programmatically without touching
     * NetBeans's guarded initComponents() block.
     */
    private void buildSystemAdminUI() {
        this.removeAll();
        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(new EmptyBorder(14, 16, 14, 16));
        this.setBackground(new Color(248, 250, 252));

        // --- Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout(10, 4));
        headerPanel.setOpaque(false);

        jLabel1.setText("System Administrator Console");
        jLabel1.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        jLabel1.setForeground(new Color(15, 23, 42));

        JLabel lblSubtitle = new JLabel("Preview, add, modify, and delete Accounts, Enterprises, and Networks across the EcoSystem");
        lblSubtitle.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(71, 85, 105));

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        titleStack.add(jLabel1, BorderLayout.NORTH);
        titleStack.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);

        JButton btnReporting = new JButton("Network Reporting & KPI Analytics");
        btnReporting.addActionListener(e -> openNetworkReporting());

        JButton btnRefreshAll = new JButton("Refresh");
        btnRefreshAll.addActionListener(e -> refreshAll());

        headerActions.add(btnReporting);
        headerActions.add(btnRefreshAll);
        headerActions.add(btnBack);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);

        // --- Tabbed Workspace ---
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Accounts & Admins", buildAccountsTab());
        tabbedPane.addTab("Enterprises", buildEnterprisesTab());
        tabbedPane.addTab("Networks", buildNetworksTab());

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(tabbedPane, BorderLayout.CENTER);

        this.revalidate();
        this.repaint();
    }

    /**
     * @desc Builds Tab 1: Live searchable table of all Ecosystem UserAccounts + Add/Modify/Delete form.
     */
    private JPanel buildAccountsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- Search & Scope Filter Bar ---
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterBar.add(new JLabel("Search:"));

        txtAccountSearch = new JTextField(20);
        txtAccountSearch.setToolTipText("Filter by username, name, email, role, enterprise, or organization");
        txtAccountSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                populateAccountsTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                populateAccountsTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                populateAccountsTable();
            }
        });
        filterBar.add(txtAccountSearch);

        filterBar.add(new JLabel("Show:"));
        cmbAccountFilter = new JComboBox<>(new String[]{
            "All Accounts",
            "Enterprise Admins Only",
            "System Admins Only",
            "Operational Staff Only"
        });
        cmbAccountFilter.addActionListener(e -> populateAccountsTable());
        filterBar.add(cmbAccountFilter);

        // --- Accounts Preview Table ---
        accountsTableModel = createReadOnlyTableModel(new String[]{
            "Username", "Employee Name", "Email", "Age", "Role", "Enterprise", "Organization / Tier"
        });
        tblAccounts = new JTable(accountsTableModel);
        tblAccounts.setRowHeight(24);
        tblAccounts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAccounts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedAccountIntoForm();
            }
        });

        JScrollPane tableScroll = new JScrollPane(tblAccounts);
        tableScroll.setPreferredSize(new Dimension(720, 210));

        // --- Inline Add / Modify / Delete Form ---
        JPanel formContainer = new JPanel(new BorderLayout(8, 8));
        formContainer.setBorder(BorderFactory.createTitledBorder("Account Details (Select a row above to Modify/Delete, or fill fields to Add)"));

        lblSelectedAccountHint = new JLabel("Mode: Ready to Add New Account (or click a row above to edit/delete)");
        lblSelectedAccountHint.setFont(new Font("Helvetica Neue", Font.ITALIC, 11));
        lblSelectedAccountHint.setForeground(new Color(15, 118, 110));
        lblSelectedAccountHint.setBorder(new EmptyBorder(2, 6, 4, 6));

        JPanel formGrid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTargetScope = new JComboBox<>();
        txtAccName = new JTextField(16);
        txtAccEmail = new JTextField(16);
        txtAccAge = new JTextField(6);
        txtAccUsername = new JTextField(16);
        txtAccPassword = new JPasswordField(16);

        // Row 0: Target Enterprise / Org / Role (spanning across)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Assign Scope / Role:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formGrid.add(cmbTargetScope, gbc);

        // Row 1: Full Name & Email
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.5;
        formGrid.add(txtAccName, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.5;
        formGrid.add(txtAccEmail, gbc);

        // Row 2: Username & Age
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.5;
        formGrid.add(txtAccUsername, gbc);

        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Age (16-100):"), gbc);
        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 0.5;
        formGrid.add(txtAccAge, gbc);

        // Row 3: Password
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 3; gbc.weightx = 1.0;
        txtAccPassword.setToolTipText("Required when adding. Leave blank when modifying to keep existing password.");
        formGrid.add(txtAccPassword, gbc);

        // Action Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnAddAccount = new JButton("Add Account");
        btnAddAccount.addActionListener(e -> addAccountAction());

        JButton btnModifyAccount = new JButton("Modify Selected");
        btnModifyAccount.addActionListener(e -> modifySelectedAccountAction());

        JButton btnDeleteAccount = new JButton("Delete Selected");
        btnDeleteAccount.addActionListener(e -> deleteSelectedAccountAction());

        JButton btnClearForm = new JButton("Clear Form");
        btnClearForm.addActionListener(e -> clearAccountForm());

        btnBar.add(btnClearForm);
        btnBar.add(btnAddAccount);
        btnBar.add(btnModifyAccount);
        btnBar.add(btnDeleteAccount);

        formContainer.add(lblSelectedAccountHint, BorderLayout.NORTH);
        formContainer.add(formGrid, BorderLayout.CENTER);
        formContainer.add(btnBar, BorderLayout.SOUTH);

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(formContainer, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * @desc Builds Tab 2: Live preview table and CRUD controls for Enterprises.
     */
    private JPanel buildEnterprisesTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        enterprisesTableModel = createReadOnlyTableModel(new String[]{
            "Network", "Enterprise Name", "Enterprise Type", "Organizations", "Admin Accounts"
        });
        tblEnterprises = new JTable(enterprisesTableModel);
        tblEnterprises.setRowHeight(24);
        tblEnterprises.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnAddEnt = new JButton("Add Enterprise");
        btnAddEnt.addActionListener(e -> addEnterpriseAction());

        JButton btnRenameEnt = new JButton("Rename Selected");
        btnRenameEnt.addActionListener(e -> renameSelectedEnterpriseAction());

        JButton btnDeleteEnt = new JButton("Delete Selected");
        btnDeleteEnt.addActionListener(e -> deleteSelectedEnterpriseAction());

        btnBar.add(btnAddEnt);
        btnBar.add(btnRenameEnt);
        btnBar.add(btnDeleteEnt);

        panel.add(new JScrollPane(tblEnterprises), BorderLayout.CENTER);
        panel.add(btnBar, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * @desc Builds Tab 3: Live preview table and CRUD controls for Networks.
     */
    private JPanel buildNetworksTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        networksTableModel = createReadOnlyTableModel(new String[]{
            "Network Name", "Enterprises", "Organizations", "Total Accounts"
        });
        tblNetworks = new JTable(networksTableModel);
        tblNetworks.setRowHeight(24);
        tblNetworks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnAddNet = new JButton("Add Network");
        btnAddNet.addActionListener(e -> addNetworkAction());

        JButton btnRenameNet = new JButton("Rename Selected");
        btnRenameNet.addActionListener(e -> renameSelectedNetworkAction());

        JButton btnDeleteNet = new JButton("Delete Selected");
        btnDeleteNet.addActionListener(e -> deleteSelectedNetworkAction());

        btnBar.add(btnAddNet);
        btnBar.add(btnRenameNet);
        btnBar.add(btnDeleteNet);

        panel.add(new JScrollPane(tblNetworks), BorderLayout.CENTER);
        panel.add(btnBar, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * @desc Helper to create a non-editable table model so users cannot corrupt cells directly.
     */
    private DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // =========================================================================
    // DATA REFRESH & TABLE POPULATION
    // =========================================================================

    /**
     * @desc Reloads Networks, Enterprises, Scope Dropdown, and Accounts tables.
     */
    private void refreshAll() {
        populateNetworksTable();
        populateEnterprisesTable();
        populateScopeDropdown();
        populateAccountsTable();
    }

    private void populateNetworksTable() {
        displayedNetworks.clear();
        networksTableModel.setRowCount(0);

        if (system == null || system.getNetworkList() == null) {
            return;
        }

        for (Network net : system.getNetworkList()) {
            displayedNetworks.add(net);
            int entCount = 0;
            int orgCount = 0;
            int accCount = 0;

            if (net.getEnterpriseDirectory() != null) {
                for (Enterprise ent : net.getEnterpriseDirectory().getEnterpriseList()) {
                    entCount++;
                    accCount += ent.getUserAccountDirectory().getUserAccountList().size();
                    if (ent.getOrganizationDirectory() != null) {
                        for (Organization org : ent.getOrganizationDirectory().getOrganizationList()) {
                            orgCount++;
                            accCount += org.getUserAccountDirectory().getUserAccountList().size();
                        }
                    }
                }
            }

            networksTableModel.addRow(new Object[]{
                net.getName(), entCount, orgCount, accCount
            });
        }
    }

    private void populateEnterprisesTable() {
        displayedEnterprises.clear();
        enterprisesTableModel.setRowCount(0);

        if (system == null || system.getNetworkList() == null) {
            return;
        }

        for (Network net : system.getNetworkList()) {
            if (net.getEnterpriseDirectory() == null) {
                continue;
            }
            for (Enterprise ent : net.getEnterpriseDirectory().getEnterpriseList()) {
                displayedEnterprises.add(new EnterpriseRow(net, ent));
                int orgCount = (ent.getOrganizationDirectory() != null)
                        ? ent.getOrganizationDirectory().getOrganizationList().size() : 0;
                int adminCount = ent.getUserAccountDirectory().getUserAccountList().size();
                String typeLabel = (ent.getEnterpriseType() != null)
                        ? ent.getEnterpriseType().getValue() : "Unknown";

                enterprisesTableModel.addRow(new Object[]{
                    net.getName(), ent.getName(), typeLabel, orgCount, adminCount
                });
            }
        }
    }

    private void populateScopeDropdown() {
        cmbTargetScope.removeAllItems();
        if (system == null) {
            return;
        }

        // Option 1: Global System Admin
        cmbTargetScope.addItem(new ScopeChoice(
                system,
                new SystemAdminRole(),
                "[System] Global EcoSystem — SystemAdminRole"
        ));

        // Option 2 & 3: Every Enterprise Admin and every Organization Role
        for (Network net : system.getNetworkList()) {
            if (net.getEnterpriseDirectory() == null) {
                continue;
            }
            for (Enterprise ent : net.getEnterpriseDirectory().getEnterpriseList()) {
                Role entAdminRole = (ent.getSupportedRole() != null && !ent.getSupportedRole().isEmpty())
                        ? ent.getSupportedRole().get(0) : new EnterpriseAdminRole();
                cmbTargetScope.addItem(new ScopeChoice(
                        ent,
                        entAdminRole,
                        "[Enterprise Admin] " + ent.getName()
                ));

                if (ent.getOrganizationDirectory() != null) {
                    for (Organization org : ent.getOrganizationDirectory().getOrganizationList()) {
                        if (org.getSupportedRole() != null) {
                            for (Role role : org.getSupportedRole()) {
                                cmbTargetScope.addItem(new ScopeChoice(
                                        org,
                                        role,
                                        "[Staff] " + ent.getName() + " > " + org.getName() + " — " + role.toString()
                                ));
                            }
                        }
                    }
                }
            }
        }
    }

    private void populateAccountsTable() {
        displayedAccounts.clear();
        accountsTableModel.setRowCount(0);

        if (system == null) {
            return;
        }

        String keyword = (txtAccountSearch != null) ? txtAccountSearch.getText().trim().toLowerCase() : "";
        String filter = (cmbAccountFilter != null && cmbAccountFilter.getSelectedItem() != null)
                ? cmbAccountFilter.getSelectedItem().toString() : "All Accounts";

        List<AccountRow> allRows = new ArrayList<>();

        // 1. Root EcoSystem accounts (System Admins)
        for (UserAccount ua : system.getUserAccountDirectory().getUserAccountList()) {
            allRows.add(new AccountRow(ua, system, "Global EcoSystem", "System Root", "System Admins Only"));
        }

        // 2. Enterprise Admins & Organization Operational Accounts
        for (Network net : system.getNetworkList()) {
            if (net.getEnterpriseDirectory() == null) {
                continue;
            }
            for (Enterprise ent : net.getEnterpriseDirectory().getEnterpriseList()) {
                for (UserAccount ua : ent.getUserAccountDirectory().getUserAccountList()) {
                    allRows.add(new AccountRow(ua, ent, ent.getName(), "Enterprise Level", "Enterprise Admins Only"));
                }
                if (ent.getOrganizationDirectory() != null) {
                    for (Organization org : ent.getOrganizationDirectory().getOrganizationList()) {
                        for (UserAccount ua : org.getUserAccountDirectory().getUserAccountList()) {
                            allRows.add(new AccountRow(ua, org, ent.getName(), org.getName(), "Operational Staff Only"));
                        }
                    }
                }
            }
        }

        for (AccountRow row : allRows) {
            if (!"All Accounts".equals(filter) && !row.tierCategory.equals(filter)) {
                continue;
            }

            String un = safe(row.account.getUsername());
            String empName = (row.account.getEmployee() != null) ? safe(row.account.getEmployee().getName()) : "";
            String email = (row.account.getEmployee() != null) ? safe(row.account.getEmployee().getEmail()) : "";
            int age = (row.account.getEmployee() != null) ? row.account.getEmployee().getAge() : 0;
            String roleStr = (row.account.getRole() != null) ? row.account.getRole().toString() : "N/A";

            if (!keyword.isEmpty()) {
                String haystack = (un + " " + empName + " " + email + " " + roleStr + " "
                        + row.enterpriseName + " " + row.orgName).toLowerCase();
                if (!haystack.contains(keyword)) {
                    continue;
                }
            }

            displayedAccounts.add(row);
            accountsTableModel.addRow(new Object[]{
                un, empName, email, age > 0 ? age : "", roleStr, row.enterpriseName, row.orgName
            });
        }
    }

    // =========================================================================
    // ACCOUNTS CRUD ACTIONS (ADD / MODIFY / DELETE)
    // =========================================================================

    private void loadSelectedAccountIntoForm() {
        int idx = tblAccounts.getSelectedRow();
        if (idx < 0 || idx >= displayedAccounts.size()) {
            return;
        }
        AccountRow row = displayedAccounts.get(idx);
        UserAccount ua = row.account;
        Employee emp = ua.getEmployee();

        txtAccUsername.setText(safe(ua.getUsername()));
        txtAccPassword.setText("");
        txtAccName.setText(emp != null ? safe(emp.getName()) : "");
        txtAccEmail.setText(emp != null ? safe(emp.getEmail()) : "");
        txtAccAge.setText(emp != null ? String.valueOf(emp.getAge()) : "30");

        // Match dropdown to the selected account's organization and role
        for (int i = 0; i < cmbTargetScope.getItemCount(); i++) {
            ScopeChoice choice = cmbTargetScope.getItemAt(i);
            if (choice.targetOrg == row.ownerOrg
                    && ua.getRole() != null
                    && choice.role.toString().equals(ua.getRole().toString())) {
                cmbTargetScope.setSelectedIndex(i);
                break;
            }
        }

        lblSelectedAccountHint.setText("Editing '" + ua.getUsername() + "' (" + row.enterpriseName
                + " / " + row.orgName + ") — leave Password blank to keep current password");
    }

    private void clearAccountForm() {
        tblAccounts.clearSelection();
        txtAccName.setText("");
        txtAccEmail.setText("");
        txtAccAge.setText("");
        txtAccUsername.setText("");
        txtAccPassword.setText("");
        lblSelectedAccountHint.setText("Mode: Ready to Add New Account (or click a row above to edit/delete)");
    }

    private void addAccountAction() {
        ScopeChoice scope = (ScopeChoice) cmbTargetScope.getSelectedItem();
        if (scope == null || scope.targetOrg == null) {
            JOptionPane.showMessageDialog(this, "Create a network and enterprise first.", "No Target Scope", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtAccName.getText().trim();
        String email = txtAccEmail.getText().trim();
        String ageText = txtAccAge.getText().trim();
        String username = txtAccUsername.getText().trim();
        String password = new String(txtAccPassword.getPassword()).trim();

        if (!AppValidator.isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid full name (letters, spaces, . ' - only).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!AppValidator.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address (e.g., admin@goodlife.ca).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
            if (!AppValidator.isValidAge(age)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age between 16 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!AppValidator.isValidUsername(username)) {
            JOptionPane.showMessageDialog(this, "Username must be 3-30 characters (letters, digits, ., _, -).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!system.checkIfUserIsUnique(username)) {
            JOptionPane.showMessageDialog(this, "Username '" + username + "' already exists across the ecosystem.", "Duplicate Username", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!AppValidator.isStrongPassword(password)) {
            JOptionPane.showMessageDialog(this, AppValidator.PASSWORD_RULES, "Weak Password", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Employee emp = scope.targetOrg.getEmployeeDirectory().createEmployee(name, email, age);
        scope.targetOrg.getUserAccountDirectory().createUserAccount(username, password, emp, scope.role);

        JOptionPane.showMessageDialog(this, "Account '" + username + "' created under " + scope.label + ".", "Account Added", JOptionPane.INFORMATION_MESSAGE);
        clearAccountForm();
        refreshAll();
    }

    private void modifySelectedAccountAction() {
        int idx = tblAccounts.getSelectedRow();
        if (idx < 0 || idx >= displayedAccounts.size()) {
            JOptionPane.showMessageDialog(this, "Please select an account from the table to modify.", "No Account Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ScopeChoice newScope = (ScopeChoice) cmbTargetScope.getSelectedItem();
        if (newScope == null || newScope.targetOrg == null || newScope.role == null) {
            JOptionPane.showMessageDialog(this, "Please select a valid target scope and role.", "No Target Scope", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AccountRow row = displayedAccounts.get(idx);
        UserAccount ua = row.account;

        String name = txtAccName.getText().trim();
        String email = txtAccEmail.getText().trim();
        String ageText = txtAccAge.getText().trim();
        String newUsername = txtAccUsername.getText().trim();
        String newPassword = new String(txtAccPassword.getPassword()).trim();

        if (!AppValidator.isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid full name (letters, spaces, . ' - only).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!AppValidator.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
            if (!AppValidator.isValidAge(age)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age between 16 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!AppValidator.isValidUsername(newUsername)) {
            JOptionPane.showMessageDialog(this, "Username must be 3-30 characters (letters, digits, ., _, -).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!newUsername.equalsIgnoreCase(ua.getUsername()) && !system.checkIfUserIsUnique(newUsername)) {
            JOptionPane.showMessageDialog(this, "Username '" + newUsername + "' is already taken.", "Duplicate Username", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPassword.isEmpty() && !AppValidator.isStrongPassword(newPassword)) {
            JOptionPane.showMessageDialog(this, AppValidator.PASSWORD_RULES, "Weak Password", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Prevent demoting the last System Administrator so you cannot lock yourself out
        boolean isCurrentlySysAdmin = ua.getRole() instanceof SystemAdminRole;
        boolean targetIsSysAdmin = newScope.role instanceof SystemAdminRole;
        if (isCurrentlySysAdmin && !targetIsSysAdmin
                && system.getUserAccountDirectory().getUserAccountList().size() <= 1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot change the role of the only remaining System Administrator.",
                    "Role Change Blocked",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // 1. Update UserAccount credentials and Role
        ua.setUsername(newUsername);
        if (!newPassword.isEmpty()) {
            ua.setPassword(newPassword);
        }
        ua.setRole(newScope.role);

        // 2. Update linked Employee details (or create one in the target scope if missing)
        Employee emp = ua.getEmployee();
        if (emp != null) {
            emp.setName(name);
            emp.setEmail(email);
            emp.setAge(age);
        } else {
            emp = newScope.targetOrg.getEmployeeDirectory().createEmployee(name, email, age);
            ua.setEmployee(emp);
        }

        // 3. Relocate UserAccount and Employee if assigned to a different Organization / Enterprise / EcoSystem
        if (newScope.targetOrg != row.ownerOrg) {
            row.ownerOrg.getUserAccountDirectory().getUserAccountList().remove(ua);
            if (!newScope.targetOrg.getUserAccountDirectory().getUserAccountList().contains(ua)) {
                newScope.targetOrg.getUserAccountDirectory().getUserAccountList().add(ua);
            }

            row.ownerOrg.getEmployeeDirectory().getEmployeeList().remove(emp);
            if (!newScope.targetOrg.getEmployeeDirectory().getEmployeeList().contains(emp)) {
                newScope.targetOrg.getEmployeeDirectory().getEmployeeList().add(emp);
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "Account '" + newUsername + "' updated (" + newScope.label + ").",
                "Account Modified",
                JOptionPane.INFORMATION_MESSAGE
        );
        clearAccountForm();
        refreshAll();
    }

    private void deleteSelectedAccountAction() {
        int idx = tblAccounts.getSelectedRow();
        if (idx < 0 || idx >= displayedAccounts.size()) {
            JOptionPane.showMessageDialog(this, "Please select an account from the table to delete.", "No Account Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AccountRow row = displayedAccounts.get(idx);
        UserAccount ua = row.account;

        // Prevent deleting the last System Administrator so the user cannot lock themselves out
        if (ua.getRole() instanceof SystemAdminRole
                && system.getUserAccountDirectory().getUserAccountList().size() <= 1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete the only remaining System Administrator account.",
                    "Deletion Blocked",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete account '" + ua.getUsername() + "' from " + row.enterpriseName + " (" + row.orgName + ")?",
                "Confirm Delete Account",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        row.ownerOrg.getUserAccountDirectory().getUserAccountList().remove(ua);
        if (ua.getEmployee() != null) {
            row.ownerOrg.getEmployeeDirectory().getEmployeeList().remove(ua.getEmployee());
        }

        JOptionPane.showMessageDialog(this, "Account '" + ua.getUsername() + "' deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        clearAccountForm();
        refreshAll();
    }

    // =========================================================================
    // ENTERPRISES CRUD ACTIONS (ADD / RENAME / DELETE)
    // =========================================================================

    private void addEnterpriseAction() {
        if (system.getNetworkList().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Create a network first.", "No Network", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Network selectedNetwork = (Network) JOptionPane.showInputDialog(
                this,
                "Select a network:",
                "Add Enterprise",
                JOptionPane.QUESTION_MESSAGE,
                null,
                system.getNetworkList().toArray(),
                system.getNetworkList().get(0)
        );
        if (selectedNetwork == null) {
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter enterprise name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        for (Enterprise existing : selectedNetwork.getEnterpriseDirectory().getEnterpriseList()) {
            if (existing.getName().equalsIgnoreCase(name.trim())) {
                JOptionPane.showMessageDialog(this, "An enterprise with that name already exists in this network.", "Duplicate Enterprise", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Enterprise.EnterpriseType selectedType = (Enterprise.EnterpriseType) JOptionPane.showInputDialog(
                this,
                "Select enterprise type:",
                "Enterprise Type",
                JOptionPane.QUESTION_MESSAGE,
                null,
                Enterprise.EnterpriseType.values(),
                Enterprise.EnterpriseType.values()[0]
        );
        if (selectedType == null) {
            return;
        }

        selectedNetwork.getEnterpriseDirectory().createAndAddEnterprise(name.trim(), selectedType);
        JOptionPane.showMessageDialog(this, "Enterprise '" + name.trim() + "' created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    private void renameSelectedEnterpriseAction() {
        int idx = tblEnterprises.getSelectedRow();
        if (idx < 0 || idx >= displayedEnterprises.size()) {
            JOptionPane.showMessageDialog(this, "Please select an enterprise to rename.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EnterpriseRow row = displayedEnterprises.get(idx);
        String newName = (String) JOptionPane.showInputDialog(
                this,
                "Enter new enterprise name:",
                "Rename Enterprise",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                row.enterprise.getName()
        );
        if (newName == null || newName.trim().isEmpty()) {
            return;
        }
        row.enterprise.setName(newName.trim());
        JOptionPane.showMessageDialog(this, "Enterprise renamed successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    private void deleteSelectedEnterpriseAction() {
        int idx = tblEnterprises.getSelectedRow();
        if (idx < 0 || idx >= displayedEnterprises.size()) {
            JOptionPane.showMessageDialog(this, "Please select an enterprise to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EnterpriseRow row = displayedEnterprises.get(idx);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete enterprise '" + row.enterprise.getName() + "' and its organizations/accounts?",
                "Confirm Delete Enterprise",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        row.network.getEnterpriseDirectory().getEnterpriseList().remove(row.enterprise);
        JOptionPane.showMessageDialog(this, "Enterprise deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    // =========================================================================
    // NETWORKS CRUD ACTIONS (ADD / RENAME / DELETE)
    // =========================================================================

    private void addNetworkAction() {
        String name = JOptionPane.showInputDialog(this, "Enter new network name:", "Add Network", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        for (Network existing : system.getNetworkList()) {
            if (existing.getName().equalsIgnoreCase(name.trim())) {
                JOptionPane.showMessageDialog(this, "A network with that name already exists.", "Duplicate Network", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        system.createAndAddNetwork(name.trim());
        JOptionPane.showMessageDialog(this, "Network '" + name.trim() + "' created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    private void renameSelectedNetworkAction() {
        int idx = tblNetworks.getSelectedRow();
        if (idx < 0 || idx >= displayedNetworks.size()) {
            JOptionPane.showMessageDialog(this, "Please select a network to rename.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Network net = displayedNetworks.get(idx);
        String newName = (String) JOptionPane.showInputDialog(
                this,
                "Enter new network name:",
                "Rename Network",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                net.getName()
        );
        if (newName == null || newName.trim().isEmpty()) {
            return;
        }
        net.setName(newName.trim());
        JOptionPane.showMessageDialog(this, "Network renamed successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    private void deleteSelectedNetworkAction() {
        int idx = tblNetworks.getSelectedRow();
        if (idx < 0 || idx >= displayedNetworks.size()) {
            JOptionPane.showMessageDialog(this, "Please select a network to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Network net = displayedNetworks.get(idx);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete network '" + net.getName() + "' and all enterprises inside it?",
                "Confirm Delete Network",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        system.getNetworkList().remove(net);
        JOptionPane.showMessageDialog(this, "Network deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    /**
     * @desc Navigates to NetworkReportingJPanel inside the parent CardLayout container.
     */
    private void openNetworkReporting() {
        if (container == null || !(container.getLayout() instanceof CardLayout)) {
            return;
        }
        NetworkReportingJPanel reportingPanel = new NetworkReportingJPanel(container, system);
        container.add("NetworkReportingJPanel", reportingPanel);
        CardLayout layout = (CardLayout) container.getLayout();
        layout.next(container);
    }

    private String safe(String s) {
        return (s == null) ? "" : s;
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
        btnManageNetworks = new javax.swing.JButton();
        btnManageEnterpriseAdmins = new javax.swing.JButton();
        btnManageEnterprises = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel1.setText("System Administrator Work Area");

        btnManageNetworks.setText("Manage Networks");
        btnManageNetworks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageNetworksActionPerformed(evt);
            }
        });

        btnManageEnterpriseAdmins.setText("Manage Enterprise Admins");
        btnManageEnterpriseAdmins.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageEnterpriseAdminsActionPerformed(evt);
            }
        });

        btnManageEnterprises.setText("Manage Enterprises");
        btnManageEnterprises.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageEnterprisesActionPerformed(evt);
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
                .addGap(62, 62, 62)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnManageEnterprises)
                    .addComponent(btnManageEnterpriseAdmins)
                    .addComponent(btnManageNetworks)
                    .addComponent(jLabel1))
                .addContainerGap(339, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBack)
                .addGap(91, 91, 91))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel1)
                .addGap(34, 34, 34)
                .addComponent(btnManageNetworks)
                .addGap(64, 64, 64)
                .addComponent(btnManageEnterprises)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 69, Short.MAX_VALUE)
                .addComponent(btnManageEnterpriseAdmins)
                .addGap(47, 47, 47)
                .addComponent(btnBack)
                .addGap(64, 64, 64))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnManageNetworksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageNetworksActionPerformed
        if (tabbedPane != null) {
            tabbedPane.setSelectedIndex(2);
        }
    }//GEN-LAST:event_btnManageNetworksActionPerformed

    private void btnManageEnterpriseAdminsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageEnterpriseAdminsActionPerformed
        if (tabbedPane != null) {
            tabbedPane.setSelectedIndex(0);
        }
    }//GEN-LAST:event_btnManageEnterpriseAdminsActionPerformed

    private void btnManageEnterprisesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageEnterprisesActionPerformed
        if (tabbedPane != null) {
            tabbedPane.setSelectedIndex(1);
        }
    }//GEN-LAST:event_btnManageEnterprisesActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.remove(this);
            CardLayout layout = (CardLayout) container.getLayout();
            layout.previous(container);
        }
    }//GEN-LAST:event_btnBackActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnManageEnterpriseAdmins;
    private javax.swing.JButton btnManageEnterprises;
    private javax.swing.JButton btnManageNetworks;
    private javax.swing.JLabel jLabel1;
    // End of variables declaration//GEN-END:variables
}