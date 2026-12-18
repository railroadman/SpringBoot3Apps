package demo.tx;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BankController {

    private final BankService bank;

    public BankController(BankService bank) {
        this.bank = bank;
    }

    @GetMapping("/accounts")
    List<Map<String, Object>> accounts() {
        return bank.accounts().stream()
                .map(a -> Map.<String, Object>of("owner", a.getOwner(), "balance", a.getBalance())).toList();
    }

    @GetMapping("/audit")
    List<String> audit() {
        return bank.auditLog().stream().map(AuditLog::getMessage).toList();
    }

    @PostMapping("/transfer")
    String transfer(@RequestParam String from, @RequestParam String to, @RequestParam long amount,
                    @RequestParam(defaultValue = "false") boolean fail) {
        bank.transfer(from, to, amount, fail);
        return "ok";
    }

    @PostMapping("/transfer/checked")
    String checked(@RequestParam String from, @RequestParam String to, @RequestParam long amount,
                   @RequestParam(defaultValue = "false") boolean rollbackFor) throws TransferFailedException {
        if (rollbackFor) bank.transferCheckedRollback(from, to, amount);
        else bank.transferCheckedNoRollback(from, to, amount);
        return "ok";
    }

    /** mode: requires-new | required | self */
    @PostMapping("/transfer/audited")
    String audited(@RequestParam String from, @RequestParam String to, @RequestParam long amount,
                   @RequestParam(defaultValue = "requires-new") String mode,
                   @RequestParam(defaultValue = "true") boolean fail) {
        switch (mode) {
            case "required" -> bank.transferAuditedRequired(from, to, amount, fail);
            case "self" -> bank.transferSelfInvocation(from, to, amount, fail);
            default -> bank.transferAudited(from, to, amount, fail);
        }
        return "ok";
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, String>> error(Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getClass().getSimpleName() + ": " + e.getMessage()));
    }
}
