package guru.qa.rangiffler.userdata.config;


import guru.qa.rangiffler.userdata.exception.FriendshipNotFoundException;
import guru.qa.rangiffler.userdata.exception.FriendshipRequestNotFoundException;
import guru.qa.rangiffler.userdata.exception.UserNotFoundException;
import io.grpc.Status;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@Slf4j
@GrpcAdvice
public class GrpcErrorHandler {

    @GrpcExceptionHandler(Exception.class)
    public Status handleException(Exception e) {
        if (e instanceof FriendshipNotFoundException) {
            return buildStatus(Status.NOT_FOUND, "Friendship not found", e, false);
        }
        if (e instanceof FriendshipRequestNotFoundException) {
            return buildStatus(Status.NOT_FOUND, "Friendship request not found", e, false);
        }
        if (e instanceof UserNotFoundException) {
            return buildStatus(Status.NOT_FOUND, "User not found", e, false);
        }
        if (e instanceof IllegalArgumentException) {
            return buildStatus(Status.INVALID_ARGUMENT, "Invalid argument", e, true);
        }
        return buildStatus(Status.INTERNAL, "Unexpected error occurred", e, true);
    }

    private Status buildStatus(Status status, String baseMessage, Exception e, boolean logAsError) {
        if (logAsError) {
            log.error("{}: {}", baseMessage, e.getMessage(), e);
        } else {
            log.warn("{}: {}", baseMessage, e.getMessage());
        }
        return status.withDescription(baseMessage + ": " + e.getMessage()).withCause(e);
    }
}
