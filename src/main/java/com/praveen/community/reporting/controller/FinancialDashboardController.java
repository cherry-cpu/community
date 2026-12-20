package com.praveen.community.reporting.controller;
import com.praveen.community.reporting.dto.FinancialDashboardResponse; import com.praveen.community.reporting.service.FinancialDashboardService; import lombok.RequiredArgsConstructor; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.time.LocalDate;
@RestController @RequestMapping("/api/reports/financial") @RequiredArgsConstructor @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public class FinancialDashboardController {
 private final FinancialDashboardService service;
 @GetMapping public FinancialDashboardResponse summary(@RequestParam LocalDate from,@RequestParam LocalDate to){return service.summarize(from,to);}
}
