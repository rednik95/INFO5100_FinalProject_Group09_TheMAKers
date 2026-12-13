/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.role.Role;
import business.role.SystemAdminRole;
import business.domain.CustomerProfile;
import business.domain.DeliveryServiceArea;
import business.domain.EquipmentModel;
import business.domain.SubscriptionPlan;
import business.employee.Employee;
import business.workqueue.EquipmentRentalOrderWorkRequest;
import business.workqueue.WorkRequest;
import java.util.ArrayList;

/**
 * @desc Singleton root node of the Composite hierarchy. Inherits Organization
 * capabilities (UserAccountDirectory, EmployeeDirectory, WorkQueue) while
 * managing all regional Networks.
 *
 * @author Kinder Izzo Celemin
 */
public class EcoSystem extends Organization {

    private static EcoSystem business;
    private ArrayList<Network> networkList;
    private int[] savedIdCounters;

    private EcoSystem() {
        super("GoodLife-FlexGear Global EcoSystem");
        this.networkList = new ArrayList<>();
    }

    public static EcoSystem getInstance() {
        if (business == null) {
            business = new EcoSystem();
        }
        return business;
    }

    public Network createAndAddNetwork(String name) {
        Network network = new Network(name);
        networkList.add(network);
        return network;
    }

    public ArrayList<Network> getNetworkList() {
        return networkList;
    }

    public boolean checkIfUserIsUnique(String username) {
        if (!this.getUserAccountDirectory().checkIfUsernameIsUnique(username)) {
            return false;
        }
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (!enterprise.getUserAccountDirectory().checkIfUsernameIsUnique(username)) {
                    return false;
                }
                for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    if (!org.getUserAccountDirectory().checkIfUsernameIsUnique(username)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roleList = new ArrayList<>();
        roleList.add(new SystemAdminRole());
        return roleList;
    }

    /**
     * Copies the static ID counters into this object so DB4O saves them.
     */
    public void saveIdCounters() {
        savedIdCounters = new int[]{
            WorkRequest.getIdCounter(),
            EquipmentRentalOrderWorkRequest.getOrderCounter(),
            Employee.getIdCounter(),
            Organization.getIdCounter(),
            CustomerProfile.getIdCounter(),
            EquipmentModel.getIdCounter(),
            SubscriptionPlan.getIdCounter(),
            DeliveryServiceArea.getIdCounter()
        };
    }

    /**
     * Restores the static ID counters after loading from DB4O, so new objects
     * never reuse an ID that already exists.
     */
    public void restoreIdCounters() {
        if (savedIdCounters == null || savedIdCounters.length < 8) {
            return;
        }
        WorkRequest.setIdCounter(savedIdCounters[0]);
        EquipmentRentalOrderWorkRequest.setOrderCounter(savedIdCounters[1]);
        Employee.setIdCounter(savedIdCounters[2]);
        Organization.setIdCounter(savedIdCounters[3]);
        CustomerProfile.setIdCounter(savedIdCounters[4]);
        EquipmentModel.setIdCounter(savedIdCounters[5]);
        SubscriptionPlan.setIdCounter(savedIdCounters[6]);
        DeliveryServiceArea.setIdCounter(savedIdCounters[7]);
    }
}
