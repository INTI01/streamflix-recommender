const userSelect = document.getElementById("userSelect");
const userMeta = document.getElementById("userMeta");
const movieSelect = document.getElementById("movieSelect");
const predictBtn = document.getElementById("predictBtn");

const collabRow = document.getElementById("collabRow");
const contentRow = document.getElementById("contentRow");
const historyRow = document.getElementById("historyRow");
const ratingsCount = document.getElementById("ratingsCount");

let usersCache = [];
let moviesCache = [];

async function init() {
    const [usersRes, moviesRes] = await Promise.all([
        fetch("/api/users"),
        fetch("/api/movies")
    ]);
    usersCache = await usersRes.json();
    moviesCache = await moviesRes.json();

    usersCache.forEach(u => {
        const opt = document.createElement("option");
        opt.value = u.id;
        opt.textContent = `#${u.id} — ${u.name} (${u.age} años)`;
        userSelect.appendChild(opt);
    });

    moviesCache.forEach(m => {
        const opt = document.createElement("option");
        opt.value = m.id;
        opt.textContent = `${m.title} (${m.year})`;
        movieSelect.appendChild(opt);
    });

    userSelect.addEventListener("change", () => loadUserDashboard(Number(userSelect.value)));
    predictBtn.addEventListener("click", () => runPrediction());
    movieSelect.addEventListener("change", () => runPrediction());

    if (usersCache.length > 0) {
        await loadUserDashboard(usersCache[0].id);
    }
}

async function loadUserDashboard(userId) {
    const user = usersCache.find(u => u.id === userId);
    if (user) {
        userMeta.textContent = `${user.country} • ${user.age} años`;
    }

    const [collabRes, contentRes, ratingsRes] = await Promise.all([
        fetch(`/api/users/${userId}/recommendations?type=collab&n=10`),
        fetch(`/api/users/${userId}/recommendations?type=content&n=10`),
        fetch(`/api/users/${userId}/ratings`)
    ]);

    const collabRecs = await collabRes.json();
    const contentRecs = await contentRes.json();
    const ratings = await ratingsRes.json();

    renderRecCards(collabRow, collabRecs, "collab");
    renderRecCards(contentRow, contentRecs, "content");
    renderHistoryCards(historyRow, ratings);

    // Preselecciona la primera recomendación colaborativa para evaluarla con el árbol
    if (collabRecs.length > 0) {
        movieSelect.value = collabRecs[0].movieId;
    }
    await runPrediction();
}

function renderRecCards(container, items, mode) {
    container.innerHTML = "";
    if (!items || items.length === 0) {
        container.innerHTML = `<p class="section-desc">Sin recomendaciones disponibles.</p>`;
        return;
    }

    items.forEach(item => {
        const card = document.createElement("article");
        card.className = "movie-card";

        const badgeClass = mode === "collab" ? "score-collab" : "score-content";
        const scoreLabel = mode === "collab"
            ? `★ ${item.score.toFixed(2)} / 5`
            : `${Math.round(item.score * 100)}% afinidad`;

        card.innerHTML = `
            <div class="card-poster">
                <span class="card-year">${item.year}</span>
                <span class="card-score ${badgeClass}">${scoreLabel}</span>
            </div>
            <div>
                <h3>${item.title}</h3>
                <p class="genres">${item.genres.join(" • ")}</p>
            </div>
        `;

        card.addEventListener("click", () => {
            movieSelect.value = item.movieId;
            runPrediction();
            window.scrollTo({ top: 0, behavior: "smooth" });
        });

        container.appendChild(card);
    });
}

function renderHistoryCards(container, ratings) {
    container.innerHTML = "";
    ratingsCount.textContent = `${ratings.length} películas`;

    const sorted = [...ratings].sort((a, b) => b.score - a.score);
    sorted.forEach(r => {
        const movie = moviesCache.find(m => m.id === r.movieId);
        const year = movie ? movie.year : "";
        const genres = movie ? movie.genres.join(" • ") : "";

        const card = document.createElement("article");
        card.className = "movie-card";
        card.innerHTML = `
            <div class="card-poster">
                <span class="card-year">${year} • ${r.watchedMinutes} min</span>
                <span class="card-score score-history">Tu nota: ★ ${r.score.toFixed(1)}</span>
            </div>
            <div>
                <h3>${r.title}</h3>
                <p class="genres">${genres}</p>
            </div>
        `;

        card.addEventListener("click", () => {
            movieSelect.value = r.movieId;
            runPrediction();
            window.scrollTo({ top: 0, behavior: "smooth" });
        });

        container.appendChild(card);
    });
}

async function runPrediction() {
    const userId = Number(userSelect.value);
    const movieId = Number(movieSelect.value);
    if (!userId || !movieId) return;

    const res = await fetch(`/api/predict?userId=${userId}&movieId=${movieId}`);
    const pred = await res.json();

    document.getElementById("predMovieTitle").textContent = pred.movieTitle;

    const verdictEl = document.getElementById("predVerdict");
    verdictEl.textContent = pred.liked ? "LE GUSTARÁ" : "NO LE GUSTARÁ";
    verdictEl.className = "verdict " + (pred.liked ? "yes" : "no");

    const pct = Math.round(pred.probability * 1000) / 10;
    document.getElementById("predProb").textContent = `${pct}% prob.`;

    const fillEl = document.getElementById("probBarFill");
    fillEl.style.width = `${pct}%`;
    fillEl.style.background = pred.liked ? "var(--accent-green)" : "var(--accent-red)";

    const watchedBadge = document.getElementById("watchedBadge");
    if (pred.alreadyWatched) {
        watchedBadge.classList.remove("hidden");
    } else {
        watchedBadge.classList.add("hidden");
    }

    document.getElementById("predUserDetail").textContent =
        `Evaluado para ${pred.userName} (ID #${pred.userId}) con DecisionTree (maxDepth=4).`;
}

init();