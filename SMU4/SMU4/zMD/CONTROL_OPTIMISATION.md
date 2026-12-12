# Optimisation du Service CONTROLS - Utilisation des API d'Analyse

## Problème Actuel

Le code actuel de création de Control nécessite que tous les champs soient fournis manuellement via `ControlCreatedCommand`:

```java
Control control = Control.builder()
    .controlId(UUID.randomUUID().toString())
    .controlCode(code)
    // Référentiels
    .pharmacyCode(command.pharmacyCode())
    .pharmacyName(command.pharmacyName())
    // Achats (manuels)
    .totalPurchaseAmount(command.totalPurchaseAmount())
    .totalPurchaseCount(command.totalPurchaseCount())
    .totalPurchasePaid(command.totalPurchasePaid())
    .totalPurchaseDue(command.totalPurchaseDue())
    // Ventes (manuels)
    .totalSaleAmount(command.totalSaleAmount())
    .totalSaleCount(command.totalSaleCount())
    .totalSalePaid(command.totalSalePaid())
    .totalSaleDue(command.totalSaleDue())
    // Stock (manuels)
    .totalStockValue(command.totalStockValue())
    .totalStockQuantity(command.totalStockQuantity())
    .stockAlertCount(command.stockAlertCount())
    .expiredDrugCount(command.expiredDrugCount())
    .nearExpiryDrugCount(command.nearExpiryDrugCount())
    // Finances (manuels)
    .totalExpenseAmount(command.totalExpenseAmount())
    .totalDepositAmount(command.totalDepositAmount())
    .totalWithdrawAmount(command.totalWithdrawAmount())
    .cashBalance(command.cashBalance())
    .bankBalance(command.bankBalance())
    // Résultats (manuels)
    .grossMargin(command.grossMargin())
    .netResult(command.netResult())
    .lossAmount(command.lossAmount())
    .incidentCount(command.incidentCount())
    .crashCount(command.crashCount())
    .build();
```

## Solution Proposée

Utiliser les API d'analyse des différents microservices pour récupérer automatiquement les données agrégées.

### Architecture

```
CONTROLS Service
    ↓ (Feign Clients)
    ├→ SALE Service (GET /api/v1/smu/league/invoices/analyse?start=&end=&pharmacyCode=)
    ├→ PURCHASES Service (GET /api/v1/smu/league/purchases/analyse?start=&end=&pharmacyCode=)
    ├→ STOCKS Service (GET /api/v1/smu/league/stocks/analyse?start=&end=&pharmacyCode=)
    ├→ BANK Service (GET /api/v1/smu/league/bank/analyse?start=&end=&pharmacyCode=)
    └→ OPERATIONS Service (GET /api/v1/smu/league/incidents/analyse?start=&end=&pharmacyCode=)
```

### Étapes d'Implémentation

#### 1. Créer les Feign Clients dans FEIGN Module

```java
// FEIGN/src/main/java/com/smu/league/feign/query/client/SaleAnalyseClient.java
@FeignClient(name = "sale-service", url = "${services.sale.url}")
public interface SaleAnalyseClient {
    @GetMapping("/api/v1/smu/league/invoices/analyse")
    Mono<InvoiceAnalyseResponse> getAnalyse(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String pharmacyCode,
        @RequestParam String start,
        @RequestParam String end
    );
}

// FEIGN/src/main/java/com/smu/league/feign/query/client/PurchaseAnalyseClient.java
@FeignClient(name = "purchases-service", url = "${services.purchases.url}")
public interface PurchaseAnalyseClient {
    @GetMapping("/api/v1/smu/league/purchases/analyse")
    Mono<PurchaseAnalyseResponse> getAnalyse(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String pharmacyCode,
        @RequestParam String start,
        @RequestParam String end
    );
}

// FEIGN/src/main/java/com/smu/league/feign/query/client/StockAnalyseClient.java
@FeignClient(name = "stocks-service", url = "${services.stocks.url}")
public interface StockAnalyseClient {
    @GetMapping("/api/v1/smu/league/stocks/analyse")
    Mono<StockAnalyseResponse> getAnalyse(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String pharmacyCode,
        @RequestParam String start,
        @RequestParam String end
    );
}

// FEIGN/src/main/java/com/smu/league/feign/query/client/BankAnalyseClient.java
@FeignClient(name = "bank-service", url = "${services.bank.url}")
public interface BankAnalyseClient {
    @GetMapping("/api/v1/smu/league/bank/analyse")
    Mono<BankAnalyseResponse> getAnalyse(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String pharmacyCode,
        @RequestParam String start,
        @RequestParam String end
    );
}

// FEIGN/src/main/java/com/smu/league/feign/query/client/OperationsAnalyseClient.java
@FeignClient(name = "operations-service", url = "${services.operations.url}")
public interface OperationsAnalyseClient {
    @GetMapping("/api/v1/smu/league/incidents/analyse")
    Mono<IncidentAnalyseResponse> getAnalyse(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String pharmacyCode,
        @RequestParam String start,
        @RequestParam String end
    );
}
```

#### 2. Créer un Service d'Agrégation dans CONTROLS

```java
// CONTROLS/src/main/java/com/smu/league/controls/control/core/service/ControlAggregationService.java
@Service
@RequiredArgsConstructor
public class ControlAggregationService {
    
    private final SaleAnalyseClient saleClient;
    private final PurchaseAnalyseClient purchaseClient;
    private final StockAnalyseClient stockClient;
    private final BankAnalyseClient bankClient;
    private final OperationsAnalyseClient operationsClient;
    
    public Mono<ControlAggregatedData> aggregateData(String pharmacyCode, String start, String end) {
        return Mono.zip(
            saleClient.getAnalyse(null, null, pharmacyCode, start, end),
            purchaseClient.getAnalyse(null, null, pharmacyCode, start, end),
            stockClient.getAnalyse(null, pharmacyCode, start, end),
            bankClient.getAnalyse(null, pharmacyCode, start, end),
            operationsClient.getAnalyse(null, pharmacyCode, start, end)
        ).map(tuple -> {
            InvoiceAnalyseResponse saleData = tuple.getT1();
            PurchaseAnalyseResponse purchaseData = tuple.getT2();
            StockAnalyseResponse stockData = tuple.getT3();
            BankAnalyseResponse bankData = tuple.getT4();
            IncidentAnalyseResponse incidentData = tuple.getT5();
            
            return ControlAggregatedData.builder()
                // Ventes
                .totalSaleAmount(saleData.globalKpi().totalamount())
                .totalSaleCount(saleData.globalKpi().totalinvoices())
                .totalSalePaid(calculatePaidFromStatus(saleData.statusStats()))
                .totalSaleDue(calculateDueFromStatus(saleData.statusStats()))
                // Achats
                .totalPurchaseAmount(purchaseData.globalKpi().totalamount())
                .totalPurchaseCount(purchaseData.globalKpi().totalpurchases())
                .totalPurchasePaid(calculatePaidFromStatus(purchaseData.statusStats()))
                .totalPurchaseDue(calculateDueFromStatus(purchaseData.statusStats()))
                // Stock
                .totalStockValue(stockData.globalKpi().totalamount())
                .totalStockQuantity(stockData.globalKpi().totalquantity())
                .stockAlertCount(calculateLowStock(stockData.statusStats()))
                .expiredDrugCount(calculateExpired(stockData.statusStats()))
                .nearExpiryDrugCount(calculateNearExpiry(stockData.expiryStats()))
                // Banque
                .bankBalance(bankData.globalKpi().totalamount())
                // Opérations
                .incidentCount(incidentData.globalKpi().totalincidents())
                .lossAmount(incidentData.globalKpi().totalamount())
                .crashCount(calculateCrashCount(incidentData.incidentTypeStats()))
                // Calculs dérivés
                .grossMargin(saleData.globalKpi().totalamount() - purchaseData.globalKpi().totalamount())
                .netResult(calculateNetResult(saleData, purchaseData, incidentData))
                .build();
        });
    }
    
    private Double calculatePaidFromStatus(List<?> statusStats) {
        // Implémenter la logique pour extraire les montants payés
        return statusStats.stream()
            .filter(s -> s.toString().contains("PAID"))
            .mapToDouble(s -> extractAmount(s))
            .sum();
    }
    
    private Double calculateDueFromStatus(List<?> statusStats) {
        return statusStats.stream()
            .filter(s -> s.toString().contains("PENDING") || s.toString().contains("DUE"))
            .mapToDouble(s -> extractAmount(s))
            .sum();
    }
    
    // ... autres méthodes utilitaires
}
```

#### 3. Simplifier le Command et le Controller

```java
// Command simplifié - seulement les métadonnées requises
public record ControlCreatedCommand(
    String controlName,
    String controlType,
    String controlStatus,
    double periodMonth,
    double periodYear,
    String periodStart,
    String periodEnd,
    String pharmacyCode,
    String pharmacyName,
    String departmentCode,
    String departmentName,
    String userCode,
    String userName,
    String observation
) {}
```

#### 4. Modifier le Handler pour utiliser l'agrégation

```java
@Override
public Mono<Control> create(ControlCreatedCommand command) {
    return controlPayload.getCode()
        .flatMap(code -> {
            // Récupérer les données agrégées automatiquement
            return aggregationService.aggregateData(
                command.pharmacyCode(),
                command.periodStart(),
                command.periodEnd()
            ).flatMap(data -> {
                Control control = Control.builder()
                    .controlId(UUID.randomUUID().toString())
                    .controlCode(code)
                    .controlName(command.controlName())
                    .controlType(command.controlType())
                    .controlStatus(command.controlStatus())
                    .periodMonth(command.periodMonth())
                    .periodYear(command.periodYear())
                    .periodStart(command.periodStart())
                    .periodEnd(command.periodEnd())
                    // Référentiels
                    .pharmacyCode(command.pharmacyCode())
                    .pharmacyName(command.pharmacyName())
                    .departmentCode(command.departmentCode())
                    .departmentName(command.departmentName())
                    .userCode(command.userCode())
                    .userName(command.userName())
                    // Données agrégées automatiquement
                    .totalPurchaseAmount(data.totalPurchaseAmount())
                    .totalPurchaseCount(data.totalPurchaseCount())
                    .totalPurchasePaid(data.totalPurchasePaid())
                    .totalPurchaseDue(data.totalPurchaseDue())
                    .totalSaleAmount(data.totalSaleAmount())
                    .totalSaleCount(data.totalSaleCount())
                    .totalSalePaid(data.totalSalePaid())
                    .totalSaleDue(data.totalSaleDue())
                    .totalStockValue(data.totalStockValue())
                    .totalStockQuantity(data.totalStockQuantity())
                    .stockAlertCount(data.stockAlertCount())
                    .expiredDrugCount(data.expiredDrugCount())
                    .nearExpiryDrugCount(data.nearExpiryDrugCount())
                    .bankBalance(data.bankBalance())
                    .grossMargin(data.grossMargin())
                    .netResult(data.netResult())
                    .lossAmount(data.lossAmount())
                    .incidentCount(data.incidentCount())
                    .crashCount(data.crashCount())
                    // Audit
                    .controlDate(LocalDate.now().toString())
                    .observation(command.observation())
                    .status(STATUS.ENABLE.getCode())
                    .logCreatedAt(LOGCREATED.AT())
                    .logCreatedDate(LOGCREATED.DATE())
                    .logCreatedMonth(LOGCREATED.MONTH())
                    .logCreatedYear(LOGCREATED.YEAR())
                    .build();
                
                return template.insert(control);
            });
        })
        .doOnNext(saved -> log.info("Control created with aggregated data: {}", saved.getControlId()));
}
```

## Avantages

1. **Automatisation**: Les données sont calculées automatiquement à partir des sources de vérité
2. **Consistance**: Pas de risque d'erreur de saisie manuelle
3. **Performance**: Les appels API sont parallèles via Mono.zip()
4. **Maintenabilité**: Moins de code à maintenir dans le service CONTROLS
5. **Scalabilité**: Facile d'ajouter de nouvelles sources de données

## Configuration application.yml

```yaml
services:
  sale:
    url: http://localhost:8081
  purchases:
    url: http://localhost:8082
  stocks:
    url: http://localhost:8083
  bank:
    url: http://localhost:8084
  operations:
    url: http://localhost:8085
```

## Timeout et Circuit Breaker

Ajouter Resilience4j pour gérer les timeouts et les échecs:

```java
@CircuitBreaker(name = "sale-service", fallbackMethod = saleFallback")
@TimeLimiter(name = "sale-service")
Mono<InvoiceAnalyseResponse> getAnalyse(...);

private Mono<InvoiceAnalyseResponse> saleFallback(...) {
    return Mono.just(InvoiceAnalyseResponse.empty());
}
```
