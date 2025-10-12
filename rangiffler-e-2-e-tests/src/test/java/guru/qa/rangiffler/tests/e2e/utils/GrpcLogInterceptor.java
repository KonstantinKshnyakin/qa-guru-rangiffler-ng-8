package guru.qa.rangiffler.tests.e2e.utils;

import com.google.protobuf.ByteString;
import com.google.protobuf.Descriptors;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.util.JsonFormat;
import io.grpc.*;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class GrpcLogInterceptor implements ClientInterceptor {

    private static final JsonFormat.Printer JSON_PRINTER = JsonFormat.printer();
    public static final ByteString MASK_BYTES_FOR_LOG = ByteString.copyFromUtf8("[BYTES REMOVED FOR LOG]");

    @Override
    public <T, A> ClientCall<T, A> interceptCall(
        MethodDescriptor<T, A> method,
        CallOptions callOptions,
        Channel next
    ) {
        return new ForwardingClientCall.SimpleForwardingClientCall<>(next.newCall(method, callOptions.withoutWaitForReady())) {

            private final String fullMethodName = method.getFullMethodName();

            @Override
            public void sendMessage(T message) {
                logMessage(fullMethodName + " Request body", message);
                super.sendMessage(message);
            }

            @Override
            public void start(Listener<A> responseListener, Metadata headers) {
                final Listener<A> listener = new ForwardingClientCallListener<A>() {
                    @Override
                    protected Listener<A> delegate() {
                        return responseListener;
                    }

                    @Override
                    public void onMessage(A message) {
                        logMessage(fullMethodName + " Response body", message);
                        super.onMessage(message);
                    }

                    @Override
                    public void onClose(io.grpc.Status status, Metadata trailers) {
                        log.info("\n---- gRPC Response ----\nStatus: {}\nResponse headers: {}\n", status, trailers);
                        super.onClose(status, trailers);
                    }
                };
                super.start(listener, headers);
            }
        };
    }

    private void logMessage(String prefix, Object message) {
        if (message instanceof Message grpcMessage) {
            try {
                Message messageIgnoreBytes = maskBytesRecursively(grpcMessage);
                log.info("{}:\n{}", prefix, JSON_PRINTER.print(messageIgnoreBytes));
            } catch (InvalidProtocolBufferException e) {
                log.warn("{} (failed to parse as JSON): {}", prefix, message, e);
            }
        } else {
            log.warn("{} (not a protobuf message): {}", prefix, message.toString());
        }
    }

    public static Message maskBytesRecursively(Message msg) {
        Message.Builder builder = msg.toBuilder();

        for (Descriptors.FieldDescriptor field : msg.getDescriptorForType().getFields()) {
            Object value = msg.getField(field);

            switch (field.getType()) {
                case BYTES:
                    if (field.isRepeated()) {
                        List<?> list = (List<?>) value;
                        List<ByteString> maskedList = new ArrayList<>();
                        for (Object elem : list) {
                            maskedList.add(MASK_BYTES_FOR_LOG);
                        }
                        builder.setField(field, maskedList);
                    } else if (msg.hasField(field)) {
                        builder.setField(field, MASK_BYTES_FOR_LOG);
                    }
                    break;

                case MESSAGE:
                    if (field.isRepeated()) {
                        List<?> list = (List<?>) value;
                        List<Message> maskedList = new ArrayList<>();
                        for (Object elem : list) {
                            maskedList.add(maskBytesRecursively((Message) elem));
                        }
                        builder.setField(field, maskedList);
                    } else if (msg.hasField(field)) {
                        builder.setField(field, maskBytesRecursively((Message) value));
                    }
                    break;

                default:
                    break;
            }
        }
        return builder.build();
    }
}
