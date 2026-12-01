package vn.rikkei.cinemabox.showtime;

import vn.rikkei.cinemabox.movie.Movie;
import vn.rikkei.cinemabox.movie.MovieResponse;

public record RoomResponse (
        Long id,
        String name,
        Integer totalSeats,
        Integer showtimeCount
) {
    public static RoomResponse from(Room r, int showtimeCount) {
        return new RoomResponse(r.getId(), r.getName(), r.getTotalSeats(), showtimeCount);
    }
}
