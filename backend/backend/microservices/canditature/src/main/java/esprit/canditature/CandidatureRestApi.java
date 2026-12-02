package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.service.CandidatureService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/candidature")
public class CandidatureRestApi {

    private final CandidatureService candidatureService;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(
            CandidatureService candidatureService,
            CandidatClient candidatClient,
            JobClient jobClient
    ) {
        this.candidatureService = candidatureService;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    /*
     * Route simple de vérification du microservice.
     */
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from candidature!";
    }

    /*
     * Routes de démonstration OpenFeign.
     * Elles prouvent les appels vers CANDIDAT et JOB.
     */
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }

    /*
     * Lister toutes les candidatures.
     */
    @GetMapping
    public List<CandidatureResponse> findAll() {
        return candidatureService.findAll();
    }

    /*
     * Chercher une candidature par son identifiant.
     */
    @GetMapping("/{id}")
    public CandidatureResponse findById(
            @PathVariable("id") Long id
    ) {
        return candidatureService.findById(id);
    }

    /*
     * Créer une candidature.
     */
    @PostMapping
    public ResponseEntity<CandidatureResponse> create(
            @Valid @RequestBody CandidatureRequest request
    ) {
        CandidatureResponse created =
                candidatureService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(created);
    }

    /*
     * Modifier une candidature.
     */
    @PutMapping("/{id}")
    public CandidatureResponse update(
            @PathVariable("id") Long id,
            @Valid @RequestBody CandidatureRequest request
    ) {
        return candidatureService.update(id, request);
    }

    /*
     * Supprimer une candidature.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id
    ) {
        candidatureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}