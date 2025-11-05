package net.cukrus.demo.kitchen.api;

import net.cukrus.demo.kitchen.model.OrderAction;
import net.cukrus.demo.kitchen.service.OrderAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.List;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/audit")
public class AuditController {
    private static final Logger LOG = LoggerFactory.getLogger(AuditController.class);

    private final ExecutorService sharedCachedExecutor;
    private final OrderAuditService auditService;

    @Autowired
    public AuditController(ExecutorService sharedCachedExecutor, OrderAuditService auditService) {
        this.sharedCachedExecutor = sharedCachedExecutor;
        this.auditService = auditService;
    }

    @GetMapping("/ledger")
    public DeferredResult<ResponseEntity<List<OrderAction>>> fetchAndClearLedger() {
        LOG.info("Received GET fetchAndClearLedger request");
        DeferredResult<ResponseEntity<List<OrderAction>>> result = new DeferredResult<>();
        sharedCachedExecutor.execute(() -> {
            var actionLog = auditService.getActionLog().stream().toList();
            result.setResult(ResponseEntity.ok(actionLog));
            auditService.clearLog();
        });
        return result;
    }
}
