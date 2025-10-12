package guru.qa.rangiffler.photo.data.repository;


import guru.qa.rangiffler.photo.data.CountryStatistic;
import guru.qa.rangiffler.photo.data.StatisticEntity;
import guru.qa.rangiffler.photo.data.StatisticId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface StatisticRepository extends JpaRepository<StatisticEntity, StatisticId> {

  @Query("""
      select
      new guru.qa.rangiffler.photo.data.CountryStatistic(s.id.countryCode, sum(s.count))
      from StatisticEntity s
      where s.id.userId in (:userIds)
      group by s.id.countryCode
      """)
  List<CountryStatistic> countStatistic(@Param("userIds") List<UUID> userIds);
}
