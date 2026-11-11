package de.thi.inf.cnd.rest.adapter.ingoing.rest.post;

import de.thi.inf.cnd.rest.adapter.ingoing.rest.comment.CommentResponse;
import de.thi.inf.cnd.rest.domain.PostService;
import de.thi.inf.cnd.rest.domain.model.Post;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController // Annotationen, dekorieren die Klasse mit Zusatzinformationen
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public Iterable<PostResponse> listPosts() {
        List<PostResponse> responses = new ArrayList<>();
        this.postService.findAll().forEach((el) ->
                responses.add(new PostResponse(
                        el.getId(),
                        el.getTitle(),
                        el.getContent(),
                        el.getDate())));
        return responses;
    }

    @GetMapping("/{id}")
    public PostDetailResponse getPostById(@PathVariable UUID id) {
        Post post = this.postService.findById(id);
        if (post != null) {
            List<CommentResponse> comments = new ArrayList<>();
            post.getComments().forEach((el) ->
                    comments.add(new CommentResponse(el.getId(), el.getText(), el.getDate())));
            return new PostDetailResponse(
                    post.getId(),
                    post.getTitle(),
                    post.getContent(),
                    post.getDate(),
                    comments
            );
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PostMapping
    public ResponseEntity addPost(@RequestBody CreatePostRequest post) {
        // validierung ggf. davor
        Post entry = this.postService.createNewPost(post.getTitle(), post.getContent());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entry.getId())
                .toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public PostResponse updatePost(@PathVariable UUID id, @RequestBody CreatePostRequest post) {
        Post entry = this.postService.updatePost(id, post.getTitle(), post.getContent());
        if (entry == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new PostResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getContent(),
                entry.getDate()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletePost(@PathVariable UUID id) {
        this.postService.deletePost(id);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }
}
