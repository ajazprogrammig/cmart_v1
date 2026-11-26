package com.coe.BarcodeController;

public final class ApiRoutes {

    private ApiRoutes() {
        // Prevent instantiation
    }

    // View Routes
    public static final String VIEW_INDEX = "/";
    public static final String VIEW_PRINT_SHEET = "/print-sheet";

    // Base API Routes
    public static final String API_BASE = "/api/barcode";
    public static final String GENERATE = "/generate";
    public static final String SAVE = "/save";

    // Standard CRUD Sub-Routes
    public static final String ID_PARAM = "/{id}";
    public static final String HEADER_CREATED_BY = "X-Created-By";
}
