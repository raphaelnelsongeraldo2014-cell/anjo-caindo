const themeButton = document.querySelector("#themeButton");
const shareButton = document.querySelector("#shareButton");
const toast = document.querySelector("#toast");
const backgroundAudio = document.querySelector("#backgroundAudio");

document.body.addEventListener("pointerdown", () => {
  backgroundAudio.play().catch(() => {});
}, { once: true });
themeButton.addEventListener("click", () => {
  document.body.classList.toggle("light");
});

shareButton.addEventListener("click", async () => {
  const shareData = {
    title: "vandagodkps",
    text: "Confira meu perfil",
    url: window.location.href
  };

  try {
    if (navigator.share) {
      await navigator.share(shareData);
      return;
    }
    await navigator.clipboard.writeText(window.location.href);
  } catch (error) {
    if (error.name !== "AbortError") {
      await navigator.clipboard?.writeText(window.location.href).catch(() => {});
    }
  }

  toast.classList.add("visible");
  window.setTimeout(() => toast.classList.remove("visible"), 2200);
});
