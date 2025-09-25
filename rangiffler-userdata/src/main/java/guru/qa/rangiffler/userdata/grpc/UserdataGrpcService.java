package guru.qa.rangiffler.userdata.grpc;

import guru.qa.rangiffler.grpc.userdata.*;
import guru.qa.rangiffler.userdata.service.UserdataService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@RequiredArgsConstructor
@GrpcService
public class UserdataGrpcService extends UserdataServiceGrpc.UserdataServiceImplBase {

    private final UserdataService userdataService;

    @Override
    public void getUsers(UsersRequest request, StreamObserver<UsersResponse> responseObserver) {
        UsersResponse usersResponse = userdataService.getUsers(request);
        responseObserver.onNext(usersResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void getUserByUsername(UsernameRequest request, StreamObserver<User> responseObserver) {
        User userByUsername = userdataService.getUserByUsername(request);
        responseObserver.onNext(userByUsername);
        responseObserver.onCompleted();
    }

    @Override
    public void getUserIdByUsername(UsernameRequest request, StreamObserver<UserIdResponse> responseObserver) {
        UserIdResponse userIdResponse = userdataService.getUserIdByUsername(request);
        responseObserver.onNext(userIdResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void getUserById(UserByIdRequest request, StreamObserver<User> responseObserver) {
        User userResponse = userdataService.getUserById(request);
        responseObserver.onNext(userResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void getFriendsIds(UsernameRequest request, StreamObserver<FriendIdsResponse> responseObserver) {
        FriendIdsResponse idsResponse = userdataService.getFriendsIds(request);
        responseObserver.onNext(idsResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void updateUser(User request, StreamObserver<User> responseObserver) {
        User userResponse = userdataService.updateUser(request);
        responseObserver.onNext(userResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void updateFriendship(UpdateFriendshipRequest request, StreamObserver<User> responseObserver) {
        User userResponse = userdataService.updateFriendship(request);
        responseObserver.onNext(userResponse);
        responseObserver.onCompleted();
    }
}
