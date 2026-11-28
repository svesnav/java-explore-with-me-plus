package ru.practicum.ewm.comment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// решение админа по комментарию
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModerateCommentRequest {

    @NotNull
    private Action action;

    public enum Action {
        PUBLISH,
        REJECT
    }
}
