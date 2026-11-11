package de.thi.inf.cnd.rest.application.ports;

import de.thi.inf.cnd.rest.domain.model.Post;

import java.util.UUID;

public interface PostRespository {
    Post findById(UUID id);
    void save(Post post);
    Iterable<Post> findAll();
    void delete(UUID id);
}
