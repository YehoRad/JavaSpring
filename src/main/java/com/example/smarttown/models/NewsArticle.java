package com.example.smarttown.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Маркування класу як сутності JPA та опис об'єкта для Swagger/OpenAPI документації
// Mapping class as JPA entity and adding object metadata schemas for OpenAPI docs
@Entity
@Table(name = "news_articles")
@Schema(description = "Сутність картки новини, аварійного сповіщення або інформаційного віджета")
public class NewsArticle {

    // Автоінкрементний первинний ключ бази даних H2
    // Auto-incremented primary key constraint config inside H2 database
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Унікальний ідентифікатор новини", example = "1")
    private Long id;

    // Поле заголовка новин (обов'язкове для заповнення на рівні СУБД)
    // News title text definition configured with persistent NOT NULL constraint
    @Column(nullable = false)
    @Schema(description = "Заголовок новини", example = "Звіт поточного стану погоди: у Дніпрі малохмарно")
    private String title;

    // Тіло новини з розширеним лімітом символів до 2000 знаків
    // Target news body content configured with extended 2000 character length limits
    @Column(length = 2000)
    @Schema(description = "Текстовий зміст новини",
            example = "За даними оперативного моніторингу синоптиків Meteofor, температура повітря становить 24°C.")
    private String content;

    // Посилання на першоджерело із конфігурацією унікальності стовпця для захисту від дублікатів
    // Target upstream link configured as UNIQUE database index to prevent duplicate entries
    @Column(name = "source_url", unique = true)
    @Schema(description = "Унікальне посилання на першоджерело",
            example = "https://meteofor.com.ua/weather-dnipro-5077/now/live-widget")
    private String sourceUrl;

    @Schema(description = "Дата та час публікації новини або останньої успішної синхронізації з міським шлюзом", example = "2026-06-09T15:30:00")
    private LocalDateTime publishedAt;

    // Зв'язок багатьох новин до однієї служби через зовнішній ключ "service_id"
    // Many-to-One relational mapping using "service_id" foreign key column join bounds
    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    @Schema(description = "Міська комунальна або інформаційна служба, яка є автором цієї публікації")
    private ServiceEntity service;

    // Обов'язковий пустий конструктор для роботи Hibernate
    // Standard default constructor enforced by Hibernate ORM layer specs
    public NewsArticle() {}

    // Конструктор для ініціалізації об'єктів у логіці Jsoup-парсеров
    // Complete args constructor optimized for parser execution pipelines
    public NewsArticle(String title, String content, String sourceUrl, LocalDateTime publishedAt, ServiceEntity service) {
        this.title = title;
        this.content = content;
        this.sourceUrl = sourceUrl;
        this.publishedAt = publishedAt;
        this.service = service;
    }

    // Геттери та Сеттери
    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public ServiceEntity getService() { return service; }
    public void setService(ServiceEntity service) { this.service = service; }
}