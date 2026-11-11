package de.thi.inf.cnd.rest.adapter.ingoing.grpc.statistic;

import de.thi.inf.cnd.hexa.grpc.CountCommentsRequest;
import de.thi.inf.cnd.hexa.grpc.CountCommentsResponse;
import de.thi.inf.cnd.hexa.grpc.ListPostIdsRequest;
import de.thi.inf.cnd.hexa.grpc.ListPostIdsResponse;
import de.thi.inf.cnd.hexa.grpc.StatisticServiceGrpc.StatisticServiceImplBase;
import de.thi.inf.cnd.rest.domain.PostService;
import de.thi.inf.cnd.rest.domain.model.Post;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;
import java.util.UUID;

@GrpcService
public class StatisticController extends StatisticServiceImplBase {
    private final PostService postService;

    public StatisticController(PostService postService) {
        this.postService = postService;
    }

    @Override
    public void countComments(CountCommentsRequest request, StreamObserver<CountCommentsResponse> responseObserver) {
        // Suchen des Posts nach ID, Commentare zählen, Resp erzeugen
        Post post = this.postService.findById(UUID.fromString(request.getPostId()));

        CountCommentsResponse.Builder responseBuilder = CountCommentsResponse.newBuilder();
        if (post != null) {
            int size = post.getComments().size();
            responseBuilder.setCount(size);
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void listPostIds(ListPostIdsRequest request, StreamObserver<ListPostIdsResponse> responseObserver) {
        Iterable<Post> all = this.postService.findAll();
        ListPostIdsResponse.Builder resp = ListPostIdsResponse.newBuilder();
        for(Post post : all) {
            resp.addPostId(post.getId().toString());
        }

        responseObserver.onNext(resp.build());
        responseObserver.onCompleted();
    }
}