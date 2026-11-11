package de.thi.inf.cnd.rest.application;

import de.thi.inf.cnd.rest.application.ports.CommentRepository;
import de.thi.inf.cnd.rest.application.ports.PostEvent;
import de.thi.inf.cnd.rest.application.ports.PostRespository;
import de.thi.inf.cnd.rest.domain.PostService;
import de.thi.inf.cnd.rest.domain.model.Post;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PostServiceImpl implements PostService {

    private final PostEvent events;
    private final PostRespository postRespository;
    private final CommentRepository commentRepository;

    public PostServiceImpl(PostEvent events, PostRespository postRespository, CommentRepository commentRepository) {
        this.events = events;
        this.postRespository = postRespository;
        this.commentRepository = commentRepository;
    }

    @Override
    public Iterable<Post> findAll() {
        return this.postRespository.findAll();
    }

    @Override
    public Post createNewPost(String title, String content) {
        // ggf. Post-Konstruktor mit Titel/Content, der den Rest selbst setzt
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setDate(LocalDateTime.now());
        this.postRespository.save(post);
        this.events.publish(post);
        return post;
    }

    @Override
    public Post findById(UUID id) {
        Post post = this.postRespository.findById(id);
        if (post != null) {
            post.setComments(this.commentRepository.findByPostId(id));
        }
        return post;
    }

    @Override
    public Post updatePost(UUID id, String title, String content) {
        Post post = this.postRespository.findById(id);
        if (post != null) {
            post.setTitle(title);
            post.setContent(content);
            post.setDate(LocalDateTime.now());
            this.postRespository.save(post);
        }
        return post;
    }

    @Override
    public void deletePost(UUID id) {
        this.commentRepository.deleteByPostId(id);
        this.postRespository.delete(id);
    }
}
