package com.amsa.timetable.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CsvPreviewResultDto {
    private String entityType;
    private int totalRows;
    private int validRows;
    private int invalidRows;
    private boolean canImport;
    private List<RowError> errors = new ArrayList<>();
    private List<Map<String, String>> previewRows = new ArrayList<>();

    public static class RowError {
        private int rowNumber;
        private String column;
        private String errorMessage;

        public RowError() {}

        public RowError(int rowNumber, String column, String errorMessage) {
            this.rowNumber = rowNumber;
            this.column = column;
            this.errorMessage = errorMessage;
        }

        public int getRowNumber() { return rowNumber; }
        public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }

        public String getColumn() { return column; }
        public void setColumn(String column) { this.column = column; }

        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }

    public CsvPreviewResultDto() {}

    public CsvPreviewResultDto(String entityType, int totalRows, int validRows, int invalidRows, boolean canImport) {
        this.entityType = entityType;
        this.totalRows = totalRows;
        this.validRows = validRows;
        this.invalidRows = invalidRows;
        this.canImport = canImport;
    }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getValidRows() { return validRows; }
    public void setValidRows(int validRows) { this.validRows = validRows; }

    public int getInvalidRows() { return invalidRows; }
    public void setInvalidRows(int invalidRows) { this.invalidRows = invalidRows; }

    public boolean isCanImport() { return canImport; }
    public void setCanImport(boolean canImport) { this.canImport = canImport; }

    public List<RowError> getErrors() { return errors; }
    public void setErrors(List<RowError> errors) { this.errors = errors; }

    public List<Map<String, String>> getPreviewRows() { return previewRows; }
    public void setPreviewRows(List<Map<String, String>> previewRows) { this.previewRows = previewRows; }
}
