package com.gomobi.router.common.dto.request;

import com.gomobi.router.common.constants.Region;
import com.gomobi.router.common.constants.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data transfer object for router requests.
 * Contains the payment method, region, and amount for routing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouterRequest {

    private PaymentMethod paymentMethod;
    private Region region;
    private double amount;
}
