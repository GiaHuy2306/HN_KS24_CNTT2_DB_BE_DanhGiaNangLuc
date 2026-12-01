package vn.rikkei.cinemabox.showtime;

import org.springframework.stereotype.Service;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id){
        Room room = roomRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Không tìm thấy phòng id=" + id));
        return RoomResponse.from(room, Math.toIntExact(roomRepository.countShowtimes(id)));
    }
}
