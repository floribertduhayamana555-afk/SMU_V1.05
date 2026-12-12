package com.smu.league.obr.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table("obr_items")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ObrItem", description = "Ligne d'article/médicament d'une facture OBR")
public class ObrItem {

    @Id
    @Column("item_id")
    private String itemId;

    @Column("obr_id")
    private String obrId; // Clé étrangère vers la table "obrs"

    @Column("item_designation")
    private String itemDesignation; // Nom du médicament (ex: "Amoxicilline 500mg")

    @Column("item_code")
    private String itemCode; // Code interne ou code-barres du médicament

    @Column("item_quantity")
    private BigDecimal itemQuantity; // Quantité vendue

    @Column("item_price")
    private BigDecimal itemPrice; // Prix unitaire HT

    @Column("item_ct")
    private BigDecimal itemCt; // Taxe de consommation (0 en général en pharmacie)

    @Column("item_tl")
    private BigDecimal itemTl; // Prélèvement forfaitaire (0 en général)

    @Column("item_price_nvat")
    private BigDecimal itemPriceNvat; // Prix total Hors TVA (quantité * prix unitaire)

    @Column("vat_rate")
    private BigDecimal vatRate; // 0.00 (Médicament exonéré) ou 18.00 (Produit taxé)

    @Column("vat")
    private BigDecimal vat; // Montant de la TVA pour cette ligne

    @Column("item_price_wvat")
    private BigDecimal itemPriceWvat; // Prix total avec TVA

    @Column("item_total_amount")
    private BigDecimal itemTotalAmount; // Montant final de la ligne TTC
}
