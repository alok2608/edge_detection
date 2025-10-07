const imgEl = document.getElementById('frame') as HTMLImageElement;
const statsEl = document.getElementById('stats') as HTMLDivElement;

function loadSample() {
  // In a real app, fetch or receive over WebSocket. Here, a base64 placeholder.
  const sample = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8z8AABfMBc9JjtrAAAAAASUVORK5CYII=';
  imgEl.src = sample;
  statsEl.textContent = `Resolution: 1x1 | FPS: 0`;
}

loadSample();

