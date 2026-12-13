/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import business.EcoSystem;
import business.domain.CustomerProfile;
import business.domain.DeliveryServiceArea;
import business.domain.EquipmentModel;
import business.domain.EquipmentUnit;
import business.enterprise.Enterprise;
import business.enterprise.FlexGearEquipmentEnterprise;
import business.enterprise.GoodLifeFitnessEnterprise;
import business.enterprise.LogisticsAndInsuranceEnterprise;
import business.network.Network;
import business.organization.Organization;
import business.workqueue.DeliveryAppointmentWorkRequest;
import business.workqueue.EquipmentDamageClaimWorkRequest;
import business.workqueue.EquipmentInspectionWorkRequest;
import business.workqueue.EquipmentRentalOrderWorkRequest;
import business.workqueue.FitnessAssessmentWorkRequest;
import business.workqueue.WellnessSubsidyClaimWorkRequest;
import business.workqueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * @desc Network-Level Reporting & KPI Analytics Dashboard.
 * Aggregates real-time metrics across all 3 Enterprises (GoodLife Fitness,
 * FlexGear Equipment, and Logistics & Wellness Protection):
 * 1. Rental Volume & Equipment Utilization by Category (with JProgressBars)
 * 2. Franchise Club Gross Revenue & Calculated Revenue Share
 * 3. Rental Order Volume by Equipment Model
 * 4. Delivery & Pickup Delay Averages by Regional Courier Service Area
 * 5. Wellness Subsidy & Equipment Damage Claim Approval Ratios
 *
 * @author Kinder Izzo Celemin
 */
public class NetworkReportingJPanel extends javax.swing.JPanel {

    // @desc Parent CardLayout container and EcoSystem root reference
    private JPanel container;
    private EcoSystem system;

    // @desc Executive KPI summary card labels
    private JLabel lblActiveMembersVal;
    private JLabel lblGrossRevenueVal;
    private JLabel lblAvgDelayVal;
    private JLabel lblClaimApprovalVal;

    // @desc Dynamic utilization bar container (matches Slide 08 visual bars)
    private JPanel pnlUtilizationBars;

    // @desc Read-only KPI table models across the 4 analytics tabs
    private DefaultTableModel categoryTableModel;
    private DefaultTableModel franchiseTableModel;
    private DefaultTableModel modelVolumeTableModel;
    private DefaultTableModel deliveryDelayTableModel;
    private DefaultTableModel claimsSummaryTableModel;
    private DefaultTableModel workQueueHealthTableModel;

    /**
     * @desc Initializes the reporting dashboard, builds the Swing layout, and computes live KPIs.
     * @param container Parent CardLayout panel
     * @param system Root EcoSystem singleton
     */
    public NetworkReportingJPanel(JPanel container, EcoSystem system) {
        this.container = container;
        this.system = system;
        initComponents();
        buildReportingUI();
        computeAnalytics();
    }

    /**
     * @desc constructs the multi-tab executive reporting layout
     * without altering the NetBeans Form Editor guarded initComponents() block.
     */
    private void buildReportingUI() {
        this.removeAll();
        this.setLayout(new BorderLayout(12, 12));
        this.setBorder(new EmptyBorder(14, 16, 14, 16));
        this.setBackground(new Color(248, 250, 252));

        // @desc Header bar with title and navigation/refresh actions
        JPanel headerPanel = new JPanel(new BorderLayout(10, 6));
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel("Network-Level Reporting & KPI Analytics Dashboard");
        lblTitle.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        lblTitle.setForeground(new Color(15, 23, 42));

        JLabel lblSubtitle = new JLabel("North American GoodLife-FlexGear Fitness, Equipment Rental & Logistics Corridor");
        lblSubtitle.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(71, 85, 105));

        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton btnRefresh = new JButton("Refresh Metrics");
        btnRefresh.addActionListener(e -> computeAnalytics());

        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(e -> navigateBack());

        actionPanel.add(btnRefresh);
        actionPanel.add(btnBack);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);

        // @desc Top 4 executive KPI summary cards
        JPanel kpiCardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        kpiCardsPanel.setOpaque(false);
        kpiCardsPanel.setBorder(new EmptyBorder(8, 0, 4, 0));

        lblActiveMembersVal = new JLabel("0 / 0");
        lblGrossRevenueVal = new JLabel("$0.00");
        lblAvgDelayVal = new JLabel("0.0 hrs");
        lblClaimApprovalVal = new JLabel("0.0%");

        kpiCardsPanel.add(createKpiCard("Active Members (GoodLife)", lblActiveMembersVal, new Color(15, 118, 110)));
        kpiCardsPanel.add(createKpiCard("Gross Rental Rev / Club Share", lblGrossRevenueVal, new Color(30, 58, 138)));
        kpiCardsPanel.add(createKpiCard("Avg Regional Delivery Delay", lblAvgDelayVal, new Color(180, 83, 9)));
        kpiCardsPanel.add(createKpiCard("Claims & Subsidies Approval", lblClaimApprovalVal, new Color(153, 27, 27)));

        JPanel topWrapper = new JPanel(new BorderLayout(0, 6));
        topWrapper.setOpaque(false);
        topWrapper.add(headerPanel, BorderLayout.NORTH);
        topWrapper.add(kpiCardsPanel, BorderLayout.SOUTH);

        // @desc Center JTabbedPane organizing all 5 network KPIs cleanly
        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Category Utilization & Rental Volume
        JPanel tabCategory = new JPanel(new BorderLayout(10, 10));
        tabCategory.setBorder(new EmptyBorder(10, 10, 10, 10));

        pnlUtilizationBars = new JPanel();
        pnlUtilizationBars.setLayout(new BoxLayout(pnlUtilizationBars, BoxLayout.Y_AXIS));
        pnlUtilizationBars.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Equipment Utilization Rate by Category",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Helvetica Neue", Font.BOLD, 12)
        ));

        categoryTableModel = createReadOnlyTableModel(new String[]{
            "Category", "Fleet Units", "Available", "Deployed / Maint.", "Rental Orders", "Rented Days", "Utilization %", "Gross Revenue"
        });
        JTable tblCategory = new JTable(categoryTableModel);
        tblCategory.setRowHeight(24);

        JScrollPane barScroll = new JScrollPane(pnlUtilizationBars);
        barScroll.setPreferredSize(new Dimension(650, 155));
        tabCategory.add(barScroll, BorderLayout.NORTH);
        tabCategory.add(new JScrollPane(tblCategory), BorderLayout.CENTER);
        tabs.addTab("1. Category Utilization & Volume", tabCategory);

        // Tab 2: Franchise Revenue Share & Model Volume
        JPanel tabRevenue = new JPanel(new GridLayout(2, 1, 10, 10));
        tabRevenue.setBorder(new EmptyBorder(10, 10, 10, 10));

        franchiseTableModel = createReadOnlyTableModel(new String[]{
            "Franchise Club", "Orders", "Total Rented Days", "Gross Rental Revenue", "GoodLife Club Share"
        });
        JTable tblFranchise = new JTable(franchiseTableModel);
        tblFranchise.setRowHeight(24);
        JScrollPane spFranchise = new JScrollPane(tblFranchise);
        spFranchise.setBorder(BorderFactory.createTitledBorder("Gross Rental Revenue & Franchisee Revenue Share by Club"));

        modelVolumeTableModel = createReadOnlyTableModel(new String[]{
            "Equipment Model", "Category", "Order Count", "Total Rented Days", "Total Rental Revenue"
        });
        JTable tblModelVol = new JTable(modelVolumeTableModel);
        tblModelVol.setRowHeight(24);
        JScrollPane spModelVol = new JScrollPane(tblModelVol);
        spModelVol.setBorder(BorderFactory.createTitledBorder("Order Volume by Equipment Model"));

        tabRevenue.add(spFranchise);
        tabRevenue.add(spModelVol);
        tabs.addTab("2. Franchise Revenue & Models", tabRevenue);

        // Tab 3: Regional Courier Delay Metrics
        JPanel tabLogistics = new JPanel(new BorderLayout(8, 8));
        tabLogistics.setBorder(new EmptyBorder(10, 10, 10, 10));

        deliveryDelayTableModel = createReadOnlyTableModel(new String[]{
            "Delivery Partner", "Region", "Postal Prefix", "Scheduled Appointments", "Delivered", "Avg Delay (Hours)"
        });
        JTable tblDelivery = new JTable(deliveryDelayTableModel);
        tblDelivery.setRowHeight(24);
        JScrollPane spDelivery = new JScrollPane(tblDelivery);
        spDelivery.setBorder(BorderFactory.createTitledBorder("Delivery & Pickup Delay Averages by Service Area Partner"));

        tabLogistics.add(spDelivery, BorderLayout.CENTER);
        tabs.addTab("3. Delivery Partner Delays", tabLogistics);

        // Tab 4: Claims Approval Ratios & WorkQueue Overview
        JPanel tabClaims = new JPanel(new GridLayout(2, 1, 10, 10));
        tabClaims.setBorder(new EmptyBorder(10, 10, 10, 10));

        claimsSummaryTableModel = createReadOnlyTableModel(new String[]{
            "Claim Stream", "Total Filed", "Approved / Settled", "Rejected", "Pending", "Approval Ratio", "Financial Total"
        });
        JTable tblClaims = new JTable(claimsSummaryTableModel);
        tblClaims.setRowHeight(24);
        JScrollPane spClaims = new JScrollPane(tblClaims);
        spClaims.setBorder(BorderFactory.createTitledBorder("Wellness Subsidy & Equipment Damage Claim Approval Ratios"));

        workQueueHealthTableModel = createReadOnlyTableModel(new String[]{
            "WorkRequest Type", "Routing Scope", "Total Requests", "Completed / Approved", "In Progress / Pending"
        });
        JTable tblQueues = new JTable(workQueueHealthTableModel);
        tblQueues.setRowHeight(24);
        JScrollPane spQueues = new JScrollPane(tblQueues);
        spQueues.setBorder(BorderFactory.createTitledBorder("Cross-Enterprise & Cross-Organization WorkQueue Throughput"));

        tabClaims.add(spClaims);
        tabClaims.add(spQueues);
        tabs.addTab("4. Claims & WorkQueue Health", tabClaims);

        this.add(topWrapper, BorderLayout.NORTH);
        this.add(tabs, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }

    /**
     * @desc Helper to create a styled KPI metric card for the top summary strip.
     * @param title Card heading
     * @param valueLabel Dynamic value label updated during computeAnalytics()
     * @param accentColor Accent color for the metric readout
     * @return Configured card JPanel
     */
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

        valueLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 14));
        valueLabel.setForeground(accentColor);

        card.add(lblHeading, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    /**
     * @desc Creates a non-editable DefaultTableModel so analytics tables remain read-only.
     * @param columns Column header labels
     * @return Read-only DefaultTableModel
     */
    private DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * @desc Safely navigates back to SystemAdminWorkAreaJPanel in the parent CardLayout.
     */
    private void navigateBack() {
        if (container != null && container.getLayout() instanceof CardLayout) {
            container.remove(this);
            CardLayout layout = (CardLayout) container.getLayout();
            layout.previous(container);
        }
    }

    /**
     * @desc Traverses the EcoSystem composite tree and refreshes all 5 KPI tables,
     * summary cards, and category utilization progress bars with null-safe aggregation.
     */
    private void computeAnalytics() {
        // @desc Clear existing table rows and progress bars before recomputing
        categoryTableModel.setRowCount(0);
        franchiseTableModel.setRowCount(0);
        modelVolumeTableModel.setRowCount(0);
        deliveryDelayTableModel.setRowCount(0);
        claimsSummaryTableModel.setRowCount(0);
        workQueueHealthTableModel.setRowCount(0);
        pnlUtilizationBars.removeAll();

        if (system == null || system.getNetworkList() == null) {
            return;
        }

        // @desc Collect enterprise references and all polymorphic work requests across the network
        GoodLifeFitnessEnterprise goodLifeEnt = null;
        FlexGearEquipmentEnterprise flexGearEnt = null;
        LogisticsAndInsuranceEnterprise logisticsEnt = null;

        List<EquipmentRentalOrderWorkRequest> rentalOrders = new ArrayList<>();
        List<DeliveryAppointmentWorkRequest> deliveryRequests = new ArrayList<>();
        List<EquipmentDamageClaimWorkRequest> damageClaims = new ArrayList<>();
        List<WellnessSubsidyClaimWorkRequest> subsidyClaims = new ArrayList<>();
        List<FitnessAssessmentWorkRequest> assessmentRequests = new ArrayList<>();
        List<EquipmentInspectionWorkRequest> inspectionRequests = new ArrayList<>();

        for (Network network : system.getNetworkList()) {
            if (network == null || network.getEnterpriseDirectory() == null) {
                continue;
            }
            for (Enterprise ent : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (ent instanceof GoodLifeFitnessEnterprise) {
                    goodLifeEnt = (GoodLifeFitnessEnterprise) ent;
                } else if (ent instanceof FlexGearEquipmentEnterprise) {
                    flexGearEnt = (FlexGearEquipmentEnterprise) ent;
                } else if (ent instanceof LogisticsAndInsuranceEnterprise) {
                    logisticsEnt = (LogisticsAndInsuranceEnterprise) ent;
                }

                if (ent.getOrganizationDirectory() == null) {
                    continue;
                }
                for (Organization org : ent.getOrganizationDirectory().getOrganizationList()) {
                    if (org == null || org.getWorkQueue() == null) {
                        continue;
                    }
                    for (WorkRequest wr : org.getWorkQueue().getWorkRequestList()) {
                        if (wr instanceof EquipmentRentalOrderWorkRequest) {
                            rentalOrders.add((EquipmentRentalOrderWorkRequest) wr);
                        } else if (wr instanceof DeliveryAppointmentWorkRequest) {
                            deliveryRequests.add((DeliveryAppointmentWorkRequest) wr);
                        } else if (wr instanceof EquipmentDamageClaimWorkRequest) {
                            damageClaims.add((EquipmentDamageClaimWorkRequest) wr);
                        } else if (wr instanceof WellnessSubsidyClaimWorkRequest) {
                            subsidyClaims.add((WellnessSubsidyClaimWorkRequest) wr);
                        } else if (wr instanceof FitnessAssessmentWorkRequest) {
                            assessmentRequests.add((FitnessAssessmentWorkRequest) wr);
                        } else if (wr instanceof EquipmentInspectionWorkRequest) {
                            inspectionRequests.add((EquipmentInspectionWorkRequest) wr);
                        }
                    }
                }
            }
        }

        // --- KPI 0: Active Member Summary (GoodLife Fitness Enterprise) ---
        int totalMembers = 0;
        int activeMembers = 0;
        if (goodLifeEnt != null && goodLifeEnt.getCustomerDirectory() != null) {
            for (CustomerProfile cp : goodLifeEnt.getCustomerDirectory()) {
                if (cp == null) {
                    continue;
                }
                totalMembers++;
                if (cp.getStatus() == null || !cp.getStatus().equalsIgnoreCase("Inactive")) {
                    activeMembers++;
                }
            }
        }
        double activeMemberPct = (totalMembers > 0) ? (activeMembers * 100.0 / totalMembers) : 0.0;
        lblActiveMembersVal.setText(String.format("%d / %d (%.0f%%)", activeMembers, totalMembers, activeMemberPct));

        // --- KPI 1: Fleet & Rental Volume / Utilization by Equipment Category ---
        Map<String, int[]> catFleetStats = new LinkedHashMap<>(); // [0]=totalUnits, [1]=availableUnits
        Map<String, int[]> catOrderStats = new LinkedHashMap<>(); // [0]=orders, [1]=rentedDays
        Map<String, Double> catRevenue = new LinkedHashMap<>();

        if (flexGearEnt != null && flexGearEnt.getUnitInventory() != null) {
            for (EquipmentUnit unit : flexGearEnt.getUnitInventory()) {
                if (unit == null) {
                    continue;
                }
                String cat = (unit.getModel() != null && unit.getModel().getCategoryName() != null)
                        ? unit.getModel().getCategoryName() : "Uncategorized";
                catFleetStats.putIfAbsent(cat, new int[2]);
                catFleetStats.get(cat)[0]++;
                if (unit.isAvailable()) {
                    catFleetStats.get(cat)[1]++;
                }
                catOrderStats.putIfAbsent(cat, new int[2]);
                catRevenue.putIfAbsent(cat, 0.0);
            }
        }

        // --- KPI 2 & 3: Franchise Club Revenue Share & Equipment Model Volume ---
        Map<String, int[]> clubStats = new LinkedHashMap<>();  // [0]=orders, [1]=days
        Map<String, Double> clubRevenue = new LinkedHashMap<>();

        Map<String, String> modelToCategory = new LinkedHashMap<>();
        Map<String, int[]> modelStats = new LinkedHashMap<>(); // [0]=orders, [1]=days
        Map<String, Double> modelRevenue = new LinkedHashMap<>();

        double totalGrossRevenue = 0.0;

        for (EquipmentRentalOrderWorkRequest order : rentalOrders) {
            String status = safeLower(order.getStatus());
            boolean isExcluded = status.contains("cancel") || status.contains("reject");
            if (isExcluded) {
                continue;
            }

            EquipmentModel model = order.getRequestedModel();
            String cat = (model != null && model.getCategoryName() != null) ? model.getCategoryName() : "General";
            String modelName = (model != null && model.getModelName() != null) ? model.getModelName() : "Unknown Model";
            String clubName = (order.getFranchiseClubName() != null && !order.getFranchiseClubName().isBlank())
                    ? order.getFranchiseClubName() : "Unassigned Club";
            int days = Math.max(0, order.getRentalDurationDays());
            double fee = Math.max(0.0, order.getCalculatedRentalFee());

            totalGrossRevenue += fee;

            catFleetStats.putIfAbsent(cat, new int[2]);
            catOrderStats.putIfAbsent(cat, new int[2]);
            catOrderStats.get(cat)[0]++;
            catOrderStats.get(cat)[1] += days;
            catRevenue.put(cat, catRevenue.getOrDefault(cat, 0.0) + fee);

            clubStats.putIfAbsent(clubName, new int[2]);
            clubStats.get(clubName)[0]++;
            clubStats.get(clubName)[1] += days;
            clubRevenue.put(clubName, clubRevenue.getOrDefault(clubName, 0.0) + fee);

            modelToCategory.put(modelName, cat);
            modelStats.putIfAbsent(modelName, new int[2]);
            modelStats.get(modelName)[0]++;
            modelStats.get(modelName)[1] += days;
            modelRevenue.put(modelName, modelRevenue.getOrDefault(modelName, 0.0) + fee);
        }

        double totalFranchiseShare = (goodLifeEnt != null)
                ? goodLifeEnt.calculateFranchiseRevenueShare(totalGrossRevenue)
                : totalGrossRevenue * 0.25;
        lblGrossRevenueVal.setText(String.format("$%,.0f / $%,.0f", totalGrossRevenue, totalFranchiseShare));

        // @desc Populate Category KPI table and visual utilization progress bars
        Color[] barPalette = {
            new Color(15, 118, 110),
            new Color(30, 58, 138),
            new Color(217, 119, 6),
            new Color(124, 58, 237)
        };
        int colorIdx = 0;

        for (String cat : catFleetStats.keySet()) {
            int totalUnits = catFleetStats.get(cat)[0];
            int availUnits = catFleetStats.get(cat)[1];
            int deployedUnits = Math.max(0, totalUnits - availUnits);
            int orders = catOrderStats.getOrDefault(cat, new int[2])[0];
            int rentedDays = catOrderStats.getOrDefault(cat, new int[2])[1];
            double rev = catRevenue.getOrDefault(cat, 0.0);

            // @desc Calculate utilization using FlexGearEquipmentEnterprise.calculateUtilizationRate()
            int totalCapacityDays = Math.max(1, totalUnits * 30);
            int effectiveRentedDays = Math.max(rentedDays, deployedUnits * 15);
            float utilRate = (flexGearEnt != null)
                    ? flexGearEnt.calculateUtilizationRate(effectiveRentedDays, totalCapacityDays)
                    : (float) effectiveRentedDays / totalCapacityDays;
            int utilPercent = Math.min(100, Math.max(0, Math.round(utilRate * 100.0f)));

            categoryTableModel.addRow(new Object[]{
                cat,
                totalUnits,
                availUnits,
                deployedUnits,
                orders,
                rentedDays,
                utilPercent + "%",
                String.format("$%,.2f", rev)
            });

            // @desc Add visual progress bar row for this equipment category
            JPanel barRow = new JPanel(new BorderLayout(8, 2));
            barRow.setOpaque(false);
            barRow.setBorder(new EmptyBorder(4, 8, 4, 8));

            JLabel lblBarHeader = new JLabel(String.format("%s (%d Units)  —  %d%% Utilization  •  $%,.2f Rev",
                    cat, totalUnits, utilPercent, rev));
            lblBarHeader.setFont(new Font("Helvetica Neue", Font.BOLD, 12));

            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(utilPercent);
            bar.setStringPainted(true);
            bar.setString(utilPercent + "%");
            bar.setForeground(barPalette[colorIdx % barPalette.length]);
            bar.setPreferredSize(new Dimension(500, 18));
            colorIdx++;

            barRow.add(lblBarHeader, BorderLayout.NORTH);
            barRow.add(bar, BorderLayout.CENTER);
            pnlUtilizationBars.add(barRow);
            pnlUtilizationBars.add(Box.createVerticalStrut(2));
        }

        // @desc Populate Franchise Club Revenue Share table
        for (String club : clubStats.keySet()) {
            int orders = clubStats.get(club)[0];
            int days = clubStats.get(club)[1];
            double rev = clubRevenue.getOrDefault(club, 0.0);
            double share = (goodLifeEnt != null)
                    ? goodLifeEnt.calculateFranchiseRevenueShare(rev)
                    : rev * 0.25;

            franchiseTableModel.addRow(new Object[]{
                club,
                orders,
                days,
                String.format("$%,.2f", rev),
                String.format("$%,.2f", share)
            });
        }

        // @desc Populate Order Volume by Equipment Model table
        for (String modelName : modelStats.keySet()) {
            int orders = modelStats.get(modelName)[0];
            int days = modelStats.get(modelName)[1];
            double rev = modelRevenue.getOrDefault(modelName, 0.0);

            modelVolumeTableModel.addRow(new Object[]{
                modelName,
                modelToCategory.getOrDefault(modelName, "General"),
                orders,
                days,
                String.format("$%,.2f", rev)
            });
        }

        // --- KPI 4: Delivery & Pickup Delay Averages by Service Area ---
        double cumulativeAvgDelay = 0.0;
        int delayAreaCount = 0;

        if (logisticsEnt != null && logisticsEnt.getServiceAreas() != null) {
            for (DeliveryServiceArea area : logisticsEnt.getServiceAreas()) {
                if (area == null) {
                    continue;
                }
                String prefix = (area.getPostalPrefix() != null) ? area.getPostalPrefix().trim() : "";
                int matchedCount = 0;
                int deliveredCount = 0;
                int recordedDelaySum = 0;

                for (DeliveryAppointmentWorkRequest req : deliveryRequests) {
                    String postal = (req.getPostalCode() != null) ? req.getPostalCode().trim() : "";
                    if (!prefix.isEmpty() && postal.toUpperCase().startsWith(prefix.toUpperCase())) {
                        matchedCount++;
                        if (safeLower(req.getStatus()).contains("deliver") || safeLower(req.getStatus()).contains("complet")) {
                            deliveredCount++;
                        }
                        recordedDelaySum += Math.max(0, req.getDelayHours());
                    }
                }

                double avgDelay = (matchedCount > 0 && recordedDelaySum > 0)
                        ? (double) recordedDelaySum / matchedCount
                        : area.getAverageDelayHours();

                cumulativeAvgDelay += avgDelay;
                delayAreaCount++;

                deliveryDelayTableModel.addRow(new Object[]{
                    area.getPartnerName(),
                    area.getRegionName(),
                    prefix.toUpperCase(),
                    matchedCount,
                    deliveredCount,
                    String.format("%.1f hrs", avgDelay)
                });
            }
        }
        double networkAvgDelay = (delayAreaCount > 0) ? (cumulativeAvgDelay / delayAreaCount) : 0.0;
        lblAvgDelayVal.setText(String.format("%.1f hrs (%d areas)", networkAvgDelay, delayAreaCount));

        // --- KPI 5: Wellness Subsidy & Damage Claim Approval Ratios ---
        int dmgApproved = 0;
        int dmgRejected = 0;
        int dmgPending = 0;
        double totalDamagePayout = 0.0;

        for (EquipmentDamageClaimWorkRequest c : damageClaims) {
            String st = safeLower(c.getStatus());
            if (st.contains("settle") || st.contains("approv")) {
                dmgApproved++;
                totalDamagePayout += Math.max(0.0, c.getApprovedPayoutAmount());
            } else if (st.contains("reject") || st.contains("deni")) {
                dmgRejected++;
            } else {
                dmgPending++;
            }
        }
        double dmgRatio = (!damageClaims.isEmpty()) ? (dmgApproved * 100.0 / damageClaims.size()) : 0.0;
        claimsSummaryTableModel.addRow(new Object[]{
            "Equipment Damage Claims (WR5)",
            damageClaims.size(),
            dmgApproved,
            dmgRejected,
            dmgPending,
            String.format("%.1f%%", dmgRatio),
            String.format("$%,.2f Settled", totalDamagePayout)
        });

        int subApproved = 0;
        int subRejected = 0;
        int subPending = 0;
        double totalSubsidyRequested = 0.0;

        for (WellnessSubsidyClaimWorkRequest c : subsidyClaims) {
            String st = safeLower(c.getStatus());
            totalSubsidyRequested += Math.max(0.0, c.getRequestedSubsidyAmount());
            if (st.contains("rebate") || st.contains("verif") || st.contains("approv")) {
                subApproved++;
            } else if (st.contains("reject") || st.contains("deni")) {
                subRejected++;
            } else {
                subPending++;
            }
        }
        double subRatio = (!subsidyClaims.isEmpty()) ? (subApproved * 100.0 / subsidyClaims.size()) : 0.0;
        claimsSummaryTableModel.addRow(new Object[]{
            "Wellness Subsidy Claims (WR6)",
            subsidyClaims.size(),
            subApproved,
            subRejected,
            subPending,
            String.format("%.1f%%", subRatio),
            String.format("$%,.2f Requested", totalSubsidyRequested)
        });

        int totalClaimsAll = damageClaims.size() + subsidyClaims.size();
        int totalApprovedAll = dmgApproved + subApproved;
        double combinedClaimRatio = (totalClaimsAll > 0) ? (totalApprovedAll * 100.0 / totalClaimsAll) : 0.0;
        lblClaimApprovalVal.setText(String.format("%.1f%% (%d/%d)", combinedClaimRatio, totalApprovedAll, totalClaimsAll));

        // @desc Populate overall WorkQueue Throughput summary across WR1-WR6
        addWorkQueueRow("WR1: Fitness Assessment", "Cross-Org (Ent 1)", assessmentRequests);
        addWorkQueueRow("WR2: Equipment Rental Order", "Cross-Ent (Ent 1 -> Ent 2)", rentalOrders);
        addWorkQueueRow("WR3: Equipment Inspection", "Cross-Org (Ent 2)", inspectionRequests);
        addWorkQueueRow("WR4: Delivery Appointment", "Cross-Ent (Ent 2 -> Ent 3)", deliveryRequests);
        addWorkQueueRow("WR5: Equipment Damage Claim", "Cross-Org (Ent 3)", damageClaims);
        addWorkQueueRow("WR6: Wellness Subsidy Claim", "Cross-Ent (Ent 1 -> Ent 3)", subsidyClaims);

        pnlUtilizationBars.revalidate();
        pnlUtilizationBars.repaint();
    }

    /**
     * @desc Summarizes total, completed/approved, and open counts for a WorkRequest list.
     * @param label Display name of the WorkRequest stream
     * @param scope Routing scope description
     * @param requests List of requests in that queue
     */
    private void addWorkQueueRow(String label, String scope, List<? extends WorkRequest> requests) {
        int completed = 0;
        for (WorkRequest wr : requests) {
            String st = safeLower(wr.getStatus());
            if (st.contains("approv") || st.contains("complet") || st.contains("certif")
                    || st.contains("deliver") || st.contains("settle") || st.contains("rebate")) {
                completed++;
            }
        }
        int open = Math.max(0, requests.size() - completed);
        workQueueHealthTableModel.addRow(new Object[]{label, scope, requests.size(), completed, open});
    }

    /**
     * @desc Null-safe lowercase helper for status string matching.
     * @param s Input string
     * @return Lowercase trimmed string or empty string
     */
    private String safeLower(String s) {
        return (s == null) ? "" : s.trim().toLowerCase();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}