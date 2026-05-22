package com.fyr.finapp.adapters.driving.http;

import com.fyr.finapp.adapters.driving.http.admin.AdminMetricsQueryService;
import com.fyr.finapp.adapters.driving.http.dto.AdminMetricsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.base-path}/admin/metrics")
class AdminMetricsController {
    private final AdminMetricsQueryService adminMetricsQueryService;

    @PreAuthorize("isAuthenticated() and @adminMetricsAccess.canRead(authentication)")
    @GetMapping
    ResponseEntity<AdminMetricsResponse> get() {
        return ResponseEntity.ok(adminMetricsQueryService.get());
    }
}
