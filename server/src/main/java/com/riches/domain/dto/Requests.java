package com.riches.domain.dto;

import com.riches.domain.enums.ActionType;
import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Element;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Request DTOs grouped in one file to keep the contract easy to scan. */
public final class Requests {

    private Requests() {
    }

    public static class CreateGameRequest {
        private Difficulty difficulty;

        public Difficulty getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(Difficulty difficulty) {
            this.difficulty = difficulty;
        }
    }

    public static class ActionRequest {

        /** Client-generated UUID; retries with the same id never double-charge. */
        @NotBlank
        @Size(max = 64)
        private String actionId;

        @NotNull
        private ActionType type;

        @NotBlank
        @Size(max = 8)
        private String continentCode;

        private Element element;

        public String getActionId() {
            return actionId;
        }

        public void setActionId(String actionId) {
            this.actionId = actionId;
        }

        public ActionType getType() {
            return type;
        }

        public void setType(ActionType type) {
            this.type = type;
        }

        public String getContinentCode() {
            return continentCode;
        }

        public void setContinentCode(String continentCode) {
            this.continentCode = continentCode;
        }

        public Element getElement() {
            return element;
        }

        public void setElement(Element element) {
            this.element = element;
        }
    }

    public static class EndTurnRequest {

        /** Optional idempotency key; a random one is generated when absent. */
        private String actionId;

        public String getActionId() {
            return actionId;
        }

        public void setActionId(String actionId) {
            this.actionId = actionId;
        }
    }
}
