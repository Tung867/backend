package com.unispace.controller;

import com.unispace.dto.request.ReservationCreateRequest;
import com.unispace.dto.response.ApiResponse;
import com.unispace.dto.response.ReservationView;
import com.unispace.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Tag(name = "Reservation", description = "예약 / 반납 / 조회 (중복 충돌 방지)")
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "공간 예약 (중복 시간대 충돌 방지)")
    @PostMapping
    public ResponseEntity<ApiResponse<ReservationView>> create(Principal principal,
                                                               @Valid @RequestBody ReservationCreateRequest req) {
        var r = reservationService.createWithPurpose(principal.getName(),
                req.spaceId(), req.startTime(), req.endTime(), req.purpose());
        return ResponseEntity.ok(ApiResponse.ok(ReservationView.from(r)));
    }

    @Operation(summary = "내 예약 목록")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ReservationView>>> my(Principal principal) {
        List<ReservationView> list = reservationService.myEntities(principal.getName())
                .stream().map(ReservationView::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @Operation(summary = "공간별 예약 현황")
    @GetMapping("/space/{spaceId}")
    public ResponseEntity<ApiResponse<List<ReservationView>>> bySpace(@PathVariable Long spaceId) {
        List<ReservationView> list = reservationService.spaceEntities(spaceId)
                .stream().map(ReservationView::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @Operation(summary = "예약 취소")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancel(Principal principal, @PathVariable Long id) {
        reservationService.cancel(principal.getName(), id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
