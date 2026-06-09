package com.example.smarttown.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

// Опис об'єкта передачі даних (DTO) для документації Swagger/OpenAPI
// Data Transfer Object (DTO) metadata schema mapping for OpenAPI documentation
@Schema(description = "Об'єкт передачі даних новини (DTO) для міського порталу")
public class NewsDTO {

    // Ідентифікатор об'єкта (необхідний для операцій читання/оновлення через API)
    // Unique record identifier utilized for API payload read and update cycles
    @Schema(description = "Унікальний ідентифікатор новини в базі H2 (при створенні залишати порожнім або 0)", example = "0")
    private Long id;

    @Schema(description = "Заголовок міської або аварійної новини", example = "🚨 АВАРІЯ: Обрив ліній ДТЕК у центрі", required = true)
    private String title;

    @Schema(description = "Детальний вміст та інструкції для громадян", example = "Через негоду відсутнє світло за адресами...", required = true)
    private String content;

    @Schema(description = "Посилання на оригінальний сайт-джерело інформації", example = "https://www.dtek-dnem.com.ua/ua")
    private String sourceUrl;

    @Schema(description = "Дата та час публікації або редагування", example = "2026-06-09T12:00:00")
    private LocalDateTime publishedAt;

    // Сплощене поле назви служби замість важкого вкладеного об'єкта сутності
    // Flattened service string token avoiding heavy cyclical object serialization inside JSON streams
    @Schema(description = "Назва міської служби (Доступні: Дніпроводоканал, Гідрометцентр, ДТЕК, Громадський транспорт)", example = "ДТЕК")
    private String serviceName;

    // Порожній конструктор за замовчуванням (необхідний для десеріалізації бібліотекою Jackson)
    // Default no-arg constructor required by the Jackson JSON deserialization process
    public NewsDTO() {}

    // Конструктор для мапування сутностей (Entities) у плоскі DTO об'єкти в контролері
    // Arguments constructor optimized for entity-to-dto transformation mapping pipelines
    public NewsDTO(Long id, String title, String content, String sourceUrl, LocalDateTime publishedAt, String serviceName) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.sourceUrl = sourceUrl;
        this.publishedAt = publishedAt;
        this.serviceName = serviceName;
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
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
}