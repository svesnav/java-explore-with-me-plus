package ru.practicum.ewm.comment;

import ru.practicum.ewm.comment.dto.CommentDto;
import ru.practicum.ewm.comment.dto.ModerateCommentRequest;
import ru.practicum.ewm.comment.dto.NewCommentDto;

import java.util.List;

public interface CommentService {

    CommentDto create(Long userId, Long eventId, NewCommentDto dto);

    CommentDto update(Long userId, Long commentId, NewCommentDto dto);

    void deleteByAuthor(Long userId, Long commentId);

    List<CommentDto> getUserComments(Long userId, int from, int size);

    List<CommentDto> getEventComments(Long eventId, int from, int size);

    CommentDto getPublished(Long commentId);

    List<CommentDto> getForAdmin(List<Long> users, List<Long> events, CommentStatus status, int from, int size);

    CommentDto moderate(Long commentId, ModerateCommentRequest request);

    void deleteByAdmin(Long commentId);
}
