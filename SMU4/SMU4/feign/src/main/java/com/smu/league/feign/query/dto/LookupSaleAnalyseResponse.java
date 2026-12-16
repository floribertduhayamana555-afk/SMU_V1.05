package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.SaleAnalyseResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "LookupSaleAnalyseResponse")
public record LookupSaleAnalyseResponse(boolean success, SaleAnalyseResponse saleAnalyseResponse) implements Serializable { }
