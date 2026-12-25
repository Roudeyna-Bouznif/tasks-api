package com.devops.tasks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.LivenessState;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Pannes simulées pour la démo. Désactivable avec CHAOS_ENABLED=false. */
@RestController
@RequestMapping("/chaos")
@ConditionalOnProperty(name = "app.chaos.enabled", havingValue = "true")
public class ChaosController {
    private static final Logger log = LoggerFactory.getLogger(ChaosController.class);
    private final ApplicationContext context;

    public ChaosController(ApplicationContext context) {
        this.context = context;
    }

    /** La liveness passe à DOWN : Kubernetes redémarre le conteneur. */
    @PostMapping("/crash")
    public String crash() {
        log.error("Simulated failure: liveness set to BROKEN");
        AvailabilityChangeEvent.publish(context, LivenessState.BROKEN);
        return "Application marked as broken";
    }

    /** Réponse lente, pour observer la latence dans Grafana. */
    @GetMapping("/slow")
    public String slow(@RequestParam(defaultValue = "2000") long ms) throws InterruptedException {
        if (ms < 0 || ms > 10_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ms must be between 0 and 10000");
        }
        Thread.sleep(ms);
        return "Responded after " + ms + " ms";
    }
}
