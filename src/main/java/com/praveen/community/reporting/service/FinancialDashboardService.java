package com.praveen.community.reporting.service;
import com.praveen.community.bulk.entity.*; import com.praveen.community.bulk.repository.*; import com.praveen.community.event.entity.*; import com.praveen.community.event.repository.*; import com.praveen.community.finance.entity.*; import com.praveen.community.finance.repository.*; import com.praveen.community.reporting.dto.FinancialDashboardResponse; import com.praveen.community.tenant.TenantContext;
import com.praveen.community.bulk.repository.BulkPurchaseParticipationRepository;
import com.praveen.community.bulk.repository.BulkPurchaseRepository;
import com.praveen.community.event.entity.EventContribution;
import com.praveen.community.event.entity.EventExpense;
import com.praveen.community.event.repository.EventContributionRepository;
import com.praveen.community.event.repository.EventExpenseRepository;
import com.praveen.community.finance.entity.Contribution;
import com.praveen.community.finance.entity.MaintenanceBill;
import com.praveen.community.finance.entity.PaymentStatus;
import com.praveen.community.finance.entity.PaymentTransaction;
import com.praveen.community.finance.repository.ContributionRepository;
import com.praveen.community.finance.repository.MaintenanceBillRepository;
import com.praveen.community.finance.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import java.math.*; import java.time.*;
@Service @RequiredArgsConstructor public class FinancialDashboardService {
 private final PaymentTransactionRepository payments; private final MaintenanceBillRepository bills; private final ContributionRepository contributions; private final BulkPurchaseRepository purchases; private final BulkPurchaseParticipationRepository participations; private final EventExpenseRepository expenses; private final EventContributionRepository eventContributions;
 public FinancialDashboardResponse summarize(LocalDate from,LocalDate to){if(from==null||to==null||to.isBefore(from))throw new IllegalArgumentException("Invalid reporting period");java.util.UUID tenant= TenantContext.requireTenantId();Instant start=from.atStartOfDay(ZoneOffset.UTC).toInstant();Instant end=to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();BigDecimal income=payments.findByTenantIdAndCreatedAtBetween(tenant,start,end).stream().filter(p->p.getStatus()== PaymentStatus.SUCCESS).map(PaymentTransaction::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal dues=bills.findByTenantIdAndDueDateBetween(tenant,from,to).stream().filter(b->b.getStatus()!=PaymentStatus.SUCCESS).map(MaintenanceBill::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal collections=contributions.findByTenantIdAndCreatedAtBetween(tenant,start,end).stream().map(Contribution::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal eventSpending=expenses.findByTenantIdAndCreatedAtBetween(tenant,start,end).stream().map(EventExpense::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal eventCollections=eventContributions.findByTenantIdAndCreatedAtBetween(tenant,start,end).stream().map(EventContribution::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal savings=purchases.findByTenantIdAndCreatedAtBetween(tenant,start,end).stream().flatMap(p->participations.findByTenantIdAndPurchaseId(tenant,p.getId()).stream().map(x->p.getMarketUnitPrice().subtract(p.getUnitPrice()).multiply(x.getQuantity()))).reduce(BigDecimal.ZERO,BigDecimal::add);return new FinancialDashboardResponse(from,to,income,eventSpending,dues,collections.add(eventCollections),eventSpending,savings);}
}
