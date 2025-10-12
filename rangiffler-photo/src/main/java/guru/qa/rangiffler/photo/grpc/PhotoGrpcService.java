package guru.qa.rangiffler.photo.grpc;

import com.google.protobuf.BoolValue;
import guru.qa.rangiffler.grpc.photo.*;
import guru.qa.rangiffler.photo.data.PhotoEntity;
import guru.qa.rangiffler.photo.mapper.PhotoMapper;
import guru.qa.rangiffler.photo.service.PhotoService;
import guru.qa.rangiffler.photo.service.StatisticService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.Page;

@RequiredArgsConstructor
@GrpcService
public class PhotoGrpcService extends PhotoServiceGrpc.PhotoServiceImplBase {

    private final PhotoService photoService;
    private final StatisticService statisticService;

    @Override
    public void getPhotos(PhotoRequest request, StreamObserver<PhotoResponse> responseObserver) {
        Page<PhotoEntity> photos = photoService.getPhotos(request);
        PhotoResponse photoResponse = PhotoResponse.newBuilder()
            .addAllPhotos(photos.map(PhotoMapper::toMessage).toList())
            .setHasNext(photos.hasNext())
            .build();
        responseObserver.onNext(photoResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void createPhoto(CreatePhotoRequest request, StreamObserver<Photo> responseObserver) {
        PhotoEntity photoEntity = photoService.createPhoto(request);
        Photo photoResponse = PhotoMapper.toMessage(photoEntity);
        responseObserver.onNext(photoResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void updatePhoto(UpdatePhotoRequest request, StreamObserver<Photo> responseObserver) {
        PhotoEntity photoEntity = photoService.updatePhoto(request);
        Photo photoResponse = PhotoMapper.toMessage(photoEntity);
        responseObserver.onNext(photoResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void likePhoto(LikePhotoRequest request, StreamObserver<Photo> responseObserver) {
        PhotoEntity photoEntity = photoService.likePhoto(request);
        Photo photoResponse = PhotoMapper.toMessage(photoEntity);
        responseObserver.onNext(photoResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void deletePhoto(DeletePhotoRequest request, StreamObserver<BoolValue> responseObserver) {
        photoService.deletePhoto(request);
        responseObserver.onNext(BoolValue.of(true));
        responseObserver.onCompleted();
    }

    @Override
    public void getStatistic(StatisticRequest request, StreamObserver<StatisticResponse> responseObserver) {
        StatisticResponse statisticResponse = statisticService.getStatistic(request);
        responseObserver.onNext(statisticResponse);
        responseObserver.onCompleted();
    }
}
