const games = [
  {
    id: "terasology",
    number: "01",
    title: "Terasology",
    coverName: "Terasology",
    coverStatus: "DESKTOP BUILD",
    coverType: "OFFICIAL DOWNLOAD",
    description: "Get the official desktop game; there is no Android version.",
    summary: "Terasology is a modular voxel sandbox. Its official GitHub releases provide a desktop game ZIP and a multi-platform launcher for Windows, macOS, and Linux. This library links to those upstream downloads; it does not bundle the game.",
    genre: "Voxel sandbox",
    engine: "Java 17 · Desktop",
    engineShort: "DESKTOP · JAVA 17",
    tag: "VOXEL · DESKTOP GAME",
    categories: ["voxel", "sandbox"],
    path: "voxel/Terasology",
    readme: "https://github.com/MovingBlocks/Terasology#readme",
    repo: "https://github.com/MovingBlocks/Terasology",
    downloadUrl: "https://github.com/MovingBlocks/Terasology/releases/latest/download/TerasologyOmega.zip",
    downloadLabel: "Download desktop game ZIP",
    launcherUrl: "https://github.com/MovingBlocks/TerasologyLauncher/releases/latest",
    launcherLabel: "Get official launcher",
    note: "Desktop only: the official requirements list Windows, macOS, or Linux (64-bit). The direct game ZIP requires Java 17; the recommended launcher offers platform-specific downloads and fetches game data. These are large external downloads from the official MovingBlocks GitHub releases. No Android build is available."
  },
  {
    id: "defy",
    number: "02",
    title: "Defy",
    coverName: "DEFY",
    coverStatus: "SOURCE ONLY",
    coverType: "NO BUILD BUNDLED",
    description: "Defy source is available here; no ready-to-play build is bundled.",
    summary: "Defy is an open-source, GTA-inspired open-world sandbox built with Godot / Redot 4.x. This repository includes its project source, but the library does not currently bundle a playable build.",
    genre: "Open-world sandbox project",
    engine: "Godot / Redot 4.x",
    engineShort: "GODOT / REDOT",
    tag: "OPEN WORLD · SOURCE",
    categories: ["open-world", "sandbox"],
    path: "gta-lac/defy",
    readme: "https://github.com/FOSS-Supremacy/defy#readme",
    repo: "https://github.com/FOSS-Supremacy/defy",
    note: "The repository contains the Godot project source. The separate CI test APK is not bundled here and has not been device-tested."
  },
  {
    id: "openmw",
    number: "03",
    title: "OpenMW",
    coverName: "OpenMW",
    coverStatus: "SOURCE ONLY",
    coverType: "ENGINE SOURCE",
    description: "Engine source only; original Morrowind game data is not included.",
    summary: "OpenMW is a modern reimplementation of the Morrowind engine, with contemporary rendering and Lua scripting. The engine source is here; the original game data is not included.",
    genre: "Open-world RPG engine",
    engine: "C++ · OpenSceneGraph",
    engineShort: "C++ · OPENSCENEGRAPH",
    tag: "RPG · ENGINE SOURCE",
    categories: ["open-world", "rpg"],
    path: "engines/openmw",
    readme: "https://github.com/OpenMW/openmw#readme",
    repo: "https://github.com/OpenMW/openmw",
    note: "OpenMW is an engine project, not a bundled game. You will need legally obtained Morrowind game data to play."
  }
];

const categoryNames = {
  all: "All worlds",
  "open-world": "Open world",
  voxel: "Voxel",
  rpg: "RPG",
  sandbox: "Sandbox"
};

const storageKeys = {
  favorites: "magin-ground:favorites",
  recent: "magin-ground:recent"
};

function readList(key) {
  try {
    const value = JSON.parse(window.localStorage.getItem(key) || "[]");
    return Array.isArray(value) ? value : [];
  } catch {
    return [];
  }
}

function saveList(key, value) {
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
  } catch {
    showToast("Your browser could not save this change.");
  }
}

const knownIds = new Set(games.map((game) => game.id));
const favorites = new Set(readList(storageKeys.favorites).filter((id) => knownIds.has(id)));
let recent = readList(storageKeys.recent).filter((id) => knownIds.has(id));
const state = {
  category: "all",
  view: "discover",
  query: "",
  sort: "featured"
};

const elements = {
  appShell: document.getElementById("appShell"),
  grid: document.getElementById("gamesGrid"),
  empty: document.getElementById("emptyState"),
  emptyTitle: document.getElementById("emptyTitle"),
  emptyCopy: document.getElementById("emptyCopy"),
  search: document.getElementById("searchInput"),
  sort: document.getElementById("sortSelect"),
  heading: document.getElementById("collectionTitle"),
  headingCount: document.getElementById("headingCount"),
  eyebrow: document.getElementById("sectionEyebrow"),
  description: document.getElementById("sectionDescription"),
  libraryCount: document.getElementById("libraryCount"),
  favoriteCount: document.getElementById("favoriteCount"),
  overviewCount: document.getElementById("overviewWorldCount"),
  dialog: document.getElementById("gameDialog"),
  toast: document.getElementById("toast"),
  mobileMenu: document.getElementById("mobileMenu"),
  backdrop: document.getElementById("sidebarBackdrop")
};

function padCount(value) {
  return String(value).padStart(2, "0");
}

function categoryCount(category) {
  if (category === "all") return games.length;
  return games.filter((game) => game.categories.includes(category)).length;
}

function updateViewCopy() {
  const copy = {
    discover: {
      eyebrow: "PICK YOUR NEXT ADVENTURE",
      title: "Your library",
      description: "Terasology has an official desktop download; Defy and OpenMW are source-only entries."
    },
    library: {
      eyebrow: state.category === "all" ? "YOUR PERSONAL UNIVERSE" : `EXPLORE ${categoryNames[state.category].toUpperCase()}`,
      title: state.category === "all" ? "My library" : categoryNames[state.category],
      description: state.category === "all" ? "Get Terasology's official desktop game here; the other entries are source-only." : `Projects tagged ${categoryNames[state.category].toLowerCase()}.`
    },
    favorites: {
      eyebrow: "YOUR SHORTLIST",
      title: "Saved worlds",
      description: "The places you want to come back to."
    },
    recent: {
      eyebrow: "PICK UP WHERE YOU LEFT OFF",
      title: "Recently viewed",
      description: "A trail through the projects you have explored."
    }
  }[state.view];

  elements.eyebrow.textContent = copy.eyebrow;
  elements.heading.firstChild.textContent = copy.title;
  elements.description.textContent = copy.description;
}

function getVisibleGames() {
  let visible = games.filter((game) => {
    const matchesCategory = state.category === "all" || game.categories.includes(state.category);
    const matchesView = state.view !== "favorites" || favorites.has(game.id);
    const matchesRecent = state.view !== "recent" || recent.includes(game.id);
    const query = state.query.trim().toLowerCase();
    const searchable = `${game.title} ${game.description} ${game.summary} ${game.genre} ${game.engine} ${game.tag}`.toLowerCase();
    return matchesCategory && matchesView && matchesRecent && (!query || searchable.includes(query));
  });

  if (state.view === "recent") {
    visible.sort((a, b) => recent.indexOf(a.id) - recent.indexOf(b.id));
  } else if (state.sort === "name") {
    visible.sort((a, b) => a.title.localeCompare(b.title));
  }
  return visible;
}

function cardMarkup(game) {
  const isSaved = favorites.has(game.id);
  const statusClass = game.downloadUrl ? "status-download" : "status-source";
  return `
    <article class="game-card">
      <button class="card-main" type="button" data-open-game="${game.id}" aria-label="View details for ${game.title}">
        <div class="cover cover--${game.id}" aria-hidden="true">
          <div class="cover-topline">
            <span class="cover-code">MAGIN / ${game.number}</span>
            <span class="cover-status ${statusClass}"><i></i>${game.coverStatus}</span>
          </div>
          <span class="cover-wordmark">${game.coverName}</span>
          <div class="cover-bottomline"><span class="cover-type">${game.coverType}</span><span class="cover-code">↗</span></div>
        </div>
        <div class="card-copy">
          <div class="card-title-row"><span class="card-title">${game.title}</span><span class="card-title-arrow" aria-hidden="true">↗</span></div>
          <p class="card-description">${game.description}</p>
          <div class="card-meta"><span class="card-tag">${game.tag}</span><span class="card-engine">${game.engineShort}</span></div>
        </div>
      </button>
      <button class="favorite-button${isSaved ? " is-saved" : ""}" type="button" data-favorite="${game.id}" aria-label="${isSaved ? "Remove" : "Add"} ${game.title} ${isSaved ? "from" : "to"} favorites" aria-pressed="${isSaved}" title="${isSaved ? "Remove from" : "Add to"} favorites">
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M20.8 8.8c0 5.1-8.8 10.4-8.8 10.4S3.2 13.9 3.2 8.8A4.3 4.3 0 0 1 12 7a4.3 4.3 0 0 1 8.8 1.8Z" /></svg>
      </button>
    </article>`;
}

function updateFilters() {
  document.querySelectorAll(".filter-chip").forEach((button) => {
    const active = button.dataset.category === state.category;
    button.classList.toggle("is-active", active);
    button.setAttribute("aria-pressed", String(active));
    const count = button.querySelector("span");
    if (count) count.textContent = padCount(categoryCount(button.dataset.category));
  });

  document.querySelectorAll(".genre-link").forEach((button) => {
    button.classList.toggle("is-active", button.dataset.category === state.category);
  });

  document.querySelectorAll("[data-view]").forEach((button) => {
    const active = button.dataset.view === state.view;
    button.classList.toggle("is-active", active);
    if (active) button.setAttribute("aria-current", "page");
    else button.removeAttribute("aria-current");
  });
}

function updateEmptyState(visible) {
  if (visible.length) {
    elements.empty.hidden = true;
    elements.grid.hidden = false;
    return;
  }

  elements.grid.hidden = true;
  elements.empty.hidden = false;
  if (state.view === "favorites" && favorites.size === 0) {
    elements.emptyTitle.textContent = "Your shortlist starts here";
    elements.emptyCopy.textContent = "Tap the heart on any project to save it for later.";
  } else if (state.view === "recent" && recent.length === 0) {
    elements.emptyTitle.textContent = "Your story is just beginning";
    elements.emptyCopy.textContent = "Open a project to add it to your recent list.";
  } else if (state.query.trim()) {
    elements.emptyTitle.textContent = "No worlds found";
    elements.emptyCopy.textContent = `Nothing matches “${state.query.trim()}”. Try another search.`;
  } else {
    elements.emptyTitle.textContent = "No worlds in this view";
    elements.emptyCopy.textContent = "Try another filter to explore the full collection.";
  }
}

function render() {
  updateViewCopy();
  updateFilters();
  const visible = getVisibleGames();
  elements.grid.setAttribute("aria-busy", "true");
  elements.grid.innerHTML = visible.map(cardMarkup).join("");
  elements.grid.setAttribute("aria-busy", "false");
  elements.headingCount.textContent = ` / ${padCount(visible.length)}`;
  elements.libraryCount.textContent = padCount(games.length);
  elements.favoriteCount.textContent = padCount(favorites.size);
  elements.overviewCount.textContent = padCount(games.filter((game) => game.downloadUrl).length);
  updateEmptyState(visible);
}

let toastTimer;
function showToast(message) {
  if (!elements.toast) return;
  elements.toast.textContent = message;
  elements.toast.classList.add("is-visible");
  window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => elements.toast.classList.remove("is-visible"), 2200);
}

function toggleFavorite(id) {
  const game = games.find((item) => item.id === id);
  if (!game) return;
  if (favorites.has(id)) {
    favorites.delete(id);
    showToast(`${game.title} removed from favorites`);
  } else {
    favorites.add(id);
    showToast(`${game.title} saved to favorites`);
  }
  saveList(storageKeys.favorites, [...favorites]);
  render();
}

function rememberGame(id) {
  recent = [id, ...recent.filter((item) => item !== id)].slice(0, games.length);
  saveList(storageKeys.recent, recent);
}

function openGame(id) {
  const game = games.find((item) => item.id === id);
  if (!game) return;

  rememberGame(id);
  document.getElementById("dialogArt").className = `dialog-art dialog-art--${game.id}`;
  document.getElementById("dialogWordmark").textContent = game.coverName;
  document.getElementById("dialogIndex").textContent = `MAGIN / ${game.number}`;
  document.getElementById("dialogStatus").textContent = game.coverStatus;
  document.getElementById("dialogTitle").textContent = game.title;
  document.getElementById("dialogDescription").textContent = game.summary;
  document.getElementById("dialogGenre").textContent = game.genre;
  document.getElementById("dialogEngine").textContent = game.engine;
  document.getElementById("dialogPath").textContent = game.path;
  document.getElementById("dialogFootnote").textContent = game.note;

  const downloadLink = document.getElementById("gameDownloadLink");
  downloadLink.hidden = !game.downloadUrl;
  if (game.downloadUrl) {
    downloadLink.href = game.downloadUrl;
    downloadLink.innerHTML = `${game.downloadLabel} <span aria-hidden="true">↓</span>`;
  }

  const launcherLink = document.getElementById("launcherLink");
  launcherLink.hidden = !game.launcherUrl;
  if (game.launcherUrl) {
    launcherLink.href = game.launcherUrl;
    launcherLink.innerHTML = `${game.launcherLabel} <span aria-hidden="true">↗</span>`;
  }

  const repoLink = document.getElementById("repoLink");
  repoLink.href = game.repo;
  repoLink.className = "button button-outline";
  document.getElementById("readmeLink").href = game.readme;
  elements.dialog.showModal();
  render();
}

function closeSidebar() {
  elements.appShell.classList.remove("sidebar-open");
  elements.mobileMenu.setAttribute("aria-expanded", "false");
  elements.mobileMenu.setAttribute("aria-label", "Open navigation");
}

function setView(view) {
  state.view = view;
  state.category = "all";
  render();
  if (view === "favorites") showToast("Showing your saved worlds");
  if (view === "recent") showToast("Showing recently viewed projects");
  closeSidebar();
}

function setCategory(category) {
  state.category = categoryNames[category] ? category : "all";
  state.view = "library";
  render();
  closeSidebar();
}

function resetFilters() {
  state.view = "discover";
  state.category = "all";
  state.query = "";
  state.sort = "featured";
  elements.search.value = "";
  elements.sort.value = "featured";
  render();
  showToast("Showing every world in your library");
}

document.addEventListener("click", (event) => {
  const openButton = event.target.closest("[data-open-game]");
  if (openButton) {
    openGame(openButton.dataset.openGame);
    return;
  }

  const favoriteButton = event.target.closest("[data-favorite]");
  if (favoriteButton) {
    toggleFavorite(favoriteButton.dataset.favorite);
    return;
  }

  const viewButton = event.target.closest("[data-view]");
  if (viewButton) {
    setView(viewButton.dataset.view);
    return;
  }

  const categoryButton = event.target.closest("[data-category]");
  if (categoryButton) {
    setCategory(categoryButton.dataset.category);
  }
});

elements.search.addEventListener("input", (event) => {
  state.query = event.target.value;
  render();
});

elements.sort.addEventListener("change", (event) => {
  state.sort = event.target.value;
  render();
});

document.getElementById("browseButton").addEventListener("click", () => {
  document.getElementById("collection").scrollIntoView({ behavior: "smooth", block: "start" });
});

document.getElementById("resetFilters").addEventListener("click", resetFilters);
document.getElementById("dialogClose").addEventListener("click", () => elements.dialog.close());
elements.dialog.addEventListener("click", (event) => {
  if (event.target === elements.dialog) elements.dialog.close();
});
elements.mobileMenu.addEventListener("click", () => {
  const isOpen = elements.appShell.classList.toggle("sidebar-open");
  elements.mobileMenu.setAttribute("aria-expanded", String(isOpen));
  elements.mobileMenu.setAttribute("aria-label", isOpen ? "Close navigation" : "Open navigation");
});
elements.backdrop.addEventListener("click", closeSidebar);

document.addEventListener("keydown", (event) => {
  const target = event.target;
  const isTyping = target instanceof HTMLElement && (target.isContentEditable || ["INPUT", "TEXTAREA", "SELECT"].includes(target.tagName));
  if (event.key === "/" && !isTyping && !elements.dialog.open) {
    event.preventDefault();
    elements.search.focus();
  }
  if (event.key === "Escape") closeSidebar();
});

window.addEventListener("resize", () => {
  if (window.innerWidth > 900) closeSidebar();
});

render();
