package com.jiratracker.config;

import com.jiratracker.model.JiraItem;
import com.jiratracker.repository.JiraItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JiraItemRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new JiraItem(null, "PROJ-101", "Implement user authentication module", LocalDate.now().minusDays(10), LocalDate.now().plusDays(5), JiraItem.Status.IN_PROGRESS));
            repository.save(new JiraItem(null, "PROJ-102", "Design database schema for JIRA tracker", LocalDate.now().minusDays(20), LocalDate.now().minusDays(5), JiraItem.Status.DONE));
            repository.save(new JiraItem(null, "PROJ-103", "Create REST API endpoints for Excel operations", LocalDate.now().minusDays(3), LocalDate.now().plusDays(7), JiraItem.Status.IN_PROGRESS));
            repository.save(new JiraItem(null, "PROJ-104", "Write unit tests for service layer", LocalDate.now(), LocalDate.now().plusDays(14), JiraItem.Status.OPEN));
            repository.save(new JiraItem(null, "PROJ-105", "Performance optimization for large Excel imports", LocalDate.now().plusDays(5), LocalDate.now().plusDays(20), JiraItem.Status.OPEN));
        }
    }
}
