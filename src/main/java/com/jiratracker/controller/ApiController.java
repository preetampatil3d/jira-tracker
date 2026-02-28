package com.jiratracker.controller;

import com.jiratracker.model.JiraItem;
import com.jiratracker.service.ExcelService;
import com.jiratracker.service.JiraItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final JiraItemService jiraItemService;
    private final ExcelService excelService;

    // ─── CRUD ────────────────────────────────────────────────────────────────

    @GetMapping("/items")
    public ResponseEntity<List<JiraItem>> getAllItems() {
        return ResponseEntity.ok(jiraItemService.findAll());
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<JiraItem> getItem(@PathVariable Long id) {
        return jiraItemService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/items")
    public ResponseEntity<JiraItem> createItem(@RequestBody JiraItem item) {
        item.setId(null);
        return ResponseEntity.ok(jiraItemService.save(item));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<JiraItem> updateItem(@PathVariable Long id, @RequestBody JiraItem item) {
        return jiraItemService.findById(id)
                .map(existing -> {
                    item.setId(id);
                    return ResponseEntity.ok(jiraItemService.save(item));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Map<String, String>> deleteItem(@PathVariable Long id) {
        if (jiraItemService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        jiraItemService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Item deleted successfully"));
    }

    // ─── EXCEL ───────────────────────────────────────────────────────────────

    @GetMapping("/excel/download")
    public ResponseEntity<byte[]> downloadExcel() throws IOException {
        byte[] bytes = excelService.generateExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"jira-tracker.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @PostMapping("/excel/upload")
    public ResponseEntity<Map<String, Object>> uploadExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No file provided"));
        }
        try {
            List<JiraItem> items = excelService.importExcel(file);
            return ResponseEntity.ok(Map.of(
                    "message", "Excel imported successfully",
                    "count", items.size(),
                    "items", items
            ));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to parse Excel: " + e.getMessage()));
        }
    }
}
