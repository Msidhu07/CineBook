/**
 * 
 */

const API_URL = "http://localhost:8080/home";

async function loadMovies(){
	const movieList = document.getElementById("movieList");
	try{
		const response = await fetch(API_URL);
		if(!response.ok){
			throw new Error("Unable to load movies");
		}
		const movies = await response.json();
		
		if(movies.length === 0){
			movieList.innerHTML = "<p>No movies available. </p>";
			return;
		}
		
		movies.forEach(movie => {
			const column = document.createElement("div");
			column.className = "col-md-4 col-lg-3";
			
			const card = document.createElement("div");
			card.className = "card movie-card";
			
			const image = document.createElement("img");
			image.src = movie.posterUrl || "";
			image.alt = movie.title;
			image.className ="card-img top";
			
			const body = document.createElement("div");
			body.className = "card-body";
			
			//
			
			
		})
	}catch(error){
		movieList.textContent = "Unable to load movies. Please try again.";
		console.error(error);
		}
}


//call the method
loadMovies();