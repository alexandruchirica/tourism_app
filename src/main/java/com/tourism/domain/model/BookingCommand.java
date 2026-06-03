package com.tourism.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking_commands")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingCommand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "command_type", nullable = false, length = 20)
    private String commandType; // BOOK, CANCEL

    @Column(name = "command_data", nullable = false, columnDefinition = "TEXT")
    private String commandData; // JSON snapshot for undo

    @Column(name = "executed_at", nullable = false, updatable = false)
    private LocalDateTime executedAt;

    @Column(name = "undone_at")
    private LocalDateTime undoneAt;

    @PrePersist
    protected void onCreate() {
        executedAt = LocalDateTime.now();
    }

    public boolean isUndone() {
        return undoneAt != null;
    }
}
