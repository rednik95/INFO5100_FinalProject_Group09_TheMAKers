/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.domain.CustomerProfile;
import business.domain.EquipmentUnit;
import business.enterprise.Enterprise;
import business.enterprise.LogisticsAndInsuranceEnterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import business.util.EmailNotificationService;
import business.workqueue.EquipmentDamageClaimWorkRequest;
import business.workqueue.WellnessSubsidyClaimWorkRequest;
import business.workqueue.WorkRequest;

import java.awt.CardLayout;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.util.Date;

/**
 * @desc Role 8: Insurance Claims Specialist WorkArea (Logistics & Wellness
 * Protection Enterprise - Org 6). Adjudicates WR5 Equipment Damage Claims and
 * WR6 Member Corporate Wellness Subsidy Claims.
 *
 * @author Mayu
 */
public class InsuranceClaimsSpecialistWorkAreaJPanel extends javax.swing.JPanel {

    private JPanel container;
    private UserAccount account;
    private Organization organization;
    private LogisticsAndInsuranceEnterprise enterprise;

    private ArrayList<WorkRequest> displayedClaims = new ArrayList<>();

    /**
     * @desc Initializes the Insurance Claims Specialist work area and attaches
     * table selection listeners.
     * @param container Parent CardLayout panel
     * @param acc Logged-in claims specialist account
     * @param org Wellness & Damage Claims organization
     * @param ent Parent LogisticsAndInsuranceEnterprise
     * @param sys Root EcoSystem singleton
     */
    public InsuranceClaimsSpecialistWorkAreaJPanel(JPanel container, UserAccount acc, Organization org, Enterprise ent, EcoSystem sys) {
        this.container = container;
        this.account = acc;
        this.organization = org;
        this.enterprise = (LogisticsAndInsuranceEnterprise) ent;
        initComponents();
        // Work areas are the only card in MainJFrame: Back has nowhere to go
        // (use the Logout button in the sidebar instead)
        btnBack.setVisible(false);
        refreshAll();

        jTable1.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {
                        displaySelectedClaim();
                    }
                });
    }

    /**
     * @desc Renders full details of the currently selected WR5 or WR6 claim in
     * jTextField1.
     */
    private void displaySelectedClaim() {

        int selectedRow
                = jTable1.getSelectedRow();

        if (selectedRow < 0
                || selectedRow >= displayedClaims.size()) {

            jTextField1.setText("");
            return;
        }

        WorkRequest request
                = displayedClaims.get(selectedRow);

        if (request instanceof EquipmentDamageClaimWorkRequest) {

            EquipmentDamageClaimWorkRequest claim
                    = (EquipmentDamageClaimWorkRequest) request;

            EquipmentUnit unit
                    = claim.getDamagedUnit();

            String equipment
                    = unit == null
                            ? "Unknown equipment"
                            : unit.getSerialNumber();

            jTextField1.setText(
                    "Request: " + claim.getRequestId()
                    + " | Type: Equipment Damage"
                    + " | Equipment: " + equipment
                    + " | Description: "
                    + claim.getDamageDescription()
                    + " | Estimated repair: "
                    + String.format(
                            "$%.2f",
                            claim.getRepairCostEstimate()
                    )
                    + " | Status: " + claim.getStatus()
            );
        }

        if (request instanceof WellnessSubsidyClaimWorkRequest) {

            WellnessSubsidyClaimWorkRequest claim
                    = (WellnessSubsidyClaimWorkRequest) request;

            CustomerProfile member
                    = claim.getMember();

            String memberName
                    = member == null
                            ? "Unknown member"
                            : member.getFullName();

            jTextField1.setText(
                    "Request: " + claim.getRequestId()
                    + " | Type: Wellness Subsidy"
                    + " | Member: " + memberName
                    + " | Policy: "
                    + claim.getInsurancePolicyNumber()
                    + " | Requested amount: "
                    + String.format(
                            "$%.2f",
                            claim.getRequestedSubsidyAmount()
                    )
                    + " | Status: " + claim.getStatus()
            );
        }
    }

    /**
     * @desc Safely returns the selected WorkRequest from displayedClaims, or
     * null if out of bounds.
     * @return Selected WorkRequest or null
     */
    private WorkRequest getSelectedClaim() {

        int selectedRow
                = jTable1.getSelectedRow();

        if (selectedRow < 0
                || selectedRow >= displayedClaims.size()) {

            return null;
        }

        return displayedClaims.get(selectedRow);

    }

    /**
     * @desc Sends an asynchronous JavaMail update for a WR5 Equipment Damage
     * Claim.
     * @param claim The settled or rejected damage claim
     * @param statusLabel Final decision text ("Settled" or "Rejected")
     */
    private void notifyDamageClaim(EquipmentDamageClaimWorkRequest claim, String statusLabel) {
        if (claim.getSender() == null || claim.getSender().getEmployee() == null) {
            System.out.println("[Email Skipped] No sender employee attached to damage claim " + claim.getRequestId());
            return;
        }
        String recipient = claim.getSender().getEmployee().getEmail();
        String senderName = claim.getSender().getEmployee().getName();
        String serial = (claim.getDamagedUnit() != null)
                ? claim.getDamagedUnit().getSerialNumber() : "N/A";

        String subject = "Equipment Damage Claim " + statusLabel + " (" + claim.getRequestId() + ")";
        String body = "Hello " + senderName + ",\n\n"
                + "Your equipment damage claim has been reviewed.\n"
                + "Claim ID: " + claim.getRequestId() + "\n"
                + "Equipment Serial #: " + serial + "\n"
                + "Decision: " + statusLabel + "\n"
                + "Approved Indemnity Payout: $" + String.format("%.2f", claim.getApprovedPayoutAmount()) + "\n\n"
                + "Regards,\nWellness & Damage Claims Team";

        EmailNotificationService.sendNotificationAsync(recipient, subject, body);
    }

    /**
     * @desc Sends an asynchronous JavaMail update to the member for a WR6
     * Wellness Subsidy Claim.
     * @param claim The approved or rejected subsidy claim
     * @param statusLabel Final decision text ("Rebate Applied" or "Rejected")
     * @param approvedRate Approved subsidy rate (e.g., 0.25f for 25%, or 0.0f
     * if rejected)
     */
    private void notifyWellnessSubsidy(WellnessSubsidyClaimWorkRequest claim, String statusLabel, float approvedRate) {
        if (claim.getMember() == null) {
            System.out.println("[Email Skipped] No customer profile attached to subsidy claim " + claim.getRequestId());
            return;
        }
        String recipient = claim.getMember().getEmail();
        String memberName = claim.getMember().getFullName();

        String subject = "Corporate Wellness Subsidy " + statusLabel + " (" + claim.getRequestId() + ")";
        String body = "Hello " + memberName + ",\n\n"
                + "Your corporate wellness subsidy request has been processed.\n"
                + "Request ID: " + claim.getRequestId() + "\n"
                + "Policy Number: " + claim.getInsurancePolicyNumber() + "\n"
                + "Status: " + statusLabel + "\n"
                + "Approved Rebate Rate: " + String.format("%.1f%%", approvedRate * 100.0f) + "\n\n"
                + "Regards,\nGoodLife-FlexGear Wellness Protection";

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
        jScrollBar1 = new javax.swing.JScrollBar();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jScrollBar2 = new javax.swing.JScrollBar();
        btnApprove = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        jLabel1.setText("Claims Waiting for Review");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Request ID", "Claim Type", "Member/Equipment", "Amount", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jLabel2.setText("Claim Details");

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        btnApprove.setText("Approve");
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });

        btnReject.setText("Reject");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel3.setText("Insurance Claim Specialist");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnBack)
                                        .addGap(311, 311, 311)
                                        .addComponent(btnApprove)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnReject)
                                        .addGap(31, 31, 31)
                                        .addComponent(btnRefresh))
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 655, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jScrollBar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(255, 255, 255)
                        .addComponent(jLabel3)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(148, 148, 148)
                        .addComponent(jScrollBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(83, 83, 83))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6))
                    .addComponent(jScrollBar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnApprove)
                    .addComponent(btnRefresh)
                    .addComponent(btnReject)
                    .addComponent(btnBack))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        if (container != null
                && container.getLayout() instanceof CardLayout) {

            CardLayout layout
                    = (CardLayout) container.getLayout();

            layout.previous(container);
        }
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        // TODO add your handling code here:
        WorkRequest request
                = getSelectedClaim();

        if (request == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a claim first.",
                    "No Claim Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (request instanceof EquipmentDamageClaimWorkRequest) {

            EquipmentDamageClaimWorkRequest claim
                    = (EquipmentDamageClaimWorkRequest) request;

            claim.setClaimApproved(true);
            claim.setApprovedPayoutAmount(
                    claim.getRepairCostEstimate()
            );
            claim.setStatus("Settled");
            claim.setResolveDate(new Date());

            enterprise.addApprovedClaimPayout(
                    claim.getApprovedPayoutAmount()
            );
            notifyDamageClaim(claim, "Settled");
        }

        if (request instanceof WellnessSubsidyClaimWorkRequest) {

            WellnessSubsidyClaimWorkRequest claim
                    = (WellnessSubsidyClaimWorkRequest) request;

            claim.setPolicyVerified(true);
            claim.setApprovedSubsidyRate(0.25f);
            claim.setStatus("Rebate Applied");
            claim.setResolveDate(new Date());
            notifyWellnessSubsidy(claim, "Rebate Applied", 0.25f);

        }

        JOptionPane.showMessageDialog(
                this,
                "Claim approved successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );

        refreshAll();
        jTextField1.setText("");

    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        // TODO add your handling code here:
        WorkRequest request
                = getSelectedClaim();

        if (request == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a claim first.",
                    "No Claim Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (request instanceof EquipmentDamageClaimWorkRequest) {

            EquipmentDamageClaimWorkRequest claim
                    = (EquipmentDamageClaimWorkRequest) request;

            claim.setClaimApproved(false);
            claim.setApprovedPayoutAmount(0.0);
            claim.setStatus("Rejected");
            claim.setResolveDate(new Date());

            notifyDamageClaim(claim, "Rejected");
        }

        if (request instanceof WellnessSubsidyClaimWorkRequest) {

            WellnessSubsidyClaimWorkRequest claim
                    = (WellnessSubsidyClaimWorkRequest) request;

            claim.setPolicyVerified(false);
            claim.setApprovedSubsidyRate(0.0f);
            claim.setStatus("Rejected");
            claim.setResolveDate(new Date());

            notifyWellnessSubsidy(claim, "Rebate Rejected", 0.0f);
        }

        JOptionPane.showMessageDialog(
                this,
                "Claim rejected.",
                "Claim Rejected",
                JOptionPane.INFORMATION_MESSAGE
        );

        refreshAll();
        jTextField1.setText("");

    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:

        refreshAll();
        jTextField1.setText("");

        JOptionPane.showMessageDialog(
                this,
                "Claims refreshed.", "Refresh",
                JOptionPane.INFORMATION_MESSAGE
        );


    }//GEN-LAST:event_btnRefreshActionPerformed

    private void refreshAll() {

        displayedClaims.clear();

        DefaultTableModel model
                = (DefaultTableModel) jTable1.getModel();

        model.setRowCount(0);

        for (WorkRequest request
                : organization.getWorkQueue()
                        .getWorkRequestList()) {

            if (request instanceof EquipmentDamageClaimWorkRequest) {

                EquipmentDamageClaimWorkRequest claim
                        = (EquipmentDamageClaimWorkRequest) request;

                displayedClaims.add(claim);

                EquipmentUnit unit
                        = claim.getDamagedUnit();

                String equipmentName
                        = unit == null
                                ? "Unknown equipment"
                                : unit.getSerialNumber();

                model.addRow(new Object[]{
                    claim.getRequestId(),
                    "Equipment Damage",
                    equipmentName,
                    String.format(
                    "$%.2f",
                    claim.getRepairCostEstimate()
                    ),
                    claim.getStatus()
                });
            }

            if (request instanceof WellnessSubsidyClaimWorkRequest) {

                WellnessSubsidyClaimWorkRequest claim
                        = (WellnessSubsidyClaimWorkRequest) request;

                displayedClaims.add(claim);

                CustomerProfile member
                        = claim.getMember();

                String memberName
                        = member == null
                                ? "Unknown member"
                                : member.getFullName();

                model.addRow(new Object[]{
                    claim.getRequestId(),
                    "Wellness Subsidy",
                    memberName,
                    String.format(
                    "$%.2f",
                    claim.getRequestedSubsidyAmount()
                    ),
                    claim.getStatus()
                });

            }
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollBar jScrollBar1;
    private javax.swing.JScrollBar jScrollBar2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
