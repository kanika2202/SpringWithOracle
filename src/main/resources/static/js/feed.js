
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

let currentId = null;


// ========================================
// CSRF TOKEN
// ========================================

function getCsrfHeaders() {

    const headers = {
        "Accept": "application/json",
        "Content-Type": "application/json"
    };

    const csrf = document.querySelector('input[name="_csrf"]');

    if (csrf) {
        headers["X-CSRF-TOKEN"] = csrf.value;
    }

    return headers;
}


// ========================================
// LOAD LIKE AND COMMENT
// ========================================

async function loadSocial(id) {

    try {

        const response = await fetch(
            `/api/videos/${id}/social`,
            {
                method: "GET",
                headers: {
                    "Accept": "application/json"
                }
            }
        );

        if (!response.ok) {
            throw new Error(
                "Cannot load social data: " + response.status
            );
        }

        const data = await response.json();

        // Prevent old request from updating another video
        if (String(id) !== String(currentId)) return;

        // Display Like Count
        const likeCount = document.getElementById("likeCount");

        if (likeCount) {
            likeCount.textContent = data.likes ?? 0;
        }

        // Display Like Status (if backend returns liked)
        const likeAction = document.getElementById("likeAction");

        if (likeAction && typeof data.liked === "boolean") {
            likeAction.setAttribute(
                "aria-pressed",
                String(data.liked)
            );
        }

        // Display Comment Count
        const comments = data.comments || [];
        const totalComments = comments.length;

        const commentCount = document.getElementById("commentCount");

        if (commentCount) {
            commentCount.textContent = totalComments;
        }

        // Display Comments
        const commentsList =
            document.querySelector(".comments-list");

        if (commentsList) {

            commentsList.replaceChildren();

            comments.forEach(comment => {

                const item = document.createElement("div");
                item.className = "comment-item";

                const username = document.createElement("strong");
                username.textContent =
                    "@" + (comment.username || "user");

                const paragraph = document.createElement("p");
                paragraph.textContent = comment.text || "";

                item.appendChild(username);
                item.appendChild(paragraph);

                commentsList.appendChild(item);
            });
        }

        // Update Comments Heading
        const heading =
            document.querySelector(".comments-heading");

        if (heading) {
            heading.textContent =
                `Comments (${totalComments})`;
        }

    } catch (error) {

        console.error("Load Social Error:", error);
    }
}


// ========================================
// SEND LIKE OR COMMENT TO BACKEND
// ========================================

async function sendSocial(path, body = null) {

    if (!currentId) return false;

    try {

        const response = await fetch(
            `/api/videos/${currentId}/${path}`,
            {
                method: "POST",
                headers: getCsrfHeaders(),
                body: body ? JSON.stringify(body) : null
            }
        );

        if (response.status === 401 ||
            response.status === 403) {

            window.location.href = "/login";
            return false;
        }

        if (!response.ok) {

            const message = await response.text();

            console.error("Social Error:", message);

            alert("Error: " + response.status);

            return false;
        }

        const data = await response.json();

        // Update Like
        if (path === "like") {

            const likeAction =
                document.getElementById("likeAction");

            const likeCount =
                document.getElementById("likeCount");

            if (likeAction) {
                likeAction.setAttribute(
                    "aria-pressed",
                    String(data.liked)
                );
            }

            if (likeCount) {
                likeCount.textContent = data.likes ?? 0;
            }
        }

        // Reload Comments
        if (path === "comments") {
            await loadSocial(currentId);
        }

        return true;

    } catch (error) {

        console.error("Social Error:", error);

        alert("Something went wrong!");

        return false;
    }
}


// ========================================
// CHECK SAVED VIDEO
// ========================================

async function loadSavedStatus(id) {

    try {

        const response = await fetch(
            `/api/videos/${id}/save`,
            {
                method: "GET",
                headers: {
                    "Accept": "application/json"
                }
            }
        );

        if (!response.ok) {
            throw new Error(
                "Cannot check saved status: " + response.status
            );
        }

        const data = await response.json();

        if (String(id) !== String(currentId)) return;

        const saveAction =
            document.getElementById("saveAction");

        const saveCount =
            document.getElementById("saveCount");

        if (saveAction) {
            saveAction.setAttribute(
                "aria-pressed",
                String(data.saved)
            );
        }

        if (saveCount) {
            saveCount.textContent =
                data.saved ? "Saved" : "Save";
        }

    } catch (error) {

        console.error("Load Saved Status Error:", error);
    }
}


// ========================================
// SAVE / UNSAVE VIDEO
// ========================================

async function toggleSave() {

    if (!currentId) return;

    const saveAction =
        document.getElementById("saveAction");

    const saveCount =
        document.getElementById("saveCount");

    if (!saveAction) return;

    const active =
        saveAction.getAttribute("aria-pressed") === "true";

    const method = active ? "DELETE" : "POST";

    try {

        saveAction.disabled = true;

        const response = await fetch(
            `/api/videos/${currentId}/save`,
            {
                method: method,
                headers: getCsrfHeaders()
            }
        );

        if (response.status === 401 ||
            response.status === 403) {

            window.location.href = "/login";
            return;
        }

        if (!response.ok) {

            const message = await response.text();

            console.error("Save Error:", message);

            alert(
                "Cannot save video. Error: " + response.status
            );

            return;
        }

        const data = await response.json();

        saveAction.setAttribute(
            "aria-pressed",
            String(data.saved)
        );

        if (saveCount) {
            saveCount.textContent =
                data.saved ? "Saved" : "Save";
        }

    } catch (error) {

        console.error("Save Video Error:", error);

        alert("Something went wrong!");

    } finally {

        saveAction.disabled = false;
    }
}


// ========================================
// FOLLOW STATUS
// ========================================

async function refreshFollowStatus() {

    const button =
        document.getElementById("followAction");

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

        if (response.status === 401 ||
            response.status === 403) {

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

        // Check that the viewer still shows the same user
        if (button.dataset.userId !== followingId) return;

        setFollowButton(result.following);

    } catch (error) {

        console.error(
            "Could not load follow status.",
            error
        );
    }
}


// ========================================
// UPDATE FOLLOW BUTTON UI
// ========================================

function setFollowButton(following) {

    const button =
        document.getElementById("followAction");

    if (!button) return;

    button.classList.toggle("following", following);

    button.setAttribute(
        "aria-pressed",
        String(following)
    );

    const label =
        button.querySelector("span:last-child");

    if (label) {
        label.textContent =
            following ? "Following" : "Follow";
    }
}


// ========================================
// FOLLOW / UNFOLLOW
// ========================================

document.getElementById("followAction")
    ?.addEventListener("click", async event => {

        event.stopPropagation();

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
                    headers: getCsrfHeaders()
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

                alert(
                    "Follow request succeeded, but the server returned an invalid response."
                );

                return;
            }

            setFollowButton(result.following);

        } catch (error) {

            console.error("Follow request failed:", error);

            alert(
                "Could not update follow: " + error.message
            );

        } finally {

            button.dataset.loading = "false";
            button.disabled = false;
        }
    });


// ========================================
// OPEN VIDEO
// ========================================

function openVideo(card) {

    if (!viewer || !viewerVideo) return;

    currentId = card.dataset.id;

    if (!currentId) {

        console.error("Video ID not found!");

        return;
    }

    // Video Source
    viewerVideo.src = card.dataset.src || "";

    // Video Title
    document.getElementById("viewerTitle").textContent =
        card.dataset.title || "";

    // Video Caption
    document.getElementById("viewerCaption").textContent =
        card.dataset.caption || "";

    // Username
    document.getElementById("viewerUser").textContent =
        "@" + (card.dataset.user || "user");

    // Views
    document.getElementById("viewerViews").textContent =
        (card.dataset.views || 0) + " views";

    // Follow Button
    const followButton =
        document.getElementById("followAction");

    if (followButton) {

        followButton.dataset.userId =
            card.dataset.userId || "";

        followButton.disabled = false;

        followButton.classList.remove("following");

        followButton.setAttribute(
            "aria-pressed",
            "false"
        );
    }

    // Reset Like
    const likeAction =
        document.getElementById("likeAction");

    if (likeAction) {
        likeAction.setAttribute(
            "aria-pressed",
            "false"
        );
    }

    const likeCount =
        document.getElementById("likeCount");

    if (likeCount) {
        likeCount.textContent = "0";
    }

    // Reset Comment
    const commentCount =
        document.getElementById("commentCount");

    if (commentCount) {
        commentCount.textContent = "0";
    }

    const heading =
        document.querySelector(".comments-heading");

    if (heading) {
        heading.textContent = "Comments (0)";
    }

    const commentsList =
        document.querySelector(".comments-list");

    if (commentsList) {
        commentsList.replaceChildren();
    }

    const input =
        document.getElementById("commentInput");

    if (input) {
        input.value = "";
    }

    // Reset Save
    const saveAction =
        document.getElementById("saveAction");

    if (saveAction) {
        saveAction.setAttribute(
            "aria-pressed",
            "false"
        );
    }

    const saveCount =
        document.getElementById("saveCount");

    if (saveCount) {
        saveCount.textContent = "Save";
    }

    // Show Viewer
    viewer.classList.add("open");

    document.body.style.overflow = "hidden";

    viewerVideo.play().catch(() => {});

    // Load data from Backend
    loadSocial(currentId);

    loadSavedStatus(currentId);

    refreshFollowStatus();
}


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

    currentId = null;
}


// ========================================
// VIDEO CARD EVENTS
// ========================================

videoCards.forEach(card => {

    card.addEventListener("click", () => {
        openVideo(card);
    });

    card.addEventListener("keydown", event => {

        if (event.key === "Enter" ||
            event.key === " ") {

            event.preventDefault();

            openVideo(card);
        }
    });
});


// ========================================
// CLOSE BUTTON
// ========================================

document.getElementById("viewerClose")
    ?.addEventListener("click", closeVideo);


// ========================================
// ESCAPE KEY
// ========================================

document.addEventListener("keydown", event => {

    if (
        event.key === "Escape" &&
        viewer?.classList.contains("open")
    ) {

        closeVideo();
    }
});


// ========================================
// LIKE BUTTON
// ========================================

document.getElementById("likeAction")
    ?.addEventListener("click", async event => {

        event.stopPropagation();

        await sendSocial("like");
    });


// ========================================
// SAVE BUTTON
// ========================================

document.getElementById("saveAction")
    ?.addEventListener("click", async event => {

        event.stopPropagation();

        await toggleSave();
    });


// ========================================
// COMMENT BUTTON
// ========================================

document.getElementById("commentAction")
    ?.addEventListener("click", event => {

        event.stopPropagation();

        document.getElementById("commentInput")?.focus();
    });


// ========================================
// SEND COMMENT
// ========================================

document.getElementById("commentForm")
    ?.addEventListener("submit", async event => {

        event.preventDefault();

        event.stopPropagation();

        const input =
            document.getElementById("commentInput");

        if (!input) return;

        const text = input.value.trim();

        if (!text) return;

        const success = await sendSocial(
            "comments",
            {
                text: text
            }
        );

        if (success) {
            input.value = "";
        }
    });
