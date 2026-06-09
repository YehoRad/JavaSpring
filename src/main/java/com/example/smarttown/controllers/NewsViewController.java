package com.example.smarttown.controllers;

import com.example.smarttown.models.NewsArticle;
import com.example.smarttown.repositories.NewsRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

// Маркування класу як стандартного MVC-контролера для рендерингу HTML-сторінок Thymeleaf
// Mapping class as standard Spring MVC controller responsible for Thymeleaf HTML template rendering
@Controller
public class NewsViewController {

    private final NewsRepository newsRepository;

    // Впровадження єдиної необхідної залежності репозиторію через конструктор
    // Explicit constructor-based dependency injection for the core news repository node
    public NewsViewController(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    // Мапування кореневого URL сервера на головну сторінку інформаційного порталу
    // HTTP GET mapping anchoring application context root URL directly to index page view
    @GetMapping("/")
    public String index(Model model) {
        // Запит до БД для отримання повного списку новин із сортуванням за спаданням дати
        // Executing sorted JPA query to fetch all news items sorted from newest to oldest
        List<NewsArticle> articles = newsRepository.findAllByOrderByPublishedAtDesc();

        // Ін'єкція відсортованого колекційного списку в інтерфейсний контейнер моделі Thymeleaf
        // Injecting the sorted data collection payload directly into Thymeleaf UI model parameters
        model.addAttribute("newsList", articles);

        // Повернення текстового імені файлу-шаблону
        // Returning string token mapping directly to standard view template file resolution bounds
        return "index";
    }
}