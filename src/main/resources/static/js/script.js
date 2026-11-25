/* =========================================
   CINEBOOK - COMPLETE JAVASCRIPT
========================================= */

const MOVIE_API = "/api/movies";
const THEATRE_API = "/api/theatres";

const NO_POSTER =
    "https://placehold.co/400x600/202020/ffffff?text=No+Poster";


/* =========================================
   AUTHENTICATION HELPERS
========================================= */

function isUserLoggedIn() {

    const token =
        localStorage.getItem("token") ||
        localStorage.getItem("authToken") ||
        localStorage.getItem("cinebookToken") ||
        sessionStorage.getItem("token") ||
        sessionStorage.getItem("authToken");

    const user =
        localStorage.getItem("loggedInUser") ||
        localStorage.getItem("currentUser") ||
        sessionStorage.getItem("loggedInUser");

    return Boolean(token || user);
}


/* =========================================
   COMMON FUNCTION
========================================= */

function escapeHTML(value) {

    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}


/* =========================================
   MOVIES - LOAD
========================================= */

async function loadMovies() {

    const movieList = document.getElementById("movie-list");

    if (!movieList) {
        console.error("movie-list element not found");
        return;
    }

    movieList.innerHTML = "<p>Loading movies...</p>";

    try {

        const response = await fetch(MOVIE_API);

        if (!response.ok) {
            throw new Error("HTTP Error: " + response.status);
        }

        const movies = await response.json();

        console.log("MOVIES DATA:", movies);

        displayMovies(movies);

    } catch (error) {

        console.error("Movie loading error:", error);

        movieList.innerHTML =
            '<p class="text-danger">Unable to load movies.</p>';
    }
}


/* =========================================
   MOVIES - DISPLAY
========================================= */

function displayMovies(movies) {

    const movieList = document.getElementById("movie-list");

    if (!movieList) {
        console.error("movie-list element not found");
        return;
    }

    if (!Array.isArray(movies) || movies.length === 0) {
        movieList.innerHTML = "<p>No movies available.</p>";
        return;
    }

    movieList.innerHTML = movies.map(movie => {

        const id = Number(movie.id ?? movie.movieId);

        const poster = String(
            movie.posterUrl ?? movie.poster_url ?? ""
        ).trim();

        const duration =
            movie.durationMinutes ?? movie.duration_minutes ?? "";

        const posterImage = poster
            ? escapeHTML(poster)
            : NO_POSTER;

        return `
            <div class="col-md-6 col-lg-4 col-xl-3">
                <div class="movie-card h-100">

                    <img
                        src="${posterImage}"
                        alt="${escapeHTML(movie.title || "Movie Poster")}"
                        class="movie-poster"
                        loading="lazy"
                        onerror="this.onerror=null; this.src='${NO_POSTER}';"
                    >

                    <div class="movie-card-body">

                        <h4>${escapeHTML(movie.title || "")}</h4>

                        <p>${escapeHTML(movie.description || "")}</p>

                        <p>
                            <strong>Genre:</strong>
                            ${escapeHTML(movie.genre || "N/A")}
                        </p>

                        <p>
                            <strong>Duration:</strong>
                            ${escapeHTML(duration || "N/A")} minutes
                        </p>

                        <p>
                            <strong>Price:</strong>
                            ₹${escapeHTML(movie.price ?? "0")}
                        </p>

                        <button
                            class="btn btn-danger w-100"
                            onclick="bookTickets(${id})">
                            Book Tickets
                        </button>

                    </div>
                </div>
            </div>
        `;

    }).join("");
}


/* =========================================
   BOOK TICKETS - SESSION PROTECTION
========================================= */

async function bookTickets(movieId) {

    // Validate movie ID
    if (!Number.isInteger(movieId) || movieId <= 0) {
        alert("Invalid movie ID");
        return;
    }

    const bookingPage = `/movies/${movieId}`;

    try {

        // Check the actual backend session
        const response = await fetch("/api/users/session", {
            method: "GET",
            credentials: "include"
        });

        if (response.ok) {

            // User is authenticated
            window.location.href = bookingPage;

        } else {

            // Save the movie page for after login
            sessionStorage.setItem(
                "bookingRedirect",
                bookingPage
            );

            // Redirect unauthenticated user to login
            window.location.href = "/login";
        }

    } catch (error) {

        console.error("Session verification failed:", error);

        // Save the destination
        sessionStorage.setItem(
            "bookingRedirect",
            bookingPage
        );

        // If session cannot be checked, ask user to login
        window.location.href = "/login";
    }
}
/* =========================================
   THEATRES - LOAD
========================================= */

async function loadTheatres() {

    const theatreList = document.getElementById("theatre-list");

    if (!theatreList) {
        console.error("theatre-list element not found");
        return;
    }

    theatreList.innerHTML = "<p>Loading theatres...</p>";

    try {

        const response = await fetch(THEATRE_API);

        if (!response.ok) {
            throw new Error("HTTP Error: " + response.status);
        }

        const theatres = await response.json();

        console.log("THEATRE DATA:", theatres);

        displayTheatres(theatres);

    } catch (error) {

        console.error("Theatre loading error:", error);

        theatreList.innerHTML =
            '<p class="text-danger">Unable to load theatres.</p>';
    }
}


/* =========================================
   THEATRES - DISPLAY
========================================= */

function displayTheatres(theatres) {

    const theatreList = document.getElementById("theatre-list");

    if (!theatreList) return;

    if (!Array.isArray(theatres) || theatres.length === 0) {

        theatreList.innerHTML =
            '<p class="text-white">No theatres available.</p>';

        return;
    }

    theatreList.innerHTML = theatres.map(theatre => {

        const id = Number(theatre.id ?? theatre.theatreId);

        return `
            <div class="col-md-6 col-lg-4">
                <div class="theatre-card h-100">

                    <div class="theatre-card-body">

                        <h4>${escapeHTML(theatre.name || "")}</h4>

                        <p>
                            <strong>City:</strong>
                            ${escapeHTML(theatre.city || "")}
                        </p>

                        <p>
                            <strong>Address:</strong>
                            ${escapeHTML(theatre.address || "")}
                        </p>

                        <div class="theatre-actions">

                            <button
                                class="btn btn-warning"
                                onclick="editTheatre(${id})">
                                Edit
                            </button>

                            <button
                                class="btn btn-danger"
                                onclick="deleteTheatre(${id})">
                                Delete
                            </button>

                        </div>

                    </div>
                </div>
            </div>
        `;

    }).join("");
}


/* =========================================
   THEATRES - ADD
========================================= */

function setupAddTheatre() {

    const theatreForm = document.getElementById("theatreForm");

    if (!theatreForm) return;

    theatreForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const theatre = {
            name: document.getElementById("theatreName").value.trim(),
            city: document.getElementById("theatreCity").value.trim(),
            address: document.getElementById("theatreAddress").value.trim()
        };

        try {

            const response = await fetch(THEATRE_API, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(theatre)
            });

            if (!response.ok) {
                throw new Error(await response.text());
            }

            this.reset();

            const modal = document.getElementById("addTheatreModal");

            if (modal) {
                bootstrap.Modal.getOrCreateInstance(modal).hide();
            }

            await loadTheatres();

            alert("Theatre added successfully!");

        } catch (error) {

            console.error("Add theatre error:", error);
            alert("Failed to add theatre.");
        }
    });
}


/* =========================================
   THEATRES - EDIT
========================================= */

async function editTheatre(id) {

    try {

        const response = await fetch(`${THEATRE_API}/${id}`);

        if (!response.ok) {
            throw new Error("Theatre not found");
        }

        const theatre = await response.json();

        document.getElementById("editTheatreId").value = id;

        document.getElementById("editTheatreName").value =
            theatre.name || "";

        document.getElementById("editTheatreCity").value =
            theatre.city || "";

        document.getElementById("editTheatreAddress").value =
            theatre.address || "";

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("editTheatreModal")
        ).show();

    } catch (error) {

        console.error("Edit theatre error:", error);
        alert("Unable to open theatre details.");
    }
}


/* =========================================
   THEATRES - UPDATE
========================================= */

function setupEditTheatre() {

    const editForm = document.getElementById("editTheatreForm");

    if (!editForm) return;

    editForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const id = document.getElementById("editTheatreId").value;

        const theatre = {
            name: document.getElementById("editTheatreName").value.trim(),
            city: document.getElementById("editTheatreCity").value.trim(),
            address: document.getElementById("editTheatreAddress").value.trim()
        };

        try {

            const response = await fetch(`${THEATRE_API}/${id}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(theatre)
            });

            if (!response.ok) {
                throw new Error("Failed to update theatre");
            }

            bootstrap.Modal.getOrCreateInstance(
                document.getElementById("editTheatreModal")
            ).hide();

            await loadTheatres();

            alert("Theatre updated successfully!");

        } catch (error) {

            console.error("Update theatre error:", error);
            alert("Unable to update theatre.");
        }
    });
}


/* =========================================
   THEATRES - DELETE
========================================= */

async function deleteTheatre(id) {

    if (!confirm("Are you sure you want to delete this theatre?")) {
        return;
    }

    try {

        const response = await fetch(`${THEATRE_API}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Failed to delete theatre");
        }

        await loadTheatres();

        alert("Theatre deleted successfully!");

    } catch (error) {

        console.error("Delete theatre error:", error);
        alert("Unable to delete theatre.");
    }
}


/* =========================================
   THEATRES - SEARCH
========================================= */

function setupTheatreSearch() {

    const searchInput = document.getElementById("theatreSearch");

    if (!searchInput) return;

    searchInput.addEventListener("input", async function() {

        const searchText = this.value.toLowerCase();

        try {

            const response = await fetch(THEATRE_API);

            if (!response.ok) {
                throw new Error("Unable to search theatres");
            }

            const theatres = await response.json();

            const filteredTheatres = theatres.filter(theatre =>

                (theatre.name || "").toLowerCase().includes(searchText) ||

                (theatre.city || "").toLowerCase().includes(searchText)

            );

            displayTheatres(filteredTheatres);

        } catch (error) {

            console.error("Theatre search error:", error);
        }
    });
}


/* =========================================
   INITIALIZE APPLICATION
========================================= */

document.addEventListener("DOMContentLoaded", function() {

    console.log("CineBook JavaScript loaded");

    loadMovies();
    loadTheatres();

    setupAddTheatre();
    setupEditTheatre();
    setupTheatreSearch();

});