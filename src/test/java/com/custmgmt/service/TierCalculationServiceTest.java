package com.custmgmt.service;

import com.custmgmt.model.MembershipTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TierCalculationServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-06-08T12:00:00Z");
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 8);

    private TierCalculationService tierCalculationService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        tierCalculationService = new TierCalculationService(fixedClock);
    }

    @Test
    void calculateTier_returnsSilverWhenSpendBelowOneThousand() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("999.99"), TODAY);

        assertEquals(MembershipTier.SILVER, tier);
    }

    @Test
    void calculateTier_returnsSilverWhenSpendIsNull() {
        MembershipTier tier = tierCalculationService.calculateTier(null, TODAY);

        assertEquals(MembershipTier.SILVER, tier);
    }

    @Test
    void calculateTier_returnsGoldWhenSpendBetweenOneThousandAndTenThousandWithRecentPurchase() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("5000"), TODAY.minusMonths(6));

        assertEquals(MembershipTier.GOLD, tier);
    }

    @Test
    void calculateTier_returnsSilverWhenGoldSpendButPurchaseOlderThanTwelveMonths() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("5000"), TODAY.minusMonths(13));

        assertEquals(MembershipTier.SILVER, tier);
    }

    @Test
    void calculateTier_returnsSilverWhenGoldSpendButPurchaseDateMissing() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("5000"), null);

        assertEquals(MembershipTier.SILVER, tier);
    }

    @Test
    void calculateTier_returnsPlatinumWhenSpendAtLeastTenThousandWithRecentPurchase() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("10000"), TODAY.minusMonths(3));

        assertEquals(MembershipTier.PLATINUM, tier);
    }

    @Test
    void calculateTier_returnsSilverWhenPlatinumSpendButPurchaseOlderThanSixMonths() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("15000"), TODAY.minusMonths(7));

        assertEquals(MembershipTier.SILVER, tier);
    }

    @Test
    void calculateTier_returnsGoldAtMinimumGoldSpendBoundary() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("1000"), TODAY);

        assertEquals(MembershipTier.GOLD, tier);
    }

    @Test
    void calculateTier_returnsSilverJustBelowGoldSpendBoundary() {
        MembershipTier tier = tierCalculationService.calculateTier(new BigDecimal("999.99"), TODAY);

        assertEquals(MembershipTier.SILVER, tier);
    }
}
