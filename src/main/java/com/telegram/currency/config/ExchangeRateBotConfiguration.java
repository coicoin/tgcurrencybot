package com.telegram.currency.config;

import com.telegram.currency.bot.ExchangeRateBot;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class ExchangeRateBotConfiguration {

    @Bean
    public TelegramBotsApi telegramBotsApi(ExchangeRateBot exchangeRateBot) {
        try {
            var api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(exchangeRateBot);
            return api;
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient();
    }
}
