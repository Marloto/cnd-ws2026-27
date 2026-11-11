package de.thi.inf.cnd.rest.adapter.outgoing.jpa.comment;

import de.thi.inf.cnd.rest.application.ports.CommentRepository;
import de.thi.inf.cnd.rest.domain.model.Comment;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class JpaCommentRepositoryImpl implements CommentRepository {
    private final JpaCommentCrudRepository commentRepository;

    public JpaCommentRepositoryImpl(JpaCommentCrudRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Override
    public void save(Comment comment, UUID postId) {
        CommentEntity entity = new CommentEntity();
        entity.setId(comment.getId());
        entity.setPostId(postId);
        entity.setText(comment.getText());
        entity.setDate(comment.getDate());
        entity.setUserRef(comment.getUserRef());
        this.commentRepository.save(entity);
    }

    @Override
    public List<Comment> findByPostId(UUID postId) {
        List<Comment> comments = new ArrayList<>();
        for (CommentEntity entity : this.commentRepository.findByPostId(postId)) {
            comments.add(new Comment(
                    entity.getId(),
                    entity.getText(),
                    entity.getDate(),
                    entity.getUserRef()));
        }
        return comments;
    }

    @Override
    public void deleteByPostId(UUID postId) {
        this.commentRepository.deleteAll(this.commentRepository.findByPostId(postId));
    }
}
