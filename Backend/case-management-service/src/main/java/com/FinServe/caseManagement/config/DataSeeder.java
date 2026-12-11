package com.FinServe.caseManagement.config;

import com.FinServe.caseManagement.entity.ServiceCategory;
import com.FinServe.caseManagement.entity.SlaPolicy;
import com.FinServe.caseManagement.enums.TicketPriority;
import com.FinServe.caseManagement.repository.ServiceCategoryRepository;
import com.FinServe.caseManagement.repository.SlaPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ServiceCategoryRepository categoryRepository;
    private final SlaPolicyRepository slaPolicyRepository;

    @Override
    public void run(String... args) {
        ServiceCategory c1 = ensureCategory("Loan Statement & Foreclosure", "Loans Servicing",
                "Repayment schedules, NOC, and foreclosure queries");
        ServiceCategory c2 = ensureCategory("EMI Deduction & Card Dispute", "EMI Card Operations",
                "Duplicate EMI deduction, card block/unblock, limit issues");
        ServiceCategory c3 = ensureCategory("Fixed Deposit & Interest", "Fixed Deposits Desk",
                "FD interest certificate, TDS, and renewal requests");
        ServiceCategory c4 = ensureCategory("General Account Query", "Loans Servicing",
                "Profile updates and general service requests");

        if (slaPolicyRepository.count() == 0) {
            for (ServiceCategory cat : new ServiceCategory[]{c1, c2, c3, c4}) {
                slaPolicyRepository.save(SlaPolicy.builder().category(cat).priority(TicketPriority.CRITICAL).resolutionMinutes(240).build());
                slaPolicyRepository.save(SlaPolicy.builder().category(cat).priority(TicketPriority.HIGH).resolutionMinutes(480).build());
                slaPolicyRepository.save(SlaPolicy.builder().category(cat).priority(TicketPriority.MEDIUM).resolutionMinutes(1440).build());
                slaPolicyRepository.save(SlaPolicy.builder().category(cat).priority(TicketPriority.LOW).resolutionMinutes(2880).build());
            }
        }
    }

    private ServiceCategory ensureCategory(String name, String dept, String desc) {
        return categoryRepository.findByName(name)
                .orElseGet(() -> categoryRepository.save(ServiceCategory.builder()
                        .name(name)
                        .departmentName(dept)
                        .description(desc)
                        .active(true)
                        .build()));
    }
}
