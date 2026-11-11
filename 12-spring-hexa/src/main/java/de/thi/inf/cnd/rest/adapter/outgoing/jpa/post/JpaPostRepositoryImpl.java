package de.thi.inf.cnd.rest.adapter.outgoing.jpa.post;

import de.thi.inf.cnd.rest.application.ports.PostRespository;
import de.thi.inf.cnd.rest.domain.model.Post;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JpaPostRepositoryImpl implements PostRespository {
    private final JpaPostCrudRepository postRespository;

    public JpaPostRepositoryImpl(JpaPostCrudRepository postRespository) {
        this.postRespository = postRespository;
    }
    @Override
    public Post findById(UUID id) {
        Optional<PostEntity> byId = this.postRespository.findById(id);
        if(byId.isPresent()) {
            PostEntity entity = byId.get();

            Post post = new Post(entity.getId());
            post.setTitle(entity.getTitle());
            post.setContent(entity.getContent());
            post.setDate(entity.getDate());
            post.setUserRef(entity.getUserRef());
            return post;
        }
        return null;
    }

    @Override
    public void save(Post post) {
        PostEntity entity = new PostEntity();
        entity.setDate(post.getDate());
        entity.setContent(post.getContent());
        entity.setTitle(post.getTitle());
        entity.setId(post.getId());
        entity.setUserRef(post.getUserRef());
        this.postRespository.save(entity);
    }

    @Override
    public Iterable<Post> findAll() {
        List<Post> posts = new ArrayList<>();
        for (PostEntity entity : this.postRespository.findAll()) {
            Post post = new Post(entity.getId());
            post.setTitle(entity.getTitle());
            post.setContent(entity.getContent());
            post.setDate(entity.getDate());
            post.setUserRef(entity.getUserRef());
            posts.add(post);
        }
        // Wichtig: nicht die internen Strukturen nach außen geben,
        // hier PostEntity
        return posts;
    }

    @Override
    public void delete(UUID id) {
        this.postRespository.deleteById(id);
    }
}
