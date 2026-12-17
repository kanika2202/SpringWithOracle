
// Go to Login Page
function goToLogin() {
    window.location.href = "/login.html";
}

// Guest users must login before using protected features
document.querySelectorAll(".protected").forEach(item => {
    item.addEventListener("click", function(event) {
        event.preventDefault();

        alert("Please log in to use this feature.");

        goToLogin();
    });
});

// Category filter
const categoryButtons = document.querySelectorAll(".category");
const videoCards = document.querySelectorAll(".video-card");

categoryButtons.forEach(button => {

    button.addEventListener("click", function() {

        categoryButtons.forEach(btn => {
            btn.classList.remove("active");
        });

        this.classList.add("active");

        const selectedCategory = this.dataset.category;

        videoCards.forEach(card => {

            const videoCategory = card.dataset.category;

            if (
                selectedCategory === "All" ||
                selectedCategory === videoCategory
            ) {
                card.style.display = "block";
            } else {
                card.style.display = "none";
            }

        });

    });

});

// Search videos
const searchInput = document.getElementById("searchInput");

searchInput.addEventListener("input", function() {

    const keyword = this.value.toLowerCase();

    videoCards.forEach(card => {

        const title = card.querySelector("h4")
                           .textContent.toLowerCase();

        const username = card.querySelector("p")
                              .textContent.toLowerCase();

        card.style.display =
            title.includes(keyword) ||
            username.includes(keyword)
                ? "block"
                : "none";

    });

});
