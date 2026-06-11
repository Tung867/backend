package com.unispace.controller;

import com.unispace.dto.request.SpaceCreateRequest;
import com.unispace.dto.response.ApiResponse;
import com.unispace.dto.response.SpaceResponse;
import com.unispace.service.SpaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Space", description = "공간 (건물/유형/상태)")
@RestController
@RequestMapping("/api/spaces")
public class SpaceController {

    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @Operation(summary = "전체 공간 목록")
    @GetMapping
    public ResponseEntity<ApiResponse<List<SpaceResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(spaceService.list()));
    }

    @Operation(summary = "공간 상세")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SpaceResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(spaceService.get(id)));
    }

    @Operation(summary = "공간 생성 (Admin)")
    @PostMapping
    public ResponseEntity<ApiResponse<SpaceResponse>> create(@Valid @RequestBody SpaceCreateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(spaceService.create(req)));
    }

    @Operation(summary = "공간 수정 (Admin)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SpaceResponse>> update(@PathVariable Long id,
                                                             @RequestBody SpaceCreateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(spaceService.update(id, req)));
    }

    @Operation(summary = "공간 상태 변경 (Admin)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<SpaceResponse>> updateStatus(@PathVariable Long id,
                                                                   @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.ok(spaceService.updateStatus(id, status)));
    }
}
