package com.smu.league.obr.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Table("obrs")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Obr", description = "Modèle complet pour la facturation et les taxes OBR en pharmacie")
public class Obrr {

    @Id
    @Column("obr_id")    private String obrId;

    @Column("obr_code")    private String obrCode;

    // --- Identification de la Pharmacie (Contribuable) ---
    @Column("nif")    private String nif; // NIF de la pharmacie

    @Column("owner")    private String owner; // Nom de la pharmacie

    @Column("vat_taxpayer")    private Boolean vatTaxpayer; // Assujetti à la TVA (true/false)

    @Column("account_obr")    private String accountObr; // Compte bancaire OBR/BRB (si paiement taxe)

    @Column("period")    private String period; // Période fiscale (ex: "2026-12")

    // --- Informations de Facturation (EBMS OBR) ---
    @Column("invoice_number")    private String invoiceNumber; // Numéro séquentiel interne de la facture

    @Column("invoice_date")    private LocalDateTime invoiceDate; // Date et heure exacte de vente

    @Column("invoice_type")    private String invoiceType; // "FN" (Normale), "FA" (Avoir/Annulation)

    @Column("invoice_signature")    private String invoiceSignature; // Signature électronique générée/validée par l'OBR

    @Column("invoice_signature_date")    private LocalDateTime invoiceSignatureDate; // Date de validation par le serveur OBR

    @Column("cancelled_invoice_ref")    private String cancelledInvoiceRef; // Référence facture annulée (si invoiceType = FA)

    // --- Informations du Client / Assurance (Mutuelle) ---
    @Column("customer_name")    private String customerName; // Nom du patient ou de l'assurance (ex: MFP, SOCAR)

    @Column("customer_nif")    private String customerNif; // NIF de l'assurance ou entreprise cliente (optionnel pour particulier)

    @Column("customer_vat_taxpayer")    private Boolean customerVatTaxpayer;

    // --- Montants Financiers (Crucial pour la Pharmacie) ---
    @Column("currency")    private String currency; // "BIF", "USD", "EUR"

    @Column("amount_ht")    private BigDecimal amountHt; // Montant Total Hors Taxe

    @Column("amount_exempt")    private BigDecimal amountExempt; // Montant des médicaments exonérés de TVA

    @Column("vat_amount")    private BigDecimal vatAmount; // Montant total de la TVA (18% sur parapharmacie/cosmétique)

    @Column("amount")    private BigDecimal amount; // Montant Total TTC payé

    @Column("payment_type")    private String paymentType; // "1" (Espèces), "2" (Banque), "3" (Crédit/Assurance), "4" (Mobile Money)

    // --- Statut et Synchronisation OBR ---
    @Column("status")    private String status; // "PENDING", "SYNCED_OBR", "FAILED", "CANCELLED"

    @Column("obr_response_message")    private String obrResponseMessage; // Message d'erreur ou confirmation de l'API OBR

    // --- Traçabilité & Logs ---
    @Column("collector_fullname")    private String collectorFullname; // Caissier / Pharmacien vendeur

    @Column("user_fullname")    private String userFullname; // Utilisateur système

    @Column("log_created_at")    private LocalDateTime logCreatedAt;

    @Column("log_created_date")    private LocalDate logCreatedDate;

    @Column("log_created_month")    private String logCreatedMonth;

    @Column("log_created_year")    private String logCreatedYear;

    // --- Détails des médicaments vendus (Non stocké directement dans la table obrs) ---
    @Transient
    private List<ObrItem> items;
}
