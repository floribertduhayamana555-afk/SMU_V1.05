package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.PurchaseAnalyseResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "LookupPurchaseAnalyseResponse")
public record LookupPurchaseAnalyseResponse(boolean success, PurchaseAnalyseResponse purchaseAnalyseResponse) implements Serializable { }
