package com.recoia.interaction_service.repository;

import com.recoia.interaction_service.model.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findByUserId(Long userId);
    List<Interaction> findByUserIdAndType(Long userId, String type);
    List<Interaction> findByBookId(Long bookId);

    @Query("select i.bookId, count(i) from Interaction i where i.type = :type group by i.bookId order by count(i) desc")
List<Object[]> topBooksByType(@org.springframework.data.repository.query.Param("type") String type);

long countByType(String type);
}