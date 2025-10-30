package com.irrigation.repository;

import com.irrigation.entity.Field;
import com.irrigation.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FieldRepository extends JpaRepository<Field, Long> {
    List<Field> findByUser(User user);
    List<Field> findByUserAndStatus(User user, Field.FieldStatus status);
}
