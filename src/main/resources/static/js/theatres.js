document.addEventListener("DOMContentLoaded", function () {

    const searchInput =
        document.getElementById("theatreSearch");

    const rows =
        document.querySelectorAll("#theatreTable tr");

    searchInput.addEventListener("input", function () {

        const value = this.value.toLowerCase();

        rows.forEach(row => {

            const text = row.innerText.toLowerCase();

            row.style.display =
                text.includes(value) ? "" : "none";

        });

    });

});