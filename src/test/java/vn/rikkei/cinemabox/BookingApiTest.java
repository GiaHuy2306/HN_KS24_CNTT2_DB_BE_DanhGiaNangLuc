package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import vn.rikkei.cinemabox.booking.BookingService;
import vn.rikkei.cinemabox.booking.CreateBookingRequest;
import vn.rikkei.cinemabox.booking.NotEnoughSeatsException;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTest {
    @Autowired MockMvc mvc;
    @Autowired ShowtimeRepository showtimes;
    @Autowired BookingRepository bookings;
    @Autowired BookingService bookingService;

    @Test
    void paymentRefused_rollsBackSeatsAndBooking() throws Exception {
        int seatsBefore = showtimes.findById(14L).orElseThrow().getAvailableSeats();
        long bookingsBefore = bookings.count();

        mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":14,\"quantity\":5}"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        assertEquals(seatsBefore, showtimes.findById(14L).orElseThrow().getAvailableSeats());
        assertEquals(bookingsBefore, bookings.count());
    }

    @Test
    void goldBooking_appliesDiscountAndCanBeCancelled() throws Exception {
        int seatsBefore = showtimes.findById(12L).orElseThrow().getAvailableSeats();
        String response = mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"showtimeId\":12,\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(96000))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentRef").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        long id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(response).get("id").asLong();

        mvc.perform(post("/api/bookings/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertNotNull(bookings.findById(id).orElseThrow().getPaymentRef());
        assertEquals(seatsBefore, showtimes.findById(12L).orElseThrow().getAvailableSeats());
    }

    @Test
    void simultaneousRequests_neverSellMoreThanAvailable() throws Exception {
        var showtime = showtimes.findById(12L).orElseThrow();
        int originalSeats = showtime.getAvailableSeats();
        showtime.setAvailableSeats(3);
        showtimes.saveAndFlush(showtime);
        long confirmedBefore = bookings.findAll().stream()
                .filter(b -> b.getShowtime().getId().equals(12L) && b.getStatus().equals("CONFIRMED"))
                .mapToLong(b -> b.getQuantity()).sum();

        var pool = Executors.newFixedThreadPool(8);
        AtomicInteger succeeded = new AtomicInteger();
        try {
            var tasks = java.util.stream.IntStream.range(0, 8).<Runnable>mapToObj(i -> () -> {
                try {
                    bookingService.create(new CreateBookingRequest(2L, 12L, 1));
                    succeeded.incrementAndGet();
                } catch (NotEnoughSeatsException expected) {
                    // The remaining requests must see the committed seat count.
                }
            }).toList();
            for (Runnable task : tasks) pool.submit(task);
            pool.shutdown();
            assertTrue(pool.awaitTermination(20, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
        assertEquals(3, succeeded.get());
        assertEquals(0, showtimes.findById(12L).orElseThrow().getAvailableSeats());
        long confirmedAfter = bookings.findAll().stream()
                .filter(b -> b.getShowtime().getId().equals(12L) && b.getStatus().equals("CONFIRMED"))
                .mapToLong(b -> b.getQuantity()).sum();
        assertEquals(confirmedBefore + 3, confirmedAfter);
        var restored = showtimes.findById(12L).orElseThrow();
        restored.setAvailableSeats(originalSeats);
        showtimes.saveAndFlush(restored);
    }
}
