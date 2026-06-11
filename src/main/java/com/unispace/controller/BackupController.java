package com.unispace.controller;

import com.unispace.dto.response.ApiResponse;
import com.unispace.service.GoogleDriveBackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Backup", description = "관리자 백업 (Google Drive)")
@RestController
@RequestMapping("/api/admin/backup")
public class BackupController {

    private final GoogleDriveBackupService backupService;

    public BackupController(GoogleDriveBackupService backupService) {
        this.backupService = backupService;
    }

    @Operation(summary = "백업 실행")
    @PostMapping("/run")
    public ResponseEntity<ApiResponse<String>> run() {
        return ResponseEntity.ok(ApiResponse.ok(backupService.backupReservations()));
    }

    @Operation(summary = "백업 파일 목록 (미지원 - 빈 목록)")
    @GetMapping("/files")
    public ResponseEntity<ApiResponse<List<Object>>> files() {
        return ResponseEntity.ok(ApiResponse.ok(List.of()));
    }

    @Operation(summary = "오래된 백업 정리 (미지원)")
    @DeleteMapping("/cleanup")
    public ResponseEntity<ApiResponse<Void>> cleanup() {
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @Operation(summary = "백업 파일 삭제 (미지원)")
    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable String fileId) {
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
