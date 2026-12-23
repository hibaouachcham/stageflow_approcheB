package ma.stageflow.testing;

import ma.stageflow.application.service.AccessScopeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Test-only HTTP adapter. This class is under src/test/java and is not packaged. */
@RestController
class TestOnlyAccessProbe {
    private final AccessScopeService accessScopeService;

    TestOnlyAccessProbe(AccessScopeService accessScopeService) {
        this.accessScopeService = accessScopeService;
    }

    @GetMapping("/__test/access/student/applications/{id}")
    ResponseEntity<Void> studentApplication(@PathVariable String id, Authentication actor) {
        accessScopeService.requireStudentApplication(actor, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/__test/access/tutor/offers/{id}")
    ResponseEntity<Void> tutorOffer(@PathVariable String id, Authentication actor) {
        accessScopeService.requireTutorOffer(actor, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/__test/access/tutor/applications/{id}")
    ResponseEntity<Void> tutorApplication(@PathVariable String id, Authentication actor) {
        accessScopeService.requireTutorApplication(actor, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/__test/access/manager/offers/{id}")
    ResponseEntity<Void> managerOffer(@PathVariable String id, Authentication actor) {
        accessScopeService.requireManagerOffer(actor, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/__test/csrf")
    ResponseEntity<Void> csrfProtectedPost() {
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Void> hideMissingOrOutOfScopeResource() {
        return ResponseEntity.notFound().build();
    }
}
