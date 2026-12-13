/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.enterprise.Enterprise;
import business.enterprise.GoodLifeFitnessEnterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import business.domain.EquipmentModel;
import business.enterprise.FlexGearEquipmentEnterprise;
import business.network.Network;
import business.workqueue.EquipmentRentalOrderWorkRequest;
import business.workqueue.WorkRequest;

import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.JPanel;

/**
 * @desc Role 3: Franchise Club Manager WorkArea (GoodLife Fitness Club
 * Enterprise - Org 2). Submits cross-enterprise
 * EquipmentRentalOrderWorkRequests (WR2) to FlexGear and tracks club revenue
 * share.
 *
 * @author Mayu
 */
public class FranchiseClubManagerWorkAreaJPanel extends javax.swing.JPanel {

    private JPanel container;
    private UserAccount account;
    private Organization organization;
    private GoodLifeFitnessEnterprise enterprise;
    private EcoSystem system;

    public FranchiseClubManagerWorkAreaJPanel(JPanel container, UserAccount acc, Organization org, Enterprise ent, EcoSystem sys) {
        this.container = container;
        this.account = acc;
        this.organization = org;
        this.enterprise = (GoodLifeFitnessEnterprise) ent;
        this.system = sys;
        initComponents();
        refreshData();
    }

    private void refreshData() {
        cmbFranciseclub.removeAllItems();

        for (String club : enterprise.getFranchiseClubs()) {
            cmbFranciseclub.addItem(club);
        }

        cmbEquipmentmodel.removeAllItems();

        FlexGearEquipmentEnterprise flexGear
                = findFlexGearEnterprise();

        if (flexGear != null) {
            for (EquipmentModel model
                    : flexGear.getEquipmentCatalog().getModelList()) {

                cmbEquipmentmodel.addItem(model.getModelName());
            }
        }

        populateOrderTable();
        updateEstimateRate();

    }

    private void populateOrderTable() {
        DefaultTableModel model
                = (DefaultTableModel) jTable1.getModel();

        model.setRowCount(0);

        for (WorkRequest request
                : account.getWorkQueue().getWorkRequestList()) {

            if (request instanceof EquipmentRentalOrderWorkRequest) {
                EquipmentRentalOrderWorkRequest order
                        = (EquipmentRentalOrderWorkRequest) request;

                model.addRow(new Object[]{
                    order.getOrderId(),
                    order.getFranchiseClubName(),
                    order.getRequestedModel().getModelName(),
                    order.getRentalDurationDays(),
                    String.format(
                    "$%.2f",
                    order.getCalculatedRentalFee()
                    ),
                    order.getStatus()
                });
            }
        }
    }

    private void updateEstimateRate() {
        String modelName
                = (String) cmbEquipmentmodel.getSelectedItem();

        if (modelName == null) {
            txtEstimaterate.setText("");
            return;
        }

        try {
            int days = Integer.parseInt(
                    txtRentalduration.getText().trim()
            );

            EquipmentModel model
                    = findEquipmentModel(modelName);

            if (model != null) {
                double estimate
                        = model.getDailyRentalPrice() * days;

                txtEstimaterate.setText(
                        String.format("$%.2f", estimate)
                );
            }
        } catch (NumberFormatException ex) {
            txtEstimaterate.setText("");
        }
    }

    private FlexGearEquipmentEnterprise findFlexGearEnterprise() {
        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise
                    : network.getEnterpriseDirectory()
                            .getEnterpriseList()) {

                if (enterprise instanceof FlexGearEquipmentEnterprise) {

                    return (FlexGearEquipmentEnterprise) enterprise;
                }
            }
        }

        return null;
    }

    /**
     * @desc Finds Org 3 (Equipment Catalog & Rental) inside FlexGear Enterprise
     * for cross-enterprise WR2 routing.
     */
    private Organization findFlexGearRentalOrg() {
        FlexGearEquipmentEnterprise flexGear = findFlexGearEnterprise();
        if (flexGear == null) {
            return null;
        }
        for (Organization org : flexGear.getOrganizationDirectory().getOrganizationList()) {
            if (org.getName().equals(Organization.Type.EquipmentCatalogAndRental.getValue())) {
                return org;
            }
        }
        return null;
    }

    private EquipmentModel findEquipmentModel(
            String modelName) {

        FlexGearEquipmentEnterprise flexGear
                = findFlexGearEnterprise();

        if (flexGear == null) {
            return null;
        }

        for (EquipmentModel model
                : flexGear.getEquipmentCatalog().getModelList()) {

            if (model.getModelName().equals(modelName)) {
                return model;
            }
        }

        return null;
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
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnSubmitorder = new javax.swing.JButton();
        cmbFranciseclub = new javax.swing.JComboBox<>();
        txtRentalduration = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnRefresh = new javax.swing.JButton();
        cmbEquipmentmodel = new javax.swing.JComboBox<>();
        txtEstimaterate = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();

        jLabel1.setText("Franchise club");

        jLabel2.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel2.setText("Franchise Club Manager");

        jLabel3.setText("Equipment model:");

        jLabel4.setText("Rental duration (days):");

        btnSubmitorder.setText("Submit Order");
        btnSubmitorder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitorderActionPerformed(evt);
            }
        });

        cmbFranciseclub.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Order ID", "Club", "Equipment", "Days", "Fee", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        cmbEquipmentmodel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtEstimaterate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEstimaterateActionPerformed(evt);
            }
        });

        jLabel5.setText("New Rental Order");

        jLabel6.setText("My rental orders");

        jLabel7.setText("Estimate rate");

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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtRentalduration)
                                    .addComponent(cmbFranciseclub, 0, 234, Short.MAX_VALUE)
                                    .addComponent(cmbEquipmentmodel, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtEstimaterate))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnSubmitorder)
                                .addGap(74, 74, 74))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel5)
                                        .addGap(202, 202, 202)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 222, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(btnBack)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh)
                .addGap(50, 50, 50))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(jLabel5))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFranciseclub, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbEquipmentmodel))
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtRentalduration, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 14, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEstimaterate, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSubmitorder)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addGap(23, 23, 23)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefresh)
                    .addComponent(btnBack))
                .addContainerGap(51, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtEstimaterateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEstimaterateActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEstimaterateActionPerformed

    private void btnSubmitorderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitorderActionPerformed
        // TODO add your handling code here:
        String club
                = (String) cmbFranciseclub.getSelectedItem();

        String modelName
                = (String) cmbEquipmentmodel.getSelectedItem();

        EquipmentModel equipment
                = findEquipmentModel(modelName);

        int rentalDays;

        try {
            rentalDays = Integer.parseInt(
                    txtRentalduration.getText().trim()
            );

            if (rentalDays <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid rental duration.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (club == null || equipment == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a club and equipment model.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EquipmentRentalOrderWorkRequest order
                = new EquipmentRentalOrderWorkRequest();

        order.setFranchiseClubName(club);
        order.setRequestedModel(equipment);
        order.setRentalDurationDays(rentalDays);
        order.calculateTotalOrderFee();
        order.setSender(account);
        order.setStatus("Submitted");

        order.setMessage(
                "Rental order for "
                + club
                + " - "
                + equipment.getModelName()
        );
        
        Organization flexGearRentalOrg = findFlexGearRentalOrg();
        if (flexGearRentalOrg == null) {
            JOptionPane.showMessageDialog(this, "FlexGear Rental Desk organization was not found.", "Routing Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        flexGearRentalOrg.getWorkQueue().getWorkRequestList().add(order);
        account.getWorkQueue().getWorkRequestList().add(order);

        account.getWorkQueue()
                .getWorkRequestList()
                .add(order);

        JOptionPane.showMessageDialog(
                this,
                "Rental order submitted successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );

        refreshData();

    }//GEN-LAST:event_btnSubmitorderActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        CardLayout layout
                = (CardLayout) container.getLayout();

        layout.previous(container);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        refreshData();

        JOptionPane.showMessageDialog(
                this,
                "Order table refreshed.",
                "Refresh",
                JOptionPane.INFORMATION_MESSAGE
        );
    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSubmitorder;
    private javax.swing.JComboBox<String> cmbEquipmentmodel;
    private javax.swing.JComboBox<String> cmbFranciseclub;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtEstimaterate;
    private javax.swing.JTextField txtRentalduration;
    // End of variables declaration//GEN-END:variables
}
