-- I2. Suất chiếu buổi tối còn ghế (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
select 	m.title, 
	r.name AS room_name, 
	s.start_time, 
	s.available_seats
from showtimes s
join movies m on s.movie_id = m.id
join rooms r on s.room_id = r.id
where time(s.start_time) between '18:00:00' and '25:59:59'
order by s.start_time asc, room_name asc;