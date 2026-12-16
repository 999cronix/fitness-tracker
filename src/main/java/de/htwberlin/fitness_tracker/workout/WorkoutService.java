package de.htwberlin.fitness_tracker.workout;

import de.htwberlin.fitness_tracker.exercise.Exercise;
import de.htwberlin.fitness_tracker.exercise.ExerciseService;
import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Regeln fuer Trainingseinheiten. Jeder Nutzer sieht und aendert nur seine eigenen Einheiten;
 * fremde Einheiten verhalten sich wie nicht vorhandene (404), damit die API nicht verraet, welche ids es gibt.
 */
@Service
public class WorkoutService {

    /** So viele Einheiten liefert GET /workouts hoechstens auf einmal (die neuesten). */
    static final int MAX_WORKOUTS_PER_RESPONSE = 500;

    /** So viele Einheiten darf ein Nutzer insgesamt speichern. Danach antwortet POST mit 429. */
    static final long MAX_WORKOUTS_PER_USER = 10_000;

    /**
     * So viele Einheiten speichert die Datenbank insgesamt, ueber alle Nutzer. Mit hoechstens 50 Saetzen pro Einheit
     * bleibt das weit unter dem 1 GB der kostenlosen Datenbank auf Render. Danach antwortet POST fuer alle mit 429.
     */
    static final long MAX_WORKOUTS_TOTAL = 20_000;

    private final WorkoutRepository repository;
    private final ExerciseService exerciseService;

    public WorkoutService(WorkoutRepository repository, ExerciseService exerciseService) {
        this.repository = repository;
        this.exerciseService = exerciseService;
    }

    /** @return die neuesten Einheiten des Nutzers: nach Datum absteigend, bei gleichem Datum die zuletzt angelegte zuerst */
    @Transactional(readOnly = true)
    public List<WorkoutResponse> listFor(AppUser user) {
        PageRequest newestFirst = PageRequest.of(
                0, MAX_WORKOUTS_PER_RESPONSE, Sort.by(Sort.Direction.DESC, "date", "id"));
        return repository.findByUser(user, newestFirst).stream().map(WorkoutResponse::from).toList();
    }

    /** @throws ResponseStatusException 400 bei unbekannter Uebung, 429 wenn das Limit erreicht ist */
    @Transactional
    public WorkoutResponse create(AppUser user, WorkoutRequest request) {
        if (repository.countByUser(user) >= MAX_WORKOUTS_PER_USER || repository.count() >= MAX_WORKOUTS_TOTAL) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        Workout workout = new Workout(user, request.date(), normalizeNote(request.note()));
        workout.replaceSets(buildSets(user, request.sets()));
        return WorkoutResponse.from(repository.save(workout));
    }

    /** @throws ResponseStatusException 404 wenn die Einheit nicht dem Nutzer gehoert, 400 bei unbekannter Uebung */
    @Transactional
    public WorkoutResponse update(AppUser user, Long id, WorkoutRequest request) {
        Workout workout = findOwn(user, id);
        workout.changeDetails(request.date(), normalizeNote(request.note()));
        workout.replaceSets(buildSets(user, request.sets()));
        // flush, damit die neuen Saetze ihre ids bekommen, bevor die Antwort gebaut wird
        return WorkoutResponse.from(repository.saveAndFlush(workout));
    }

    /** @throws ResponseStatusException 404 wenn die Einheit nicht dem Nutzer gehoert */
    @Transactional
    public void delete(AppUser user, Long id) {
        repository.delete(findOwn(user, id));
    }

    private Workout findOwn(AppUser user, Long id) {
        return repository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    /** Baut die Saetze in der Reihenfolge der Anfrage; setNumber beginnt bei 1. */
    private List<WorkoutSet> buildSets(AppUser user, List<WorkoutSetRequest> requests) {
        List<Long> exerciseIds = requests.stream().map(WorkoutSetRequest::exerciseId).distinct().toList();
        Map<Long, Exercise> exercises = exerciseService.findUsable(user, exerciseIds);

        List<WorkoutSet> sets = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            WorkoutSetRequest set = requests.get(i);
            Exercise exercise = exercises.get(set.exerciseId());
            if (exercise == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unbekannte Übung: " + set.exerciseId());
            }
            sets.add(new WorkoutSet(exercise, i + 1, set.weightKg(), set.reps(),
                    Boolean.TRUE.equals(set.warmup())));
        }
        return sets;
    }

    /** Leere Notizen werden als null gespeichert, Leerzeichen am Rand entfernt. */
    private static String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }
        return note.strip();
    }
}
