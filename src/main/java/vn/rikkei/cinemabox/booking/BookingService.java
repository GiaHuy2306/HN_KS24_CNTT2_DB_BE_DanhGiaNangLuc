package vn.rikkei.cinemabox.booking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.payment.PaymentGateway;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final CustomerRepository customers;
    private final ShowtimeRepository showtimes;
    private final PaymentGateway paymentGateway;

    public BookingService(BookingRepository bookings, CustomerRepository customers,
                          ShowtimeRepository showtimes, PaymentGateway paymentGateway) {
        this.bookings = bookings;
        this.customers = customers;
        this.showtimes = showtimes;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public BookingResponse create(CreateBookingRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + request.customerId()));
        Showtime showtime = showtimes.findByIdForUpdate(request.showtimeId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu id=" + request.showtimeId()));
        if (showtime.getAvailableSeats() < request.quantity())
            throw new NotEnoughSeatsException("Suất chiếu không đủ ghế");

        showtime.setAvailableSeats(showtime.getAvailableSeats() - request.quantity());
        long gross = Math.multiplyExact(showtime.getPrice(), request.quantity().longValue());
        long amount = "GOLD".equals(customer.getMemberLevel()) ? gross * 80 / 100 : gross;
        String paymentRef = paymentGateway.charge(customer.getId(), amount);

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShowtime(showtime);
        booking.setQuantity(request.quantity());
        booking.setTotalAmount(amount);
        booking.setStatus("CONFIRMED");
        booking.setPaymentRef(paymentRef);
        return BookingResponse.from(bookings.save(booking));
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = bookings.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vé id=" + id));
        if (!"CONFIRMED".equals(booking.getStatus()))
            throw new InvalidBookingStateException("Chỉ huỷ được vé CONFIRMED");
        booking.setStatus("CANCELLED");
        Showtime showtime = showtimes.findByIdForUpdate(booking.getShowtime().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu"));
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getQuantity());
        return BookingResponse.from(booking);
    }
}
