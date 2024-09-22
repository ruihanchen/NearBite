package com.chendev.nearbite.repository;

import com.chendev.nearbite.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.Set;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Query("SELECT r.id FROM User u JOIN u.favorites r WHERE u.id = :userId")
    Set<Long> findFavoriteRestaurantIds(@Param("userId") Long userId);

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM User u JOIN u.favorites r WHERE u.id = :userId AND r.id = :restaurantId")
    boolean isFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);

    // Hibernate L1 cache doesn't know about native DML; stale isFavorite reads without clearAutomatically
    @Modifying(clearAutomatically = true)
    @Query(value = "INSERT INTO user_favorites (user_id, restaurant_id) VALUES (:userId, :restaurantId)", nativeQuery = true)
    void addFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);

    @Modifying(clearAutomatically = true)
    @Query(value = "DELETE FROM user_favorites WHERE user_id = :userId AND restaurant_id = :restaurantId", nativeQuery = true)
    void removeFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);
}