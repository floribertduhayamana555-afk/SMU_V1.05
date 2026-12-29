package com.smu.league.settings.stockchechedbook.query.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Shelf Lots Response")
public class ShelfLotsResponse {
    
    @Schema(description = "Shelf code")
    private String shelfCode;
    
    @Schema(description = "Shelf name")
    private String shelfName;
    
    @Schema(description = "List of lots in this shelf with their quantities")
    private List<LotInfo> lots;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "Lot Info")
    public static class LotInfo {
        
        @Schema(description = "Lot number")
        private String lot;
        
        @Schema(description = "Product name")
        private String productName;
        
        @Schema(description = "Total quantity for this lot")
        private double totalQty;
        
        @Schema(description = "Number of stock items for this lot")
        private int stockCount;
    }
}
