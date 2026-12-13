/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.enterprise.Enterprise;
import business.enterprise.FlexGearEquipmentEnterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import business.util.EmailNotificationService;
import business.domain.EquipmentUnit;
import business.workqueue.EquipmentInspectionWorkRequest;
import business.workqueue.EquipmentRentalOrderWorkRequest;

import javax.swing.JPanel;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import java.util.Date;
import javax.swing.JOptionPane;

/**
 * @desc Role 4: Rental Order Coordinator WorkArea (FlexGear Enterprise - Org
 * 3). Reviews inbound cross-enterprise WR2 rental orders from GoodLife
 * Franchise Club Managers, approves or rejects orders, and dispatches automated
 * JavaMail status notifications to the requesting club contact.
 *
 * @author Kinder
 */
public class RentalOrderCoordinatorWorkAreaJPanel extends javax.swing.JPanel {

    // @desc Navigation container and authenticated session context
    private JPanel container;
    private UserAccount account;
    private Organization organization;
    private FlexGearEquipmentEnterprise enterprise;

    private ArrayList<EquipmentRentalOrderWorkRequest> rentalOrders = new ArrayList<>();

    /**
     * @desc Initializes the Rental Order Coordinator work area with session
     * context.
     * @param container Parent CardLayout panel
     * @param acc Logged-in coordinator account
     * @param org Equipment Catalog & Rental organization
     * @param ent Parent FlexGearEquipmentEnterprise
     * @param sys Root EcoSystem singleton
     */
    public RentalOrderCoordinatorWorkAreaJPanel(JPanel container, UserAccount acc, Organization org, Enterprise ent, EcoSystem sys) {
        this.container = container;
        this.account = acc;
        this.organization = org;
        this.enterprise = (FlexGearEquipmentEnterprise) ent;
        initComponents();
        // Work areas are the only card in MainJFrame: Back has nowhere to go
        // (use the Logout button in the sidebar instead)
        btnBack.setVisible(false);
        refreshAll();
    }

    /**
     * @desc Dispatches a cross-organization WR3 EquipmentInspectionWorkRequest
     * to Org 4 (Maintenance Tech) when a WR2 rental order is approved.
     */
    private void dispatchInspectionRequest(EquipmentRentalOrderWorkRequest order) {
        if (enterprise == null || enterprise.getOrganizationDirectory() == null) {
            return;
        }
        Organization inspectionOrg = null;
        for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
            if (org.getName().equals(Organization.Type.EquipmentInspectionAndRepair.getValue())) {
                inspectionOrg = org;
                break;
            }
        }
        if (inspectionOrg == null) {
            return;
        }

        // Find a matching serialized unit for the requested model (or fall back to first available unit)
        EquipmentUnit targetUnit = null;
        for (EquipmentUnit unit : enterprise.getUnitInventory()) {
            if (unit.isAvailable() && !"Inactive".equalsIgnoreCase(unit.getCurrentCondition())) {
                if (order.getRequestedModel() != null && unit.getModel() == order.getRequestedModel()) {
                    targetUnit = unit;
                    break;
                }
                if (targetUnit == null) {
                    targetUnit = unit;
                }
            }
        }
        if (targetUnit == null) {
            return;
        }

        EquipmentInspectionWorkRequest wr3 = new EquipmentInspectionWorkRequest();
        wr3.setEquipmentUnit(targetUnit);
        wr3.setPreRentalCondition(targetUnit.getCurrentCondition());
        wr3.setSafetyPassed(false);
        wr3.setSender(account);
        wr3.setStatus("Pending Inspection");
        wr3.setMessage("Pre-rental safety check for Order " + order.getOrderId() + " (" + targetUnit.getSerialNumber() + ")");

        inspectionOrg.getWorkQueue().getWorkRequestList().add(wr3);
        account.getWorkQueue().getWorkRequestList().add(wr3);
        // Take the unit out of service until the technician certifies it
        targetUnit.updateCondition(targetUnit.getCurrentCondition(), false);
    }

    private void notifyOrderSender(EquipmentRentalOrderWorkRequest order, String decision, String note) {
        if (order.getSender() == null || order.getSender().getEmployee() == null) {
            System.out.println("[Email Skipped] No sender employee attached to order " + order.getOrderId());
            return;
        }
        String recipient = order.getSender().getEmployee().getEmail();
        String senderName = order.getSender().getEmployee().getName();
        String modelName = (order.getRequestedModel() != null)
                ? order.getRequestedModel().getModelName() : "Requested Equipment";

        String subject = "FlexGear Rental Order " + decision + ": " + order.getOrderId();
        String body = "Hello " + senderName + ",\n\n"
                + "Your equipment rental order status has been updated to: " + decision + "\n"
                + "Order ID: " + order.getOrderId() + "\n"
                + "Franchise Club: " + order.getFranchiseClubName() + "\n"
                + "Equipment Model: " + modelName + "\n"
                + "Duration: " + order.getRentalDurationDays() + " days\n"
                + "Total Rental Fee: $" + String.format("%.2f", order.getCalculatedRentalFee()) + "\n"
                + "Details: " + note + "\n\n"
                + "Regards,\nFlexGear Rental Desk";

        EmailNotificationService.sendNotificationAsync(recipient, subject, body);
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();
        btnApproveOrder = new javax.swing.JButton();
        btnRejectOrder = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel1.setText("Rental Order Coordinator Work Area");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Order ID", "Club Name", "Equipment Model", "Rental Days ", "Rental Fee", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        btnApproveOrder.setText("Approve Order");
        btnApproveOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveOrderActionPerformed(evt);
            }
        });

        btnRejectOrder.setText("Reject Order");
        btnRejectOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectOrderActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 694, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(14, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(btnBack)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnApproveOrder)
                .addGap(69, 69, 69)
                .addComponent(btnRejectOrder)
                .addGap(67, 67, 67))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBack)
                    .addComponent(btnApproveOrder)
                    .addComponent(btnRejectOrder))
                .addContainerGap(57, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnApproveOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveOrderActionPerformed
        // TODO add your handling code here:
        int selectedRow = jTable1.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a rental order first.",
                    "No Order Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EquipmentRentalOrderWorkRequest order
                = rentalOrders.get(selectedRow);

        order.setStatus("Approved");
        order.setReceiver(account);
        order.setResolveDate(new Date());
        order.setMessage(
                "Rental order approved for "
                + order.getFranchiseClubName()
        );

        dispatchInspectionRequest(order);

        // @desc Trigger asynchronous JavaMail notification to the requesting club contact
        String approvalMsg = "Rental order approved for " + order.getFranchiseClubName();
        notifyOrderSender(order, "Approved", approvalMsg);

        JOptionPane.showMessageDialog(
                this,
                "Rental order approved successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );

        refreshAll();
    }//GEN-LAST:event_btnApproveOrderActionPerformed

    private void btnRejectOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectOrderActionPerformed
        // TODO add your handling code here:
        int selectedRow = jTable1.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a rental order first.",
                    "No Order Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EquipmentRentalOrderWorkRequest order
                = rentalOrders.get(selectedRow);

        String reason = JOptionPane.showInputDialog(
                this,
                "Enter rejection reason:"
        );

        if (reason == null
                || reason.trim().isEmpty()) {
            return;
        }

        // Update work request status, assignee, and resolution date
        order.setStatus("Rejected");
        order.setReceiver(account);
        order.setResolveDate(new Date());
        order.setMessage(reason.trim());

        // Trigger asynchronous JavaMail notification with the rejection reason
        notifyOrderSender(order, "Rejected", "Reason: " + reason.trim());

        JOptionPane.showMessageDialog(
                this,
                "Rental order rejected.",
                "Order Rejected",
                JOptionPane.INFORMATION_MESSAGE
        );

        refreshAll();
    }//GEN-LAST:event_btnRejectOrderActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        if (container != null
                && container.getLayout() instanceof java.awt.CardLayout) {

            java.awt.CardLayout layout
                    = (java.awt.CardLayout) container.getLayout();

            layout.previous(container);
        }
    }//GEN-LAST:event_btnBackActionPerformed

    /**
     * @desc Reloads all EquipmentRentalOrderWorkRequest (WR2) entries from the
     * organization queue into jTable1.
     */
    private void refreshAll() {
        rentalOrders.clear();

        DefaultTableModel tableModel
                = (DefaultTableModel) jTable1.getModel();

        tableModel.setRowCount(0);

        for (business.workqueue.WorkRequest workRequest
                : organization.getWorkQueue()
                        .getWorkRequestList()) {

            if (workRequest instanceof EquipmentRentalOrderWorkRequest) {

                EquipmentRentalOrderWorkRequest order
                        = (EquipmentRentalOrderWorkRequest) workRequest;

                rentalOrders.add(order);

                String modelName = "";

                if (order.getRequestedModel() != null) {
                    modelName
                            = order.getRequestedModel()
                                    .getModelName();
                }

                tableModel.addRow(new Object[]{
                    order.getOrderId(),
                    order.getFranchiseClubName(),
                    modelName,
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApproveOrder;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRejectOrder;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
