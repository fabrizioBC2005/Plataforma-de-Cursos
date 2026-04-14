package com.plataforma.cursos.repository;

import com.plataforma.cursos.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findAllByOrderByCreatedAtDesc();
    List<Ticket> findByStatus(Ticket.TicketStatus status);
    List<Ticket> findByCreatedByIdOrderByCreatedAtDesc(Long userId);
}