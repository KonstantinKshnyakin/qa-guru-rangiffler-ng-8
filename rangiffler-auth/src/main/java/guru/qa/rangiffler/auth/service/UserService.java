package guru.qa.rangiffler.auth.service;

import guru.qa.rangiffler.auth.data.Authority;
import guru.qa.rangiffler.auth.data.AuthorityEntity;
import guru.qa.rangiffler.auth.data.UserEntity;
import guru.qa.rangiffler.auth.data.repository.UserRepository;
import guru.qa.rangiffler.auth.model.KafkaUser;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final KafkaTemplate<String, KafkaUser> kafkaTemplate;

  @Transactional
  public @Nonnull String registerUser(@Nonnull String username, @Nonnull String password, @Nonnull String country) {
    UserEntity userEntity = buildUserEntity(username, password);
    UserEntity savedUser  = userRepository.save(userEntity);
    username = savedUser.getUsername();
    sendUserRegisteredEvent(username, country);
    return username;
  }

  private void sendUserRegisteredEvent(String username, String country) {
    KafkaUser kafkaUser = new KafkaUser(username, country);
    kafkaTemplate.send("users", kafkaUser)
        .whenComplete((result, ex) -> {
          if (ex != null) {
            log.error("Failed to send Kafka event for user [{}]", username, ex);
          } else {
            log.info("Kafka event sent for user [{}], topic=[{}], offset={}",
                username,
                result.getRecordMetadata().topic(),
                result.getRecordMetadata().offset());
          }
        });
  }

  private UserEntity buildUserEntity(String username, String rawPassword) {
    UserEntity userEntity = new UserEntity();
    userEntity.setEnabled(true);
    userEntity.setAccountNonExpired(true);
    userEntity.setCredentialsNonExpired(true);
    userEntity.setAccountNonLocked(true);
    userEntity.setUsername(username);
    userEntity.setPassword(passwordEncoder.encode(rawPassword));

    userEntity.addAuthorities(
        new AuthorityEntity(Authority.READ),
        new AuthorityEntity(Authority.WRITE)
    );
    return userEntity;
  }
}
