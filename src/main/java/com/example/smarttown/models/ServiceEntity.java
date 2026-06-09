package com.example.smarttown.models;

import jakarta.persistence.*;
import java.util.List;

// Маркування класу як JPA-сутности та призначення імені таблиці в базі даних
// Mapping the class as a JPA entity and setting the relational database table name
@Entity
@Table(name = "services")
public class ServiceEntity {

    // Первинний ключ таблиці з автоматичною генерацією ID (Стратегія Identity)
    // Table primary key configured with automatic incrementation strategy
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Обов'язкове для заповнення текстове поле назви міської служби
    // Mandatory database text column constraint for city service name representation
    @Column(nullable = false)
    private String name;

    private String description;
    private String phoneNumber;

    // Зв'язок One-to-Many з каскадним видаленням та лінивим завантаженням новин
    // One-to-Many bidirectional relationship setup with lazy fetching strategy and cascade updates
    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NewsArticle> articles;

    // Обов'язковий порожній конструктор для специфікації Hibernate/JPA
    // Default no-arg constructor strictly required by Hibernate specification runtime
    public ServiceEntity() {}

    // Бізнес-конструктор для швидкої ініціалізації об'єкта міської служби
    // Target arg-constructor utilized for rapid programmatic entity provisioning
    public ServiceEntity(String name, String description, String phoneNumber) {
        this.name = name;
        this.description = description;
        this.phoneNumber = phoneNumber;
    }

    // Геттери та Сеттери
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public List<NewsArticle> getArticles() { return articles; }
    public void setArticles(List<NewsArticle> articles) { this.articles = articles; }
}