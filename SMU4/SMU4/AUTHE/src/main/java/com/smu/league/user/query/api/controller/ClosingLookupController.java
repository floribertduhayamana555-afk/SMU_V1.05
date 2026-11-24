//package bi.gov.otraco.global.account.user.query.api.controller;
//
import com.smu.league.feign.core.dto.MessageResponse;
//import com.smu.league.user.query.api.handler.UserQueryHandler;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import lombok.AllArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Mono;
//
//@RestController
//@AllArgsConstructor
//@RequestMapping(path = "api/v1/smu/league/auth/closing/")
//@Tag(name = "Closing-system", description = "Data REST API for user resource")
//public class ClosingLookupController {
//    private final UserQueryHandler userQueryHandler;
//
//    @Operation(summary = "Verify closing")
//    @GetMapping(path = "verify-closing", produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<MessageResponse>> verifyClosing() {
//        return userQueryHandler.verifyClosing()
//                .map(ResponseEntity::ok);
//    }
//}
