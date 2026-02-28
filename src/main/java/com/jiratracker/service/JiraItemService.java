package com.jiratracker.service;

import com.jiratracker.model.JiraItem;
import com.jiratracker.repository.JiraItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JiraItemService {

    private final JiraItemRepository repository;

    public List<JiraItem> findAll() {
        return repository.findAll();
    }

    public Optional<JiraItem> findById(Long id) {
        return repository.findById(id);
    }

    public JiraItem save(JiraItem item) {
        return repository.save(item);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
