import de.thi.inf.cnd.simplegrpc.HelloRequest;
import de.thi.inf.cnd.simplegrpc.HelloResponse;
import de.thi.inf.cnd.simplegrpc.HelloServiceGrpc;
import io.grpc.stub.StreamObserver;

public class HelloServiceImpl extends HelloServiceGrpc.HelloServiceImplBase {
    public void hello(HelloRequest request, StreamObserver<HelloResponse> responseObserver) {
        String firstName = request.getFirstName();
        String lastName = request.getLastName();

        String greeting = "Hello " + firstName + " " + lastName;

        HelloResponse response = HelloResponse.newBuilder()
                .setGreeting(greeting)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
