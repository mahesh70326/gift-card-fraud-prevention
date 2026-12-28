package com.bc0409.giftcard;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;
import java.math.BigDecimal;import java.util.*;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
@RestController public class CardController {
 private final CardService service;private final AuditRepository audits;
 public CardController(CardService service,AuditRepository audits){this.service=service;this.audits=audits;}
 public record CreateRequest(@NotNull @DecimalMin("0.01") BigDecimal amount){}
 public record Credentials(@NotBlank String cardNumber,@NotBlank String pin){}
 public record RedeemRequest(@NotBlank String cardNumber,@NotBlank String pin,@NotNull @DecimalMin("0.01") BigDecimal amount){}
 @PostMapping("/api/cards/create") public Map<String,Object> create(@Valid @RequestBody CreateRequest request){
  return service.create(request.amount());}
 private ResponseEntity<?> response(CardService.Result r){return r.status()==HttpStatus.OK?ResponseEntity.ok(Map.of("balance",r.balance())):ResponseEntity.status(r.status()).body(Map.of("error",r.status()==HttpStatus.CONFLICT?"Insufficient balance":"Invalid credentials or locked card"));}
 @PostMapping("/api/cards/balance") public ResponseEntity<?> balance(@Valid @RequestBody Credentials request){return response(service.balance(request.cardNumber(),request.pin()));}
 @PostMapping("/api/cards/redeem") public ResponseEntity<?> redeem(@Valid @RequestBody RedeemRequest request){return response(service.redeem(request.cardNumber(),request.pin(),request.amount()));}
 @GetMapping("/api/admin/alerts") public List<AuditEvent> alerts(){return audits.findTop100ByOrderByOccurredAtDesc().stream().filter(e->e.action.equals("ALERT")).toList();}
 @RestControllerAdvice static class Errors {
 @ExceptionHandler(ApiError.class) ResponseEntity<?> api(ApiError e){return ResponseEntity.status(e.status).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class) ResponseEntity<?> invalid(){return ResponseEntity.badRequest().body(Map.of("error","Invalid request"));}
 }
}
