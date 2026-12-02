package esprit.canditature.service;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.exception.BusinessConflictException;
import esprit.canditature.exception.RemoteServiceException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.CandidatureRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(
            CandidatureRepository candidatureRepository,
            CandidatClient candidatClient,
            JobClient jobClient
    ) {
        this.candidatureRepository = candidatureRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Transactional(readOnly = true)
    public List<CandidatureResponse> findAll() {
        return candidatureRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidatureResponse findById(Long id) {
        Candidature candidature = findEntityById(id);
        return toResponse(candidature);
    }

    public CandidatureResponse create(CandidatureRequest request) {
        Candidate candidate = getCandidate(request.candidateId());
        JobResponse job = getJob(request.jobId());

        verifyJobAvailable(job);
        verifyNoDuplicate(
                request.candidateId(),
                request.jobId(),
                null
        );

        LocalDate applicationDate = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();

        verifyDate(applicationDate);

        Candidature candidature = new Candidature(
                candidate.id(),
                job.id(),
                request.motivation(),
                applicationDate
        );

        Candidature saved = candidatureRepository.save(candidature);

        return new CandidatureResponse(
                saved.getId(),
                saved.getMotivation(),
                saved.getApplicationDate(),
                candidate,
                job
        );
    }

    public CandidatureResponse update(
            Long id,
            CandidatureRequest request
    ) {
        Candidature candidature = findEntityById(id);

        Candidate candidate = getCandidate(request.candidateId());
        JobResponse job = getJob(request.jobId());

        verifyJobAvailable(job);
        verifyNoDuplicate(
                request.candidateId(),
                request.jobId(),
                id
        );

        LocalDate applicationDate = request.applicationDate() == null
                ? candidature.getApplicationDate()
                : request.applicationDate();

        verifyDate(applicationDate);

        candidature.setCandidateId(candidate.id());
        candidature.setJobId(job.id());
        candidature.setMotivation(request.motivation());
        candidature.setApplicationDate(applicationDate);

        Candidature updated = candidatureRepository.save(candidature);

        return new CandidatureResponse(
                updated.getId(),
                updated.getMotivation(),
                updated.getApplicationDate(),
                candidate,
                job
        );
    }

    public void delete(Long id) {
        Candidature candidature = findEntityById(id);
        candidatureRepository.delete(candidature);
    }

    private Candidature findEntityById(Long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature avec l'id " + id + " introuvable"
                ));
    }

    private Candidate getCandidate(Long candidateId) {
        try {
            return candidatClient.findById(candidateId);
        } catch (FeignException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "Candidat avec l'id " + candidateId + " introuvable"
            );
        } catch (FeignException.ServiceUnavailable exception) {
            throw exception;
        } catch (FeignException exception) {
            throw new RemoteServiceException(
                    "Erreur pendant l'appel du microservice CANDIDAT"
            );
        }
    }

    private JobResponse getJob(Long jobId) {
        try {
            return jobClient.findById(jobId);
        } catch (FeignException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "Job avec l'id " + jobId + " introuvable"
            );
        } catch (FeignException.ServiceUnavailable exception) {
            throw exception;
        } catch (FeignException exception) {
            throw new RemoteServiceException(
                    "Erreur pendant l'appel du microservice JOB"
            );
        }
    }

    private void verifyJobAvailable(JobResponse job) {
        if (!Boolean.TRUE.equals(job.available())) {
            throw new BusinessConflictException(
                    "Le job avec l'id " + job.id()
                            + " n'est pas disponible"
            );
        }
    }

    private void verifyNoDuplicate(
            Long candidateId,
            Long jobId,
            Long excludedId
    ) {
        boolean duplicate;

        if (excludedId == null) {
            duplicate = candidatureRepository
                    .existsByCandidateIdAndJobId(
                            candidateId,
                            jobId
                    );
        } else {
            duplicate = candidatureRepository
                    .existsByCandidateIdAndJobIdAndIdNot(
                            candidateId,
                            jobId,
                            excludedId
                    );
        }

        if (duplicate) {
            throw new BusinessConflictException(
                    "Ce candidat a déjà postulé à ce job"
            );
        }
    }

    private void verifyDate(LocalDate applicationDate) {
        if (applicationDate.isAfter(LocalDate.now())) {
            throw new BusinessConflictException(
                    "La date de candidature ne peut pas être dans le futur"
            );
        }
    }

    private CandidatureResponse toResponse(Candidature candidature) {
        Candidate candidate =
                getCandidate(candidature.getCandidateId());

        JobResponse job =
                getJob(candidature.getJobId());

        return new CandidatureResponse(
                candidature.getId(),
                candidature.getMotivation(),
                candidature.getApplicationDate(),
                candidate,
                job
        );
    }
}