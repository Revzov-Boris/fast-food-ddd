package ff.shared;

import java.time.*;

import org.springframework.context.annotation.*;

@Configuration
public class TimeConfig {
    @Bean
    Clock restaurantClock() {
        return Clock.system(ZoneId.of("Europe/Moscow"));
    }
}
