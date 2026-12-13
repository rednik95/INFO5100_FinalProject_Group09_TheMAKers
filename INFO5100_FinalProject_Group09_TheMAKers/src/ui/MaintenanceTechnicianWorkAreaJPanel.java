/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.enterprise.Enterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import javax.swing.JPanel;
import business.workqueue.EquipmentInspectionWorkRequest;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import java.util.Date;
import javax.swing.JOptionPane;

/**
 * @desc Role 6: Maintenance Technician WorkArea (FlexGear Enterprise - Org 4).
 * Executes mechanical safety inspections (WR3), updates unit condition history,
 * and sets isSafetyPassed Boolean.
 *
 * @author Kinder
 */
public class MaintenanceTechnicianWorkAreaJPanel extends javax.swing.JPanel {

    /**
     * Creates new form MaintenanceTechnicianWorkAreaJPanel
     */
    private JPanel container;
    private UserAccount account;
    private Organization organization;

    private ArrayList<EquipmentInspectionWorkRequest> inspectionRequests
            = new ArrayList<>();

    public MaintenanceTechnicianWorkAreaJPanel(JPanel container, UserAccount acc, Organization org, Enterprise ent, EcoSystem sys) {
        this.container = container;
        this.account = acc;
        this.organization = org;
        initComponents();
        // Work areas are the only card in MainJFrame: Back has nowhere to go
        // (use the Logout button in the sidebar instead)
        btnBack.setVisible(false);

        refreshTable();
    }

    private void passInspection() {

        int selectedRow = jTable1.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an inspection request.",
                    "No Request Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EquipmentInspectionWorkRequest request
                = inspectionRequests.get(selectedRow);
        if (!"Pending Inspection".equals(request.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "Inspection " + request.getRequestId()
                    + " is already closed (" + request.getStatus() + ").",
                    "Inspection Closed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String condition = JOptionPane.showInputDialog(
                this,
                "Enter the equipment condition:"
        );

        if (condition == null
                || condition.trim().isEmpty()) {
            return;
        }

        String notes = JOptionPane.showInputDialog(
                this,
                "Enter technician notes:"
        );

        if (notes == null) {
            notes = "";
        }

        if (request.getEquipmentUnit() != null) {
            request.getEquipmentUnit().updateCondition(condition.trim(), true); // or ("Needs Repair", false) in failInspection()
        }

        request.setPostRentalCondition(condition.trim());
        request.setSafetyPassed(true);
        request.setTechnicianNotes(notes.trim());
        request.setStatus("Certified");
        request.setReceiver(account);
        request.setResolveDate(new Date());

        request.getEquipmentUnit().updateCondition(
                condition.trim(),
                true
        );

        JOptionPane.showMessageDialog(
                this,
                "Inspection passed successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );

        refreshTable();

    }

    private void failInspection() {

        int selectedRow = jTable1.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an inspection request.",
                    "No Request Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EquipmentInspectionWorkRequest request
                = inspectionRequests.get(selectedRow);
        if (!"Pending Inspection".equals(request.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "Inspection " + request.getRequestId()
                    + " is already closed (" + request.getStatus() + ").",
                    "Inspection Closed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String notes = JOptionPane.showInputDialog(
                this,
                "Enter the reason for failing the inspection:"
        );

        if (notes == null
                || notes.trim().isEmpty()) {
            return;
        }

        if (request.getEquipmentUnit() != null) {
            request.getEquipmentUnit().updateCondition("Needs Repair", false);
        }

        request.setPostRentalCondition("Damaged");
        request.setSafetyPassed(false);
        request.setTechnicianNotes(notes.trim());
        request.setStatus("Failed - Repair Required");
        request.setReceiver(account);
        request.setResolveDate(new Date());

        request.getEquipmentUnit().updateCondition(
                "Damaged",
                false
        );

        JOptionPane.showMessageDialog(
                this,
                "Inspection failed. The unit requires repair.",
                "Inspection Failed",
                JOptionPane.WARNING_MESSAGE
        );

        refreshTable();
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
        btnPassInspection = new javax.swing.JButton();
        btnFailInspection = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel1.setText("MaintenanceTechnicianWorkArea");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Request ID", "Unit Serial Number", "Model Name", "Pre-Condition", "Post-Condition", "Sefty Passed", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btnPassInspection.setText("Pass Inspection");
        btnPassInspection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPassInspectionActionPerformed(evt);
            }
        });

        btnFailInspection.setText("Fail Inspection");
        btnFailInspection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFailInspectionActionPerformed(evt);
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
                .addGap(31, 31, 31)
                .addComponent(btnBack)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnPassInspection)
                .addGap(63, 63, 63)
                .addComponent(btnFailInspection)
                .addGap(43, 43, 43))
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 281, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 656, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPassInspection)
                    .addComponent(btnFailInspection)
                    .addComponent(btnBack))
                .addContainerGap(37, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnPassInspectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPassInspectionActionPerformed
        // TODO add your handling code here:

        passInspection();
    }//GEN-LAST:event_btnPassInspectionActionPerformed

    private void btnFailInspectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFailInspectionActionPerformed
        // TODO add your handling code here:
        failInspection();
    }//GEN-LAST:event_btnFailInspectionActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:

        if (container != null
                && container.getLayout() instanceof java.awt.CardLayout) {

            java.awt.CardLayout layout
                    = (java.awt.CardLayout) container.getLayout();

            layout.previous(container);
        }
    }//GEN-LAST:event_btnBackActionPerformed

    private void refreshTable() {
        inspectionRequests.clear();

        DefaultTableModel tableModel
                = (DefaultTableModel) jTable1.getModel();

        tableModel.setRowCount(0);

        for (business.workqueue.WorkRequest workRequest
                : organization.getWorkQueue()
                        .getWorkRequestList()) {

            if (workRequest instanceof EquipmentInspectionWorkRequest) {

                EquipmentInspectionWorkRequest request
                        = (EquipmentInspectionWorkRequest) workRequest;

                inspectionRequests.add(request);

                String unitSerialNumber
                        = request.getEquipmentUnit()
                                .getSerialNumber();

                String modelName
                        = request.getEquipmentUnit()
                                .getModel()
                                .getModelName();

                tableModel.addRow(new Object[]{
                    request.getRequestId(),
                    unitSerialNumber,
                    modelName,
                    request.getPreRentalCondition(),
                    request.getPostRentalCondition(),
                    request.isSafetyPassed()
                    ? "Yes"
                    : "No",
                    request.getStatus()
                });
            }
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnFailInspection;
    private javax.swing.JButton btnPassInspection;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
