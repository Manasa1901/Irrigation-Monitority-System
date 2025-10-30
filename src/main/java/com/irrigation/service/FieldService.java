package com.irrigation.service;

import com.irrigation.entity.Field;
import com.irrigation.entity.User;
import com.irrigation.repository.FieldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FieldService {

    private final FieldRepository fieldRepository;

    public Field createField(Field field, User user) {
        field.setUser(user);
        field.setCreatedAt(LocalDateTime.now());
        return fieldRepository.save(field);
    }

    public Optional<Field> getFieldById(Long id) {
        return fieldRepository.findById(id);
    }

    public List<Field> getFieldsByUser(User user) {
        return fieldRepository.findByUser(user);
    }

    public List<Field> getActiveFieldsByUser(User user) {
        return fieldRepository.findByUserAndStatus(user, Field.FieldStatus.ACTIVE);
    }

    public Field updateField(Field field) {
        field.setUpdatedAt(LocalDateTime.now());
        return fieldRepository.save(field);
    }

    public void deleteField(Long id) {
        fieldRepository.deleteById(id);
    }

    public List<Field> getAllFields() {
        return fieldRepository.findAll();
    }
}
