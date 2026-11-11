package de.thi.inf.cnd.rest.application.ports;

import de.thi.inf.cnd.rest.domain.model.Post;

public interface PostEvent {
    void publish(Post post);
}
