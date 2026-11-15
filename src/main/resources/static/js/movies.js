document.addEventListener("DOMContentLoaded", function () {

    const searchInput =
        document.getElementById("movieSearch");

    const movieCards =
        document.querySelectorAll(".movie-card");

    searchInput.addEventListener("input", function () {

        const searchValue =
            searchInput.value.toLowerCase();

        movieCards.forEach(card => {

            const movieName =
                card.querySelector("h5")
                    .textContent.toLowerCase();

            card.parentElement.style.display =
                movieName.includes(searchValue)
                    ? ""
                    : "none";

        });

    });

});
