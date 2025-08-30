package com.training.service;

import com.training.exceptions.BillingException;
import com.training.exceptions.ResourceNotFoundException;
import com.training.model.*;
import com.training.repository.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class BillingServiceImpl implements BillingService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final UsageRepository usageRepository;
    private final CustomerRepository customerRepository;
    private final BillRepository billRepository;

    private static final double GST_RATE = 0.18; // 18% GST

    public BillingServiceImpl(SubscriptionRepository subRepo, PlanRepository planRepo, UsageRepository usageRepo, CustomerRepository custRepo, BillRepository billRepo) {
        this.subscriptionRepository = subRepo;
        this.planRepository = planRepo;
        this.usageRepository = usageRepo;
        this.customerRepository = custRepo;
        this.billRepository = billRepo;
    }

    @Override
    public Bill generateInvoice(String subscriptionId, YearMonth billingCycle) {
        Subscription sub = subscriptionRepository.findById(subscriptionId);
        if (sub == null) throw new ResourceNotFoundException("Subscription not found: " + subscriptionId);

        Plan plan = planRepository.findById(sub.getPlanId());
        if (plan == null) throw new ResourceNotFoundException("Plan not found: " + sub.getPlanId());

        Customer customer = customerRepository.findById(sub.getCustomerId());
        if (customer == null) throw new ResourceNotFoundException("Customer not found: " + sub.getCustomerId());

        List<Usage> usages = usageRepository.findBySubscriptionAndCycle(subscriptionId, billingCycle);
        Bill bill = new Bill(subscriptionId, billingCycle);

        // 1. Base Rental
        bill.setBaseRental(plan.getMonthlyRental());

        // 2. Calculate Total Usage and Rollover
        double effectiveDataAllowance = plan.getDataAllowanceGb() + sub.getLastMonthRolloverDataGb();

        double totalDataUsed = usages.stream().mapToDouble(u -> u.isNightTime() ? u.getDataGb() * 0.5 : u.getDataGb()).sum();

        int totalVoiceUsed = usages.stream()
                .filter(u -> !(plan.hasWeekendFreeMinutes() && isWeekend(u.getTimestamp().toLocalDate())))
                .mapToInt(Usage::getVoiceMinutes).sum();

        int totalSmsUsed = usages.stream().mapToInt(Usage::getSmsCount).sum();

        // 3. Calculate Overage Charges
        double dataOverage = Math.max(0, totalDataUsed - effectiveDataAllowance);
        bill.setDataOverageCharge(dataOverage * plan.getOverageRateData());

        int voiceOverage = Math.max(0, totalVoiceUsed - plan.getVoiceAllowanceMinutes());
        bill.setVoiceOverageCharge(voiceOverage * plan.getOverageRateVoice());

        int smsOverage = Math.max(0, totalSmsUsed - plan.getSmsAllowance());
        bill.setSmsOverageCharge(smsOverage * plan.getOverageRateSms());

        // 4. Calculate Roaming Charges
        double roamingCharge = usages.stream().filter(Usage::isRoaming)
                .mapToDouble(u -> u.isInternational() ? plan.getInternationalRoamingChargeFlat() : u.getDataGb() * plan.getOverageRateData() * (plan.getDomesticRoamingDataUpliftPercent() / 100.0))
                .sum();
        bill.setRoamingCharge(roamingCharge);

        // 5. Family Fairness Surcharge
        if (sub.getFamilyId() != null) {
            double fairnessThreshold = plan.getDataAllowanceGb() * plan.getFamilyShareCapPercent();
            if (totalDataUsed > fairnessThreshold) {
                // Assuming a flat surcharge amount is defined in the plan or a constant
                bill.setFamilyFairnessSurcharge(250.0);
            }
        }

        // 6. Referral Discount
        if (customer.getReferredById() != null) {
            // 5% discount on base rental
            bill.setReferralDiscount(bill.getBaseRental() * 0.05);
        }

        // 7. Subtotal and Tax
        double subtotal = bill.getBaseRental() + bill.getDataOverageCharge() + bill.getVoiceOverageCharge() + bill.getSmsOverageCharge() + bill.getRoamingCharge() + bill.getFamilyFairnessSurcharge() - bill.getReferralDiscount();
        bill.setSubtotal(subtotal);
        bill.setGst(subtotal * GST_RATE);
        bill.setTotalAmount(subtotal + bill.getGst());

        // 8. Update Rollover for Next Month
        double unusedData = Math.max(0, effectiveDataAllowance - totalDataUsed);
        double rolloverCap = plan.getDataAllowanceGb() * 0.5;
        sub.setLastMonthRolloverDataGb(Math.min(unusedData, rolloverCap));
        subscriptionRepository.save(sub);

        // 9. Credit Control Check
        applyCreditControl(customer);

        billRepository.save(bill);
        return bill;
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private void applyCreditControl(Customer customer) {
        List<Bill> unpaidBills = billRepository.findByCustomerId(customer.getCustomerId()).stream()
                .filter(b -> !b.isPaid()).collect(Collectors.toList());

        boolean hasOverdueBill = unpaidBills.stream()
                .anyMatch(bill -> ChronoUnit.DAYS.between(bill.getDueDate(), LocalDate.now()) > 60);

        if (hasOverdueBill) {
            customer.setCreditBlocked(true);
            customerRepository.save(customer);
        }
    }
}