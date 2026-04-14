package com.plataforma.cursos.controller;

import com.plataforma.cursos.entity.Ticket;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.repository.TicketRepository;
import com.plataforma.cursos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    private User getUser(UserDetails ud) {
        return userRepository.findByEmail(ud.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<Map<String, Object>>> getAllTickets() {
        return ResponseEntity.ok(
            ticketRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toMap).collect(Collectors.toList())
        );
    }

    @PostMapping("/tickets")
    public ResponseEntity<Map<String, Object>> createTicket(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails ud) {
        User user = getUser(ud);
        Ticket ticket = Ticket.builder()
            .title(body.get("title"))
            .description(body.get("description"))
            .status(Ticket.TicketStatus.OPEN)
            .priority(Ticket.TicketPriority.valueOf(
                body.getOrDefault("priority", "MEDIUM")))
            .createdBy(user)
            .build();
        return ResponseEntity.ok(toMap(ticketRepository.save(ticket)));
    }

    @PutMapping("/tickets/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket", id));
        ticket.setStatus(Ticket.TicketStatus.valueOf(body.get("status")));
        ticket.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(toMap(ticketRepository.save(ticket)));
    }

    @PutMapping("/tickets/{id}/respond")
    public ResponseEntity<Map<String, Object>> respond(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails ud) {
        User user = getUser(ud);
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket", id));
        ticket.setResponse(body.get("response"));
        ticket.setStatus(Ticket.TicketStatus.IN_PROGRESS);
        ticket.setResolvedBy(user);
        ticket.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(toMap(ticketRepository.save(ticket)));
    }

    @DeleteMapping("/tickets/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        ticketRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toMap(Ticket t) {
        return Map.ofEntries(
            Map.entry("id", t.getId()),
            Map.entry("title", t.getTitle()),
            Map.entry("description", t.getDescription() != null ? t.getDescription() : ""),
            Map.entry("status", t.getStatus().name()),
            Map.entry("priority", t.getPriority() != null ? t.getPriority().name() : "MEDIUM"),
            Map.entry("response", t.getResponse() != null ? t.getResponse() : ""),
            Map.entry("createdBy", t.getCreatedBy() != null ?
                t.getCreatedBy().getFirstName() + " " + t.getCreatedBy().getLastName() : ""),
            Map.entry("resolvedBy", t.getResolvedBy() != null ?
                t.getResolvedBy().getFirstName() + " " + t.getResolvedBy().getLastName() : ""),
            Map.entry("createdAt", t.getCreatedAt() != null ? t.getCreatedAt().toString() : ""),
            Map.entry("updatedAt", t.getUpdatedAt() != null ? t.getUpdatedAt().toString() : "")
        );
    }
}