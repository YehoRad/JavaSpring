package com.example.smarttown.repositories;

import com.example.smarttown.models.NewsArticle;
import com.example.smarttown.models.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NewsRepository extends JpaRepository<NewsArticle, Long> {

    boolean existsBySourceUrl(String sourceUrl);

    Optional<NewsArticle> findFirstByService(ServiceEntity service);

    List<NewsArticle> findAllByOrderByPublishedAtDesc();

    @Modifying
    @Transactional
    void deleteByPublishedAtBefore(LocalDateTime dateTime);
}