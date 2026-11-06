package com.studyroom.reservation;

import com.studyroom.global.auth.AuthInterceptor;
import com.studyroom.reservation.dto.CreateReservationRequest;
import com.studyroom.reservation.dto.MyReservationResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final MyReservationService myReservationService;

    public ReservationController(ReservationService reservationService, MyReservationService myReservationService) {
        this.reservationService = reservationService;
        this.myReservationService = myReservationService;
    }

    @PostMapping
    public ResponseEntity<Long> reserve(@RequestAttribute(AuthInterceptor.LOGIN_MEMBER_ID) Long memberId,
                                        @RequestBody @Valid CreateReservationRequest request) {
        Long id = reservationService.reserve(memberId, request.roomId(), request.startAt(), request.endAt());
        return ResponseEntity.ok(id);
    }

    @GetMapping("/me")
    public List<MyReservationResponse> myReservations(@RequestAttribute(AuthInterceptor.LOGIN_MEMBER_ID) Long memberId) {
        return myReservationService.findMyReservations(memberId);
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<Void> cancel(@RequestAttribute(AuthInterceptor.LOGIN_MEMBER_ID) Long memberId,
                                       @PathVariable Long reservationId) {
        reservationService.cancel(memberId, reservationId);
        return ResponseEntity.noContent().build();
    }
}
