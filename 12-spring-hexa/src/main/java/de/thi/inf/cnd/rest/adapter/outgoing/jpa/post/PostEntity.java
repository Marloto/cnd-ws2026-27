package de.thi.inf.cnd.rest.adapter.outgoing.jpa.post;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostEntity {
    @Id
    private UUID id;
    private String title;
    private String content;
    private LocalDateTime date;
    private String userRef;
}
