package guru.qa.rangiffler.userdata.service;

import guru.qa.rangiffler.userdata.model.KafkaUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class KafkaUsersListener {

    private final UserdataService userService;

    @KafkaListener(topics = "users", groupId = "userdata-service")
    public void listen(@Payload KafkaUser user) {
        log.info("Received user event: {}", user);
        userService.saveUser(user);
        log.info("User {} successfully saved to database", user.username());
    }
}
