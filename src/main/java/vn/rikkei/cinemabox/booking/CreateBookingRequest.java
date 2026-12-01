package vn.rikkei.cinemabox.booking;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateBookingRequest(
        @NotNull(message = "customerId là bắt buộc") @Positive(message = "customerId phải lớn hơn 0") Long customerId,
        @NotNull(message = "showtimeId là bắt buộc") @Positive(message = "showtimeId phải lớn hơn 0") Long showtimeId,
        @NotNull(message = "quantity là bắt buộc") @Min(value = 1, message = "quantity phải từ 1 đến 6") @Max(value = 6, message = "quantity phải từ 1 đến 6") Integer quantity) { }
