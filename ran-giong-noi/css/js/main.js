import { SnakeGame } from './game.js';
import { VoiceController } from './voice.js';

const scoreEl = document.getElementById('score');
const levelEl = document.getElementById('level');
const highEl = document.getElementById('highScore');
const heardEl = document.getElementById('heardWord');
const statusEl = document.getElementById('micStatus');
const volEl = document.getElementById('volFill');
const overlay = document.getElementById('overlay');
const overlayTitle = document.getElementById('overlayTitle');
const startBtn = document.getElementById('startBtn');

let highScore = Number(localStorage.getItem('snake_ln_best') || 0);
highEl.textContent = highScore;

// Âm thanh tổng hợp Web Audio API
let audioCtx = null;
function beep(freq, dur = 0.08, type = 'sine', delay = 0) {
  if (!audioCtx) return;
  const startTime = audioCtx.currentTime + delay;
  const osc = audioCtx.createOscillator();
  const gain = audioCtx.createGain();
  osc.type = type;
  osc.frequency.value = freq;
  gain.gain.setValueAtTime(0.12, startTime);
  gain.gain.exponentialRampToValueAtTime(0.001, startTime + dur);
  osc.connect(gain);
  gain.connect(audioCtx.destination);
  osc.start(startTime);
  osc.stop(startTime + dur);
}

const game = new SnakeGame(document.getElementById('gameCanvas'), {
  onScore: (s) => {
    scoreEl.textContent = s;
    if (s > 0) beep(880, 0.12);
  },
  onLevelUp: (lvl, maxLvl, isNotify) => {
    levelEl.textContent = lvl >= maxLvl ? `${lvl} (MAX)` : `${lvl} / ${maxLvl}`;
    levelEl.style.color = lvl >= maxLvl ? '#facc15' : '#38bdf8';
    if (isNotify) {
      // Chuỗi 3 nốt nhạc báo lên cấp
      beep(587.33, 0.1, 'triangle', 0);
      beep(783.99, 0.1, 'triangle', 0.09);
      beep(1046.5, 0.18, 'triangle', 0.18);
    }
  },
  onTurn: (side) => beep(side === 'L' ? 520 : 660, 0.06, 'triangle'),
  onGameOver: (finalScore) => {
    voice.stop();
    beep(180, 0.3, 'sawtooth');
    if (finalScore > highScore) {
      highScore = finalScore;
      localStorage.setItem('snake_ln_best', highScore);
      highEl.textContent = highScore;
    }
    overlayTitle.textContent = `Kết thúc! Bạn đạt ${finalScore} điểm`;
    startBtn.textContent = '↻ CHƠI LẠI';
    overlay.classList.remove('hidden');
  }
});

const voice = new VoiceController({
  onCommand: (cmd) => game.queueTurn(cmd),
  onWord: (w) => { heardEl.textContent = `"${w}"`; },
  onStatus: (msg) => { statusEl.textContent = msg; },
  onVolume: (pct) => { volEl.style.width = `${pct}%`; }
});

startBtn.addEventListener('click', () => {
  if (!audioCtx) audioCtx = new (window.AudioContext || window.webkitAudioContext)();
  if (audioCtx.state === 'suspended') audioCtx.resume();

  overlay.classList.add('hidden');
  heardEl.textContent = '---';
  const speed = Number(document.getElementById('speedSelect').value);
  game.start(speed);
  voice.start();
});

document.getElementById('btnLeft').addEventListener('click', () => game.queueTurn('L'));
document.getElementById('btnRight').addEventListener('click', () => game.queueTurn('N'));

window.addEventListener('keydown', (e) => {
  const k = e.key.toLowerCase();
  if (k === 'l' || k === 'arrowleft' || k === 'a') game.queueTurn('L');
  if (k === 'n' || k === 'arrowright' || k === 'd') game.queueTurn('N');
});