package vn.rikkei.cinemabox.showtime;

import org.springframework.stereotype.Service;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public RoomResponse getRoomById(Long id){
        Room room = roomRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Không tìm thấy phòng với id này "));
        return RoomResponse.from(room);
    }
}
