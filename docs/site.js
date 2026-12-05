// Points the download button at the newest GitHub Release.
//
// On GitHub Pages (https://OWNER.github.io/REPO/) the owner and repo are worked out
// from the address, so nothing needs editing. If you use a custom domain, fill in
// REPO_OVERRIDE, e.g. "your-name/signage-player".
//
// No analytics: GitHub itself counts downloads of release files.
(function () {
  var REPO_OVERRIDE = "e94823-ops/signage-player";
  var ASSET = "SignagePlayer.apk";

  function detectRepo() {
    if (REPO_OVERRIDE) return REPO_OVERRIDE;
    var host = location.hostname;
    var m = host.match(/^([^.]+)\.github\.io$/i);
    if (!m) return "";
    var owner = m[1];
    var first = location.pathname.split("/").filter(Boolean)[0];
    // A user site (OWNER.github.io) is served from a repo named OWNER.github.io.
    return owner + "/" + (first && !/\.html?$/i.test(first) ? first : host);
  }

  var repo = detectRepo();
  var download = document.getElementById("download");
  var info = document.getElementById("release-info");
  var source = document.getElementById("source-link");
  var address = document.getElementById("page-address");

  // Show the address to type into Downloader, without "https://" or a trailing slash.
  if (address) {
    var shown = (location.host + location.pathname).replace(/index\.html$/, "").replace(/\/$/, "");
    if (shown && location.protocol.indexOf("http") === 0) address.textContent = shown;
  }

  if (!repo) {
    // Opened locally or on an unknown host: leave a clear message instead of a dead link.
    info.textContent = "Download link appears once this page is on GitHub Pages.";
    return;
  }

  var base = "https://github.com/" + repo + "/releases";
  download.href = base + "/latest/download/" + ASSET;
  source.href = base;

  // Optional: show version and size. If GitHub's API is unreachable, the button still works.
  if (!window.fetch) return;
  fetch("https://api.github.com/repos/" + repo + "/releases/latest", {
    headers: { Accept: "application/vnd.github+json" }
  })
    .then(function (r) { return r.ok ? r.json() : null; })
    .then(function (rel) {
      if (!rel) return;
      var asset = (rel.assets || []).filter(function (a) { return a.name === ASSET; })[0];
      var parts = [];
      if (rel.tag_name) parts.push("Version " + rel.tag_name.replace(/^v/, ""));
      if (asset) parts.push((asset.size / 1048576).toFixed(1) + " MB");
      if (rel.published_at) {
        parts.push(new Date(rel.published_at).toLocaleDateString(undefined, {
          year: "numeric", month: "short", day: "numeric"
        }));
      }
      if (parts.length) info.textContent = parts.join(" · ");
    })
    .catch(function () { /* leave it blank */ });
})();
