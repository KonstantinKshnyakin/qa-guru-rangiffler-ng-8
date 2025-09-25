package guru.qa.rangiffler.tests.e2e.test.grpc.country;


import guru.qa.rangiffler.grpc.country.CountryServiceGrpc;
import guru.qa.rangiffler.grpc.country.CountryServiceGrpc.CountryServiceBlockingStub;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.GrpcTest;
import guru.qa.rangiffler.tests.e2e.utils.GrpcLogInterceptor;
import io.grpc.Channel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.qameta.allure.grpc.AllureGrpc;
import org.junit.jupiter.api.function.Executable;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;
import static org.junit.jupiter.api.Assertions.*;

@GrpcTest
public abstract class CountryTestBase {

    private static final Channel channel = ManagedChannelBuilder
        .forAddress(CFG.countryHost(), CFG.countryPort())
        .intercept(new GrpcLogInterceptor())
        .intercept(new AllureGrpc())
        .usePlaintext()
        .build();

    protected static final CountryServiceBlockingStub COUNTRY_SERVICE_STUB = CountryServiceGrpc.newBlockingStub(channel);

    protected StatusRuntimeException assertGrpcException(Executable executable, String... messageContains) {
        StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, executable,
            "Ожидается ошибка GRPC вызова");
        for (String message : messageContains) {
            assertTrue(exception.getMessage().contains(message),
                "Сообщение исключения не содержит '%s'".formatted(message));
        }
        return exception;
    }

    protected StatusRuntimeException assertGrpcException(Executable executable, Status.Code grpcStatusCode) {
        StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, executable,
            "Ожидается ошибка GRPC вызова");
        assertEquals(grpcStatusCode, exception.getStatus().getCode(), "Ожидалась ошибка " + grpcStatusCode);
        return exception;
    }
}
