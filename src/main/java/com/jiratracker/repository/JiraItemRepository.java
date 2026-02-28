package com.jiratracker.repository;

import com.jiratracker.model.JiraItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface JiraItemRepository extends JpaRepository<JiraItem, Long> {
    Optional<JiraItem> findByJira(String jira);
    boolean existsByJira(String jira);
}
