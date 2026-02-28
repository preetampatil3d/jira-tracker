package com.jiratracker.service;

import com.jiratracker.model.JiraItem;
import com.jiratracker.repository.JiraItemRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelService {

    private final JiraItemRepository repository;

    private static final String[] HEADERS = {"JIRA", "Description", "Start Date", "End Date", "Status"};

    public byte[] generateExcel() throws IOException {
        List<JiraItem> items = repository.findAll();

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("JIRA Tracker");

            // Header style
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)41, (byte)128, (byte)185}, null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Data cell style
            XSSFCellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            // Date style
            XSSFCellStyle dateStyle = workbook.createCellStyle();
            dateStyle.cloneStyleFrom(dataStyle);
            CreationHelper createHelper = workbook.getCreationHelper();
            dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd"));

            // Create header row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 5000);
            }
            sheet.setColumnWidth(1, 10000); // wider for description

            // Create data rows
            int rowIdx = 1;
            for (JiraItem item : items) {
                Row row = sheet.createRow(rowIdx++);

                Cell c0 = row.createCell(0);
                c0.setCellValue(item.getJira() != null ? item.getJira() : "");
                c0.setCellStyle(dataStyle);

                Cell c1 = row.createCell(1);
                c1.setCellValue(item.getDescription() != null ? item.getDescription() : "");
                c1.setCellStyle(dataStyle);

                Cell c2 = row.createCell(2);
                if (item.getStartDate() != null) {
                    c2.setCellValue(item.getStartDate().toString());
                }
                c2.setCellStyle(dataStyle);

                Cell c3 = row.createCell(3);
                if (item.getEndDate() != null) {
                    c3.setCellValue(item.getEndDate().toString());
                }
                c3.setCellStyle(dataStyle);

                Cell c4 = row.createCell(4);
                c4.setCellValue(item.getStatus() != null ? item.getStatus().name() : "");
                c4.setCellStyle(dataStyle);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public List<JiraItem> importExcel(MultipartFile file) throws IOException {
        List<JiraItem> savedItems = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            boolean firstRow = true;

            for (Row row : sheet) {
                if (firstRow) { firstRow = false; continue; } // skip header
                if (isRowEmpty(row)) continue;

                String jira = getCellStringValue(row.getCell(0));
                if (jira == null || jira.trim().isEmpty()) continue;

                JiraItem item = repository.findByJira(jira.trim())
                        .orElse(new JiraItem());
                item.setJira(jira.trim());
                item.setDescription(getCellStringValue(row.getCell(1)));
                item.setStartDate(parseDateCell(row.getCell(2)));
                item.setEndDate(parseDateCell(row.getCell(3)));

                String statusStr = getCellStringValue(row.getCell(4));
                if (statusStr != null && !statusStr.isEmpty()) {
                    try {
                        item.setStatus(JiraItem.Status.valueOf(statusStr.trim().toUpperCase().replace(" ", "_")));
                    } catch (IllegalArgumentException e) {
                        item.setStatus(JiraItem.Status.OPEN);
                    }
                }

                savedItems.add(repository.save(item));
            }
        }
        return savedItems;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                    : String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private LocalDate parseDateCell(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                return cell.getLocalDateTimeCellValue().toLocalDate();
            } else {
                String s = getCellStringValue(cell);
                return (s != null && !s.isEmpty()) ? LocalDate.parse(s) : null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) return false;
        }
        return true;
    }
}
