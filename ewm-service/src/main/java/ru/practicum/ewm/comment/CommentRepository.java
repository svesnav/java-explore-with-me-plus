package ru.practicum.ewm.comment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = {"event", "author"})
    Page<Comment> findAllByEventIdAndStatus(Long eventId, CommentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"event", "author"})
    Page<Comment> findAllByAuthorId(Long authorId, Pageable pageable);

    @EntityGraph(attributePaths = {"event", "author"})
    Optional<Comment> findByIdAndStatus(Long id, CommentStatus status);

    // пустой фильтр значит без фильтра
    @EntityGraph(attributePaths = {"event", "author"})
    @Query("""
            SELECT c FROM Comment c
            WHERE (:users IS NULL OR c.author.id IN :users)
              AND (:events IS NULL OR c.event.id IN :events)
              AND (:status IS NULL OR c.status = :status)
            """)
    Page<Comment> findForAdmin(@Param("users") List<Long> users,
                               @Param("events") List<Long> events,
                               @Param("status") CommentStatus status,
                               Pageable pageable);
}
