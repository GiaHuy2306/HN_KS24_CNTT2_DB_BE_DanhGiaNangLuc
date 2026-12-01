package vn.rikkei.cinemabox.booking;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) { return service.create(request); }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id) { return service.cancel(id); }
}
