package com.aashish.urlshortener.controller;

import com.aashish.urlshortener.dto.ApiResponse;
import com.aashish.urlshortener.dto.UrlRequest;
import com.aashish.urlshortener.dto.UrlResponse;
import com.aashish.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping("/api/urls")
    public ResponseEntity<ApiResponse<UrlResponse>> createShortUrl(
            @Valid @RequestBody UrlRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        UrlResponse response = urlService.createShortUrl(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Short URL created", response));
    }

    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode, HttpServletResponse response) throws IOException {
        String originalUrl = urlService.redirect(shortCode);
        response.sendRedirect(originalUrl);
    }

    @GetMapping("/api/urls/my")
    public ResponseEntity<ApiResponse<List<UrlResponse>>> getMyUrls(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<UrlResponse> urls = urlService.getMyUrls(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("URLs fetched successfully", urls));
    }

    @DeleteMapping("/api/urls/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUrl(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        urlService.deleteUrl(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("URL deleted successfully"));
    }
}
