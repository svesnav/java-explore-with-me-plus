package ru.practicum.ewm.comment;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.comment.dto.CommentDto;
import ru.practicum.ewm.user.UserMapper;

@UtilityClass
public class CommentMapper {

    public CommentDto toCommentDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .text(comment.getText())
                .eventId(comment.getEvent().getId())
                .author(UserMapper.toUserShortDto(comment.getAuthor()))
                .status(comment.getStatus().name())
                .created(comment.getCreated())
                .updated(comment.getUpdated())
                .build();
    }
}
