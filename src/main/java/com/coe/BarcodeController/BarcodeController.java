package com.coe.BarcodeController;

import com.coe.BarcodeRequest.BarcodeRequest;
import com.coe.BarcodeService.BarcodeService;
import com.coe.BarcodeService.BarcodeService.GeneratedBarcode;
import com.coe.BarcodeService.RequestLogService;
import com.coe.Entity.Product;
import com.coe.ProductRepository.ProductRepository;
import com.coe.dto.ProductSaveRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Controller
@CrossOrigin(origins = "*")
public class BarcodeController {

    // =========================================================================
    // 0. ALL URLS & CONSTANTS (Defined at top for easy maintenance)
    // =========================================================================
    public static final String VIEW_INDEX = "/";
    public static final String VIEW_PRINT_SHEET = "/print-sheet";

    public static final String API_BASE = "/api/barcode";
    public static final String API_GENERATE = API_BASE + "/generate";
    public static final String API_SAVE = API_BASE + "/save";
    public static final String API_CRUD_BASE = API_BASE + "/products";
    public static final String API_CRUD_BY_ID = API_CRUD_BASE + "/{id}";

    public static final String HEADER_CREATED_BY = "X-Created-By";

    private final BarcodeService barcodeService;
    private final ProductRepository productRepository;
    private final RequestLogService requestLogService;
    private final JsonMapper jsonMapper;

    public BarcodeController(
            BarcodeService barcodeService,
            ProductRepository productRepository,
            RequestLogService requestLogService) {
        this.barcodeService = barcodeService;
        this.productRepository = productRepository;
        this.requestLogService = requestLogService;
        this.jsonMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }

    // Common helper: logs incoming JSON (from Postman or Web) to MySQL & parses DTO/Entity
    private <D> D logAndParse(String endpoint, String rawJson, String createdByHeader, Class<D> targetType) throws Exception {
        requestLogService.logIncomingJson(endpoint, rawJson, createdByHeader);
        return jsonMapper.readValue(rawJson, targetType);
    }

    // =========================================================================
    // 1. PAGE CONTROLLER PART (HTML / Thymeleaf Views)
    // =========================================================================
    @GetMapping(VIEW_INDEX)
    public String indexPage() {
        return "index";
    }

    @GetMapping(VIEW_PRINT_SHEET)
    public String printSheetPage() {
        return "print-sheet";
    }

    // =========================================================================
    // 2. COMMON CRUD PART (Create, Read, Update, Delete for Product)
    // =========================================================================
    @PostMapping(value = API_CRUD_BASE, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Product> crudCreate(
            @RequestBody String rawJson,
            @RequestHeader(value = HEADER_CREATED_BY, required = false) String createdByHeader) throws Exception {

        Product product = logAndParse(API_CRUD_BASE, rawJson, createdByHeader, Product.class);
        Product saved = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping(value = API_CRUD_BASE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Product>> crudGetAll() {
        return ResponseEntity.ok(productRepository.findAll());
    }

    @GetMapping(value = API_CRUD_BY_ID, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Product> crudGetById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(value = API_CRUD_BY_ID, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Product> crudUpdate(
            @PathVariable Long id,
            @RequestBody String rawJson,
            @RequestHeader(value = HEADER_CREATED_BY, required = false) String createdByHeader) throws Exception {

        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Product product = logAndParse(API_CRUD_BASE + "/" + id, rawJson, createdByHeader, Product.class);
        product.setProductId(id);
        Product updated = productRepository.save(product);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping(API_CRUD_BY_ID)
    @ResponseBody
    public ResponseEntity<Void> crudDelete(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // 3. BARCODE CONTROLLER PART (Generate QR & Save Product with QR)
    // =========================================================================
    @PostMapping(value = API_GENERATE, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> generateBarcode(
            @RequestBody String rawJson,
            @RequestHeader(value = HEADER_CREATED_BY, required = false) String createdByHeader) throws Exception {

        BarcodeRequest request = logAndParse(API_GENERATE, rawJson, createdByHeader, BarcodeRequest.class);

        GeneratedBarcode generated = barcodeService.generateBarcode(
                request.getProductName(),
                request.getMrp(),
                request.getSaleAmount()
        );

        return ResponseEntity.ok()
                .header("X-Barcode-ID", generated.getBarcodeId())
                .header("X-Generated-At", generated.getGeneratedAt())
                .contentType(MediaType.IMAGE_PNG)
                .body(generated.getImage());
    }

    @PostMapping(value = API_SAVE, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Product> saveProduct(
            @RequestBody String rawJson,
            @RequestHeader(value = HEADER_CREATED_BY, required = false) String createdByHeader) throws Exception {

        ProductSaveRequest request = logAndParse(API_SAVE, rawJson, createdByHeader, ProductSaveRequest.class);
        Product savedProduct = barcodeService.saveProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }
}