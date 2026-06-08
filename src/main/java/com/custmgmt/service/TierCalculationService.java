package com.custmgmt.service;

import com.custmgmt.model.MembershipTier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
public class TierCalculationService {

    private static final BigDecimal GOLD_MIN_SPEND = new BigDecimal("1000");
    private static final BigDecimal PLATINUM_MIN_SPEND = new BigDecimal("10000");

    private final Clock clock;

    public TierCalculationService(Clock clock) {
        this.clock = clock;
    }

    public MembershipTier calculateTier(BigDecimal annualSpend, LocalDate lastPurchaseDate) {
        BigDecimal spend = annualSpend == null ? BigDecimal.ZERO : annualSpend;

        if (isPlatinumEligible(spend, lastPurchaseDate)) {
            return MembershipTier.PLATINUM;
        }

        if (isGoldEligible(spend, lastPurchaseDate)) {
            return MembershipTier.GOLD;
        }

        return MembershipTier.SILVER;
    }

    private boolean isPlatinumEligible(BigDecimal annualSpend, LocalDate lastPurchaseDate) {
        return annualSpend.compareTo(PLATINUM_MIN_SPEND) >= 0
                && isWithinMonths(lastPurchaseDate, 6);
    }

    private boolean isGoldEligible(BigDecimal annualSpend, LocalDate lastPurchaseDate) {
        return annualSpend.compareTo(GOLD_MIN_SPEND) >= 0
                && annualSpend.compareTo(PLATINUM_MIN_SPEND) < 0
                && isWithinMonths(lastPurchaseDate, 12);
    }

    private boolean isWithinMonths(LocalDate lastPurchaseDate, int months) {
        if (lastPurchaseDate == null) {
            return false;
        }

        LocalDate today = LocalDate.now(clock);
        LocalDate cutoff = today.minusMonths(months);
        return !lastPurchaseDate.isBefore(cutoff) && !lastPurchaseDate.isAfter(today);
    }
}
