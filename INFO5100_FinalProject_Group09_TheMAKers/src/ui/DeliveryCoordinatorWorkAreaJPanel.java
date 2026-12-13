/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.domain.DeliveryServiceArea;
import business.domain.EquipmentUnit;
import business.enterprise.Enterprise;
import business.enterprise.LogisticsAndInsuranceEnterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import business.util.EmailNotificationService;
import business.workqueue.DeliveryAppointmentWorkRequest;
import business.workqueue.EquipmentDamageClaimWorkRequest;
import business.workqueue.WorkRequest;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * @desc Role 7: Delivery Coordinator WorkArea (Logistics & Wellness Protection
 * Enterprise - Org 5). Matches postal prefixes to regional courier service
 * areas, completes WR4 deliveries, and files cross-organization WR5 Equipment
 * Damage Claims.
 *
 * @author Mayu
 */
public class DeliveryCoordinatorWorkAreaJPanel extends javax.swing.JPanel {

    private JPanel container;
    private UserAccount account;
    private Organization organization;
    private LogisticsAndInsuranceEnterprise enterprise;
    private EcoSystem business;
    private List<DeliveryAppointmentWorkRequest> displayedDeliveries = new ArrayList<>();

    public DeliveryCoordinatorWorkAreaJPanel(JPanel container, UserAccount acc, Organization org, Enterprise ent, EcoSystem sys) {
        this.container = container;
        this.account = acc;
        this.organization = org;
        this.enterprise = (LogisticsAndInsuranceEnterprise) ent;
        this.business = sys;
        initComponents();
        // Work areas are the only card in MainJFrame: Back has nowhere to go
        // (use the Logout button in the sidebar instead)
        btnBack.setVisible(false);
        configureTableAndListeners();
        refreshAll();

    }

    private void configureTableAndListeners() {
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateSelectedRequestDetails();
            }
        });

        setDetailFieldsEditable(false);
    }

    private void setDetailFieldsEditable(boolean editable) {
        txtUnit.setEditable(editable);
        txtType.setEditable(editable);
        txtAddress.setEditable(editable);
        txtCarrier.setEditable(editable);
        txtStatus.setEditable(editable);
    }

    private void clearDetailFields() {
        txtUnit.setText("");
        txtType.setText("");
        txtAddress.setText("");
        txtCarrier.setText("");
        txtStatus.setText("");
    }

    private DeliveryAppointmentWorkRequest getSelectedDeliveryRequest() {
        int row = jTable1.getSelectedRow();
        if (row < 0 || row >= displayedDeliveries.size()) {
            return null;
        }
        return displayedDeliveries.get(row);
    }

    private String resolveCarrierSummary(DeliveryAppointmentWorkRequest req) {
        String postal = req.getPostalCode();
        if (postal == null || postal.trim().length() < 3) {
            return "No partner (invalid postal code)";
        }
        String prefix = postal.trim().substring(0, 3);
        for (DeliveryServiceArea a : enterprise.getServiceAreas()) {
            if (a.getPostalPrefix().equalsIgnoreCase(prefix)) {
                return a.getPartnerName() + " (" + a.getRegionName() + ", Avg Delay: " + a.getAverageDelayHours() + "h)";
            }
        }
        return "No partner covers " + prefix.toUpperCase();
    }

    private void populateSelectedRequestDetails() {
        DeliveryAppointmentWorkRequest req = getSelectedDeliveryRequest();
        if (req == null) {
            clearDetailFields();
            return;
        }

        EquipmentUnit unit = req.getAssignedUnit();
        String unitLabel = unit != null
                ? unit.getSerialNumber() + (unit.getModel() != null ? " - " + unit.getModel().getModelName() : "")
                : safeString(req.getMessage());

        String address = safeString(req.getCustomerAddress());
        txtUnit.setText(unitLabel);
        txtType.setText(safeString(req.getAppointmentType()));
        txtAddress.setText(address);
        txtCarrier.setText(resolveCarrierSummary(req));
        txtStatus.setText(safeString(req.getStatus()));
    }

    private String extractZipOrPostal(String address) {
        if (address == null || address.isBlank()) {
            return "";
        }
        String[] tokens = address.trim().split("\\s+");
        for (int i = tokens.length - 1; i >= 0; i--) {
            String clean = tokens[i].replaceAll("[^A-Za-z0-9-]", "");
            if (clean.matches("\\d{5}(-\\d{4})?") || clean.matches("[A-Za-z]\\d[A-Za-z]\\d[A-Za-z]\\d")) {
                return clean;
            }
        }
        return tokens[tokens.length - 1];
    }

    private String safeString(String s) {
        return s == null ? "" : s;
    }

    private Organization findClaimsOrg() {
        for (Organization o : enterprise.getOrganizationDirectory().getOrganizationList()) {
            if (o.getName().equals(Organization.Type.WellnessAndDamageClaims.getValue())) {
                return o;
            }
        }
        return null;
    }

    /**
     * @desc Sends an asynchronous JavaMail delivery status alert to the
     * appointment's requesting contact.
     * @param req The updated WR4 delivery appointment
     * @param extraNote Optional status details (e.g., carrier summary or damage
     * claim note)
     */
    private void notifyDeliverySender(DeliveryAppointmentWorkRequest req, String extraNote) {
        if (req.getSender() == null || req.getSender().getEmployee() == null) {
            System.out.println("[Email Skipped] No sender employee attached to delivery " + safeString(req.getRequestId()));
            return;
        }
        String recipient = req.getSender().getEmployee().getEmail();
        String senderName = req.getSender().getEmployee().getName();
        String serial = (req.getAssignedUnit() != null)
                ? req.getAssignedUnit().getSerialNumber() : "N/A";

        String subject = "Delivery Update [" + safeString(req.getStatus()) + "]: " + safeString(req.getRequestId());
        String body = "Hello " + senderName + ",\n\n"
                + "Your delivery appointment status has been updated to: " + safeString(req.getStatus()) + "\n"
                + "Unit Serial #: " + serial + "\n"
                + "Scheduled Date: " + safeString(req.getScheduledDate()) + "\n"
                + "Destination: " + safeString(req.getCustomerAddress()) + "\n"
                + "Assigned Partner: " + resolveCarrierSummary(req) + "\n"
                + "Notes: " + safeString(extraNote) + "\n\n"
                + "Regards,\nRegional Delivery Dispatch";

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
        btnProcess = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        txtUnit = new javax.swing.JTextField();
        txtAddress = new javax.swing.JTextField();
        txtType = new javax.swing.JTextField();
        txtCarrier = new javax.swing.JTextField();
        txtStatus = new javax.swing.JTextField();
        btnBack = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel1.setText("Delivery and pickup appointments");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Request Date", "Unit", "Type", "Zip Code", "Sender", "Reciever", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btnProcess.setText("Process");
        btnProcess.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProcessActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        txtUnit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUnitActionPerformed(evt);
            }
        });

        txtAddress.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAddressActionPerformed(evt);
            }
        });

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        jLabel2.setText("Unit");

        jLabel3.setText("Type");

        jLabel4.setText("Address");

        jLabel5.setText("Carrier");

        jLabel6.setText("Status");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 322, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addGap(119, 119, 119)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtType)
                            .addComponent(txtUnit)
                            .addComponent(txtAddress)
                            .addComponent(txtCarrier, javax.swing.GroupLayout.DEFAULT_SIZE, 296, Short.MAX_VALUE)
                            .addComponent(txtStatus)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnProcess)
                                .addGap(18, 18, 18)
                                .addComponent(btnRefresh))
                            .addComponent(btnBack)))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 556, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(14, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnProcess)
                    .addComponent(btnRefresh))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUnit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtType, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCarrier, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnBack)
                .addContainerGap(11, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        refreshAll();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void txtUnitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUnitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUnitActionPerformed

    private void txtAddressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAddressActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAddressActionPerformed

    private void btnProcessActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProcessActionPerformed
        // TODO add your handling code here:
        DeliveryAppointmentWorkRequest req = getSelectedDeliveryRequest();
        if (req == null) {
            JOptionPane.showMessageDialog(this, "Please select a delivery or pickup appointment first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // An appointment can only be processed once
        if (!"Scheduled".equals(req.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "Appointment " + safeString(req.getRequestId())
                    + " is already closed (" + safeString(req.getStatus()) + ").",
                    "Appointment Closed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] options = {"Complete WR4 Delivery/Pickup", "File WR5 Damage Claim", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Select an action for Request ID: " + safeString(req.getRequestId()),
                "Process Appointment",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        // Option 0: "Complete WR4 Delivery/Pickup"
        if (choice == 0) {
            boolean isPickup = "Return Pickup".equals(req.getAppointmentType());
            String newStatus = isPickup ? "Completed" : "Delivered";

            req.setStatus(newStatus);
            req.setReceiver(account);
            req.setResolveDate(new Date());
            if (req.getAssignedUnit() != null) {
                // Delivered: the unit is now at the customer.
                // Picked up: it must pass a WR3 inspection before it can be rented again.
                req.getAssignedUnit().updateCondition(req.getAssignedUnit().getCurrentCondition(), false);
            }

            notifyDeliverySender(req, isPickup
                    ? "Equipment picked up and returned to FlexGear (awaiting safety inspection)."
                    : "Equipment delivered to the customer.");
            refreshAll();
            JOptionPane.showMessageDialog(this, "WR4 appointment marked as " + newStatus + ".");
        } // Option 1: "File WR5 Damage Claim"
        else if (choice == 1) {
            String description = JOptionPane.showInputDialog(this, "Describe the equipment damage for the WR5 claim:");
            if (description == null || description.trim().isEmpty()) {
                return;
            }

            String estimateInput = JOptionPane.showInputDialog(this, "Enter estimated repair cost ($):");
            double estimate = 0.0;
            try {
                if (estimateInput != null && !estimateInput.trim().isEmpty()) {
                    estimate = Double.parseDouble(estimateInput.trim());
                    if (estimate < 0) {
                        JOptionPane.showMessageDialog(this, "Repair cost estimate cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric repair cost.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Organization claimsOrg = findClaimsOrg();
            if (claimsOrg == null) {
                JOptionPane.showMessageDialog(this, "The Wellness & Damage Claims organization isn't set up.");
                return;
            }

            EquipmentDamageClaimWorkRequest claim = new EquipmentDamageClaimWorkRequest();
            claim.setDamagedUnit(req.getAssignedUnit());
            claim.setDamageDescription(description.trim());
            claim.setRepairCostEstimate(estimate);
            claim.setClaimApproved(false);
            claim.setSender(account);
            claim.setMessage("WR5 Damage Claim from " + safeString(req.getRequestId()) + ": " + description.trim());
            claim.setStatus("Claim Filed");

            claimsOrg.getWorkQueue().getWorkRequestList().add(claim);
            if (req.getAssignedUnit() != null) {
                req.getAssignedUnit().updateCondition("Damaged", false);
            }

            req.setStatus("Damage Claim Filed (WR5)");
            req.setReceiver(account);
            req.setResolveDate(new Date());

            // @desc Notify the original inventory contact that return damage was logged
            notifyDeliverySender(req, "Damage reported (" + description.trim() + "). WR5 Claim ID: " + claim.getRequestId());

            refreshAll();
            JOptionPane.showMessageDialog(this, "WR5 Equipment Damage Claim routed to Wellness & Damage Claims.");
        }
    }//GEN-LAST:event_btnProcessActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        container.remove(this);
        CardLayout layout = (CardLayout) container.getLayout();
        layout.previous(container);
    }//GEN-LAST:event_btnBackActionPerformed

    private void refreshAll() {
        displayedDeliveries.clear();

        DefaultTableModel tableModel
                = (DefaultTableModel) jTable1.getModel();

        tableModel.setRowCount(0);
        clearDetailFields();

        for (WorkRequest workRequest
                : organization.getWorkQueue()
                        .getWorkRequestList()) {

            if (workRequest instanceof DeliveryAppointmentWorkRequest) {

                DeliveryAppointmentWorkRequest request
                        = (DeliveryAppointmentWorkRequest) workRequest;

                displayedDeliveries.add(request);

                String unitName = "";

                if (request.getAssignedUnit() != null) {
                    unitName
                            = request.getAssignedUnit()
                                    .getSerialNumber();
                }

                String senderName = request.getSender() == null
                        ? ""
                        : request.getSender().toString();

                String receiverName = request.getReceiver() == null
                        ? ""
                        : request.getReceiver().toString();

                tableModel.addRow(new Object[]{
                    request.getRequestDate(),
                    unitName,
                    request.getAppointmentType(),
                    request.getPostalCode(),
                    senderName,
                    receiverName,
                    request.getStatus()
                });
            }
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnProcess;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtCarrier;
    private javax.swing.JTextField txtStatus;
    private javax.swing.JTextField txtType;
    private javax.swing.JTextField txtUnit;
    // End of variables declaration//GEN-END:variables
}
