
let currentId = null;

const viewer = document.getElementById("videoViewer");
const viewerVideo = document.getElementById("viewerVideo");

async function loadSocial(id) {

    const res = await fetch(`/api/videos/${id}/social`);

    if (!res.ok || String(id) !== String(currentId)) {
        console.error("Cannot load social data:", res.status);
        return;
    }

    const data = await res.json();

    // Update Like count
    document.getElementById("likeCount").textContent =
        data.likes ?? 0;

    // Update Comment list
    const list = document.querySelector(".comments-list");

    list.replaceChildren();

    const comments = data.comments || [];

    comments.forEach(comment => {

        const item = document.createElement("div");
        item.className = "comment-item";

        const p = document.createElement("p");
        p.textContent = comment;

        item.appendChild(p);
        list.appendChild(item);

    });

    // Update Comment heading
    document.querySelector(".comments-heading").textContent =
        `Comments (${comments.length})`;
}

async function send(path, body = null) {

    if (!currentId) return false;

    const headers = {
        "Content-Type": "application/json"
    };

    const csrf = document.querySelector('input[name="_csrf"]');

    if (csrf) {
        headers["X-CSRF-TOKEN"] = csrf.value;
    }

    const res = await fetch(
        `/api/videos/${currentId}/${path}`,
        {
            method: "POST",
            headers: headers,
            body: body ? JSON.stringify(body) : null
        }
    );

    if (!res.ok) {
        alert("Error: " + res.status);
        return false;
    }

    await loadSocial(currentId);

    return true;
}

function openVideo(card) {

    currentId = card.dataset.id;

    if (!currentId) {
        console.error("Video ID not found!");
        return;
    }

    viewerVideo.src = card.dataset.src;

    document.getElementById("viewerTitle").textContent =
        card.dataset.title || "";

    document.getElementById("viewerCaption").textContent =
        card.dataset.caption || "";

    document.getElementById("viewerUser").textContent =
        "@" + (card.dataset.user || "user");

    document.getElementById("viewerViews").textContent =
        (card.dataset.views || 0) + " views";

    document.getElementById("likeCount").textContent = "0";

    document.querySelector(".comments-list").replaceChildren();

    document.querySelector(".comments-heading").textContent =
        "Comments (0)";

    document.getElementById("commentInput").value = "";

    viewer.classList.add("open");

    document.body.style.overflow = "hidden";

    viewerVideo.play().catch(() => {});

    loadSocial(currentId);
}

function closeVideo() {

    viewer.classList.remove("open");

    viewerVideo.pause();

    viewerVideo.removeAttribute("src");

    viewerVideo.load();

    document.body.style.overflow = "";

    currentId = null;
}

// Open video
document.querySelectorAll(".video-card").forEach(card => {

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

// Close video
document.getElementById("viewerClose")
    .addEventListener("click", closeVideo);

// Like button
document.getElementById("likeAction")
    .addEventListener("click", () => {

        send("like");

    });

// Comment button - scroll to comment box
document.getElementById("commentAction")
    .addEventListener("click", () => {

        document.getElementById("commentInput").focus();

    });

// Send comment
document.getElementById("commentForm")
    .addEventListener("submit", async event => {

        event.preventDefault();

        const input = document.getElementById("commentInput");

        const text = input.value.trim();

        if (!text) return;

        if (await send("comments", { text: text })) {
            input.value = "";
        }

    });

// Escape to close
document.addEventListener("keydown", event => {

    if (
        event.key === "Escape" &&
        viewer.classList.contains("open")
    ) {
        closeVideo();
    }

});
