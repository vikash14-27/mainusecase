package com.training.presentation;

import com.training.exceptions.*;
import com.training.model.*;
import com.training.repository.*;
import com.training.service.*;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.DoubleSummaryStatistics;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {


    private static PlanService planService;
    private static CustomerService customerService;
    private static BillingService billingService;
    private static AnalyticsService analyticsService;
    private static UsageService usageService;

    public static void main(String[] args) {
        initializeAndSeedData();
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("Enter your choice: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1: generateMonthlyInvoices(scanner); break;
                    case 2: addManualUsage(scanner); break;
                    case 3: simulateDefaultUsage(scanner); break;
                    case 4: viewSubscriptionUsage(scanner); break; // New
                    case 5: viewCustomerDetails(scanner); break;
                    case 6: listAllSubscriptions(); break;
                    case 7: subscribeCustomerToPlan(scanner); break;
                    case 8: changeSubscriptionPlan(scanner); break;
                    case 9: runAnalyticsReports(scanner); break;
                    case 10: listAllCustomers(); break;
                    case 11: listAllPlans(); break;
                    case 12: addNewCustomer(scanner); break;
                    case 0:
                        System.out.println("Exiting application. Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.err.println("ERROR: Invalid input. Please enter a number.");
                scanner.nextLine();
            } catch (ResourceNotFoundException | InvalidOperationException e) {
                System.err.println("ERROR: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("An unexpected error occurred: " + e.getMessage());
                e.printStackTrace();
            }
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Telecom Billing & Analytics Menu ---");
        System.out.println("1. Generate Monthly Invoices");
        System.out.println("2. Add Usage (Manual Entry)");
        System.out.println("3. Simulate Default Monthly Usage");
        System.out.println("4. View Subscription Usage Details"); // New
        System.out.println("5. View Customer Details");
        System.out.println("6. List All Subscriptions");
        System.out.println("7. Subscribe Customer to Plan");
        System.out.println("8. Change a Subscription's Plan");
        System.out.println("9. Run Analytics Reports");
        System.out.println("10. List All Customers");
        System.out.println("11. List All Plans");
        System.out.println("12. Add a New Customer");
        System.out.println("0. Exit");
    }
    private static void viewSubscriptionUsage(Scanner scanner) {
        System.out.print("Enter Subscription ID to view usage for: ");
        String subId = scanner.nextLine();

        Subscription sub = customerService.findSubscriptionById(subId); // Verify subscription exists
        Customer customer = customerService.findCustomerById(sub.getCustomerId());

        System.out.printf("\n--- Usage Details for %s (Sub ID: %s) ---\n", customer.getName(), sub.getSubscriptionId());
        List<Usage> usages = usageService.findUsageBySubscription(subId);

        if (usages.isEmpty()) {
            System.out.println("No usage records found for this subscription.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.printf("%-20s | %-10s | %-10s | %-5s | %s\n", "Timestamp", "Data (GB)", "Voice (Min)", "SMS", "Flags");
        System.out.println("-------------------------------------------------------------------------");
        for (Usage usage : usages) {
            String flags = (usage.isRoaming() ? "R" : "") + (usage.isInternational() ? "I" : "") + (usage.isNightTime() ? "N" : "");
            System.out.printf("%-20s | %-10.2f | %-10d | %-5d | %s\n",
                    usage.getTimestamp().format(formatter),
                    usage.getDataGb(),
                    usage.getVoiceMinutes(),
                    usage.getSmsCount(),
                    flags.isEmpty() ? "-" : flags);
        }
    }


    // --- NEW METHODS FOR ADDING USAGE ---

    private static void addManualUsage(Scanner scanner) {
        System.out.print("Enter Subscription ID to add usage for: ");
        String subId = scanner.nextLine();

        System.out.print("Enter Data used (GB): ");
        double dataGb = scanner.nextDouble();

        System.out.print("Enter Voice used (minutes): ");
        int voiceMin = scanner.nextInt();

        System.out.print("Enter SMS count: ");
        int sms = scanner.nextInt();
        scanner.nextLine(); // consume newline

        System.out.print("Was this roaming? (y/n): ");
        boolean isRoaming = scanner.nextLine().equalsIgnoreCase("y");

        boolean isInternational = false;
        if (isRoaming) {
            System.out.print("Was this international roaming? (y/n): ");
            isInternational = scanner.nextLine().equalsIgnoreCase("y");
        }

        usageService.addUsageRecord(subId, LocalDateTime.now(), dataGb, voiceMin, sms, isRoaming, isInternational, LocalDateTime.now().getHour() < 6);
        System.out.println("Successfully added usage record for subscription " + subId);
    }

    private static void simulateDefaultUsage(Scanner scanner) {
        System.out.print("Enter Subscription ID to simulate usage for: ");
        String subId = scanner.nextLine();

        System.out.print("Enter Simulation Year (e.g., 2025): ");
        int year = scanner.nextInt();
        System.out.print("Enter Simulation Month (e.g., 8 for August): ");
        int month = scanner.nextInt();
        scanner.nextLine();

        YearMonth cycle = YearMonth.of(year, month);
        usageService.simulateDefaultMonthlyUsage(subId, cycle);
        System.out.println("Successfully simulated default usage for subscription " + subId + " for " + cycle);
    }


    private static void viewCustomerDetails(Scanner scanner) {
        System.out.print("Enter Customer ID: ");
        String customerId = scanner.nextLine();
        Customer customer = customerService.findCustomerById(customerId);
        System.out.println("\n--- Customer Details ---");
        System.out.printf("ID: %s | Name: %s | Email: %s | Credit Blocked: %s\n",
                customer.getCustomerId(), customer.getName(), customer.getEmail(), customer.isCreditBlocked());

        List<Subscription> subs = customerService.findAllSubscriptions().stream()
                .filter(s -> s.getCustomerId().equals(customerId))
                .collect(Collectors.toList());

        if (subs.isEmpty()) {
            System.out.println("This customer has no active subscriptions.");
        } else {
            System.out.println("Subscriptions:");
            for (Subscription sub : subs) {
                Plan plan = planService.findPlanById(sub.getPlanId());
                System.out.printf("  - Sub ID: %s | Mobile: %s | Plan: '%s'\n",
                        sub.getSubscriptionId(), sub.getMobileNumber(), plan.getPlanName());
            }
        }
    }

    private static void listAllSubscriptions() {
        System.out.println("\n--- All Subscriptions ---");
        List<Subscription> subscriptions = customerService.findAllSubscriptions();
        for (Subscription sub : subscriptions) {
            Customer customer = customerService.findCustomerById(sub.getCustomerId());
            Plan plan = planService.findPlanById(sub.getPlanId());
            String mnpStatus = sub.isMnpPending() ? " (MNP Pending)" : "";
            System.out.printf("Sub ID: %s | Customer: %s | Mobile: %s | Plan: '%s'%s\n",
                    sub.getSubscriptionId(), customer.getName(), sub.getMobileNumber(), plan.getPlanName(), mnpStatus);
        }
    }

    private static void subscribeCustomerToPlan(Scanner scanner) {
        System.out.print("Enter Customer ID to subscribe: ");
        String custId = scanner.nextLine();
        System.out.print("Enter Plan ID to subscribe to: ");
        String planId = scanner.nextLine();
        System.out.print("Enter new Mobile Number (e.g., 9988776655): ");
        String mobile = scanner.nextLine();
        Subscription newSub = customerService.subscribeCustomerToPlan(custId, planId, mobile, null);
        System.out.println("Success! Subscribed customer " + custId + " to plan " + planId + " with new subscription ID " + newSub.getSubscriptionId());
    }

    private static void runAnalyticsReports(Scanner scanner) {
        System.out.println("\n--- Analytics Sub-Menu ---");
        System.out.println("1. Run Monthly Report (ARPU, Top Users, etc.)");
        System.out.println("2. Run Credit Risk Report");
        System.out.println("0. Back to Main Menu");
        System.out.print("Enter your choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                runMonthlyAnalytics(scanner);
                break;
            case 2:
                runCreditRiskReport();
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void runMonthlyAnalytics(Scanner scanner) {
        System.out.print("Enter Analytics Year (e.g., 2025): ");
        int year = scanner.nextInt();
        System.out.print("Enter Analytics Month (e.g., 8 for August): ");
        int month = scanner.nextInt();
        scanner.nextLine();
        YearMonth cycle = YearMonth.of(year, month);
        System.out.println("\n--- Monthly Analytics for " + cycle + " ---");

        // Top N Data Users
        System.out.println("\n[Analytics] Top 3 Data Users:");
        List<String> topUsers = analyticsService.topNDataUsers(3, cycle);
        topUsers.forEach(subId -> {
            Subscription s = customerService.findSubscriptionById(subId);
            Customer c = customerService.findCustomerById(s.getCustomerId());
            System.out.printf("  - Customer: %s (Sub ID: %s)\n", c.getName(), s.getSubscriptionId());
        });

        // ARPU
        System.out.println("\n[Analytics] Average Revenue Per User by Plan:");
        analyticsService.arpuByPlan(cycle).forEach((planId, avg) ->
                System.out.printf("  - Plan '%s': ₹%.2f\n", planService.findPlanById(planId).getPlanName(), avg));

        // Overage
        System.out.println("\n[Analytics] Overage Distribution:");
        Map<String, DoubleSummaryStatistics> overageStats = analyticsService.overageDistributionByPlan(cycle);
        if (overageStats.isEmpty()) {
            System.out.println("  - No users paid overages this month.");
        } else {
            overageStats.forEach((planId, stats) -> System.out.printf("  - Plan '%s': %d user(s) paid overages with an average of ₹%.2f.\n", planService.findPlanById(planId).getPlanName(), stats.getCount(), stats.getAverage()));
        }
    }

    private static void runCreditRiskReport() {
        System.out.println("\n--- Credit Risk Report ---");
        List<Customer> creditRiskCustomers = customerService.findCreditRiskCustomers();
        if (creditRiskCustomers.isEmpty()) {
            System.out.println("No customers currently at credit risk.");
        } else {
            System.out.println("Customers with bills unpaid > 60 days:");
            creditRiskCustomers.forEach(c -> System.out.println("  - Customer: " + c.getName() + " (ID: " + c.getCustomerId() + ")"));
        }
    }

    // Other methods like generateMonthlyInvoices, addNewCustomer, etc., are unchanged...
    // The full, correct code for them is included here for completeness.

    private static void generateMonthlyInvoices(Scanner scanner) {
        System.out.print("Enter Billing Year (e.g., 2025): ");
        int year = scanner.nextInt();
        System.out.print("Enter Billing Month (e.g., 8 for August): ");
        int month = scanner.nextInt();
        scanner.nextLine(); // consume newline

        YearMonth billingCycle = YearMonth.of(year, month);
        System.out.println("\n--- Generating Invoices for " + billingCycle + " ---");

        List<Subscription> allSubscriptions = customerService.findAllSubscriptions();
        if (allSubscriptions.isEmpty()) {
            System.out.println("No subscriptions found to generate invoices for.");
            return;
        }
        for (Subscription sub : allSubscriptions) {
            Bill bill = billingService.generateInvoice(sub.getSubscriptionId(), billingCycle);
            Customer customer = customerService.findCustomerById(sub.getCustomerId());
            printBillDetails(bill, customer);
        }
        System.out.println("--- Invoice Generation Complete ---");
    }

    private static void changeSubscriptionPlan(Scanner scanner) {
        System.out.print("Enter Subscription ID to change: ");
        String subId = scanner.nextLine();
        System.out.print("Enter NEW Plan ID: ");
        String newPlanId = scanner.nextLine();
        customerService.changePlan(subId, newPlanId);
        System.out.println("Success! Subscription " + subId + " has been moved to plan " + newPlanId + ".");
    }

    private static void listAllCustomers() {
        System.out.println("\n--- All Customers ---");
        customerService.findAllCustomers().forEach(c -> System.out.printf("ID: %s | Name: %s\n", c.getCustomerId(), c.getName()));
    }

    private static void listAllPlans() {
        System.out.println("\n--- All Plans ---");
        planService.findAllPlans().forEach(p -> System.out.printf("ID: %s | Name: %s | Rental: ₹%.2f\n", p.getPlanId(), p.getPlanName(), p.getMonthlyRental()));
    }

    private static void addNewCustomer(Scanner scanner) {
        System.out.print("Enter new customer name: ");
        String name = scanner.nextLine();
        System.out.print("Enter new customer email: ");
        String email = scanner.nextLine();
        Customer newCustomer = customerService.addCustomer(name, email, null);
        System.out.println("Success! Created new customer:");
        System.out.printf("ID: %s | Name: %s\n", newCustomer.getCustomerId(), newCustomer.getName());
    }

    private static void printBillDetails(Bill bill, Customer customer) {
        Subscription sub = customerService.findSubscriptionById(bill.getSubscriptionId());
        Plan plan = planService.findPlanById(sub.getPlanId());
        System.out.println("--------------------------------------------------");
        System.out.printf("INVOICE FOR: %s (%s) on Plan '%s'\n", customer.getName(), sub.getMobileNumber(), plan.getPlanName());
        System.out.printf("  - Cycle: %s\n", bill.getBillingCycle());
        System.out.printf("  - Base Rental:         ₹%.2f\n", bill.getBaseRental());
        System.out.printf("  - Data Overage:        ₹%.2f\n", bill.getDataOverageCharge());
        System.out.printf("  - Voice Overage:       ₹%.2f\n", bill.getVoiceOverageCharge());
        System.out.printf("  - Roaming Charges:     ₹%.2f\n", bill.getRoamingCharge());
        System.out.printf("  - Fairness Surcharge:  ₹%.2f\n", bill.getFamilyFairnessSurcharge());
        System.out.printf("  - Referral Discount:  -₹%.2f\n", bill.getReferralDiscount());
        System.out.printf("  - Subtotal:            ₹%.2f\n", bill.getSubtotal());
        System.out.printf("  - GST (18%%):           ₹%.2f\n", bill.getGst());
        System.out.printf("  - TOTAL AMOUNT:        ₹%.2f\n", bill.getTotalAmount());
        System.out.println("--------------------------------------------------");
    }

    private static void initializeAndSeedData() {
        System.out.println("--- Initializing & Seeding Data ---");
        SubscriptionRepository subRepo = new SubscriptionRepositoryImpl();
        PlanRepository planRepo = new PlanRepositoryImpl();
        CustomerRepository custRepo = new CustomerRepositoryImpl();
        UsageRepository usageRepo = new UsageRepositoryImpl();
        BillRepository billRepo = new BillRepositoryImpl(subRepo);

        planService = new PlanServiceImpl(planRepo);
        customerService = new CustomerServiceImpl(custRepo, subRepo, planRepo, billRepo);
        usageService = new UsageServiceImpl(usageRepo);
        billingService = new BillingServiceImpl(subRepo, planRepo, usageRepo, custRepo, billRepo);
        analyticsService = new AnalyticsServiceImpl(usageRepo, billRepo, subRepo, planRepo);

        // === MORE PLANS & CUSTOMERS ADDED ===
        System.out.println("Seeding plans...");
        Plan soloLite = new Plan("Solo Lite", 499, 10, 500, 100, 50, 1, 0.5, 10, 500, false, 0.0);
        Plan familyPlus = new Plan("Family Plus", 1299, 120, 3000, 1000, 40, 1, 0.5, 15, 600, true, 0.60);
        Plan studentPack = new Plan("Student Pack", 299, 20, 200, 500, 60, 2, 1, 20, 800, true, 0.0);
        Plan businessPro = new Plan("Business Pro", 1999, 500, 10000, 5000, 30, 0.5, 0.25, 5, 350, true, 0.0);
        planService.createPlan(soloLite);
        planService.createPlan(familyPlus);
        planService.createPlan(studentPack);
        planService.createPlan(businessPro);

        System.out.println("Seeding customers and subscriptions...");
        Customer alice = customerService.addCustomer("Alice", "alice@a.com", null);
        customerService.subscribeCustomerToPlan(alice.getCustomerId(), soloLite.getPlanId(), "9876543210", null);

        Customer bob = customerService.addCustomer("Bob Patel", "bob@p.com", null);
        Customer charlie = customerService.addCustomer("Charlie Patel", "charlie@p.com", null);
        customerService.subscribeCustomerToPlan(bob.getCustomerId(), familyPlus.getPlanId(), "8765432109", "patel-family");
        customerService.subscribeCustomerToPlan(charlie.getCustomerId(), familyPlus.getPlanId(), "7654321098", "patel-family");

        Customer diana = customerService.addCustomer("Diana", "diana@d.com", alice.getCustomerId());
        customerService.subscribeCustomerToPlan(diana.getCustomerId(), studentPack.getPlanId(), "6543210987", null);

        System.out.println("Seeding default usage for August 2025...");
        usageService.simulateDefaultMonthlyUsage("1", YearMonth.of(2025, 8)); // Alice
        usageService.simulateDefaultMonthlyUsage("2", YearMonth.of(2025, 8)); // Bob
        usageService.addUsageRecord("3", LocalDateTime.of(2025, 8, 15, 23, 0), 80, 500, 100, false, false, true); // Charlie (heavy user)
        usageService.simulateDefaultMonthlyUsage("4", YearMonth.of(2025, 8)); // Diana
        System.out.println("--- Seeding Complete. Welcome! ---");
    }


}