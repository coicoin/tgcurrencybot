package com.telegram.currency.bot;

import com.telegram.currency.exception.ServiceException;
import com.telegram.currency.service.ExchangeRatesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDate;

@Component
public class ExchangeRateBot extends TelegramLongPollingBot {

    private static final Logger LOG = LoggerFactory.getLogger(ExchangeRateBot.class);

    private static final String START = "/start";
    private static final String USD = "/usd";
    private static final String EUR = "/eur";
    private static final String HELP = "/help";

    @Value("${bot.username}")
    private String username;

    @Autowired
    private ExchangeRatesService exchangeRatesService;

    public ExchangeRateBot(@Value("${bot.token}") String botToken) {
        super(botToken);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        var message = update.getMessage().getText();
        var chatId = update.getMessage().getChatId();
        switch (message) {
            case START -> {
                String username = update.getMessage().getChat().getUserName();
                startCommand(chatId, username);
            }
            case USD -> usdCommand(chatId);
            case EUR -> euroCommand(chatId);
            case HELP -> helpCommand(chatId);
            default -> unknownCommand(chatId);
        }
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    private void startCommand(Long chatId, String username) {
        var text = """
                Welcome to the bot, %s!
                
                You could get today's official exchange rate of RF CB.
                
                Use commands:
                /usd - USD
                /eur - EURO
                /help - information
                """;
        var formattedText = String.format(text, username);
        sendMessage(chatId, formattedText);
    }

    private void usdCommand(Long chatId) {
        String formattedText;
        try {
            var usd = exchangeRatesService.getUSDExchangeRate();
            var text = "USD rate on the %s is %s RUB";
            formattedText = String.format(text, LocalDate.now(), usd);
        } catch (ServiceException e) {
            LOG.error("Error getting USD rate", e);
            formattedText = "Error getting USD rate, please, try later";
        }
        sendMessage(chatId, formattedText);
    }

    private void euroCommand(Long chatId) {
        String formattedText;
        try {
            var euro = exchangeRatesService.getEURExchangeRate();
            var text = "EUR rate on the %s is %s RUB";
            formattedText = String.format(text, LocalDate.now(), euro);
        } catch (ServiceException e) {
            LOG.error("Error getting EUR rate", e);
            formattedText = "Error getting EUR rate, please, try later";
        }
        sendMessage(chatId, formattedText);
    }

    private void helpCommand(Long chatId) {
        var text = """
                Bot information
                
                Use commands:
                /start - start bot
                /usd - USD
                /eur - EURO
                /help - information
                """;
        sendMessage(chatId, text);
    }

    private void unknownCommand(Long chatId) {
        var text = "Unknown command";
        sendMessage(chatId, text);
    }

    private void sendMessage(Long chatId, String text) {
        var chatIdStr = String.valueOf(chatId);
        var sendMessage = new SendMessage(chatIdStr, text);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            LOG.error("Sending message error occurred", e);
        }
    }
}
