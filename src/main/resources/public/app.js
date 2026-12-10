let currentUser = null;
let catalogMap = new Map();
let userRatingsMap = new Map();
let activeModalMovieId = null;
let toastTimer = null;

const authView = document.getElementById("authView");
const appView = document.getElementById("appView");
const tabLogin = document.getElementById("tabLogin");
const tabRegister = document.getElementById("tabRegister");
const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");

const heroBanner = document.getElementById("heroBanner");
const searchInput = document.getElementById("searchInput");
const searchSection = document.getElementById("searchSection");
const searchGrid = document.getElementById("searchGrid");
const searchCount = document.getElementById("searchCount");

const popularRow = document.getElementById("popularRow");
const suggestionsRow = document.getElementById("suggestionsRow");
const secHistory = document.getElementById("secHistory");
const historyRow = document.getElementById("historyRow");
const historyCount = document.getElementById("historyCount");

const playerModal = document.getElementById("playerModal");
const fullVideoPlayer = document.getElementById("fullVideoPlayer");

tabLogin.addEventListener("click", () => {
    tabLogin.classList.add("active");
    tabRegister.classList.remove("active");
    loginForm.classList.remove("hidden");
    registerForm.classList.add("hidden");
});

tabRegister.addEventListener("click", () => {
    tabRegister.classList.add("active");
    tabLogin.classList.remove("active");
    registerForm.classList.remove("hidden");
    loginForm.classList.add("hidden");
});

document.querySelectorAll(".chip-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        document.getElementById("loginEmail").value = btn.dataset.id;
        document.getElementById("loginPassword").value = "1234";
        loginForm.requestSubmit();
    });
});

loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const errEl = document.getElementById("loginError");
    errEl.classList.add("hidden");

    const res = await fetch("/api/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            email: document.getElementById("loginEmail").value,
            password: document.getElementById("loginPassword").value
        })
    });
    const data = await res.json();
    if (!res.ok) {
        errEl.textContent = data.error || "Error al iniciar sesión";
        errEl.classList.remove("hidden");
        return;
    }
    enterPlatform(data);
});

registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const errEl = document.getElementById("regError");
    errEl.classList.add("hidden");

    const genres = Array.from(document.querySelectorAll("#genreCheckboxes input:checked"))
        .map(cb => cb.value);

    const res = await fetch("/api/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            name: document.getElementById("regName").value,
            age: Number(document.getElementById("regAge").value),
            country: document.getElementById("regCountry").value,
            email: document.getElementById("regEmail").value,
            password: document.getElementById("regPassword").value,
            genres
        })
    });
    const data = await res.json();
    if (!res.ok) {
        errEl.textContent = data.error || "No se pudo crear la cuenta";
        errEl.classList.remove("hidden");
        return;
    }
    enterPlatform(data);
});

document.getElementById("logoutBtn").addEventListener("click", () => {
    currentUser = null;
    localStorage.removeItem("streamflix_user");
    searchInput.value = "";
    searchSection.classList.add("hidden");
    heroBanner.classList.remove("hidden");
    appView.classList.add("hidden");
    authView.classList.remove("hidden");
});

async function enterPlatform(user) {
    currentUser = user;
    localStorage.setItem("streamflix_user", JSON.stringify(user));

    document.getElementById("activeUserBadge").textContent =
        `${user.name} • ${user.country} (${user.age} años)`;

    authView.classList.add("hidden");
    appView.classList.remove("hidden");

    if (catalogMap.size === 0) {
        const catRes = await fetch("/api/catalog");
        const catalog = await catRes.json();
        catalog.forEach(m => catalogMap.set(m.id, m));
    }

    await refreshCarousels();
}

async function refreshCarousels() {
    const [popRes, collabRes, contentRes, histRes] = await Promise.all([
        fetch("/api/movies/popular"),
        fetch(`/api/users/${currentUser.id}/recommendations?type=collab&n=10`),
        fetch(`/api/users/${currentUser.id}/recommendations?type=content&n=10`),
        fetch(`/api/users/${currentUser.id}/ratings`)
    ]);

    const popular = await popRes.json();
    const collab = await collabRes.json();
    const content = await contentRes.json();
    const history = await histRes.json();

    userRatingsMap.clear();
    history.forEach(h => userRatingsMap.set(h.movieId, h.score));

    // Hero Banner con la película #1 más popular
    if (popular.length > 0) {
        const featured = popular[0];
        heroBanner.style.backgroundImage = `url('${featured.posterUrl}')`;
        document.getElementById("heroTitle").textContent = featured.title;
        document.getElementById("heroMeta").textContent =
            `${featured.genres.join(" • ")} | ${featured.durationMinutes} min | ${featured.year}`;
        document.getElementById("heroPlayBtn").onclick = () => openFullPlayer(featured);
        document.getElementById("heroInfoBtn").onclick = () => openFullPlayer(featured);
    }

    // 1. Top 10 películas más populares
    popularRow.innerHTML = "";
    popular.forEach((m, index) => {
        const wrapper = document.createElement("div");
        wrapper.className = "top10-item";
        const num = document.createElement("span");
        num.className = "rank-number";
        num.textContent = index + 1;
        wrapper.appendChild(num);
        wrapper.appendChild(createMovieCard(m, `${Math.round(m.popularity * 100)}% pop.`, "pill-yellow"));
        popularRow.appendChild(wrapper);
    });

    // 2. Sugerencias personalizadas (excluyendo estrictamente las ya vistas/calificadas)
    suggestionsRow.innerHTML = "";
    const seenIds = new Set(userRatingsMap.keys());
    collab.forEach(rec => {
        const full = catalogMap.get(rec.movieId);
        if (full && !seenIds.has(full.id)) {
            seenIds.add(full.id);
            suggestionsRow.appendChild(createMovieCard(full, `★ ${rec.score.toFixed(2)}`, "pill-green"));
        }
    });
    content.forEach(rec => {
        const full = catalogMap.get(rec.movieId);
        if (full && !seenIds.has(full.id)) {
            seenIds.add(full.id);
            suggestionsRow.appendChild(createMovieCard(full, `${Math.round(rec.score * 100)}% afinidad`, "pill-green"));
        }
    });

    // 3. Volver a ver
    historyRow.innerHTML = "";
    if (history.length > 0) {
        secHistory.classList.remove("hidden");
        historyCount.textContent = history.length;
        const sortedHist = [...history].reverse();
        sortedHist.forEach(h => {
            const full = catalogMap.get(h.movieId);
            if (full) {
                historyRow.appendChild(createMovieCard(full, `★ ${h.score.toFixed(1)}`, "pill-blue"));
            }
        });
    } else {
        secHistory.classList.add("hidden");
    }
}

// Buscador: oculta el Hero mientras hay texto en la barra
searchInput.addEventListener("input", () => {
    const q = searchInput.value.trim().toLowerCase();
    if (!q) {
        searchSection.classList.add("hidden");
        heroBanner.classList.remove("hidden");
        return;
    }

    heroBanner.classList.add("hidden");

    const matches = Array.from(catalogMap.values()).filter(m =>
        m.title.toLowerCase().includes(q) ||
        m.genres.some(g => g.toLowerCase().includes(q)) ||
        String(m.year).includes(q)
    );

    searchCount.textContent = matches.length;
    searchGrid.innerHTML = "";
    matches.forEach(m => {
        searchGrid.appendChild(createMovieCard(m, `${m.durationMinutes} min`, "pill-yellow"));
    });
    searchSection.classList.remove("hidden");
});

function createMovieCard(movie, badgeText, badgeClass) {
    const card = document.createElement("article");
    card.className = "movie-card";

    card.innerHTML = `
        <div class="media-box">
            <img src="${movie.posterUrl}" alt="${movie.title}" loading="lazy">
            <video src="${movie.videoUrl}" muted loop playsinline preload="metadata"></video>
            <span class="score-pill ${badgeClass}">${badgeText}</span>
            <div class="preview-progress"></div>
        </div>
        <div class="card-body">
            <h3>${movie.title}</h3>
            <p class="card-meta">${movie.year} • ${movie.genres.join(", ")}</p>
        </div>
    `;

    const video = card.querySelector("video");
    const progressBar = card.querySelector(".preview-progress");
    let previewTimer = null;
    let progressInterval = null;

    const startPreview = () => {
        card.classList.add("previewing");
        video.currentTime = 0;
        video.play().catch(() => {});

        const startTime = Date.now();
        progressInterval = setInterval(() => {
            const elapsed = Date.now() - startTime;
            const pct = Math.min(100, (elapsed / 20000) * 100);
            progressBar.style.width = `${pct}%`;
        }, 100);

        previewTimer = setTimeout(() => {
            stopPreview();
        }, 20000);
    };

    const stopPreview = () => {
        clearTimeout(previewTimer);
        clearInterval(progressInterval);
        card.classList.remove("previewing");
        progressBar.style.width = "0%";
        video.pause();
    };

    card.addEventListener("mouseenter", startPreview);
    card.addEventListener("mouseleave", stopPreview);

    card.addEventListener("click", () => {
        stopPreview();
        openFullPlayer(movie);
    });

    return card;
}

function syncModalRatingUI(movieId) {
    const existingScore = userRatingsMap.get(movieId);
    const scoreLabel = document.getElementById("modalUserScoreLabel");
    const statusLabel = document.getElementById("modalWatchStatus");

    document.querySelectorAll("#starButtons button").forEach(b => {
        const btnScore = Number(b.dataset.score);
        if (existingScore !== undefined && Math.floor(existingScore) === btnScore) {
            b.classList.add("active");
        } else {
            b.classList.remove("active");
        }
    });

    if (existingScore !== undefined) {
        scoreLabel.textContent = `Tu puntuación: ★ ${existingScore.toFixed(1)}`;
        statusLabel.textContent = "Estado: Vista • Guardada en Volver a ver";
    } else {
        scoreLabel.textContent = "Tu puntuación: Sin calificar";
        statusLabel.textContent = "Estado: Califica con 1★–5★ para guardar en tu historial";
    }
}

async function openFullPlayer(movie) {
    activeModalMovieId = movie.id;
    document.getElementById("modalTitle").textContent = movie.title;
    document.getElementById("modalMeta").textContent =
        `${movie.year} • ${movie.durationMinutes} min • ${movie.genres.join(" / ")}`;

    syncModalRatingUI(movie.id);

    fullVideoPlayer.src = movie.videoUrl;
    playerModal.classList.remove("hidden");
    fullVideoPlayer.play().catch(() => {});

    await updateModalAiPrediction(movie.id);
}

async function updateModalAiPrediction(movieId) {
    const predRes = await fetch(`/api/predict?userId=${currentUser.id}&movieId=${movieId}`);
    const pred = await predRes.json();
    const pct = Math.round(pred.probability * 1000) / 10;
    document.getElementById("modalAiVerdict").textContent =
        `${pred.liked ? "Te gustará" : "Poco probable que te guste"} (${pct}% de probabilidad)`;
}

async function saveMovieRating(movieId, score) {
    await fetch("/api/watch", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ userId: currentUser.id, movieId, score })
    });

    userRatingsMap.set(movieId, score);
    syncModalRatingUI(movieId);

    await Promise.all([
        refreshCarousels(),
        updateModalAiPrediction(movieId)
    ]);

    showToast("Calificación guardada • Recomendaciones actualizadas");
}


// Al hacer clic en 1★ - 5★ dentro del modal
document.querySelectorAll("#starButtons button").forEach(btn => {
    btn.addEventListener("click", async () => {
        if (!activeModalMovieId || !currentUser) return;
        const score = Number(btn.dataset.score);
        await saveMovieRating(activeModalMovieId, score);
    });
});

document.getElementById("closeModalBtn").addEventListener("click", () => {
    fullVideoPlayer.pause();
    fullVideoPlayer.src = "";
    playerModal.classList.add("hidden");
    activeModalMovieId = null;
});

function showToast(message) {
    const toast = document.getElementById("toastBanner");
    toast.textContent = message;
    toast.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
        toast.classList.add("hidden");
    }, 3000);
}

const savedUser = localStorage.getItem("streamflix_user");
if (savedUser) {
    enterPlatform(JSON.parse(savedUser));
}