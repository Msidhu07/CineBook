package com.cinebook.controller;

import com.cinebook.entity.Theatre;
import com.cinebook.service.TheatreService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/theatres")
public class TheatreController {
	
    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    // Display all theatres
    @GetMapping
    public String getAllThreate(Model model) {

        model.addAttribute(
            "theatres",
            theatreService.getAllThreate()
        );

        model.addAttribute("theatre", new Theatre());

        return "theatres";
    }

    // Add theatre
    @PostMapping("/save")
    public String saveTheatre(@ModelAttribute Theatre theatre) {

        theatreService.addTheatre(theatre);

        return "redirect:/theatres";
    }

    // Edit theatre page
    @GetMapping("/edit/{id}")
    public String editTheatre(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
            "theatre",
            theatreService.getTheatreById(id)
        );

        return "edit-theatre";
    }

    // Update theatre
    @PostMapping("/update/{id}")
    public String updateTheatre(
            @PathVariable Long id,
            @ModelAttribute Theatre theatre) {

        theatreService.updateTheatre(id, theatre);

        return "redirect:/theatres";
    }

    // Delete theatre
    @GetMapping("/delete/{id}")
    public String deleteTheatre(
            @PathVariable Long id) {

        theatreService.deleteTheatre(id);

        return "redirect:/theatres";
    }
}