package com.FinServe.caseManagement.repository;

import com.FinServe.caseManagement.entity.TicketComment;
import com.FinServe.caseManagement.enums.CommentVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {
    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
    List<TicketComment> findByTicketIdAndVisibilityOrderByCreatedAtAsc(Long ticketId, CommentVisibility visibility);
}
