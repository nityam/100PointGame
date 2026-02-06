package com.cardgame.hundredpoints.config;

import com.cardgame.hundredpoints.service.GameService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameConfig {

    @Bean
    public GameService gameService() {
        return new GameService();
    }
}
