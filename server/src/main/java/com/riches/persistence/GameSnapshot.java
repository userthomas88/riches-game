package com.riches.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

/** One row per game: the full GameState serialized as JSON. */
@Entity
@Table(name = "game_snapshot")
public class GameSnapshot {

    @Id
    private String id;

    @Lob
    private String json;

    private Instant updatedAt;

    public GameSnapshot() {
    }

    public GameSnapshot(String id, String json, Instant updatedAt) {
        this.id = id;
        this.json = json;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
