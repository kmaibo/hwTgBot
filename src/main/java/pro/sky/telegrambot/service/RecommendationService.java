package pro.sky.telegrambot.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class RecommendationService {

    private final List<String> recommendations = List.of(
            "У нас есть специальное предложение для вас!",
            "Не пропустите нашу новую коллекцию!",
            "Эксклюзивная скидка только для вас!",
            "Специально подобранные товары ждут вас!",
            "Персональная подборка лучших товаров!"
    );

    public String getPersonalizedRecommendation(String username) {
        String baseMessage = String.format("Привет, %s! ", username);
        String randomRecommendation = recommendations.get(
                new Random().nextInt(recommendations.size())
        );
        return baseMessage + randomRecommendation;
    }
}