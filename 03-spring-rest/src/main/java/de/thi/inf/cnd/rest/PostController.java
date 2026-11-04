package de.thi.inf.cnd.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostRepository postRepository;


    // PostRepository wird nicht von uns erzeugt, dies wird von Spring Boot instanziiert
    // -> ebenso die Implementierung der Schnittstelle wird durch Spring Boot bereitgestellt
    // -> wir erhalten eine Instanz
    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // Auflisten: GET /api/posts
    @GetMapping
    public Iterable<Post> listPosts() {
        Iterable<Post> all = this.postRepository.findAll();
        return all;
    }

    // Einzeln: GET /api/posts/<id>
    // 404 wenn nicht existiert
    @GetMapping("/{id}")
    public Post getPost(@PathVariable UUID id) {
        Optional<Post> post = this.postRepository.findById(id);
        if(!post.isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return post.get();
    }

    // Hinzufügen: POST /api/posts
    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody Post data) {
        // Im Konstruktor wird eine ID erzeugt
        Post post = new Post();
        post.setTitle(data.getTitle());
        post.setContent(data.getContent());
        post.setDate(LocalDateTime.now());
        this.postRepository.save(post);
        // Location in HTTP-Header
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(post.getId())
                .toUri();

        return ResponseEntity.created(location).build();
    }

    // Löschen
    // -> delete

    // Aktualisieren
    // -> findById && save
}
