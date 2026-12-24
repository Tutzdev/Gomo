(function () {
  try {
    if (location.pathname !== "/" || location.hash || !localStorage.getItem("gomo:signed-in")) {return;}

    document.documentElement.hidden = true;
    location.replace("/app");
  } catch {
    // Sem localStorage, a página inicial abre normalmente.
  }
})();
