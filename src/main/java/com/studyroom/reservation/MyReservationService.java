package com.studyroom.reservation;

import com.studyroom.reservation.dto.MyReservationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MyReservationService {

    private final ReservationRepository reservationRepository;

    public MyReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public List<MyReservationResponse> findMyReservations(Long memberId) {
        return reservationRepository.findByMemberId(memberId).stream()
                .map(MyReservationResponse::from)
                .toList();
    }
}
