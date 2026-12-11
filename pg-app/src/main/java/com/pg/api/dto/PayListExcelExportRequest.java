package com.pg.api.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 결제내역 엑셀 — 검색 조건과 표시 열만 받아 서버에서 파일을 만든다. */
public class PayListExcelExportRequest {

    private Map<String, Object> search = new LinkedHashMap<>();
    private List<Column> columns = new ArrayList<>();
    private List<String> textKeys = new ArrayList<>();
    private String sheetName = "결제내역";
    private boolean downloadAll;
    private int page = 1;
    private int size = 50;

    public Map<String, Object> getSearch() {
        return search;
    }

    public void setSearch(Map<String, Object> search) {
        this.search = search;
    }

    public List<Column> getColumns() {
        return columns;
    }

    public void setColumns(List<Column> columns) {
        this.columns = columns;
    }

    public List<String> getTextKeys() {
        return textKeys;
    }

    public void setTextKeys(List<String> textKeys) {
        this.textKeys = textKeys;
    }

    public String getSheetName() {
        return sheetName;
    }

    public void setSheetName(String sheetName) {
        this.sheetName = sheetName;
    }

    public boolean isDownloadAll() {
        return downloadAll;
    }

    public void setDownloadAll(boolean downloadAll) {
        this.downloadAll = downloadAll;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public static class Column {
        private String key;
        private String label;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }
    }
}
