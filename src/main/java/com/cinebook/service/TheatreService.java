package com.cinebook.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cinebook.entity.Theatre;
import com.cinebook.repository.TheatreRepository;

@Service
public class TheatreService {

	// connect to Repo or configure to repo
	private final TheatreRepository repository;
	public TheatreService(TheatreRepository repository) {
		this.repository = repository;
	}
	
	public List<Theatre> getAllThreate(){
		return repository.findAll();
	}
	public Theatre getTheatreById(Long id) {
		return repository.findById(id).orElseThrow(() -> new RuntimeException("Theatre Not Found"));
	}
	
	//add theatre
	public Theatre addTheatre(Theatre theatre) {
		theatre.setId(null);
		return repository.save(theatre);
	}
	public Theatre updateTheatre(Long id, Theatre theatre) {
		
		Theatre existing = getTheatreById(id);
	
		existing.setName(theatre.getName());
		existing.setCity(theatre.getCity());
		existing.setAddress(theatre.getAddress());
		
		return repository.save(existing);
	}
	
	public void deleteTheatre(Long id) {
		if(!repository.existsById(id)) {
			throw new RuntimeException("Theatre Not found");
		}
		repository.deleteById(id);
	}
	
	//find by city
	public List<Theatre> getByCity(String city){
		return repository.findByCityIgnoreCase(city);
	}
	
}
