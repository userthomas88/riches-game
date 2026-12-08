package com.riches.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riches.domain.GameState;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/** JSON-blob persistence so the engine never depends on JPA annotations. */
@Service
public class SnapshotStore {

    private final GameSnapshotRepository repository;
    private final ObjectMapper objectMapper;

    public SnapshotStore(GameSnapshotRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public GameState save(GameState state) {
        try {
            String json = objectMapper.writeValueAsString(state);
            repository.save(new GameSnapshot(state.getId(), json, Instant.now()));
            return state;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to persist game snapshot", e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<GameState> load(String id) {
        return repository.findById(id).map(snapshot -> {
            try {
                return objectMapper.readValue(snapshot.getJson(), GameState.class);
            } catch (Exception e) {
                throw new IllegalStateException("Failed to read game snapshot", e);
            }
        });
    }
}
