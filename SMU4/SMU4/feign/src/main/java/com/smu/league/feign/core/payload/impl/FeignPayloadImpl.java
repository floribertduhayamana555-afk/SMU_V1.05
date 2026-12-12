
package com.smu.league.feign.core.payload.impl;

import com.smu.league.feign.cmd.*;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.query.dto.LookupPharmacyResponse;
import com.smu.league.feign.query.dto.LookupUserResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import jakarta.annotation.PostConstruct;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class FeignPayloadImpl implements FeignPayload {
    private static final Logger log = LoggerFactory.getLogger(FeignPayloadImpl.class);
    private final WebClient.Builder webClientBuilder;
    private WebClient webClientGlobal;
    private WebClient webClientStock;
    private WebClient webClientSetting;
    private WebClient webClientPurchase;
    private WebClient webClientOperation;
    private WebClient webClientBank;
    private static final String JWT_TOKEN_CONTEXT_KEY = "jwtToken";

    @PostConstruct
    public void init() throws UnknownHostException {
        String hostIp = InetAddress.getLocalHost().getHostAddress();
        this.webClientGlobal = this.webClientBuilder.baseUrl("http://" + hostIp + ":6001").build();
        this.webClientSetting = this.webClientBuilder.baseUrl("http://" + hostIp + ":6002").build();
        this.webClientPurchase = this.webClientBuilder.baseUrl("http://" + hostIp + ":6003").build();
        this.webClientStock = this.webClientBuilder.baseUrl("http://" + hostIp + ":6004").build();
        this.webClientOperation = this.webClientBuilder.baseUrl("http://" + hostIp + ":6009").build();
        this.webClientBank = this.webClientBuilder.baseUrl("http://" + hostIp + ":6006").build();
//                "")
    }


    @Override
    public Mono<MessageResponse> createCrash(CrashCreatedCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientBank.post().uri("/api/v1/smu/league/banks/crash/create", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }


            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Crash verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Crash verifying Raw existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<Boolean> verifyProductNoPerisahableExistance(String code) {
        Map<String, String> requestBody = Map.of("code", code);
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.post().uri("/api/v1/smu/league/stocks/stock/lookup/verify-product-no-perisahable-existance", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(requestBody).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(Boolean.class).doOnSuccess((response) -> {
                log.info(" Product verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.post().uri("/api/v1/smu/league/stocks/stock/lookup/verify-product-existance", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(Boolean.class).doOnSuccess((response) -> {
                log.info(" Product verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> createStock(CreateStockCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.post().uri("/api/v1/smu/league/stocks/stock/create-stock", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Product verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> addInStock(CreateStockCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.put().uri("/api/v1/smu/league/stocks/stock/add-qty-stock", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Product verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> removeInStock(UpdateStockCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.put().uri("/api/v1/smu/league/stocks/stock/sell-stock", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                        if (token != null && !token.isEmpty()) {
                            headers.setBearerAuth(token);
                        }

                    })
                    .exchangeToMono(response -> response.bodyToMono(MessageResponse.class)

                            .defaultIfEmpty(new MessageResponse(false, response.statusCode().toString())))
                    .doOnSuccess((response) -> {
                        log.info(" Product verification success: {}", response);
                    }).doOnError((error) -> {
                        log.error(" Error verifying product existence: {}", error.getMessage());
                    });
        });
    }

    @Override
    public Mono<MessageResponse> createRawStock(CreateRawStockCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.post().uri("/api/v1/smu/league/stocks/create-raw-stock", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Raw verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying Raw existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> updateRawStock(UpdateRawCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.put().uri("/api/v1/smu/league/stocks/update-raw-stock", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Raw verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying Raw existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> createOperation(CreateOperationCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientOperation.post().uri("/api/v1/smu/league/operations/operation/create-operation", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Operation verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying Operation existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> createIncident(CreateIncidentCommand command) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientOperation.post().uri("/api/v1/smu/league/operations/incident/create-incident", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(command).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Operation verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying Operation existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<Boolean> getProductCodeAndPerishableTypeAndVillageCodeAndExpirationByCode(GetByProCodeAndPharmaAndExpirationQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) ((WebClient.RequestBodySpec) this.webClientStock.post()
                    .uri("/api/v1/smu/league/stocks/stock/lookup/get-product-code-and-perishable-type-and-village-code-and-expiration-by-code",
                            new Object[0])).accept(new MediaType[]{MediaType.APPLICATION_JSON})).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).map(MessageResponse::success).doOnSuccess((response) -> {
                log.info(" Product verification success: {}", response);
            }).onErrorResume((error) -> {
                return Mono.just((new MessageResponse(false, "Village not found")).success());
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            });
        });
    }

    @Override
    public Mono<MessageResponse> verifyDrugCode(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientSetting.put().uri("/api/v1/smu/league/settings/drug/lookup-drug/get-drug-by-code", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Drug verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Drug not found"));
            });
        });
    }



    @Override
    public Mono<LookupPharmacyResponse> retreivePharmaData(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientSetting.put().uri("/api/v1/smu/league/settings/pharmacy/lookup-pharmacy/get-pharmacy-by-code", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(LookupPharmacyResponse.class).doOnSuccess((response) -> {
                log.info(" Pharmacy verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying pharmacy existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new LookupPharmacyResponse(false, null));
            });
        });
    }


    @Override
    public Mono<MessageResponse> checkStock(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientStock.post().uri("/api/v1/smu/league/stocks/stock/lookup/check-stock", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Drug verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Drug not found"));
            });
        });
    }

    @Override
    public Mono<MessageResponse> verifyPharmacyCode(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) this.webClientSetting.put().uri("/api/v1/smu/league/settings/pharmacy/lookup-pharmacy/get-pharmacy-by-code", new Object[0])).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(MessageResponse.class).doOnSuccess((response) -> {
                log.info(" Pharmacy verification success: {}", response);
            }).doOnError((error) -> {
                log.error(" Error verifying product existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Pharmacy not found"));
            });
        });
    }

    @Override
    public Mono<MessageResponse> verifyCatogoryCode(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) ((WebClient.RequestBodySpec) this.webClientSetting.put().uri("/api/v1/smu/league/setting/category/lookup/get-by-code", new Object[0])).accept(new MediaType[]{MediaType.APPLICATION_JSON})).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(String.class).map((body) -> {
                return body != null && !body.isEmpty() && body.contains("\"success\":true") ? new MessageResponse(true, "Category verified") : new MessageResponse(false, "Category not found");
            }).doOnSuccess((response) -> {
                log.info(" Category verification success: {}", response.success());
            }).doOnError((error) -> {
                log.error(" Error verifying Category existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Category not found"));
            });
        });
    }

    @Override
    public Mono<MessageResponse> verifyTypeCode(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) ((WebClient.RequestBodySpec) this.webClientSetting.post().uri("/api/v1/smu/league/setting/type/lookup/get-by-code", new Object[0])).accept(new MediaType[]{MediaType.APPLICATION_JSON})).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(String.class).map((body) -> {
                return body != null && !body.isEmpty() && body.contains("\"success\":true") ? new MessageResponse(true, "Type verified") : new MessageResponse(false, "Type not found");
            }).doOnSuccess((response) -> {
                log.info(" Type verification success: {}", response.success());
            }).doOnError((error) -> {
                log.error(" Error verifying Type existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Type not found"));
            });
        });
    }

    @Override
    public Mono<MessageResponse> verifyUnitCode(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) ((WebClient.RequestBodySpec) this.webClientSetting.post().uri("/api/v1/smu/league/setting/unit/lookup/get-by-cat-productCode", new Object[0])).accept(new MediaType[]{MediaType.APPLICATION_JSON})).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(String.class).map((body) -> {
                return body != null && !body.isEmpty() && body.contains("\"success\":true") ? new MessageResponse(true, "Unit verified") : new MessageResponse(false, "Unit not found");
            }).doOnSuccess((response) -> {
                log.info(" Unit verification success: {}", response.success());
            }).doOnError((error) -> {
                log.error(" Error verifying Unit existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Unit not found"));
            });
        });
    }

    @Override
    public Mono<MessageResponse> verifyRawMaterialCode(GetByCodeQuery query) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return ((WebClient.RequestBodySpec) ((WebClient.RequestBodySpec) this.webClientSetting.post().uri("/api/v1/smu/league/setting/raw-material/lookup/get-by-raw-material-productCode", new Object[0])).accept(new MediaType[]{MediaType.APPLICATION_JSON})).contentType(MediaType.APPLICATION_JSON).bodyValue(query).headers((headers) -> {
                if (token != null && !token.isEmpty()) {
                    headers.setBearerAuth(token);
                }

            }).retrieve().bodyToMono(String.class).map((body) -> {
                return body != null && !body.isEmpty() && body.contains("\"success\":true") ? new MessageResponse(true, "Unit verified") : new MessageResponse(false, "Unit not found");
            }).doOnSuccess((response) -> {
                log.info(" Raw verification success: {}", response.success());
            }).doOnError((error) -> {
                log.error(" Error verifying Raw existence: {}", error.getMessage());
            }).onErrorResume((error) -> {
                return Mono.just(new MessageResponse(false, "Raw not found"));
            });
        });
    }

    @Override
    public Mono<LookupUserResponse> getUserByUsername(String username) {
        return Mono.deferContextual((contextView) -> {
            Optional var10000 = contextView.getOrEmpty("jwtToken");
            Objects.requireNonNull(String.class);
            String token = (String) var10000.map(String.class::cast).orElse((Object) null);
            return this.webClientGlobal.get()
                    .uri("/api/v1/smu/league/auth/user/lookup-user/get-user-by-username?username=" + username)
                    .headers((headers) -> {
                        if (token != null && !token.isEmpty()) {
                            headers.setBearerAuth(token);
                        }
                    })
                    .retrieve()
                    .bodyToMono(LookupUserResponse.class)
                    .doOnSuccess((response) -> {
                        log.info(" User retrieval success: {}", response);
                    })
                    .doOnError((error) -> {
                        log.error(" Error retrieving user: {}", error.getMessage());
                    })
                    .onErrorResume((error) -> {
                        return Mono.just(new LookupUserResponse(false, null));
                    });
        });
    }

    public FeignPayloadImpl(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }
}