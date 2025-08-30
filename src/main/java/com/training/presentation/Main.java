package com.training.presentation;

import com.training.exceptions.*;
import com.training.model.*;
import com.training.repository.*;
import com.training.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        // ==================================================================
        // 1. SETUP: Initialize all components
        // ==================================================================
        System.out.println("--- Telecom Billing & Analytics System Initializing ---");
        SubscriptionRepository subRepo = new SubscriptionRepositoryImpl();
        PlanRepository planRepo = new PlanRepositoryImpl();
        CustomerRepository custRepo = new CustomerRepositoryImpl();
        UsageRepository usageRepo = new UsageRepositoryImpl();
        BillRepository billRepo = new BillRepositoryImpl(subRepo);

        CustomerService customerService = new CustomerServiceImpl(custRepo, subRepo, planRepo, billRepo);
        BillingService billingService = new BillingServiceImpl(subRepo, planRepo, usageRepo, custRepo, billRepo);
        AnalyticsService analyticsService = new AnalyticsServiceImpl(usageRepo, billRepo, subRepo, planRepo);
        System.out.println("Initialization Complete.");

        // ==================================================================
        // 2. DATA SEEDING: Create plans, customers, and subscriptions
        // ==================================================================
        System.out.println("\n--- Seeding Initial Data ---");
        Plan soloLite = new Plan("Solo Lite", 499, 10, 500, 100, 50, 1, 0.5, 10, 500, false, 0.0);
        Plan bizTraveler = new Plan("Biz Traveler", 799, 50, 1500, 300, 45, 1, 0.5, 5, 400, true, 0.0); // Has weekend free minutes
        Plan familyPlus = new Plan("Family Plus", 1299, 120, 3000, 1000, 40, 1, 0.5, 15, 600, true, 0.60);
        planRepo.save(soloLite);
        planRepo.save(bizTraveler);
        planRepo.save(familyPlus);

        Customer alice = customerService.addCustomer("Alice", "alice@email.com", null);
        Customer bob = customerService.addCustomer("Bob", "bob@email.com", null);
        Customer charlie = customerService.addCustomer("Charlie Patel", "charlie@email.com", null);
        Customer dana = customerService.addCustomer("Dana Patel", "dana@email.com", charlie.getCustomerId()); // Referred by Charlie
        Customer frank = customerService.addCustomer("Frank", "frank@email.com", null);

        Subscription aliceSub = customerService.subscribeCustomerToPlan(alice.getCustomerId(), soloLite.getPlanId(), "9876543210", null);
        Subscription bobSub = customerService.subscribeCustomerToPlan(bob.getCustomerId(), bizTraveler.getPlanId(), "8765432109", null);
        Subscription charlieSub = customerService.subscribeCustomerToPlan(charlie.getCustomerId(), familyPlus.getPlanId(), "7654321098", "patel-family");
        Subscription danaSub = customerService.subscribeCustomerToPlan(dana.getCustomerId(), familyPlus.getPlanId(), "6543210987", "patel-family");
        Subscription frankSub = customerService.subscribeCustomerToPlan(frank.getCustomerId(), soloLite.getPlanId(), "5432109876", null);
        frankSub.setMnpPending(true); // For MNP restriction demo
        subRepo.save(frankSub);
        System.out.println("Data Seeding Complete.");

        try {
            // ==================================================================
            // 3. AUGUST 2025 BILLING CYCLE
            // ==================================================================
            YearMonth augustCycle = YearMonth.of(2025, 8);
            System.out.println("\n--- SIMULATING USAGE FOR: " + augustCycle + " ---");
            usageRepo.save(new Usage(aliceSub.getSubscriptionId(), LocalDateTime.of(2025, 8, 5, 10, 0), 8, 100, 20, false, false, false));
            usageRepo.save(new Usage(bobSub.getSubscriptionId(), LocalDateTime.of(2025, 8, 30, 14, 0), 20, 600, 50, false, false, false));
            usageRepo.save(new Usage(charlieSub.getSubscriptionId(), LocalDateTime.of(2025, 8, 15, 23, 0), 80, 500, 100, false, false, true));
            usageRepo.save(new Usage(danaSub.getSubscriptionId(), LocalDateTime.of(2025, 8, 20, 18, 0), 15, 200, 30, false, false, false));
            usageRepo.save(new Usage(frankSub.getSubscriptionId(), LocalDateTime.of(2025, 8, 25, 12, 0), 15, 100, 10, false, false, false));

            System.out.println("\n--- GENERATING INVOICES FOR: " + augustCycle + " ---");
            printBillDetails(billingService.generateInvoice(aliceSub.getSubscriptionId(), augustCycle), "Alice", soloLite.getPlanName(), subRepo);
            printBillDetails(billingService.generateInvoice(bobSub.getSubscriptionId(), augustCycle), "Bob", bizTraveler.getPlanName(), subRepo);
            printBillDetails(billingService.generateInvoice(charlieSub.getSubscriptionId(), augustCycle), "Charlie", familyPlus.getPlanName(), subRepo);
            printBillDetails(billingService.generateInvoice(danaSub.getSubscriptionId(), augustCycle), "Dana", familyPlus.getPlanName(), subRepo);
            Bill franksAugustBill = billingService.generateInvoice(frankSub.getSubscriptionId(), augustCycle);
            printBillDetails(franksAugustBill, "Frank", soloLite.getPlanName(), subRepo);

            franksAugustBill.setPaid(false);
            franksAugustBill.setDueDate(LocalDate.now().minusDays(70));
            billRepo.save(franksAugustBill);


            // ==================================================================
            // 4. SEPTEMBER 2025 BILLING CYCLE
            // ==================================================================
            YearMonth septemberCycle = YearMonth.of(2025, 9);
            System.out.println("\n--- SIMULATING USAGE FOR: " + septemberCycle + " ---");
            usageRepo.save(new Usage(aliceSub.getSubscriptionId(), LocalDateTime.of(2025, 9, 10, 11, 0), 11.5, 200, 30, false, false, false));
            usageRepo.save(new Usage(bobSub.getSubscriptionId(), LocalDateTime.of(2025, 9, 15, 16, 0), 5, 50, 10, true, true, false));
            usageRepo.save(new Usage(frankSub.getSubscriptionId(), LocalDateTime.of(2025, 9, 5, 9, 0), 1, 10, 5, false, false, false));


            System.out.println("\n--- GENERATING INVOICES FOR: " + septemberCycle + " ---");
            printBillDetails(billingService.generateInvoice(aliceSub.getSubscriptionId(), septemberCycle), "Alice", soloLite.getPlanName(), subRepo);
            printBillDetails(billingService.generateInvoice(bobSub.getSubscriptionId(), septemberCycle), "Bob", bizTraveler.getPlanName(), subRepo);

            System.out.println("\n--- DEMONSTRATING CREDIT CONTROL ---");
            System.out.println("Generating Frank's September bill. His account status will be checked.");
            billingService.generateInvoice(frankSub.getSubscriptionId(), septemberCycle);
            Customer updatedFrank = custRepo.findById(frank.getCustomerId());
            System.out.println("Frank's 'isCreditBlocked' status: " + updatedFrank.isCreditBlocked() + " (Expected: true)");


            // ==================================================================
            // 5. FINAL ANALYTICS & RULE DEMOS
            // ==================================================================
            System.out.println("\n--- FINAL ANALYTICS & DEMONSTRATIONS ---");

            List<String> topUsers = analyticsService.topNDataUsers(2, augustCycle);
            System.out.println("\n[Analytics] Top 2 Data Users in " + augustCycle + " (Subscription IDs): " + topUsers);

            Map<String, Double> arpu = analyticsService.arpuByPlan(augustCycle);
            System.out.println("\n[Analytics] Average Revenue Per User by Plan in " + augustCycle + ":");
            arpu.forEach((planId, avg) -> System.out.printf("  - Plan '%s': ₹%.2f\n", planRepo.findById(planId).getPlanName(), avg));

            Map<String, DoubleSummaryStatistics> overageStats = analyticsService.overageDistributionByPlan(augustCycle);
            System.out.println("\n[Analytics] Overage Distribution in " + augustCycle + ":");
            overageStats.forEach((planId, stats) -> {
                System.out.printf("  - Plan '%s': %d user(s) paid overages, with an average of ₹%.2f.\n", planRepo.findById(planId).getPlanName(), stats.getCount(), stats.getAverage());
            });

            List<Customer> creditRiskCustomers = customerService.findCreditRiskCustomers();
            System.out.println("\n[Analytics] Credit Risk Detection (Customers with bills unpaid > 60 days):");
            creditRiskCustomers.forEach(c -> System.out.println("  - Customer: " + c.getName() + " (ID: " + c.getCustomerId() + ")"));

            System.out.println("\n[Analytics] Plan Recommendations for frequent overage payers:");
            analyticsService.recommendPlanUpgrades().forEach((custId, recommendation) -> {
                System.out.println("  - For Customer " + custRepo.findById(custId).getName() + ": " + recommendation);
            });

            System.out.println("\n--- DEMONSTRATING MNP RESTRICTION ---");
            System.out.println("Attempting to change Frank's plan while MNP is pending...");
            customerService.changePlan(frankSub.getSubscriptionId(), bizTraveler.getPlanId());

        } catch (ResourceNotFoundException | InvalidOperationException | BillingException e) {
            System.err.println("SUCCESSFULLY CAUGHT EXPECTED ERROR: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected system error occurred.");
            e.printStackTrace();
        }
    }

    // CORRECTED METHOD
    private static void printBillDetails(Bill bill, String customerName, String planName, SubscriptionRepository subRepo) {
        // Now using the main repository passed as a parameter
        Subscription sub = subRepo.findById(bill.getSubscriptionId());

        if (sub == null) {
            System.err.println("Error: Could not find subscription details for bill " + bill.getBillId());
            return;
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("INVOICE FOR: %s (%s) on Plan '%s'\n", customerName, sub.getMobileNumber(), planName);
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
}