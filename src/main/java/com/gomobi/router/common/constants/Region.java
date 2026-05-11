package com.gomobi.router.common.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

import static com.gomobi.router.common.constants.PaymentMethod.*;

/**
 * Enumeration of regions supported by the router, each with a list of available payment methods.
 */
@RequiredArgsConstructor
@Getter
public enum Region {

    MY(List.of(FPX, CARD, BOOST, GRAB, TNG, SPP, DUITNOW, EZYCASH, PAYOUT)),
    IN(List.of(PAYOUT)),
    ID(List.of(VA, DANA, OVO, LINKAJA, SHOPEE, QRIS, PAYOUT));

    /**
     * The list of payment methods available in this region.
     */
    private final List<PaymentMethod> paymentMethods;

}
