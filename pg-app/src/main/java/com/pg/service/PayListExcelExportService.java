package com.pg.service;

import com.pg.api.dto.PageResult;
import com.pg.api.dto.PayListExcelExportRequest;
import com.pg.api.dto.PayListSearchRequest;
import com.pg.util.ExcelExportNumberUtil;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 결제내역 엑셀을 서버에서 페이지 단위로 조회해 스트리밍 통합문서로 만든다.
 * 브라우저가 전체 행을 JSON으로 다시 올리지 않아 한달치 다운로드가 가벼워진다.
 */
@Service
public class PayListExcelExportService {

    static final int MAX_EXPORT_ROWS = 15_000;
    private static final int CHUNK = 500;

    private final PayListService payListService;

    public PayListExcelExportService(PayListService payListService) {
        this.payListService = payListService;
    }

    public byte[] export(PayListExcelExportRequest body, String adminUiLocale, Authentication authentication)
            throws IOException {
        if (body == null || body.getColumns() == null || body.getColumns().isEmpty()) {
            throw new IllegalArgumentException("columns");
        }
        List<PayListExcelExportRequest.Column> columns = new ArrayList<>();
        for (PayListExcelExportRequest.Column col : body.getColumns()) {
            if (col == null || col.getKey() == null) {
                continue;
            }
            String key = col.getKey().trim();
            if (!key.matches("[A-Za-z0-9_]{1,80}")) {
                continue;
            }
            columns.add(col);
            if (columns.size() >= 200) {
                break;
            }
        }
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("columns");
        }
        Set<String> textKeys = new HashSet<>();
        if (body.getTextKeys() != null) {
            for (String k : body.getTextKeys()) {
                if (k != null && !k.isBlank()) {
                    textKeys.add(k.trim());
                }
            }
        }

        Map<String, String> base = stringifySearch(body.getSearch());
        boolean downloadAll = body.isDownloadAll();
        int page = Math.max(1, body.getPage());
        int size = Math.max(1, body.getSize());

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(sanitizeSheetName(body.getSheetName()));
            DataFormat df = wb.createDataFormat();

            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(headerStyle);
            Font hFont = wb.createFont();
            hFont.setBold(true);
            hFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(hFont);

            CellStyle dataCenterStyle = wb.createCellStyle();
            dataCenterStyle.setAlignment(HorizontalAlignment.CENTER);
            dataCenterStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(dataCenterStyle);

            CellStyle dataTextStyle = wb.createCellStyle();
            dataTextStyle.cloneStyleFrom(dataCenterStyle);
            dataTextStyle.setDataFormat(df.getFormat("@"));

            CellStyle intStyle = wb.createCellStyle();
            intStyle.cloneStyleFrom(dataCenterStyle);
            intStyle.setAlignment(HorizontalAlignment.RIGHT);
            intStyle.setDataFormat(df.getFormat("#,##0"));

            CellStyle decStyle = wb.createCellStyle();
            decStyle.cloneStyleFrom(dataCenterStyle);
            decStyle.setAlignment(HorizontalAlignment.RIGHT);
            decStyle.setDataFormat(df.getFormat("#,##0.########"));

            Row header = sheet.createRow(0);
            header.setHeightInPoints(22);
            for (int i = 0; i < columns.size(); i++) {
                Cell cell = header.createCell(i);
                String label = columns.get(i).getLabel();
                cell.setCellValue(label != null ? label : columns.get(i).getKey());
                cell.setCellStyle(headerStyle);
                int width = Math.min(18000, Math.max(3200, ((label != null ? label.length() : 8) + 4) * 256));
                sheet.setColumnWidth(i, width);
            }

            int written = 0;
            int excelRow = 1;
            if (downloadAll) {
                int pageNo = 1;
                while (written < MAX_EXPORT_ROWS) {
                    int want = Math.min(CHUNK, MAX_EXPORT_ROWS - written);
                    List<Map<String, Object>> rows = loadPage(base, pageNo, want, pageNo > 1, adminUiLocale, authentication);
                    excelRow = writeRows(sheet, rows, columns, textKeys, excelRow,
                            dataCenterStyle, dataTextStyle, intStyle, decStyle);
                    written += rows.size();
                    if (rows.size() < want) {
                        break;
                    }
                    pageNo++;
                }
            } else if (size <= 1000) {
                List<Map<String, Object>> rows = loadPage(base, page, Math.min(size, MAX_EXPORT_ROWS), false,
                        adminUiLocale, authentication);
                writeRows(sheet, rows, columns, textKeys, excelRow,
                        dataCenterStyle, dataTextStyle, intStyle, decStyle);
            } else {
                int remaining = Math.min(size, MAX_EXPORT_ROWS);
                int offset = (page - 1) * size;
                int pageNo = offset / CHUNK + 1;
                int skip = offset % CHUNK;
                boolean first = true;
                while (remaining > 0 && written < MAX_EXPORT_ROWS) {
                    int want = CHUNK;
                    List<Map<String, Object>> rows = loadPage(base, pageNo, want, !first, adminUiLocale, authentication);
                    first = false;
                    if (skip > 0) {
                        if (skip >= rows.size()) {
                            break;
                        }
                        rows = rows.subList(skip, rows.size());
                        skip = 0;
                    }
                    if (rows.size() > remaining) {
                        rows = rows.subList(0, remaining);
                    }
                    excelRow = writeRows(sheet, rows, columns, textKeys, excelRow,
                            dataCenterStyle, dataTextStyle, intStyle, decStyle);
                    written += rows.size();
                    remaining -= rows.size();
                    if (rows.size() < want && remaining > 0 && rows.size() == 0) {
                        break;
                    }
                    if (rows.isEmpty()) {
                        break;
                    }
                    pageNo++;
                    if (rows.size() < want && skip == 0 && remaining > 0) {
                        // last partial chunk
                        if (written > 0 && remaining > 0) {
                            // continue only if this chunk was full before trim; otherwise end
                        }
                    }
                    if (remaining <= 0) {
                        break;
                    }
                }
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }

    private List<Map<String, Object>> loadPage(Map<String, String> base, int page, int size, boolean skipCount,
                                               String adminUiLocale, Authentication authentication) {
        Map<String, String> params = new LinkedHashMap<>(base);
        params.put("page", String.valueOf(page));
        params.put("size", String.valueOf(size));
        params.put("skipMeta", "true");
        params.put("listExport", "true");
        PayListSearchRequest req = PayListSearchRequest.fromParams(params);
        req.setAdminUiLocale(adminUiLocale);
        req.setSkipMeta(true);
        req.setListExport(true);
        req.setSkipCount(skipCount);
        req.setSkipPayFollow(true);
        req.setPage(page);
        req.setSize(size);
        PageResult<Map<String, Object>> result = payListService.search(req, authentication);
        if (result == null || result.getList() == null) {
            return List.of();
        }
        return result.getList();
    }

    private static int writeRows(Sheet sheet, List<Map<String, Object>> rows,
                                 List<PayListExcelExportRequest.Column> columns, Set<String> textKeys, int excelRow,
                                 CellStyle dataCenterStyle, CellStyle dataTextStyle, CellStyle intStyle, CellStyle decStyle) {
        if (rows == null) {
            return excelRow;
        }
        for (Map<String, Object> row : rows) {
            Row dataRow = sheet.createRow(excelRow++);
            dataRow.setHeightInPoints(18);
            for (int i = 0; i < columns.size(); i++) {
                String key = columns.get(i).getKey();
                Object raw = row != null ? row.get(key) : null;
                String val = plainCell(raw, key, textKeys);
                Cell cell = dataRow.createCell(i);
                boolean asText = textKeys.contains(key);
                if (asText || val.isEmpty()) {
                    cell.setCellValue(val);
                    cell.setCellStyle(asText ? dataTextStyle : dataCenterStyle);
                } else {
                    Double num = ExcelExportNumberUtil.tryParse(val);
                    if (num != null) {
                        cell.setCellValue(num);
                        cell.setCellStyle(num == Math.rint(num) && Math.abs(num) < 1e15 ? intStyle : decStyle);
                    } else {
                        cell.setCellValue(val);
                        cell.setCellStyle(dataCenterStyle);
                    }
                }
            }
        }
        return excelRow;
    }

    private static String plainCell(Object val, String key, Set<String> textKeys) {
        if (val == null) {
            return "";
        }
        if (textKeys.contains(key)) {
            return String.valueOf(val);
        }
        if (val instanceof Number n) {
            return String.valueOf(n);
        }
        String s = String.valueOf(val);
        Double parsed = ExcelExportNumberUtil.tryParse(s);
        if (parsed != null) {
            return String.valueOf(parsed);
        }
        return s;
    }

    private static Map<String, String> stringifySearch(Map<String, Object> search) {
        Map<String, String> out = new LinkedHashMap<>();
        if (search == null) {
            return out;
        }
        for (Map.Entry<String, Object> e : search.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) {
                continue;
            }
            String k = e.getKey().trim();
            if (k.isEmpty() || "page".equals(k) || "size".equals(k)) {
                continue;
            }
            String v = String.valueOf(e.getValue()).trim();
            if (!v.isEmpty()) {
                out.put(k, v);
            }
        }
        return out;
    }

    private static void setThinBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private static String sanitizeSheetName(String name) {
        if (name == null || name.isBlank()) {
            return "결제내역";
        }
        String n = name.replaceAll("[\\\\/*?\\[\\]:]", "_").trim();
        if (n.length() > 31) {
            n = n.substring(0, 31);
        }
        return n.isEmpty() ? "결제내역" : n;
    }
}
