package com.cinebook.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cinebook.entity.Seat;
import com.cinebook.entity.Screen;
import com.cinebook.repository.ScreenRepository;
import com.cinebook.repository.SeatRepository;

@Service
public class SeatService {

	private final SeatRepository seatRepository;
	private final ScreenRepository screenRepostory;
	public SeatService(SeatRepository seatRepository , ScreenRepository screenRepostory) {
		this.seatRepository = seatRepository;
		this.screenRepostory = screenRepostory;
	}
	
	public List<Seat> getAllSeat(){
		return seatRepository.findAll();
	}
	
	public Seat addSeat(Long screenId, Seat seat) {
		Screen screen = screenRepostory.findById(screenId).orElseThrow(() -> new RuntimeException("SCreen Not Found"));
		if(seatRepository.existsByScreenIdAndSeatNumber(screenId, seat.getSeatNumber())) {
			throw new RuntimeException("Seat already Exist");
		}
		seat.setId(null);
		seat.setScreen(screen);
		return seatRepository.save(seat);
	}
	
	public List<Seat> getSeatByScreen(Long screeId){
		return seatRepository.findByScreenId(screeId);
	}
	
	public void deleteSeat(Long id) {
		if(!seatRepository.existsById(id)) {
			throw new RuntimeException("Seat Not Found");
		}
		
		seatRepository.deleteById(id);
	}
	
}
