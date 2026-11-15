package com.cinebook.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cinebook.entity.Screen;
import com.cinebook.entity.Theatre;
import com.cinebook.repository.ScreenRepository;
import com.cinebook.repository.TheatreRepository;

@Service
public class ScreenService {

	//connect to repo
	private final ScreenRepository screenRepository;
	private final TheatreRepository theatreRepository;
	public ScreenService(ScreenRepository screenRepository, TheatreRepository theatreRepository){
		this.screenRepository = screenRepository;
		this.theatreRepository = theatreRepository;
	}
	
	//findAll ,
	public List<Screen> getAllScreens(){
		return screenRepository.findAll();
	}
	
	//add screen
	public Screen addScreen(Long theatreId, Screen screen) {
		Theatre theatre = theatreRepository.findById(theatreId).orElseThrow(()-> new RuntimeException("THeatre Not found"));
		screen.setId(null);
		screen.setTheatre(theatre);
		
		return screenRepository.save(screen);
		
	}
	
	public List<Screen> getScreenByTheatre(Long id){
		return screenRepository.findByTheatreId(id);
	}
	
	//delete
	
}
