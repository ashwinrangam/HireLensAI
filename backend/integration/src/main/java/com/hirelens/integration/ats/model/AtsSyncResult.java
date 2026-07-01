package com.hirelens.integration.ats.model;

public record AtsSyncResult(int recordsProcessed, String message) {

    public static AtsSyncResult success(int recordsProcessed) {
        return new AtsSyncResult(recordsProcessed, null);
    }

    public static AtsSyncResult skipped(String message) {
        return new AtsSyncResult(0, message);
    }
}
