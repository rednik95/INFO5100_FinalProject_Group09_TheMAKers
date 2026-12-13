<div align="center">

# 🏋️‍♂️ GoodLife–FlexGear National Fitness, Equipment Rental & Wellness Protection Ecosystem

**A Multi-Enterprise Java Swing Digital Platform for Hybrid Fitness Franchises, Serialized Equipment Lifecycle Management, Last-Mile Freight Logistics & Insurance Adjudication**

[![Course](https://img.shields.io/badge/Course-INFO_5100_AED-crimson?style=for-the-badge)]([https://www.northeastern.edu/](https://www.northeastern.edu/))
[![Java](https://img.shields.io/badge/Java-JDK_17%2B_%7C_19-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![UI Framework](https://img.shields.io/badge/UI-Java_Swing_(CardLayout)-0f766e?style=for-the-badge)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Persistence](https://img.shields.io/badge/Storage-DB4O_%2B_Java_Faker-1e3a8a?style=for-the-badge)](#)
[![Notifications](https://img.shields.io/badge/Alerts-Mailtrap_REST_API-16a34a?style=for-the-badge)](#)
[![Team](https://img.shields.io/badge/Group_09-The_MAKers-f59e0b?style=for-the-badge)](#team-information)

*Northeastern University • College of Engineering • INFO 5100: Application Engineering and Development • Fall 2026*

[📖 Project Overview](#-project-overview--problem-statement) •
[🏛️ Ecosystem Architecture](#️-ecosystem-architecture) •
[🔄 Work Requests](#-work-request-routing-matrix) •
[📐 System Diagrams](#-system-diagrams) •
[⚙️ Installation & Setup](#️-installation--setup-instructions) •
[🔐 Login Credentials](#-authentication--default-test-credentials) •
[🧪 Testing Guide](#-testing-guide)

</div>

---

## 👥 Team Information

**Team Name:** Group 09 – **The MAKers** (Team of 3)  
**Instructor:** Prof. Kal Bugrara

| Team Member | NUID | Location / Time Zone | Primary Project Role & Assigned Enterprise |
| :--- | :--- | :--- | :--- |
| **Kinder Izzo Celemin** | `003947783` | Kingston, ON, Canada (EST) | **Functional Architect & Enterprise 1 Lead:** *GoodLife Fitness Club Enterprise*, System/Enterprise Admin CRUD, RBAC Router (`MainJFrame`), `ConfigureASystem` + Java Faker Seeding, `DB4OUtil` Persistence & `NetworkReportingJPanel` |
| **Astrid Noizillier** | `003942977` | Paris, France (CET) | **Object/Data Designer & Enterprise 2 Lead:** *FlexGear Equipment & Maintenance Enterprise* (Catalog, Inventory, Rental Desk & Maintenance Scope). Implemented the **WR3 Request Inspection** flow (Inventory Specialist → Maintenance Technician) with closed-inspection guards, unit availability & double-dispatch checks for **WR4**, `AppValidator` form validation (customer name/email/age, postal code, delivery date), and fresh-clone build fixes (Java 17 target, db4o classpath, `--add-opens` flags) |
| **Mayu Rocha Yamada** | `003997556` | Los Angeles, CA, USA (PST) | **UI/Workflow Lead & Enterprise 3 Lead:** *Logistics & Wellness Protection Enterprise*, Service-Area Dispatch, Insurance Claims Adjudication, `AppValidator` & Email Notification Integration |

---

## 📖 Project Overview & Problem Statement

### The Problem
Modern fitness chains (such as **GoodLife Fitness**) and specialized sports equipment rental franchises (such as **FlexGear**) operate in disconnected operational silos across club membership management, commercial and home equipment servicing, heavy last-mile freight logistics, and health/property insurance adjudication. Today's fitness consumers increasingly demand hybrid flexibility: training at a local brick-and-mortar club while renting, testing, and swapping commercial-grade equipment at home (e.g., starting with a heavy punching bag and switching to a hydro-rowing machine the following month).

Because fitness clubs, cross-border US–Canadian equipment suppliers, regional couriers, and insurance underwriters rely on fragmented legacy tools, four systemic bottlenecks occur:
1. **Unverified Equipment Safety & Liability Risks:** Franchise club managers and home subscribers lack real-time visibility into approved equipment catalogs, unit serial histories, and pre-/post-rental mechanical safety inspections.
2. **Cross-Boundary Supply & Delivery Bottlenecks:** Coordinating heavy two-person deliveries and return pickups across regional postal service areas stalls when inventory depots and courier dispatchers lack a unified work queue.
3. **Delayed Wellness Rebates & Damage Settlements:** Members whose corporate health plans subsidize gym subscriptions face slow manual verification, while in-home or in-transit equipment damage disputes freeze inventory turnover.
4. **Zero Network-Wide Analytics:** Executives cannot accurately track equipment utilization rates by category/franchisee, calculate revenue-share splits, or monitor courier delay metrics across the network.

### Why Every Enterprise Is Essential (*"Whole > Sum of the Parts"*)
* **🏢 Enterprise 1 – GoodLife Fitness Club Enterprise:** Generates member demand, manages subscription plans and promotional discounts, conducts personal trainer fitness assessments, and oversees club floor operations, but cannot overhaul heavy fitness hardware, operate freight fleets, or underwrite insurance claims.
* **🛠️ Enterprise 2 – FlexGear Equipment & Maintenance Enterprise:** Maintains the central catalog of approved sports equipment models and serialized units, processes franchisee and home-member rental orders, and performs pre-/post-rental safety inspections, but relies on GoodLife for customer demand and on external couriers and insurers to transport and protect physical units.
* **🚚 Enterprise 3 – Logistics & Wellness Protection Enterprise:** Schedules regional delivery and pickup appointments by service area, verifies employer corporate wellness subsidies, and adjudicates equipment damage claims, relying on fitness triggers from GoodLife and safety clearances from FlexGear.

---

## 🏛️ Ecosystem Architecture

Built on the recursive **Composite Design Pattern** (`EcoSystem` → `Network` → `Enterprise` → `Organization` → `UserAccount` → `Role`), this platform fulfills all implementation criteria for a team of three:
* **1 Network:** *North American GoodLife–FlexGear Fitness Network (Canada–US Commercial Fitness Corridor)*
* **3 Enterprises** (`GoodLifeFitnessEnterprise`, `FlexGearEquipmentEnterprise`, `LogisticsAndInsuranceEnterprise`)
* **6 Organizations**
* **8 Unique Operational Roles** *(excluding `SystemAdminRole` and `EnterpriseAdminRole`)*
* **6 Polymorphic Work Requests** *(3 Cross-Organization & 3 Cross-Enterprise)*

### Hierarchy Mapping Table

| Enterprise (3) | Organization (6) | Unique Operational Role (8) | Core Work Area Responsibilities |
| :--- | :--- | :--- | :--- |
| **1. GoodLife Fitness Club Enterprise** | **Org 1:** Member Subscriptions Org | **Role 1:** Membership Advisor | Registers customers, assigns subscription plans, applies soft-deletes (`Inactive`), and submits fitness assessment (`WR1`) or wellness subsidy (`WR6`) requests. |
| **1. GoodLife Fitness Club Enterprise** | **Org 2:** Club Floor Operations Org | **Role 2:** Personal Trainer | Evaluates member fitness assessments (`WR1`), sets workout goals, and recommends commercial or home-rental equipment categories. |
| **1. GoodLife Fitness Club Enterprise** | **Org 2:** Club Floor Operations Org | **Role 3:** Franchise Club Manager | Monitors club floor utilization, places franchisee/member equipment rental orders (`WR2`) with FlexGear, and tracks club revenue share. |
| **2. FlexGear Equipment & Maintenance Enterprise** | **Org 3:** Equipment Catalog & Rental Org | **Role 4:** Rental Order Coordinator | Reviews incoming equipment rental orders (`WR2`), approves/rejects orders, calculates fees, and triggers automated email notifications. |
| **2. FlexGear Equipment & Maintenance Enterprise** | **Org 3:** Equipment Catalog & Rental Org | **Role 5:** Inventory Specialist | Manages the approved equipment catalog, supplier references, and serialized unit stock; dispatches inspections (`WR3`) and courier delivery appointments (`WR4`). |
| **2. FlexGear Equipment & Maintenance Enterprise** | **Org 4:** Equipment Inspection & Repair Org | **Role 6:** Maintenance Technician | Performs mechanical safety inspections (`WR3`) before and after every rental, updates unit condition history, and flags damaged units. |
| **3. Logistics & Wellness Protection Enterprise** | **Org 5:** Regional Delivery Dispatch Org | **Role 7:** Delivery Coordinator | Matches postal prefixes to regional delivery service areas, completes customer delivery/pickup appointments (`WR4`) with email alerts, and files return damage claims (`WR5`). |
| **3. Logistics & Wellness Protection Enterprise** | **Org 6:** Wellness & Damage Claims Org | **Role 8:** Insurance Claims Specialist | Adjudicates rental equipment damage claims (`WR5`) and corporate health-plan wellness subsidies (`WR6`), triggering automated settlement/rebate email notifications. |

---

## 🔄 Work Request Routing Matrix

All 6 work requests inherit from the abstract `WorkRequest` class and enforce explicit status lifecycle transitions (`Requested / Submitted` → `Assigned / Under Review` → `Approved / Completed / Settled` or `Rejected / Cancelled`):

| ID | WorkRequest Subclass | Routing Scope | Sender Role (Origin Org) | Receiver Role (Target Org) | Payload & Status Flow |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **WR1** | `FitnessAssessmentWorkRequest` | **Cross-Organization** *(Within Ent 1)* | Membership Advisor *(Org 1)* | Personal Trainer *(Org 2)* | Customer profile, fitness goal, target weekly hours, recommended equipment category. |
| **WR2** | `EquipmentRentalOrderWorkRequest` | **Cross-Enterprise** *(Ent 1 → Ent 2)* | Franchise Club Manager *(Org 2, Ent 1)* | Rental Order Coordinator *(Org 3, Ent 2)* | Order ID, franchisee club, requested model, rental duration days, calculated rental fee. |
| **WR3** | `EquipmentInspectionWorkRequest` | **Cross-Organization** *(Within Ent 2)* | Rental Desk / Inventory *(Org 3)* | Maintenance Technician *(Org 4)* | Serialized unit, pre-/post-rental condition grade, `isSafetyPassed` boolean, tech notes. |
| **WR4** | `DeliveryAppointmentWorkRequest` | **Cross-Enterprise** *(Ent 2 → Ent 3)* | Inventory Specialist *(Org 3, Ent 2)* | Delivery Coordinator *(Org 5, Ent 3)* | Assigned serial unit, postal service area, delivery/pickup type, scheduled date, delay hours. |
| **WR5** | `EquipmentDamageClaimWorkRequest` | **Cross-Organization** *(Within Ent 3)* | Delivery Coordinator *(Org 5)* | Insurance Claims Specialist *(Org 6)* | Damaged serial unit, pickup inspection report, repair cost estimate, approved indemnity payout. |
| **WR6** | `WellnessSubsidyClaimWorkRequest` | **Cross-Enterprise** *(Ent 1 → Ent 3)* | Membership Advisor *(Org 1, Ent 1)* | Insurance Claims Specialist *(Org 6, Ent 3)* | Customer profile, employer policy number, requested subsidy amount, approved rebate rate. |

---

## 📐 System Diagrams

### High-Level Component Diagram

```mermaid
flowchart TB
    subgraph UI["1. Java Swing Presentation Layer (src/ui/ - CardLayout Views)"]
        LoginUI["MainJFrame Login & Session Router"]
        AdminUI["SystemAdmin & EnterpriseAdmin CRUD JPanels"]
        GoodLifeUI["GoodLife WorkAreas: Advisor, Trainer, Club Manager"]
        FlexGearUI["FlexGear WorkAreas: Rental Desk, Inventory, Maintenance"]
        LogisticsUI["Logistics & Insurance WorkAreas: Delivery, Claims"]
        ReportUI["NetworkReportingJPanel (4-Tab KPI Analytics Dashboard)"]
    end

    subgraph Auth["2. Authentication & Validation Layer"]
        RBAC["UserAccountDirectory Recursive Tree Authenticator"]
        Validator["AppValidator (Regex, Primitives & Null Checks)"]
    end

    subgraph Domain["3. Ecosystem Business & Workflow Layer (src/business/)"]
        Eco["EcoSystem -> Network -> Enterprise -> Organization Tree"]
        WQ["Polymorphic WorkQueue Engine (WR1-WR6 Subclasses)"]
        Models["Domain Catalogs: Customer, Subscription, Equipment, ServiceArea"]
    end

    subgraph Data["4. Data Seeding, Persistence & External APIs"]
        FakerMod["ConfigureASystem + Java Faker Seeder"]
        DB4O["DB4OUtil Object Persistence (DataBank.db4o)"]
        EmailAPI["EmailNotificationService (Mailtrap REST API via JDK HttpClient)"]
    end

    LoginUI --> RBAC
    RBAC --> AdminUI & GoodLifeUI & FlexGearUI & LogisticsUI
    AdminUI --> ReportUI
    GoodLifeUI & FlexGearUI & LogisticsUI --> Validator
    Validator --> WQ & Models
    ReportUI --> Eco & WQ & Models
    Eco <--> DB4O
    FakerMod --> Eco
    WQ --> EmailAPI
```

### Simplified Class Relationship Diagram

```mermaid
classDiagram
    Organization <|-- EcoSystem
    Organization <|-- Enterprise
    EcoSystem "1" *-- "*" Network
    Network "1" *-- "1" EnterpriseDirectory
    EnterpriseDirectory "1" *-- "*" Enterprise
    Enterprise <|-- GoodLifeFitnessEnterprise
    Enterprise <|-- FlexGearEquipmentEnterprise
    Enterprise <|-- LogisticsAndInsuranceEnterprise
    Enterprise "1" *-- "1" OrganizationDirectory
    OrganizationDirectory "1" *-- "*" Organization
    Organization "1" *-- "1" EmployeeDirectory
    Organization "1" *-- "1" UserAccountDirectory
    Organization "1" *-- "1" WorkQueue
    UserAccountDirectory "1" *-- "*" UserAccount
    UserAccount "1" --> "1" Employee
    UserAccount "1" --> "1" Role
    WorkQueue "1" *-- "*" WorkRequest
    WorkRequest <|-- FitnessAssessmentWorkRequest
    WorkRequest <|-- EquipmentRentalOrderWorkRequest
    WorkRequest <|-- EquipmentInspectionWorkRequest
    WorkRequest <|-- DeliveryAppointmentWorkRequest
    WorkRequest <|-- EquipmentDamageClaimWorkRequest
    WorkRequest <|-- WellnessSubsidyClaimWorkRequest
    GoodLifeFitnessEnterprise "1" *-- "*" CustomerProfile
    CustomerProfile "*" --> "1" SubscriptionPlan
    FlexGearEquipmentEnterprise "1" *-- "1" EquipmentCatalog
    FlexGearEquipmentEnterprise "1" *-- "*" EquipmentUnit
    EquipmentUnit "*" --> "1" EquipmentModel
    LogisticsAndInsuranceEnterprise "1" *-- "*" DeliveryServiceArea
```

*(Full high-resolution PDF versions of both the **High-Level Component Diagram** and the **Detailed UML Class Diagram** with all attributes, methods, and relationships are included in the repository root and submitted on Canvas.)*

---

## ⚙️ Installation & Setup Instructions

### Prerequisites
* **Java Development Kit (JDK):** Version **17** or **19+**
* **IDE:** **Apache NetBeans 16+** (supports Ant `build.xml` and `.form` GUI files)
* **Version Control:** **Git**
* **Bundled Libraries (`INFO5100_FinalProject_Group09_TheMAKers/lib/`):**
  * `javafaker-1.0.2.jar`, `snakeyaml-1.23.jar`, `commons-lang3-3.5.jar`, `generex-1.0.2.jar`, `automaton-1.11-8.jar` (Automated realistic data generation)
  * `db4o-all-8.0.249.jar` (Object-oriented database persistence into `DataBank.db4o`)
  * `javax.mail-1.6.2.jar` & `activation-1.1.1.jar` (Optional SMTP mail library)
  * *Email Delivery:* Built-in JDK 17+ `java.net.http.HttpClient` calling the **Mailtrap Email Sending REST API** (`[https://send.api.mailtrap.io/api/send](https://send.api.mailtrap.io/api/send)`)

### Step-by-Step Setup
1. **Clone the Repository:**
   ```bash
   git clone https://github.com/rednik95/INFO5100_FinalProject_Group09_TheMAKers.git
   cd INFO5100_FinalProject_Group09_TheMAKers
   ```
2. **Open the Project in Apache NetBeans:**
   * Launch **Apache NetBeans 16+**.
   * Navigate to **File > Open Project...** and select the `INFO5100_FinalProject_Group09_TheMAKers` subfolder.
3. **Verify JDK 17/19 VM Options for DB4O:**
   * Right-click the project → **Properties → Run → VM Options** and confirm the following flags are set so DB4O 8.0 can serialize the `EcoSystem` object graph on JDK 17+:
```text
--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED
```
4. **(Optional) Configure Mailtrap API Token via Environment Variable:**
   * If you want live transactional emails delivered through your own Mailtrap Sending API token, set `MAILTRAP_API_TOKEN` in your OS environment (if omitted or offline, `EmailNotificationService` safely falls back without crashing Swing).
5. **Clean and Build the Project:**
   * Right-click the project in the **Projects** pane and select **Clean and Build** (`Shift + F11`).
   * Verify the console outputs `BUILD SUCCESSFUL` with zero errors.
6. **Run the Application:**
   * Right-click `src/ui/MainJFrame.java` and select **Run File** (`Shift + F6`), or click **Run Project** (`F6`).
   * *(Tip: Delete `DataBank.db4o` from the project root if you want `ConfigureASystem` to generate a brand-new seeded dataset on next launch.)*

---

## 🔐 Authentication & Default Test Credentials

### Authentication & Authorization Process
When a user enters credentials in `MainJFrame`, the authentication engine traverses the composite tree:
1. Checks the root `EcoSystem.getUserAccountDirectory()` (for System Admins).
2. Iterates through each `Network` → `Enterprise.getUserAccountDirectory()` (for Enterprise Admins).
3. Iterates through each `Organization.getUserAccountDirectory()` (for the 8 Operational Roles).
4. Upon authentication, `Role.createWorkArea(...)` is invoked polymorphically, injecting the user's exact `UserAccount`, `Organization`, `Enterprise`, and `EcoSystem` references into a dedicated Swing `JPanel` inside the `CardLayout` container.

### Pre-Populated Login Credentials (`ConfigureASystem.java`)

| Access Level / Enterprise | Role | Username | Password | Target WorkArea JPanel |
| :--- | :--- | :--- | :--- | :--- |
| **System / Network Root** | System Administrator | `sysadmin` | `Admin@123` | `SystemAdminWorkAreaJPanel` *(+ `NetworkReportingJPanel`)* |
| **Enterprise 1 Admin** | GoodLife Enterprise Admin | `goodlife_admin` | `Admin@123` | `EnterpriseAdminWorkAreaJPanel` |
| **Enterprise 2 Admin** | FlexGear Enterprise Admin | `flexgear_admin` | `Admin@123` | `EnterpriseAdminWorkAreaJPanel` |
| **Enterprise 3 Admin** | Logistics Enterprise Admin | `logistics_admin` | `Admin@123` | `EnterpriseAdminWorkAreaJPanel` |
| **GoodLife (Org 1)** | Role 1: Membership Advisor | `advisor1` | `Pass@123` | `MembershipAdvisorWorkAreaJPanel` |
| **GoodLife (Org 2)** | Role 2: Personal Trainer | `trainer1` | `Pass@123` | `PersonalTrainerWorkAreaJPanel` |
| **GoodLife (Org 2)** | Role 3: Franchise Club Manager | `clubmgr1` | `Pass@123` | `FranchiseClubManagerWorkAreaJPanel` |
| **FlexGear (Org 3)** | Role 4: Rental Order Coordinator | `rentalcoord1` | `Pass@123` | `RentalOrderCoordinatorWorkAreaJPanel` |
| **FlexGear (Org 3)** | Role 5: Inventory Specialist | `inventory1` | `Pass@123` | `InventorySpecialistWorkAreaJPanel` |
| **FlexGear (Org 4)** | Role 6: Maintenance Technician | `tech1` | `Pass@123` | `MaintenanceTechnicianWorkAreaJPanel` |
| **Logistics (Org 5)** | Role 7: Delivery Coordinator | `delivery1` | `Pass@123` | `DeliveryCoordinatorWorkAreaJPanel` |
| **Logistics (Org 6)** | Role 8: Insurance Claims Specialist | `claims1` | `Pass@123` | `InsuranceClaimsSpecialistWorkAreaJPanel` |

---

## ✨ Key Features & Engineering Highlights

* **🌱 Automated Java Faker Seeding (`ConfigureASystem.java`):** Automatically generates **105** realistic customer profiles, **15** GoodLife franchise clubs, **44** serialized equipment units across 4 categories (*Cardio, Strength, Combat, Rowing*), **8** regional postal delivery service areas, and **54** polymorphic work requests across all 6 queues (`WR1`–`WR6`).
* **💾 DB4O Object Persistence (`DB4OUtil.java`):** Serializes and deserializes the complete `EcoSystem` object graph to `DataBank.db4o` on startup, logout, and window close, preserving all newly created accounts, work requests, and status transitions across restarts.
* **📊 4-Tab Network-Level KPI Reporting Dashboard (`NetworkReportingJPanel.java`):** Accessible from `SystemAdminWorkAreaJPanel` → **Network Reporting & KPI Analytics**, displaying 4 executive KPI summary cards and 4 live-refreshing tabs:
  1. **Category Utilization & Volume:** Fleet availability, rented days, revenue, and visual `JProgressBar` utilization charts by category.
  2. **Franchise Revenue & Models:** Gross rental revenue, calculated GoodLife franchisee revenue share by club, and order volume by equipment model.
  3. **Delivery Partner Delays:** Scheduled vs. delivered appointments and average delay hours per regional service-area partner.
  4. **Claims & WorkQueue Health:** Wellness subsidy (`WR6`) and damage claim (`WR5`) approval ratios plus cross-enterprise throughput across `WR1`–`WR6`.
* **📧 Asynchronous Mailtrap API Email Alerts (`EmailNotificationService.java`):** Uses JDK 17+ `HttpClient` on a background daemon thread to send real-time notifications via the Mailtrap Sending API when `WR2` rental orders, `WR4` deliveries, `WR5` damage claims, or `WR6` wellness subsidies are processed—with live delivery verification in Mailtrap Email Logs and safe console fallback if offline.
* **🛡️ Non-Destructive Soft-Deletion & Strict Validations (`AppValidator.java`):** Entities with transaction histories (`CustomerProfile`, `EquipmentUnit`, rental orders) transition to `Inactive` / `Cancelled` instead of hard deletion. Forms enforce null checks, regex patterns (email, postal code, serial IDs), and bounds checks across 4+ primitive types (`int`, `double`, `float`, `boolean`).

---

## 🚀 Usage Instructions & End-to-End Demo Walkthrough

1. **Step 1 – Member Onboarding & Subsidy Request (`advisor1`):**
   * Log in as `advisor1` (`Pass@123`). Register a new member with validated email, age, and subscription plan.
   * Submit a cross-enterprise **Wellness Subsidy Claim (`WR6`)** to Enterprise 3 and dispatch a cross-organization **Fitness Assessment (`WR1`)** to the Personal Trainer in Org 2.
2. **Step 2 – Fitness Prescription & Franchise Equipment Order (`trainer1` & `clubmgr1`):**
   * Log in as `trainer1` to complete `WR1` with an equipment category recommendation.
   * Log in as `clubmgr1` and place a cross-enterprise `EquipmentRentalOrderWorkRequest` (**WR2**) to FlexGear (`Org 3`).
3. **Step 3 – Order Approval, Safety Inspection & Inventory Allocation (`rentalcoord1`, `tech1`, `inventory1`):**
   * Log in as `rentalcoord1` to approve `WR2` (triggering an automated Mailtrap email alert).
   * Log in as `inventory1`, select a unit and click **Request Inspection** to send a cross-organization `EquipmentInspectionWorkRequest` (**WR3**) to the Maintenance Technician (`Org 4`). The unit is held as unavailable until it is inspected.
   * Log in as `tech1` to pass or fail pending inspections (`WR3`). Passing sets `isSafetyPassed = true` and returns the unit to available stock; failing marks it for repair.
   * Log in as `inventory1` to assign an inspected serialized unit and dispatch a cross-enterprise `DeliveryAppointmentWorkRequest` (**WR4**) to Enterprise 3 (`Org 5`).
4. **Step 4 – Regional Courier Dispatch & Damage Claim Filing (`delivery1`):**
   * Log in as `delivery1`, verify automatic postal-prefix courier partner matching, and either mark `WR4` **Delivered** (sending a delivery alert email) or file a cross-organization **Equipment Damage Claim (`WR5`)** to `Org 6`.
5. **Step 5 – Insurance & Wellness Subsidy Adjudication (`claims1`):**
   * Log in as `claims1` to approve/settle both `WR5` damage claims and `WR6` corporate wellness subsidies (triggering Mailtrap email notifications and updating enterprise payout totals).
6. **Step 6 – System Admin CRUD & Network KPI Review (`sysadmin`):**
   * Log in as `sysadmin` (`Admin@123`), test Network/Enterprise/Enterprise Admin management, and click **Network Reporting & KPI Analytics** to review live utilization bars, franchise revenue share, courier delays, and claim approval metrics.
   * Click **Logout** to persist all changes to `DataBank.db4o`.

---

## 🧪 Testing Guide

| Test Case ID | Feature Tested | Test Action / Input | Expected System Result |
| :--- | :--- | :--- | :--- |
| **TC-01** | Role-Based Access Control | Log in with `advisor1` vs. `tech1` vs. `claims1` vs. `sysadmin` | Each account routes strictly to its isolated `CardLayout` work area panel with zero unauthorized button access. |
| **TC-02** | Form Input & Primitive Validation | Submit forms with invalid email `abc`, negative age `-5`, or empty fields | `AppValidator` blocks submission and displays a descriptive `JOptionPane.ERROR_MESSAGE` dialog with zero console stack traces. |
| **TC-03** | Soft-Delete Integrity | Select an active customer or unit with history and deactivate it | Status transitions to `Inactive`; historical `WorkRequest` rows and `NetworkReportingJPanel` totals remain intact without `NullPointerException`. |
| **TC-04** | Cross-Enterprise Queue Routing | Submit `WR2` (`clubmgr1`), `WR4` (`inventory1`), and `WR6` (`advisor1`) | Requests immediately populate the target enterprise's organization `WorkQueue` table. |
| **TC-05** | DB4O Persistence & Faker Seeding | Create a new request, click **Logout**, close the app, and relaunch `MainJFrame` | `DataBank.db4o` reloads all 105 Faker customers, 54+ requests, and the newly created record in its exact updated state. |
| **TC-06** | Mailtrap API Email Notifications | Approve `WR2` (`rentalcoord1`), `WR5`/`WR6` (`claims1`), or deliver `WR4` (`delivery1`) | Console prints `[Mailtrap API Sent] ... "success":true` and messages appear in `themakers.group9@gmail.com` and Mailtrap Email Logs without freezing the UI. |
| **TC-07** | WR3 Inspection Workflow | As `inventory1`, select an available unit and click **Request Inspection**, try to schedule a delivery for it, then pass it as `tech1` | The unit becomes unavailable and delivery is blocked until `tech1` passes the inspection. A second request for the same unit and re-processing a closed inspection are both refused. |
| **TC-08** | Delivery Scheduling Validation | As `inventory1`, schedule a delivery with postal code `@@`, date `2020-01-01`, or a unit that was already dispatched | Each invalid input is rejected with a descriptive error dialog, and a dispatched unit cannot be delivered twice. |

---

## 🛠️ Challenges & Solutions

1. **Running DB4O 8.0 on Modern JDK 17/19:**
   * *Challenge:* JDK 17+ enforces strong encapsulation on internal reflection used by `db4o-all-8.0.249.jar`, throwing `InaccessibleObjectException`.
   * *Solution:* Configured explicit `--add-opens` JVM flags in NetBeans Run Properties and wrapped `DB4OUtil` connection handling with try/finally cleanup and `ConfigureASystem` fallback initialization.
2. **Reliable Automated Email Delivery Across Campus/Cloud Networks:**
   * *Challenge:* Institutional Microsoft 365 and consumer SMTP relays often block basic SMTP authentication or port 587.
   * *Solution:* Implemented `EmailNotificationService` using JDK 17+'s native `HttpClient` over HTTPS (port 443) against the Mailtrap Email Sending REST API on a background daemon thread, preventing UI freezes and SMTP port blocks.
3. **Preserving Referential Integrity When Deactivating Entities:**
   * *Challenge:* Physically removing a `CustomerProfile` or `EquipmentUnit` from an `ArrayList` broke historical `WorkRequest` tables and reporting calculations.
   * *Solution:* Enforced non-destructive soft-deletes (`Inactive` / `Cancelled` status flags) so active dropdowns stay clean while historical analytics remain accurate.
4. **Coordinating Work Across 3 Time Zones (EST, CET, PST):**
   * *Challenge:* Simultaneous edits to shared NetBeans `.form` files inside `src/ui/` can trigger XML merge conflicts.
   * *Solution:* Locked the shared `src/business/` domain and `WorkRequest` contracts early on `main` and separated individual role panels (`src/ui/*WorkAreaJPanel.java`) by enterprise ownership on feature branches.

---

## 🔮 Future Enhancements

* **IoT Smart-Equipment Telemetry:** Stream real-time rowing machine and treadmill usage hours into `FlexGearEquipmentEnterprise` to trigger preventive `WR3` inspections every 250 operating hours.
* **Stripe Payment Gateway Integration:** Automate recurring monthly subscription billing and franchisee revenue-share disbursements via REST API.
* **Interactive Courier Map View:** Embed OpenStreetMap tiles inside `DeliveryCoordinatorWorkAreaJPanel` to visualize regional delivery routes by postal prefix.

---

## 📦 Canvas & GitHub Submission Checklist

- [x] **Project Proposal** (`INFO5100_Final_Project_Proposal_GoodLife_FlexGear.docx`) — *Canvas & GitHub*
- [x] **Presentation Slides** (`GoodLife-FlexGear Final Presentation.pptx`) — *Canvas & GitHub*
- [x] **High-Level Component Diagram** (`High-Level Component Diagram-2026-11-11-022721.pdf`) — *Canvas & GitHub*
- [x] **UML Class Diagram** (`UML Class Diagram-2026-11-11-022542.pdf`) — *Canvas & GitHub*
- [x] **Complete Runnable Java Swing Project Folder** (`INFO5100_FinalProject_Group09_TheMAKers/` with Java Faker seeding on first run and `README.md`; `DataBank.db4o` is generated locally and ignored by Git) — *GitHub*
