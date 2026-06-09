package com.example.smarttown.config;

import com.example.smarttown.models.ServiceEntity;
import com.example.smarttown.repositories.NewsRepository;
import com.example.smarttown.repositories.ServiceRepository;
import com.example.smarttown.services.ParserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Маркування класу як компонента Spring, що автоматично запускається після старту застосунку
// Mapping class as a managed Spring Component executing logic immediately upon system startup phase
@Component
public class DataInitializer implements CommandLineRunner {

    private final ServiceRepository serviceRepository;
    private final ParserService parserService;

    // Автоматичне впровадження бінів репозиторію та сервісу через єдиний конструктор
    // Handling core layer infrastructure dependencies provisioning via implicit constructor injection
    public DataInitializer(ServiceRepository serviceRepository, NewsRepository newsRepository, ParserService parserService) {
        this.serviceRepository = serviceRepository;
        this.parserService = parserService;
    }

    // Перевизначений метод інтерфейсу CommandLineRunner, точка входу після старту контексту
    // Overridden transactional run method triggered automatically post ApplicationContext initialization
    @Override
    public void run(String... args) throws Exception {
        System.out.println(">> Ініціалізація базових служб міста... <<");

        // Перевірка наявності або первинне створення довідникового запису для Водоканалу
        // Querying existing service definitions or bootstrapping the primary state record inside memory schema
        ServiceEntity vodokanal = serviceRepository.findAll().stream()
                .filter(s -> s.getName().toLowerCase().contains("водоканал"))
                .findFirst()
                .orElseGet(() -> serviceRepository.save(new ServiceEntity(
                        "Дніпроводоканал",
                        "Моніторинг аварійних робіт та відключень водопостачання",
                        "+38 (056) 732-12-12"
                )));

        System.out.println(">> Службу '" + vodokanal.getName() + "' успішно синхронізовано в базі H2! <<");

        // Негайний запуск парсерів для заповнення UI стрічки живими даними
        // Immediate programmatic execution of scrapers ensuring populated UI on load
        System.out.println(">> Запуск первинного парсингу міських служб <<");

        try {
            parserService.fetchWeatherData();     // UA: Актуальна погода / EN: Live Weather data pipeline
            parserService.fetchSaveEcoBotData(); // UA: Індекс повітря / EN: Real-time AQI tracking
            parserService.fetchVodokanalData();   // UA: Скрапінг новин / EN: Core utility scraper execution

            System.out.println(">> Усі міські дані успішно імпортовано! <<");
        } catch (Exception e) {
            System.err.println("Помилка первинного імпорту даних при старті додатка: " + e.getMessage());
        }
    }
}