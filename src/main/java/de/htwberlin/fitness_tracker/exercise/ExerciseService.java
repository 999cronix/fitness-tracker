package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Regeln fuer Uebungen: wer was sehen, anlegen und loeschen darf. */
@Service
public class ExerciseService {

    /** So viele eigene Uebungen darf ein Nutzer hoechstens anlegen. Danach antwortet POST mit 429. */
    static final long MAX_CUSTOM_EXERCISES_PER_USER = 200;

    private final ExerciseRepository repository;

    private final ExerciseGoalRepository goals;

    public ExerciseService(ExerciseRepository repository, ExerciseGoalRepository goals) {
        this.repository = repository;
        this.goals = goals;
    }

    /** @return Standarduebungen und eigene Uebungen, alphabetisch */
    @Transactional(readOnly = true)
    public List<ExerciseResponse> listFor(AppUser user) {
        // Alle eigenen Bereiche auf einmal laden statt einzeln je Uebung
        Map<Long, GoalResponse> own = goals.findByUser(user).stream()
                .collect(Collectors.toMap(goal -> goal.getExercise().getId(), GoalResponse::from));
        return repository.findVisibleFor(user).stream()
                .map(e -> ExerciseResponse.from(e, own.getOrDefault(e.getId(), GoalResponse.DEFAULT)))
                .toList();
    }

    /**
     * Legt eine eigene Uebung an.
     *
     * @throws ResponseStatusException 409, wenn der Name schon vergeben ist; 429, wenn das Limit erreicht ist
     */
    @Transactional
    public ExerciseResponse create(AppUser user, ExerciseRequest request) {
        String name = request.name().strip();
        if (repository.countByOwner(user) >= MAX_CUSTOM_EXERCISES_PER_USER) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        if (repository.existsVisibleByName(user, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Eine Übung mit diesem Namen gibt es schon.");
        }
        try {
            Exercise saved = repository.saveAndFlush(new Exercise(name, request.category(), user));
            return ExerciseResponse.from(saved, GoalResponse.DEFAULT);
        } catch (DataIntegrityViolationException e) {
            // Zwei gleichzeitige Anfragen mit demselben Namen: Die Datenbank hat die zweite abgelehnt
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Eine Übung mit diesem Namen gibt es schon.");
        }
    }

    /**
     * Loescht eine eigene Uebung.
     *
     * @throws ResponseStatusException 404, wenn es sie nicht gibt oder sie einem anderen gehoert;
     *         403 bei einer Standarduebung; 409, wenn sie noch in einem Training oder Plan vorkommt
     */
    @Transactional
    public void delete(AppUser user, Long id) {
        Exercise exercise = repository.findById(id)
                .filter(e -> e.isVisibleFor(user))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (exercise.isStandard()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Standardübungen können nicht gelöscht werden.");
        }
        if (repository.isUsedInWorkouts(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Die Übung wird noch in Trainings verwendet.");
        }
        if (repository.isUsedInPlans(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Die Übung wird noch in einem Plan verwendet.");
        }
        try {
            repository.delete(exercise);
            // flush, damit ein Fremdschluessel-Fehler hier auftritt und nicht erst beim Commit
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            // Gleichzeitig wurde ein Training mit dieser Uebung gespeichert
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Die Übung wird noch in Trainings verwendet.");
        }
    }

    /**
     * Laedt die Uebungen zu den ids, die der Nutzer verwenden darf.
     *
     * @return Uebungen nach id; ids, die es nicht gibt oder die einem anderen gehoeren, fehlen in der Map
     */
    @Transactional(readOnly = true)
    public Map<Long, Exercise> findUsable(AppUser user, Collection<Long> ids) {
        return repository.findAllById(ids).stream()
                .filter(e -> e.isVisibleFor(user))
                .collect(Collectors.toMap(Exercise::getId, Function.identity()));
    }
}
