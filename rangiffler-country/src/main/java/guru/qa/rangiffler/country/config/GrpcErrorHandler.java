package guru.qa.rangiffler.country.config;

import guru.qa.rangiffler.country.exception.CountryNotFoundException;
import io.grpc.Status;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@Slf4j
@GrpcAdvice
public class GrpcErrorHandler {

    @GrpcExceptionHandler(CountryNotFoundException.class)
    public Status handleCountryNotFoundException(CountryNotFoundException e) {
        log.warn("{}", e.getMessage());
        return Status.NOT_FOUND.withDescription(e.getMessage());
    }

    @GrpcExceptionHandler(Exception.class)
    public Status handleGeneralException(Exception e) {
        log.error("Внутренняя ошибка сервера: {}", e.getMessage(), e);
        return Status.INTERNAL
            .withDescription("Внутренняя ошибка сервера")
            .withCause(e);
    }
}
