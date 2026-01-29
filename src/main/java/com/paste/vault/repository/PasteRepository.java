package com.paste.vault.repository;

import com.paste.vault.entity.Paste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface PasteRepository extends JpaRepository<Paste, String> {

    /**
     * Atomically increment view count only if paste is still available
     * Returns number of rows updated (1 if successful, 0 if not)
     */
    @Modifying
    @Query("""                                                                                                                                                                    
          UPDATE Paste p                                                                                                                                                            
          SET p.viewCount = p.viewCount + 1                                                                                                                                         
          WHERE p.id = :id                                                                                                                                                          
          AND (p.maxViews IS NULL OR p.viewCount < p.maxViews)                                                                                                                      
          AND (p.expiresAt IS NULL OR p.expiresAt > :currentTime)                                                                                                                   
          """)
    int incrementViewCountIfAvailable(@Param("id") String id, @Param("currentTime") Instant currentTime);

    /**
     * Find paste that is not expired and not view-limited
     */
    @Query("""                                                                                                                                                                    
          SELECT p FROM Paste p                                                                                                                                                     
          WHERE p.id = :id                                                                                                                                                          
          AND (p.maxViews IS NULL OR p.viewCount < p.maxViews)                                                                                                                      
          AND (p.expiresAt IS NULL OR p.expiresAt > :currentTime)                                                                                                                   
          """)
    Optional<Paste> findAvailablePaste(@Param("id") String id, @Param("currentTime") Instant currentTime);

    /**
     * Check if paste exists and is available
     */
    @Query("""                                                                                                                                                                    
          SELECT COUNT(p) > 0 FROM Paste p                                                                                                                                          
          WHERE p.id = :id                                                                                                                                                          
          AND (p.maxViews IS NULL OR p.viewCount < p.maxViews)                                                                                                                      
          AND (p.expiresAt IS NULL OR p.expiresAt > :currentTime)                                                                                                                   
          """)
    boolean existsAndAvailable(@Param("id") String id, @Param("currentTime") Instant currentTime);
}