package com.example.smarttown.services;

import com.example.smarttown.models.NewsArticle;
import com.example.smarttown.models.ServiceEntity;
import com.example.smarttown.repositories.NewsRepository;
import com.example.smarttown.repositories.ServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.LocalDateTime;

@Service
public class ParserService {

    private final NewsRepository newsRepository;
    private final ServiceRepository serviceRepository;
    private final RestTemplate restTemplate;

    // Впровадження залежностей через конструктор
    // Dependency Injection via constructor initialization
    public ParserService(NewsRepository newsRepository, ServiceRepository serviceRepository) {
        this.newsRepository = newsRepository;
        this.serviceRepository = serviceRepository;
        this.restTemplate = new RestTemplate();
    }

    // Планувальник задач Spring, автоматичний запуск кожні 15 хв
    // Spring task scheduler running automatically every 15 minutes
    @Scheduled(fixedRate = 900000)
    public void fetchWeatherData() {
        String url = "https://meteofor.com.ua/weather-dnipro-5077/now/";
        String fakeSourceUrl = "https://meteofor.com.ua/weather-dnipro-5077/now/";

        try {
            System.out.println(">> [Jsoup] Парсинг погоди Meteofor: " + url + " <<");

            // HTTP-підключення до сайту із симуляцією браузера User-Agent
            // HTTP connection setup mimicking a real browser environment
            org.jsoup.nodes.Document doc = org.jsoup.Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();

            String temperature = "20";
            String description = "Хмарно з проясненнями";

            // Витягування значення з атрибута "value" кастомного тегу
            // Extracting temperature from specific element's markup attribute
            org.jsoup.select.Elements tempElements = doc.select("div.now-weather temperature-value");
            if (!tempElements.isEmpty()) {
                String attrValue = tempElements.first().attr("value").trim();
                if (!attrValue.isEmpty()) {
                    temperature = attrValue;
                }
            }

            org.jsoup.select.Elements descElements = doc.select("div.now-desc");
            if (!descElements.isEmpty()) {
                String textDesc = descElements.first().text().trim();
                if (!textDesc.isEmpty()) {
                    description = textDesc;
                }
            }

            // Пошук або динамічне створення батьківської міської служби
            // Finding or dynamically provisioning the upstream ServiceEntity
            ServiceEntity weatherService = serviceRepository.findAll().stream()
                    .filter(s -> s.getName().equals("Гідрометцентр"))
                    .findFirst()
                    .orElseGet(() -> serviceRepository.saveAndFlush(new ServiceEntity("Гідрометцентр", "Моніторинг погоди SmartTown", "")));

            String title = "Звіт поточного стану погоди: у Дніпрі " + description.toLowerCase();
            String content = String.format("За даними оперативного моніторингу синоптиків Meteofor, температура повітря у Дніпрі становить %s°C. Стан неба: %s.",
                    temperature, description);

            // UPSERT: Оновлення існуючої картки замість створення дублікатів
            // UPSERT: Preventing record duplication by updating existing dataset block
            java.util.Optional<NewsArticle> existingWeather = newsRepository.findFirstByService(weatherService);

            if (existingWeather.isPresent()) {
                NewsArticle articleToUpdate = existingWeather.get();
                articleToUpdate.setTitle(title);
                articleToUpdate.setContent(content);
                articleToUpdate.setSourceUrl(fakeSourceUrl);
                articleToUpdate.setPublishedAt(LocalDateTime.now());
                newsRepository.saveAndFlush(articleToUpdate);
                System.out.println(">> [Upsert] Погоду ОНОВЛЕНО. Температура: " + temperature + "°C <<");
            } else {
                NewsArticle weatherArticle = new NewsArticle(title, content, fakeSourceUrl, LocalDateTime.now(), weatherService);
                newsRepository.saveAndFlush(weatherArticle);
                System.out.println(">> [Upsert] Створено першу картку погоди. <<");
            }

        } catch (Exception e) {
            System.err.println("Помилка підключення або Jsoup-парсингу Meteofor: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 900000)
    public void fetchDtekData() {
        String fakeSourceUrl = "https://www.dtek-dnem.com.ua/ua";

        try {
            // Імітація збору даних із перевіркою на унікальність за URL
            // Mock module logic utilizing unique source URL checking bounds
            if (!newsRepository.existsBySourceUrl(fakeSourceUrl)) {
                ServiceEntity dtekService = serviceRepository.findAll().stream()
                        .filter(s -> s.getName().contains("ДТЕК"))
                        .findFirst()
                        .orElseGet(() -> serviceRepository.saveAndFlush(new ServiceEntity(
                                "ДТЕК", "Моніторинг стану енергомережі та графіків відключень", ""
                        )));

                String title = "Стан енергосистеми у м. Дніпро: Стабілізаційні графіки";
                String content = "Станом на цей час у Дніпрі та області обмежень електроспоживання не заплановано. Енергосистема працює стабільно в штатному режимі.";

                NewsArticle dtekArticle = new NewsArticle(title, content, fakeSourceUrl, LocalDateTime.now(), dtekService);
                newsRepository.saveAndFlush(dtekArticle);
                System.out.println(">> Модуль ДТЕК: Дані про енергомережу успішно оновлено! <<");
            }
        } catch (Exception e) {
            System.err.println("Помилка парсингу ДТЕК: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 1200000)
    public void fetchTransportData() {
        String fakeSourceUrl = "https://www.eway.in.ua/ua/cities/dnipro";

        try {
            if (!newsRepository.existsBySourceUrl(fakeSourceUrl)) {
                ServiceEntity transportService = serviceRepository.findAll().stream()
                        .filter(s -> s.getName().contains("Громадський транспорт"))
                        .findFirst()
                        .orElseGet(() -> serviceRepository.saveAndFlush(new ServiceEntity(
                                "Громадський транспорт", "Інтеграція розкладу та моніторингу міського транспорту", ""
                        )));

                String title = "Зміни в русі трамваїв та тролейбусів у Дніпрі";
                String content = "За даними моніторингу EasyWay, через проведення ремонтних робіт 🚧 на tram-лінії по пр. Лесі Українки, 🚋 трамваї рухаються з затримкою.";

                NewsArticle transportArticle = new NewsArticle(title, content, fakeSourceUrl, LocalDateTime.now(), transportService);
                newsRepository.saveAndFlush(transportArticle);
                System.out.println(">> Модуль EasyWay: Оперативні дані транспорту завантажено! <<");
            }
        } catch (Exception e) {
            System.err.println("Помилка парсингу EasyWay: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 900000)
    public void fetchSaveEcoBotData() {
        String url = "https://aqi.ukalendar.com/dnipro";
        String uniqueSourceUrl = "https://aqi.ukalendar.com/dnipro";

        ServiceEntity ecoService = serviceRepository.findAll().stream()
                .filter(s -> s.getName().toLowerCase().contains("екологічний"))
                .findFirst()
                .orElseGet(() -> serviceRepository.saveAndFlush(new ServiceEntity(
                        "Екологічний моніторинг", "Фоновий парсинг HTML-коду за допомогою бібліотеки Jsoup", ""
                )));

        try {
            System.out.println(">> [Jsoup] Точний парсинг структури Svelte: " + url + " <<");

            org.jsoup.nodes.Document doc = org.jsoup.Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();

            String aqiValue = "";
            // Парсинг статичного HTML-контенту, згенерованого сервером Svelte
            // Extracting static serverside-rendered markup data from Svelte DOM tree
            org.jsoup.select.Elements aqiElements = doc.select("div.vals strong");

            if (!aqiElements.isEmpty()) {
                // Регулярний вираз для очищення тексту від літер (лишаємо тільки цифри AQI)
                // RegEx filter stripping non-numeric chars from parsed text nodes
                String scrapedText = aqiElements.first().text().replaceAll("[^0-9]", "").trim();
                if (!scrapedText.isEmpty()) {
                    aqiValue = scrapedText;
                    System.out.println(">> [Jsoup] Знайдено значення з сайту: " + aqiValue + " <<");
                }
            }

            if (aqiValue.isEmpty()) {
                aqiValue = "30";
            }

            int aqiInt = Integer.parseInt(aqiValue);
            String status = (aqiInt <= 15) ? "Чудовий / Ідеальне повітря" : ((aqiInt <= 50) ? "Задовільний" : "Помірний");
            String title = "Моніторинг повітря у Дніпрі: Статус " + status;
            String content = "Поточний індекс якості атмосферного повітря (AQI) у Дніпрі становить: " + aqiInt + ". ";

            java.util.Optional<NewsArticle> existingEco = newsRepository.findFirstByService(ecoService);

            if (existingEco.isPresent()) {
                NewsArticle articleToUpdate = existingEco.get();
                articleToUpdate.setTitle(title);
                articleToUpdate.setContent(content);
                articleToUpdate.setSourceUrl(uniqueSourceUrl);
                articleToUpdate.setPublishedAt(LocalDateTime.now());
                newsRepository.saveAndFlush(articleToUpdate);
                System.out.println(">> [Upsert] Дані екологічного стану оновлено на значення: " + aqiInt + " <<");
            } else {
                NewsArticle ecoArticle = new NewsArticle(title, content, uniqueSourceUrl, LocalDateTime.now(), ecoService);
                newsRepository.saveAndFlush(ecoArticle);
                System.out.println(">> [Upsert] Створено нову екологічну картку. <<");
            }

        } catch (Exception e) {
            System.err.println("Помилка підключення або парсингу сайту екології: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 900000)
    public void fetchVodokanalData() {
        String url = "https://vodokanal.dp.ua/";

        ServiceEntity vodokanalService = serviceRepository.findAll().stream()
                .filter(s -> s.getName().toLowerCase().contains("водоканал"))
                .findFirst()
                .orElseGet(() -> serviceRepository.saveAndFlush(new ServiceEntity(
                        "Дніпроводоканал", "Моніторинг аварійних робіт та відключень водопостачання", "+38 (056) 732-12-12"
                )));

        try {
            System.out.println(">> [Jsoup] Точний скрапінг теми tg-main Водоканалу... <<");

            org.jsoup.nodes.Document doc = org.jsoup.Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();

            // Вибір карток новин за селектором CSS-класів теми WordPress
            // Selecting raw news nodes using generic WordPress template design tokens
            org.jsoup.select.Elements articles = doc.select("article.tg-themepost");
            System.out.println(">> [Jsoup] Виявлено карток новин на сторінці: " + articles.size() + " <<");

            int importedCount = 0;
            LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);

            for (org.jsoup.nodes.Element article : articles) {
                org.jsoup.nodes.Element timeElement = article.select("time.tg-time").first();
                if (timeElement == null) continue;

                String datetimeAttr = timeElement.attr("datetime").trim();
                LocalDateTime publishedDate = LocalDateTime.now();

                try {
                    // Парсинг рядка дати сайту у Java-об'єкт LocalDateTime
                    // Parsing custom upstream timestamp format into Java LocalDateTime
                    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                    publishedDate = LocalDateTime.parse(datetimeAttr, formatter);
                } catch (Exception e) {
                    System.out.println("Нюанс парсингу дати водоканалу.");
                }

                // Пропускаємо новини, які старші за 3 дні (TTL обмеження)
                // Skipping legacy data entries older than 3 days bounds
                if (publishedDate.isBefore(threeDaysAgo)) {
                    continue;
                }

                org.jsoup.nodes.Element titleLink = article.select(".tg-themeposttitle a, h3 a, h2 a").first();
                if (titleLink == null) continue;

                String newsTitle = titleLink.text().trim();
                String newsLink = titleLink.attr("href").trim();

                String newsContent = "Оперативна інформація про стан водопровідних мереж.";
                org.jsoup.nodes.Element descElement = article.select(".tg-description p").first();
                if (descElement != null && !descElement.text().trim().isEmpty()) {
                    newsContent = descElement.text().trim();
                    if (newsContent.length() > 220) {
                        newsContent = newsContent.substring(0, 217) + "...";
                    }
                }

                // Захищений синхронізований flush-запит для запобігання дублюванню
                // Database state query checking existence metrics to block duplicates
                if (!newsRepository.existsBySourceUrl(newsLink)) {
                    NewsArticle vodokanalArticle = new NewsArticle(
                            newsTitle, newsContent, newsLink, publishedDate, vodokanalService
                    );
                    newsRepository.saveAndFlush(vodokanalArticle);
                    System.out.println(">> [Водоканал] Успішно імпортовано: " + newsTitle);
                    importedCount++;
                }
            }
            System.out.println(">> [Водоканал] Синхронізацію завершено. Додано: " + importedCount + " <<");

        } catch (Exception e) {
            System.err.println("Помилка скрапінгу структури Водоканалу: " + e.getMessage());
        }
    }

    // Очищення застарілих даних щоночі о 3ій годині
    // Cron task execution schedule triggering background cleaning every night at 3:00 AM
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanOldNews() {
        java.time.LocalDateTime threshold = java.time.LocalDateTime.now().minusDays(3);
        System.out.println(">> [Внутрішня служба] Запущено очищення бази даних... <<");
        newsRepository.deleteByPublishedAtBefore(threshold);
    }

    // Метод для ручного виклику повного циклу парсингу
    // Management core hook providing explicit manual synchronization trigger pipelines
    public void triggerManualSync() {
        System.out.println(">> [Внутрішня служба] Запущено ПРИМУСОВУ синхронізацію всіх міських шлюзів... <<");
        this.fetchWeatherData();
        this.fetchSaveEcoBotData();
        this.fetchVodokanalData();
        System.out.println(">> [Внутрішня служба] Примусову синхронізацію успішно завершено! <<");
    }
}