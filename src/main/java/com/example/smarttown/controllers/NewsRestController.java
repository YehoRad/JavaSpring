package com.example.smarttown.controllers;

import com.example.smarttown.dto.NewsDTO;
import com.example.smarttown.models.NewsArticle;
import com.example.smarttown.models.ServiceEntity;
import com.example.smarttown.repositories.NewsRepository;
import com.example.smarttown.repositories.ServiceRepository;
import com.example.smarttown.services.ParserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Маркування класу як REST-контролера та налаштування метаданих Swagger групи новин
// Mapping class as RestController and defining Swagger group metadata for news domain
@RestController
@RequestMapping("/api/news")
@Tag(name = "📰 Керування новинами стрічки", description = "Операції для публікації, редагування, видалення та синхронізації міських новин порталу SmartTown")
public class NewsRestController {

    private final NewsRepository newsRepository;
    private final ServiceRepository serviceRepository;
    private final ParserService parserService;

    // Конструктор для впровадження всіх необхідних системних архітектурних шарів (DI)
    // Injection constructor managing decoupling layout operations via core component nodes
    public NewsRestController(NewsRepository newsRepository, ServiceRepository serviceRepository, ParserService parserService) {
        this.newsRepository = newsRepository;
        this.serviceRepository = serviceRepository;
        this.parserService = parserService;
    }

    // POST (CREATE)
    // Ендпоінт для публікації екстрених новин через POST-запит із десеріалізацією DTO
    // Endpoint processing emergency announcements via HTTP POST method capturing incoming DTO payloads
    @PostMapping("/critical")
    @Operation(summary = "🚨 Опублікувати новину", description = "Створює екстрене сповіщення від міських служб (наприклад, аварія на водогоні або ДТЕК)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Новину успішно створено та опубліковано на порталі!")
    })
    public ResponseEntity<String> createCriticalNews(@RequestBody NewsDTO criticalNewsDTO) {
        ServiceEntity emergencyService = serviceRepository.findAll().stream()
                .filter(s -> s.getName().equals("SmartCity Дніпро"))
                .findFirst()
                .orElseGet(() -> serviceRepository.save(new ServiceEntity(
                        "SmartCity Дніпро",
                        "Екстрене сповіщення про надзвичайні ситуації",
                        ""
                )));

        NewsArticle criticalArticle = new NewsArticle(
                criticalNewsDTO.getTitle(),
                criticalNewsDTO.getContent(),
                "https://smarttown.gov.ua/emergency",
                LocalDateTime.now(),
                emergencyService
        );

        newsRepository.save(criticalArticle);
        return ResponseEntity.ok("Новину успішно створено та опубліковано на порталі!");
    }

    // GET
    // Повертає відсортований за часом список новин у форматі JSON (через DTO)
    // HTTP GET mapping fetching chronological database recordsets parsed cleanly into JSON DTO arrays
    @GetMapping
    @Operation(summary = "📋 Отримати всі новини", description = "Повертає повний список актуальних новин міських служб, відсортований за часом публікації")
    public List<NewsDTO> getAllNews() {
        List<NewsArticle> articles = newsRepository.findAllByOrderByPublishedAtDesc();
        List<NewsDTO> dtos = new ArrayList<>();

        for (NewsArticle article : articles) {
            NewsDTO dto = new NewsDTO(
                    article.getId(),
                    article.getTitle(),
                    article.getContent(),
                    article.getSourceUrl(),
                    article.getPublishedAt(),
                    article.getService().getName()
            );
            dtos.add(dto);
        }
        return dtos;
    }

    // UPDATE
    // Редагування існуючого запису за його ID через HTTP PUT метод
    // Processing inline field changes over target entities via HTTP PUT operation filtering by explicit dynamic path variable ID
    @PutMapping("/{id}")
    @Operation(summary = "✏️ Редагувати новину за ID", description = "Оновлює заголовок, вміст або посилання існуючої новини в базі даних")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Новину успішно оновлено"),
            @ApiResponse(responseCode = "404", description = "Помилка: Новину не знайдено")
    })
    public ResponseEntity<String> updateNews(
            @PathVariable
            @Parameter(description = "ID новини (дивитися у GET), яку потрібно відредагувати", example = "1") Long id,
            @RequestBody NewsDTO updatedNewsDTO) {

        return newsRepository.findById(id).map(existingArticle -> {
            existingArticle.setTitle(updatedNewsDTO.getTitle());
            existingArticle.setContent(updatedNewsDTO.getContent());
            existingArticle.setPublishedAt(LocalDateTime.now());

            newsRepository.save(existingArticle);
            return ResponseEntity.ok("Новину з ID " + id + " успішно оновлено.");
        }).orElseGet(() ->
                ResponseEntity.status(404).body("Помилка: Новину з ID " + id + " не знайдено для оновлення.")
        );
    }

    // DELETE
    // Повне видалення картки новини з бази даних за її первинним ключем
    // Dropping discrete record row allocations inside memory storage using resource path parameter mapping
    @DeleteMapping("/{id}")
    @Operation(summary = "🗑️ Видалити новину вручну", description = "Повністю видаляє картку новини з бази даних за її унікальним ідентифікатором ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Новину успішно видалено"),
            @ApiResponse(responseCode = "404", description = "Новину не знайдено")
    })
    public ResponseEntity<String> deleteNews(
            @PathVariable
            @Parameter(description = "ID новини (дивитися у GET), яку потрібно видалити з бази даних", example = "1") Long id) {

        if (newsRepository.existsById(id)) {
            newsRepository.deleteById(id);
            return ResponseEntity.ok("Новину з ID " + id + " успішно видалено.");
        } else {
            return ResponseEntity.status(404).body("Новину з ID " + id + " не знайдено.");
        }
    }

    // POST (MANUAL SYNC)
    // Управлінський інструмент для негайного запуску Jsoup-парсеров в обхід таймера
    // Administration management route bypassing systemic cron delay blocks to force trigger data scrapper workflows
    @PostMapping("/sync")
    @Operation(
            summary = "🔄 Пряме оновлення даних міських служб",
            description = "Негайно запускає парсери для збору актуальних даних з Meteofor, Ukalendar та Дніпроводоканалу"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Усі міські дані успішно та примусово синхронізовано наживо!"),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера під час виконання парсингу")
    })
    public ResponseEntity<String> triggerManualSync() {
        try {
            parserService.triggerManualSync();
            return ResponseEntity.ok("Оновлення даних виконано успішно!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Помилка під час оновлення: " + e.getMessage());
        }
    }
}