package de.thi.inf.cnd.rest.domain;

import de.thi.inf.cnd.rest.domain.model.Post;

import java.util.List;
import java.util.UUID;

// Use Cases der Domain, Anwendungsfälle für unsere Posts
public interface PostService {
    Iterable<Post> findAll();
    Post createNewPost(String title, String content);
    Post findById(UUID id);
    Post updatePost(UUID id, String title, String content);
    void deletePost(UUID id);
}
