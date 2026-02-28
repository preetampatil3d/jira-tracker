package com.jiratracker.controller;

import com.jiratracker.model.JiraItem;
import com.jiratracker.service.ExcelService;
import com.jiratracker.service.JiraItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final JiraItemService jiraItemService;
    private final ExcelService excelService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("items", jiraItemService.findAll());
        model.addAttribute("statuses", JiraItem.Status.values());
        return "dashboard";
    }

    @GetMapping("/item/new")
    public String newItemForm(Model model) {
        model.addAttribute("item", new JiraItem());
        model.addAttribute("statuses", JiraItem.Status.values());
        model.addAttribute("isNew", true);
        return "item-form";
    }

    @GetMapping("/item/edit/{id}")
    public String editItemForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return jiraItemService.findById(id)
                .map(item -> {
                    model.addAttribute("item", item);
                    model.addAttribute("statuses", JiraItem.Status.values());
                    model.addAttribute("isNew", false);
                    return "item-form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("error", "Item not found with id: " + id);
                    return "redirect:/dashboard";
                });
    }

    @PostMapping("/item/save")
    public String saveItem(@ModelAttribute JiraItem item, RedirectAttributes ra) {
        jiraItemService.save(item);
        ra.addFlashAttribute("success", "Item saved successfully!");
        return "redirect:/dashboard";
    }

    @PostMapping("/item/delete/{id}")
    public String deleteItem(@PathVariable Long id, RedirectAttributes ra) {
        jiraItemService.deleteById(id);
        ra.addFlashAttribute("success", "Item deleted successfully!");
        return "redirect:/dashboard";
    }

    @PostMapping("/upload")
    public String uploadExcel(@RequestParam("file") MultipartFile file, RedirectAttributes ra) {
        if (file.isEmpty()) {
            ra.addFlashAttribute("error", "Please select a file to upload.");
            return "redirect:/dashboard";
        }
        try {
            var items = excelService.importExcel(file);
            ra.addFlashAttribute("success", "Successfully imported " + items.size() + " items from Excel.");
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Failed to import Excel: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadExcel() throws IOException {
        byte[] excelBytes = excelService.generateExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"jira-tracker.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }
}
