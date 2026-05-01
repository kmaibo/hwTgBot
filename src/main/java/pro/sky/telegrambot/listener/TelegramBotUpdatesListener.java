package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.UserRepository;
import pro.sky.telegrambot.model.Users;
import pro.sky.telegrambot.service.RecommendationService;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final String START_COMMAND = "/start";
    private static final String HELP_COMMAND = "/help";

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private UserRepository  userRepository;

    @Autowired
    private RecommendationService recommendationService;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            try {
                if (!hasValidMessage(update)) {
                    continue;
                }

                Message message = update.message();
                Long chatId = message.chat().id();
                String text = message.text();
                String username = message.from().firstName();

                logger.info("Received message from chat {}: {}", chatId, text);

                switch (text) {
                    case START_COMMAND:
                        handleStartCommand(chatId, username);
                        break;
                    case HELP_COMMAND:
                        sendHelpMessage(chatId);
                        break;
                    default:
                        sendRecommendation(chatId, username);
                        break;
                }
            } catch (Exception e) {
                logger.error("Error processing update: {}", update, e);
            }
        }

        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private boolean hasValidMessage(Update update) {
        if (update == null || update.message() == null) return false;
        Message message = update.message();
        return message.text() != null && message.from() != null;
    }

    private void handleStartCommand(Long chatId, String username) {
        Users user = userRepository.findByChatId(chatId);

        String welcomeMessage = "Добро пожаловать, " + username + "! Я ваш персональный ассистент по рекламе. Напишите любое сообщение, чтобы получить персональные рекомендации!";

        sendMessage(chatId, welcomeMessage);
    }

    private Users createNewUser(Long chatId, String username) {
        Users user = new Users();
        user.setChatId(chatId);
        user.setUsername(username);
        user.setRegistrationDate(LocalDateTime.now());
        return userRepository.save(user);
    }

    private void sendHelpMessage(Long chatId) {
        String helpText = "Доступные команды:\n" +
                "/start — начать работу\n" +
                "/help — показать эту справку\n\n" +
                "Просто напишите любое сообщение для получения рекомендаций!";
        sendMessage(chatId, helpText);
    }

    private void sendRecommendation(Long chatId, String username) {
        String recommendation = recommendationService.getPersonalizedRecommendation(username);
        sendMessage(chatId, recommendation);
    }

    private void sendMessage(Long chatId, String messageText) {
        try {
            SendMessage request = new SendMessage(chatId, messageText);
            telegramBot.execute(request);
            logger.debug("Sent message to chat {}: {}", chatId, messageText);
        } catch (Exception e) {
            logger.error("Failed to send message to chat {}: {}", chatId, messageText, e);
        }
    }
}