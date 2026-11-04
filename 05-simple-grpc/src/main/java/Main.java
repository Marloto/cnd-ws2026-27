import com.google.protobuf.InvalidProtocolBufferException;
import de.thi.inf.cnd.simplegrpc.HelloResponse;

public class Main {
    public static void main(String[] args) throws InvalidProtocolBufferException {
        // Builder-Pattern: Objekt zur Erzeugung des eigentlichen Objektes
        HelloResponse response = HelloResponse.newBuilder()
                .setGreeting("Hello")
                // ... jeden weiteren setter
                .build();

        // Serialisierung / Encoding
        byte[] byteArray = response.toByteArray();

        // Deserialisierung / Decode
        HelloResponse newResp = HelloResponse.parseFrom(byteArray);
        System.out.println(newResp.getGreeting());
    }
}
