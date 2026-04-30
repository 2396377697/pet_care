package com.petcare.controller;

import com.petcare.common.ApiResponse;
import com.petcare.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final CatalogService catalogService;

    public PublicController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/home")
    public ApiResponse<?> home() {
        return ApiResponse.ok(catalogService.getHome());
    }
}
