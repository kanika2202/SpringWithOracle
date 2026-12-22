
// ========================================
// GO TO LOGIN
// ========================================

function goToLogin() {
    window.location.href = "/login";
}


// ========================================
// CATEGORY FILTER
// ========================================

const categoryButtons = document.querySelectorAll(".category");
const videoCards = document.querySelectorAll(".video-card");

categoryButtons.forEach(button => {

    button.addEventListener("click", function () {

        categoryButtons.forEach(btn =>
            btn.classList.remove("active")
        );

        this.classList.add("active");

        const selectedCategory = this.dataset.category;

        videoCards.forEach(card => {

            const videoCategory = card.dataset.category;

            card.style.display =
                selectedCategory === "All" ||
                selectedCategory === videoCategory
                    ? "block"
                    : "none";
        });
    });
});


// ========================================
// SEARCH
// ========================================

const searchInput = document.querySelector(".search-box input");

if (searchInput) {

    searchInput.addEventListener("input", function () {

        const keyword = this.value.toLowerCase();

        videoCards.forEach(card => {

            const title =
                card.querySelector("h4")?.textContent.toLowerCase() || "";

            const username =
                card.querySelector(".video-info p")
                    ?.textContent.toLowerCase() || "";

            card.style.display =
                title.includes(keyword) ||
                username.includes(keyword)
                    ? "block"
                    : "none";
        });
    });
}


// ========================================
// VIDEO VIEWER
// ========================================

const viewer = document.getElementById("videoViewer");
const viewerVideo = document.getElementById("viewerVideo");

function openVideo(card) {

    if (!viewer || !viewerVideo) return;

    viewerVideo.src = card.dataset.src || "";

    document.getElementById("viewerTitle").textContent =
        card.dataset.title || "";

    document.getElementById("viewerCaption").textContent =
        card.dataset.caption || "";

    document.getElementById("viewerUser").textContent =
        "@" + (card.dataset.user || "user");

    const followButton = document.getElementById("followAction");

    if (followButton) {
        followButton.dataset.userId = card.dataset.userId || "";
        followButton.classList.remove("following");
        followButton.setAttribute("aria-pressed", "false");
    }

    document.getElementById("viewerViews").textContent =
        (card.dataset.views || 0) + " views";

    viewer.classList.add("open");
    document.body.style.overflow = "hidden";

    viewerVideo.play().catch(() => {});

    refreshFollowStatus();
}


// ========================================
// FOLLOW STATUS
// ========================================

async function refreshFollowStatus() {

    const button = document.getElementById("followAction");

    if (!button) return;

    const followingId = button.dataset.userId;

    if (!followingId) return;

    try {

        const response = await fetch(
            `/api/follows/${followingId}`,
            {
                method: "GET",
                headers: {
                    "Accept": "application/json"
                }
            }
        );

        if (response.status === 401 || response.status === 403) {
            button.disabled = true;
            return;
        }

        if (!response.ok) {
            console.error(
                "Could not load follow status:",
                response.status
            );
            return;
        }

        const result = await response.json();

        setFollowButton(result.following);

    } catch (error) {

        console.error("Could not load follow status.", error);
    }
}


// ========================================
// UPDATE FOLLOW BUTTON UI
// ========================================

function setFollowButton(following) {

    const button = document.getElementById("followAction");

    if (!button) return;

    button.classList.toggle("following", following);

    button.setAttribute(
        "aria-pressed",
        String(following)
    );

    const label = button.querySelector("span:last-child");

    if (label) {
        label.textContent = following
            ? "Following"
            : "Follow";
    }
}


// ========================================
// FOLLOW / UNFOLLOW
// ========================================

document.getElementById("followAction")
    ?.addEventListener("click", async event => {

        const button = event.currentTarget;

        const followingId = button.dataset.userId;

        if (!followingId) {
            alert("User ID is missing.");
            return;
        }

        if (button.dataset.loading === "true") return;

        const isFollowing =
            button.classList.contains("following");

        button.dataset.loading = "true";
        button.disabled = true;

        try {

            const response = await fetch(
                `/api/follows/${followingId}`,
                {
                    method: isFollowing ? "DELETE" : "POST",
                    headers: {
                        "Accept": "application/json"
                    }
                }
            );

            if (response.status === 401 ||
                response.status === 403) {

                window.location.href = "/login";
                return;
            }

            const result = await response.json()
                .catch(() => ({}));

            if (!response.ok) {

                alert(
                    result.message ||
                    `Could not update follow (HTTP ${response.status}).`
                );

                return;
            }

            if (typeof result.following !== "boolean") {
                alert("Follow request succeeded, but the server returned an invalid response.");
                return;
            }

            setFollowButton(result.following);

        } catch (error) {

            console.error("Follow request failed:", error);

            alert("Could not update follow: " + error.message);

        } finally {

            button.dataset.loading = "false";
            button.disabled = false;
        }
    });


// ========================================
// CLOSE VIDEO
// ========================================

function closeVideo() {

    if (!viewer || !viewerVideo) return;

    viewer.classList.remove("open");

    viewerVideo.pause();
    viewerVideo.removeAttribute("src");
    viewerVideo.load();

    document.body.style.overflow = "";
}


// ========================================
// VIDEO CARD EVENTS
// ========================================

videoCards.forEach(card => {

    card.addEventListener("click", () => {
        openVideo(card);
    });

    card.addEventListener("keydown", event => {

        if (event.key === "Enter" || event.key === " ") {

            event.preventDefault();

            openVideo(card);
        }
    });
});

document.getElementById("viewerClose")
    ?.addEventListener("click", closeVideo);

document.addEventListener("keydown", event => {

    if (
        event.key === "Escape" &&
        viewer?.classList.contains("open")
    ) {
        closeVideo();
    }
});


// ========================================
// LIKE BUTTON (UI ONLY - NOT SAVED TO ORACLE)
// ========================================

const likeAction = document.getElementById("likeAction");

likeAction?.addEventListener("click", () => {

    const active =
        likeAction.getAttribute("aria-pressed") === "true";

    likeAction.setAttribute(
        "aria-pressed",
        String(!active)
    );
});


// ========================================
// SAVE BUTTON (UI ONLY - NOT SAVED TO ORACLE)
// ========================================

const saveAction = document.getElementById("saveAction");

saveAction?.addEventListener("click", () => {

    const active =
        saveAction.getAttribute("aria-pressed") === "true";

    saveAction.setAttribute(
        "aria-pressed",
        String(!active)
    );

    const saveCount = document.getElementById("saveCount");

    if (saveCount) {
        saveCount.textContent = active ? "Save" : "Saved";
    }
});


// ========================================
// COMMENT (UI ONLY - NOT SAVED TO ORACLE)
// ========================================

document.getElementById("commentAction")
    ?.addEventListener("click", () => {

        document.getElementById("commentInput")?.focus();
    });

document.getElementById("commentForm")
    ?.addEventListener("submit", event => {

        event.preventDefault();

        const input =
            document.getElementById("commentInput");

        if (!input) return;

        const text = input.value.trim();

        if (!text) return;

        const comment = document.createElement("div");

        comment.className = "comment-item";

        comment.innerHTML = "<strong>@you</strong><p></p>";

        comment.querySelector("p").textContent = text;

        document.querySelector(".comments-list")
            ?.prepend(comment);

        input.value = "";
    });
