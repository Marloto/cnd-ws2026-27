package de.thi.inf.cnd.rest.application;

import de.thi.inf.cnd.rest.application.ports.CommentRepository;
import de.thi.inf.cnd.rest.application.ports.PostRespository;
import de.thi.inf.cnd.rest.domain.CommentService;
import de.thi.inf.cnd.rest.domain.model.Comment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRespository postRespository;

    public CommentServiceImpl(CommentRepository commentRepository, PostRespository postRespository) {
        this.commentRepository = commentRepository;
        this.postRespository = postRespository;
    }

    @Override
    public Comment addComment(UUID postId, String text) {
        if (this.postRespository.findById(postId) == null) {
            return null;
        }
        Comment comment = new Comment();
        comment.setText(text);
        comment.setDate(LocalDateTime.now());
        this.commentRepository.save(comment, postId);
        return comment;
    }

    @Override
    public List<Comment> findByPostId(UUID postId) {
        if (this.postRespository.findById(postId) == null) {
            return null;
        }
        return this.commentRepository.findByPostId(postId);
    }
}
