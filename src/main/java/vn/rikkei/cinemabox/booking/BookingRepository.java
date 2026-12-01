package vn.rikkei.cinemabox.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(b.quantity), 0) from Booking b where b.showtime.id = :showtimeId and b.status = 'CONFIRMED'")
    long confirmedQuantityForShowtime(@Param("showtimeId") Long showtimeId);

    List<Booking> findByCustomer_IdAndShowtime_Id(Long customerId, Long showtimeId);
}
