package de.thi.inf.cnd.rest;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data // <- Lombok erzeugt alle Getter einfach mit
@AllArgsConstructor
public class Post {
    @Id
    @Setter(AccessLevel.NONE)
    private UUID id;
    private String title;
    private String content;
    private LocalDateTime date;
    private String userRef;

    public Post() {
        this.id = UUID.randomUUID();
    }

    // comment
}
