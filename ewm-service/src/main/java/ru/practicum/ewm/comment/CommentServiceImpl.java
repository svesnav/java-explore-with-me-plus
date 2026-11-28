package ru.practicum.ewm.comment;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.comment.dto.CommentDto;
import ru.practicum.ewm.comment.dto.ModerateCommentRequest;
import ru.practicum.ewm.comment.dto.NewCommentDto;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.event.model.EventState;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.user.User;
import ru.practicum.ewm.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CommentDto create(Long userId, Long eventId, NewCommentDto dto) {
        User author = findUserOrThrow(userId);
        Event event = findEventOrThrow(eventId);

        if (event.getState() != EventState.PUBLISHED) {
            throw new ConflictException("Event with id=" + eventId + " is not published");
        }

        Comment comment = Comment.builder()
                .text(dto.getText())
                .event(event)
                .author(author)
                .status(CommentStatus.PENDING)
                .created(LocalDateTime.now())
                .build();
        return CommentMapper.toCommentDto(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public CommentDto update(Long userId, Long commentId, NewCommentDto dto) {
        findUserOrThrow(userId);
        Comment comment = findCommentOrThrow(commentId);
        checkAuthor(comment, userId);

        // после правки снова на проверку
        comment.setText(dto.getText());
        comment.setStatus(CommentStatus.PENDING);
        comment.setUpdated(LocalDateTime.now());
        return CommentMapper.toCommentDto(comment);
    }

    @Override
    @Transactional
    public void deleteByAuthor(Long userId, Long commentId) {
        findUserOrThrow(userId);
        Comment comment = findCommentOrThrow(commentId);
        checkAuthor(comment, userId);
        commentRepository.delete(comment);
    }

    @Override
    public List<CommentDto> getUserComments(Long userId, int from, int size) {
        findUserOrThrow(userId);
        return commentRepository.findAllByAuthorId(userId, makePage(from, size)).stream()
                .map(CommentMapper::toCommentDto)
                .toList();
    }

    @Override
    public List<CommentDto> getEventComments(Long eventId, int from, int size) {
        Event event = findEventOrThrow(eventId);

        // у неопубликованного события комментариев не видно
        if (event.getState() != EventState.PUBLISHED) {
            throw new NotFoundException("Event with id=" + eventId + " was not found");
        }

        return commentRepository.findAllByEventIdAndStatus(eventId, CommentStatus.PUBLISHED, makePage(from, size))
                .stream()
                .map(CommentMapper::toCommentDto)
                .toList();
    }

    @Override
    public CommentDto getPublished(Long commentId) {
        Comment comment = commentRepository.findByIdAndStatus(commentId, CommentStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Comment with id=" + commentId + " was not found"));
        return CommentMapper.toCommentDto(comment);
    }

    @Override
    public List<CommentDto> getForAdmin(List<Long> users, List<Long> events, CommentStatus status,
                                        int from, int size) {
        return commentRepository.findForAdmin(users, events, status, makePage(from, size)).stream()
                .map(CommentMapper::toCommentDto)
                .toList();
    }

    @Override
    @Transactional
    public CommentDto moderate(Long commentId, ModerateCommentRequest request) {
        Comment comment = findCommentOrThrow(commentId);

        // решать можно только по тем, что ждут проверки
        if (comment.getStatus() != CommentStatus.PENDING) {
            throw new ConflictException("Comment with id=" + commentId + " is not pending");
        }

        if (request.getAction() == ModerateCommentRequest.Action.PUBLISH) {
            comment.setStatus(CommentStatus.PUBLISHED);
        } else {
            comment.setStatus(CommentStatus.REJECTED);
        }
        return CommentMapper.toCommentDto(comment);
    }

    @Override
    @Transactional
    public void deleteByAdmin(Long commentId) {
        Comment comment = findCommentOrThrow(commentId);
        commentRepository.delete(comment);
    }

    private Pageable makePage(int from, int size) {
        // from это сколько пропустить
        return PageRequest.of(from / size, size, Sort.by("id"));
    }

    private void checkAuthor(Comment comment, Long userId) {
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ConflictException("User with id=" + userId + " is not the author of comment");
        }
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id=" + userId + " was not found"));
    }

    private Event findEventOrThrow(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event with id=" + eventId + " was not found"));
    }

    private Comment findCommentOrThrow(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment with id=" + commentId + " was not found"));
    }
}
