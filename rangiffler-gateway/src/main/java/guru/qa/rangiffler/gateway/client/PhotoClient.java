package guru.qa.rangiffler.gateway.client;

import com.google.protobuf.ByteString;
import guru.qa.rangiffler.gateway.mapper.PhotoMapper;
import guru.qa.rangiffler.gateway.model.GqlCountry;
import guru.qa.rangiffler.gateway.model.GqlPhoto;
import guru.qa.rangiffler.gateway.model.GqlStat;
import guru.qa.rangiffler.gateway.model.PhotoInput;
import guru.qa.rangiffler.grpc.photo.*;
import guru.qa.rangiffler.grpc.photo.PhotoServiceGrpc.PhotoServiceBlockingStub;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Component
public class PhotoClient {

    @GrpcClient("grpcPhotoClient")
    private PhotoServiceBlockingStub photoServiceStub;

    private final UsersClient usersClient;
    private final CountryClient countryClient;

    public Slice<GqlPhoto> getPhotos(String userName, int page, int size, boolean withFriends) {
        List<String> userIds = new ArrayList<>();
        userIds.add(usersClient.getUserIdByName(userName));

        if (withFriends) {
            userIds.addAll(usersClient.getUserFriendsIds(userName));
        }

        PhotoResponse response = photoServiceStub.getPhotos(
            PhotoRequest.newBuilder()
                .addAllUserIds(userIds)
                .setPage(page)
                .setSize(size)
                .build()
        );

        List<GqlPhoto> photos = response.getPhotosList()
            .stream()
            .map(PhotoMapper::fromGrpcMessage)
            .toList();

        // Если фотографии есть, возвращаем их в Slice, иначе null
        return !photos.isEmpty()
            ? new SliceImpl<>(photos, PageRequest.of(page, size), response.getHasNext())
            : null;
    }

    public GqlPhoto photo(String userName, PhotoInput photo) {
        if (photo.id() == null) {
            return createPhoto(userName, photo);
        }
        if (photo.like() != null) {
            return likePhoto(photo);
        }
        return updatePhoto(userName, photo);
    }

    public GqlPhoto createPhoto(String userName, PhotoInput photo) {
        String userId = usersClient.getUserIdByName(userName);

        CreatePhotoRequest request = CreatePhotoRequest.newBuilder()
            .setUserId(userId)
            .setSrc(ByteString.copyFrom(photo.src() != null ? photo.src().getBytes(StandardCharsets.UTF_8) : new byte[]{}))
            .setCountryCode(photo.country().code())
            .setDescription(photo.description())
            .build();

        Photo response = photoServiceStub.createPhoto(request);
        return PhotoMapper.fromGrpcMessage(response);
    }

    public GqlPhoto updatePhoto(String userName, PhotoInput photo) {
        String userId = usersClient.getUserIdByName(userName);

        UpdatePhotoRequest request = UpdatePhotoRequest.newBuilder()
            .setId(photo.id())
            .setUserId(userId)
            .setSrc(ByteString.copyFrom(photo.src() != null ? photo.src().getBytes(StandardCharsets.UTF_8) : new byte[]{}))
            .setCountryCode(photo.country().code())
            .setDescription(photo.description())
            .build();

        Photo response = photoServiceStub.updatePhoto(request);
        return PhotoMapper.fromGrpcMessage(response);
    }

    public GqlPhoto likePhoto(PhotoInput photo) {
        LikePhotoRequest request = LikePhotoRequest.newBuilder()
            .setPhotoId(photo.id())
            .setUserId(photo.like().user())
            .build();

        Photo response = photoServiceStub.likePhoto(request);
        return PhotoMapper.fromGrpcMessage(response);
    }

    public boolean deletePhoto(String userName, String photoId) {
        String userId = usersClient.getUserIdByName(userName);
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setPhotoId(photoId)
            .setUserId(userId)
            .build();

        return photoServiceStub.deletePhoto(request).getValue();
    }

    public List<GqlStat> getStatistic(String userName, boolean withFriends) {
        List<String> userIds = new ArrayList<>();
        userIds.add(usersClient.getUserIdByName(userName));

        if (withFriends) {
            userIds.addAll(usersClient.getUserFriendsIds(userName));
        }
        StatisticResponse response = photoServiceStub.getStatistic(
            StatisticRequest.newBuilder().addAllUserIds(userIds).build()
        );

        return response.getStatisticList().stream()
            .map(s -> new GqlStat(s.getCount(), new GqlCountry(s.getCountryCode(), null, null)))
            .toList();
    }
}
