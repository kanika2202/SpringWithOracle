
// Go to Login Page
function goToLogin() {
    window.location.href = "/login";
}

const categoryButtons = document.querySelectorAll(".category");
const videoCards = document.querySelectorAll(".video-card");

categoryButtons.forEach(button => {
    button.addEventListener("click", function () {
        categoryButtons.forEach(btn => btn.classList.remove("active"));
        this.classList.add("active");

        const selectedCategory = this.dataset.category;
        videoCards.forEach(card => {
            const videoCategory = card.dataset.category;
            card.style.display =
                selectedCategory === "All" || selectedCategory === videoCategory
                    ? "block"
                    : "none";
        });
    });
});

const searchInput = document.querySelector(".search-box input");
if (searchInput) {
    searchInput.addEventListener("input", function () {
        const keyword = this.value.toLowerCase();
        videoCards.forEach(card => {
            const title = card.querySelector("h4")?.textContent.toLowerCase() || "";
            const username = card.querySelector(".video-info p")?.textContent.toLowerCase() || "";
            card.style.display =
                title.includes(keyword) || username.includes(keyword) ? "block" : "none";
        });
    });
}

const viewer = document.getElementById("videoViewer");
const viewerVideo = document.getElementById("viewerVideo");

function openVideo(card) {
    viewerVideo.src = card.dataset.src;
    document.getElementById("viewerTitle").textContent = card.dataset.title || "";
    document.getElementById("viewerCaption").textContent = card.dataset.caption || "";
    document.getElementById("viewerUser").textContent = "@" + (card.dataset.user || "user");
    document.getElementById("viewerViews").textContent =
        (card.dataset.views || 0) + " views";
    viewer.classList.add("open");
    document.body.style.overflow = "hidden";
    viewerVideo.play().catch(() => {});
}

function closeVideo() {
    viewer.classList.remove("open");
    viewerVideo.pause();
    viewerVideo.removeAttribute("src");
    viewerVideo.load();
    document.body.style.overflow = "";
}

videoCards.forEach(card => {
    card.addEventListener("click", () => openVideo(card));
    card.addEventListener("keydown", event => {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            openVideo(card);
        }
    });
});

document.getElementById("viewerClose")?.addEventListener("click", closeVideo);
document.addEventListener("keydown", event => {
    if (event.key === "Escape" && viewer?.classList.contains("open")) closeVideo();
});

const likeAction = document.getElementById("likeAction");
likeAction?.addEventListener("click", () => {
    const active = likeAction.getAttribute("aria-pressed") === "true";
    likeAction.setAttribute("aria-pressed", String(!active));
});

const saveAction = document.getElementById("saveAction");
saveAction?.addEventListener("click", () => {
    const active = saveAction.getAttribute("aria-pressed") === "true";
    saveAction.setAttribute("aria-pressed", String(!active));
    document.getElementById("saveCount").textContent = active ? "Save" : "Saved";
});

document.getElementById("followAction")?.addEventListener("click", event => {
    const button = event.currentTarget;
    const following = button.classList.toggle("following");
    button.querySelector("span:last-child").textContent = following ? "Following" : "Follow";
});

document.getElementById("commentAction")?.addEventListener("click", () => {
    document.getElementById("commentInput")?.focus();
});

document.getElementById("commentForm")?.addEventListener("submit", event => {
    event.preventDefault();
    const input = document.getElementById("commentInput");
    const text = input.value.trim();
    if (!text) return;

    const comment = document.createElement("div");
    comment.className = "comment-item";
    comment.innerHTML = "<strong>@you</strong><p></p>";
    comment.querySelector("p").textContent = text;
    document.querySelector(".comments-list")?.prepend(comment);
    input.value = "";
});
