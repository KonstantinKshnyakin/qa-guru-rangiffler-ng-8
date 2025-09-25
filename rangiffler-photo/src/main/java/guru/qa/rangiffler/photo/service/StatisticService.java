package guru.qa.rangiffler.photo.service;

import guru.qa.rangiffler.grpc.photo.CountryStatisticResponse;
import guru.qa.rangiffler.grpc.photo.StatisticRequest;
import guru.qa.rangiffler.grpc.photo.StatisticResponse;
import guru.qa.rangiffler.photo.data.CountryStatistic;
import guru.qa.rangiffler.photo.data.StatisticEntity;
import guru.qa.rangiffler.photo.data.StatisticId;
import guru.qa.rangiffler.photo.data.repository.StatisticRepository;
import guru.qa.rangiffler.photo.exception.StatisticNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class StatisticService {

    private final StatisticRepository statisticRepository;

    public StatisticResponse getStatistic(StatisticRequest request) {
        List<CountryStatistic> statistic = statisticRepository.countStatistic(
            request.getUserIdsList().stream()
                .map(UUID::fromString)
                .toList()
        );
        List<CountryStatisticResponse> statistics = statistic.stream()
            .map(entity -> CountryStatisticResponse.newBuilder()
                .setCount(entity.total().intValue())
                .setCountryCode(entity.countryCode())
                .build()
            ).toList();
        return StatisticResponse.newBuilder()
            .addAllStatistic(statistics)
            .build();
    }

    @Transactional
    public void increment(UUID userId, String countryCode) {
        StatisticEntity stat = statisticRepository.findById(new StatisticId(userId, countryCode))
            .orElseGet(() -> StatisticEntity.of(userId, countryCode));
        stat.setCount(stat.getCount() + 1);
        statisticRepository.save(stat);
    }

    @Transactional
    public void decrement(UUID userId, String countryCode) {
        StatisticEntity stat = statisticRepository.findById(new StatisticId(userId, countryCode))
            .orElseThrow(() -> new StatisticNotFoundException(userId, countryCode));
        stat.setCount(stat.getCount() - 1);
        if (stat.getCount() <= 0) {
            statisticRepository.delete(stat);
        } else {
            statisticRepository.save(stat);
        }
    }

    @Transactional
    public void move(UUID userId, String oldCountryId, String newCountryId) {
        decrement(userId, oldCountryId);
        increment(userId, newCountryId);
    }
}
