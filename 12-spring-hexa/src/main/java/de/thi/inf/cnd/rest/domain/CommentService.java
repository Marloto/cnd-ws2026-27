package de.thi.inf.cnd.rest.domain;

import de.thi.inf.cnd.rest.domain.model.Comment;

import java.util.List;
import java.util.UUID;

public interface CommentService {
    // beide liefern null, falls der Post nicht existiert
    Comment addComment(UUID postId, String text);
    List<Comment> findByPostId(UUID postId);
}
