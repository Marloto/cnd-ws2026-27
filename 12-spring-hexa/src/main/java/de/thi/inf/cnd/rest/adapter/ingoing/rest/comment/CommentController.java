package de.thi.inf.cnd.rest.adapter.ingoing.rest.comment;

import de.thi.inf.cnd.rest.domain.CommentService;
import de.thi.inf.cnd.rest.domain.model.Comment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public Iterable<CommentResponse> getAll(@PathVariable UUID postId) {
        List<Comment> comments = this.commentService.findByPostId(postId);
        if (comments == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        List<CommentResponse> responses = new ArrayList<>();
        comments.forEach((el) ->
                responses.add(new CommentResponse(el.getId(), el.getText(), el.getDate())));
        return responses;
    }

    @PostMapping
    public CommentResponse createComment(@PathVariable UUID postId, @RequestBody CreateCommentRequest comment) {
        Comment entry = this.commentService.addComment(postId, comment.getText());
        if (entry == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new CommentResponse(entry.getId(), entry.getText(), entry.getDate());
    }
}
