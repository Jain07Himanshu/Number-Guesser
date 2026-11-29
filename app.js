/**
 * ==============================================================================
 * NEO-BRUTALIST NUMBER GUESSING GAME
 * Game Logic & Interactive Controller
 * Replicates & Enhances Java Logic from Main.java
 * ==============================================================================
 */

// Game State Object
const gameState = {
  secretNumber: 0,
  minRange: 1,
  maxRange: 100,
  currentMin: 1,
  currentMax: 100,
  attempts: 0,
  isGameOver: false,
  guessHistory: [],
  soundEnabled: true,
  bestScore: localStorage.getItem('neoGuess_bestScore') ? parseInt(localStorage.getItem('neoGuess_bestScore')) : null
};

// Web Audio API Retro Sound Generator (100% Offline & Reliable)
class RetroAudioEngine {
  constructor() {
    this.ctx = null;
    this.initAudioContext();
  }

  initAudioContext() {
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (AudioCtx) {
      this.ctx = new AudioCtx();
    }
  }

  resumeIfNeeded() {
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume();
    }
  }

  playTone(freq, type, duration, startTimeOffset = 0, gainLevel = 0.15) {
    if (!gameState.soundEnabled || !this.ctx) return;
    this.resumeIfNeeded();

    try {
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();

      osc.type = type; // 'square', 'sine', 'triangle', 'sawtooth'
      osc.frequency.setValueAtTime(freq, this.ctx.currentTime + startTimeOffset);

      gain.gain.setValueAtTime(gainLevel, this.ctx.currentTime + startTimeOffset);
      gain.gain.exponentialRampToValueAtTime(0.0001, this.ctx.currentTime + startTimeOffset + duration);

      osc.connect(gain);
      gain.connect(this.ctx.destination);

      osc.start(this.ctx.currentTime + startTimeOffset);
      osc.stop(this.ctx.currentTime + startTimeOffset + duration);
    } catch (e) {
      console.warn("Audio error:", e);
    }
  }

  // Sound: Too Low (Ascending 2-tone chirp)
  playTooLow() {
    this.playTone(220, 'square', 0.1, 0, 0.12);
    this.playTone(330, 'square', 0.15, 0.08, 0.14);
  }

  // Sound: Too High (Descending 2-tone slide)
  playTooHigh() {
    this.playTone(440, 'square', 0.1, 0, 0.12);
    this.playTone(260, 'square', 0.16, 0.08, 0.14);
  }

  // Sound: Warning / Error (Harsh Buzz)
  playWarning() {
    this.playTone(130, 'sawtooth', 0.22, 0, 0.18);
  }

  // Sound: Subtle Button Click
  playClick() {
    this.playTone(520, 'sine', 0.04, 0, 0.08);
  }

  // Sound: Victory Fanfare (Celebratory 8-bit melody)
  playVictory() {
    const notes = [
      { f: 261.63, d: 0.12, t: 0.00 }, // C4
      { f: 329.63, d: 0.12, t: 0.12 }, // E4
      { f: 392.00, d: 0.12, t: 0.24 }, // G4
      { f: 523.25, d: 0.28, t: 0.36 }, // C5
      { f: 392.00, d: 0.12, t: 0.65 }, // G4
      { f: 523.25, d: 0.45, t: 0.77 }  // C5 long
    ];
    notes.forEach(n => this.playTone(n.f, 'square', n.d, n.t, 0.16));
  }
}

const audio = new RetroAudioEngine();

// Lightweight Self-Contained Confetti Particle Cannon
class NeoConfetti {
  constructor(canvasId) {
    this.canvas = document.getElementById(canvasId);
    this.ctx = this.canvas ? this.canvas.getContext('2d') : null;
    this.particles = [];
    this.animationId = null;
    this.colors = ['#ff0055', '#00f0ff', '#ffe600', '#00ff66', '#b026ff', '#000000', '#ffffff'];
    
    window.addEventListener('resize', () => this.resize());
    this.resize();
  }

  resize() {
    if (!this.canvas) return;
    this.canvas.width = window.innerWidth;
    this.canvas.height = window.innerHeight;
  }

  fire(count = 120) {
    if (!this.canvas || !this.ctx) return;
    this.resize();

    for (let i = 0; i < count; i++) {
      this.particles.push({
        x: this.canvas.width / 2 + (Math.random() * 200 - 100),
        y: this.canvas.height * 0.4 + (Math.random() * 100 - 50),
        w: Math.random() * 12 + 6,
        h: Math.random() * 12 + 6,
        color: this.colors[Math.floor(Math.random() * this.colors.length)],
        vx: (Math.random() - 0.5) * 16,
        vy: (Math.random() * -14) - 6,
        rot: Math.random() * 360,
        rotSpeed: (Math.random() - 0.5) * 12,
        gravity: 0.45,
        friction: 0.98,
        life: 1
      });
    }

    if (!this.animationId) {
      this.loop();
    }
  }

  loop() {
    this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);

    for (let i = this.particles.length - 1; i >= 0; i--) {
      const p = this.particles[i];
      p.vy += p.gravity;
      p.vx *= p.friction;
      p.vy *= p.friction;
      p.x += p.vx;
      p.y += p.vy;
      p.rot += p.rotSpeed;
      p.life -= 0.007;

      if (p.y > this.canvas.height || p.life <= 0) {
        this.particles.splice(i, 1);
        continue;
      }

      this.ctx.save();
      this.ctx.translate(p.x, p.y);
      this.ctx.rotate((p.rot * Math.PI) / 180);
      this.ctx.fillStyle = p.color;
      this.ctx.lineWidth = 1.5;
      this.ctx.strokeStyle = '#000000';
      this.ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
      this.ctx.strokeRect(-p.w / 2, -p.h / 2, p.w, p.h);
      this.ctx.restore();
    }

    if (this.particles.length > 0) {
      this.animationId = requestAnimationFrame(() => this.loop());
    } else {
      this.animationId = null;
      this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);
    }
  }
}

let confetti;

// DOM Element References
const DOM = {
  guessInput: document.getElementById('guess-input'),
  btnSubmit: document.getElementById('btn-submit'),
  btnReset: document.getElementById('btn-reset'),
  btnSound: document.getElementById('btn-sound'),
  secretBox: document.getElementById('secret-box'),
  attemptsDisplay: document.getElementById('attempts-display'),
  bestScoreDisplay: document.getElementById('best-score-display'),
  rangeMinText: document.getElementById('range-min-text'),
  rangeMaxText: document.getElementById('range-max-text'),
  rangeBarFill: document.getElementById('range-bar-fill'),
  popupContainer: document.getElementById('popup-container'),
  historyList: document.getElementById('history-list'),
  historyCount: document.getElementById('history-count'),
  modalOverlay: document.getElementById('modal-overlay'),
  btnPlayAgain: document.getElementById('btn-play-again'),
  victoryNumber: document.getElementById('victory-number'),
  victoryAttempts: document.getElementById('victory-attempts'),
  victoryRank: document.getElementById('victory-rank'),
  victoryBest: document.getElementById('victory-best')
};

// Initialize Game
function initGame() {
  confetti = new NeoConfetti('confetti-canvas');

  // Load sound preference
  const savedSound = localStorage.getItem('neoGuess_sound');
  if (savedSound !== null) {
    gameState.soundEnabled = savedSound === 'true';
    updateSoundButtonUI();
  }

  // Update best score display
  updateBestScoreUI();

  // Start fresh game round
  resetGame();

  // Attach event listeners
  setupEventListeners();
}

// Reset / Start New Game
function resetGame() {
  // Logic from Main.java:
  // int mynumber = (int)(Math.random() * 100) + 1;
  gameState.secretNumber = Math.floor(Math.random() * 100) + 1;
  gameState.currentMin = 1;
  gameState.currentMax = 100;
  gameState.attempts = 0;
  gameState.isGameOver = false;
  gameState.guessHistory = [];

  // Reset UI elements
  DOM.secretBox.textContent = '?';
  DOM.secretBox.classList.remove('revealed');
  DOM.attemptsDisplay.textContent = '0';
  DOM.guessInput.value = '';
  DOM.guessInput.disabled = false;
  DOM.btnSubmit.disabled = false;
  DOM.modalOverlay.classList.remove('active');

  // Render idle popup state
  showIdlePopup();

  // Update Range Meter
  updateRangeMeter();

  // Clear history UI
  renderHistory();

  // Auto focus input
  DOM.guessInput.focus();
}

// Setup Event Listeners
function setupEventListeners() {
  // Submit Guess
  DOM.btnSubmit.addEventListener('click', handleGuess);

  // Enter Key on input
  DOM.guessInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleGuess();
    }
  });

  // Reset Game button
  DOM.btnReset.addEventListener('click', () => {
    audio.playClick();
    resetGame();
  });

  // Play Again from Modal
  DOM.btnPlayAgain.addEventListener('click', () => {
    audio.playClick();
    resetGame();
  });

  // Toggle Sound
  DOM.btnSound.addEventListener('click', () => {
    gameState.soundEnabled = !gameState.soundEnabled;
    localStorage.setItem('neoGuess_sound', gameState.soundEnabled);
    updateSoundButtonUI();
    if (gameState.soundEnabled) audio.playClick();
  });

  // Quick Action Buttons (+1, -1, Midpoint)
  document.querySelectorAll('[data-quick]').forEach(btn => {
    btn.addEventListener('click', (e) => {
      audio.playClick();
      const action = e.currentTarget.getAttribute('data-quick');
      let val = parseInt(DOM.guessInput.value) || Math.floor((gameState.currentMin + gameState.currentMax) / 2);

      if (action === '+1') val = Math.min(100, val + 1);
      else if (action === '-1') val = Math.max(1, val - 1);
      else if (action === 'mid') val = Math.floor((gameState.currentMin + gameState.currentMax) / 2);
      else if (action === 'clear') val = '';

      DOM.guessInput.value = val;
      DOM.guessInput.focus();
    });
  });

  // Close modal with Escape key
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && DOM.modalOverlay.classList.contains('active')) {
      DOM.modalOverlay.classList.remove('active');
    }
  });
}

// Handle User's Guess
function handleGuess() {
  if (gameState.isGameOver) return;

  const rawInput = DOM.guessInput.value.trim();
  const guess = parseInt(rawInput, 10);

  // Validation Check: Not a number or out of bounds
  if (isNaN(guess) || guess < 1 || guess > 100) {
    audio.playWarning();
    triggerInputShake();
    showPopup({
      type: 'warning',
      icon: '⚠️',
      title: 'INVALID NUMBER!',
      desc: 'Enter a valid number between 1 and 100.',
      badge: 'OUT OF BOUNDS'
    });
    return;
  }

  // Check if number was already guessed
  const alreadyGuessed = gameState.guessHistory.some(item => item.guess === guess);
  if (alreadyGuessed) {
    audio.playWarning();
    triggerInputShake();
    showPopup({
      type: 'warning',
      icon: '🔁',
      title: 'ALREADY GUESSED!',
      desc: `You've already tested ${guess}! Pick a new number.`,
      badge: 'REPEAT'
    });
    return;
  }

  // Increment attempts
  gameState.attempts++;
  DOM.attemptsDisplay.textContent = gameState.attempts;

  // Exact Logic from Main.java:
  // if (usernumber < mynumber) { ... }
  // else if (usernumber > mynumber) { ... }
  // else { ... }

  if (guess < gameState.secretNumber) {
    // TOO LOW!
    audio.playTooLow();
    gameState.currentMin = Math.max(gameState.currentMin, guess + 1);
    
    const record = {
      attempt: gameState.attempts,
      guess: guess,
      result: 'TOO LOW',
      type: 'low'
    };
    gameState.guessHistory.push(record);

    showPopup({
      type: 'low',
      icon: '📈',
      title: 'TOO LOW! TRY AGAIN.',
      desc: `Your guess ${guess} is too small. Shoot HIGHER!`,
      badge: `RANGE: ${gameState.currentMin} - ${gameState.currentMax}`
    });

    updateRangeMeter();
    renderHistory();
    triggerInputBounce();

  } else if (guess > gameState.secretNumber) {
    // TOO HIGH!
    audio.playTooHigh();
    gameState.currentMax = Math.min(gameState.currentMax, guess - 1);

    const record = {
      attempt: gameState.attempts,
      guess: guess,
      result: 'TOO HIGH',
      type: 'high'
    };
    gameState.guessHistory.push(record);

    showPopup({
      type: 'high',
      icon: '📉',
      title: 'TOO HIGH! TRY AGAIN.',
      desc: `Your guess ${guess} is too big. Aim LOWER!`,
      badge: `RANGE: ${gameState.currentMin} - ${gameState.currentMax}`
    });

    updateRangeMeter();
    renderHistory();
    triggerInputBounce();

  } else {
    // CONGRATULATIONS! CORRECT!
    handleVictory(guess);
  }

  // Reset input field and refocus
  DOM.guessInput.value = '';
  DOM.guessInput.focus();
}

// Victory Handler
function handleVictory(guess) {
  gameState.isGameOver = true;
  DOM.guessInput.disabled = true;
  DOM.btnSubmit.disabled = true;

  // Reveal Secret Number in Box
  DOM.secretBox.textContent = gameState.secretNumber;
  DOM.secretBox.classList.add('revealed');

  // Add to history
  gameState.guessHistory.push({
    attempt: gameState.attempts,
    guess: guess,
    result: 'CORRECT! 🎉',
    type: 'win'
  });
  renderHistory();

  // Save Best Score
  let isNewBest = false;
  if (!gameState.bestScore || gameState.attempts < gameState.bestScore) {
    gameState.bestScore = gameState.attempts;
    localStorage.setItem('neoGuess_bestScore', gameState.bestScore);
    isNewBest = true;
    updateBestScoreUI();
  }

  // Play Sound & Confetti
  audio.playVictory();
  confetti.fire(160);

  // Determine Rank Title
  let rank = 'LUCKY GUESSER';
  if (gameState.attempts <= 4) rank = '🧠 GALAXY BRAIN (OPTIMAL)';
  else if (gameState.attempts <= 7) rank = '⚡ BINARY SEARCH PRO';
  else if (gameState.attempts <= 10) rank = '🎯 SOLID DETECTIVE';
  else rank = '🛡️ PERSISTENT CRACKER';

  // Fill Victory Modal Details
  DOM.victoryNumber.textContent = gameState.secretNumber;
  DOM.victoryAttempts.textContent = `${gameState.attempts} Turns`;
  DOM.victoryRank.textContent = rank;
  DOM.victoryBest.textContent = `${gameState.bestScore} Turns ${isNewBest ? '⭐ NEW RECORD!' : ''}`;

  // Show Popup Toast on board
  showPopup({
    type: 'win',
    icon: '🎉',
    title: 'CORRECT NUMBER!',
    desc: `You found ${gameState.secretNumber} in ${gameState.attempts} attempts!`,
    badge: 'WINNER'
  });

  // Delay Grand Modal slightly for dramatic effect
  setTimeout(() => {
    DOM.modalOverlay.classList.add('active');
  }, 450);
}

// ==============================================================================
// POP-UP EFFECT SYSTEM
// ==============================================================================

function showIdlePopup() {
  DOM.popupContainer.innerHTML = `
    <div class="feedback-popup popup-idle">
      <div class="popup-icon">🎲</div>
      <div class="popup-title">A secret number between 1 and 100 has been generated. Make your first guess!</div>
    </div>
  `;
}

function showPopup({ type, icon, title, desc, badge }) {
  // Types: 'high', 'low', 'warning', 'win'
  let colorClass = 'popup-idle';
  if (type === 'high') colorClass = 'popup-high';
  else if (type === 'low') colorClass = 'popup-low';
  else if (type === 'warning') colorClass = 'popup-warning';
  else if (type === 'win') colorClass = 'popup-low';

  DOM.popupContainer.innerHTML = `
    <div class="feedback-popup ${colorClass} popup-bounce" id="active-feedback-popup">
      <div class="popup-main">
        <div class="popup-icon-box">${icon}</div>
        <div class="popup-text-group">
          <div class="popup-title">${title}</div>
          <div class="popup-desc">${desc}</div>
        </div>
      </div>
      <div style="display: flex; align-items: center; gap: 8px;">
        <span class="popup-badge">${badge}</span>
        <button class="popup-close-btn" title="Dismiss" onclick="dismissPopup()">✕</button>
      </div>
    </div>
  `;
}

// Dismiss popup helper
window.dismissPopup = function() {
  showIdlePopup();
};

// UI Visual Animations
function triggerInputShake() {
  DOM.guessInput.classList.remove('shake-anim');
  void DOM.guessInput.offsetWidth; // Trigger reflow
  DOM.guessInput.classList.add('shake-anim');
  setTimeout(() => DOM.guessInput.classList.remove('shake-anim'), 400);
}

function triggerInputBounce() {
  DOM.guessInput.classList.remove('popup-bounce');
  void DOM.guessInput.offsetWidth;
  DOM.guessInput.classList.add('popup-bounce');
  setTimeout(() => DOM.guessInput.classList.remove('popup-bounce'), 400);
}

// Update Range Visualizer Bar
function updateRangeMeter() {
  DOM.rangeMinText.textContent = gameState.currentMin;
  DOM.rangeMaxText.textContent = gameState.currentMax;

  // Calculate percentage fill from min to max
  const leftPercent = ((gameState.currentMin - 1) / 99) * 100;
  const rightPercent = ((100 - gameState.currentMax) / 99) * 100;
  const widthPercent = Math.max(3, 100 - leftPercent - rightPercent);

  DOM.rangeBarFill.style.left = `${leftPercent}%`;
  DOM.rangeBarFill.style.width = `${widthPercent}%`;
}

// Render Guess History Ledger
function renderHistory() {
  DOM.historyCount.textContent = gameState.guessHistory.length;

  if (gameState.guessHistory.length === 0) {
    DOM.historyList.innerHTML = `<span class="history-empty">No guesses logged yet. Your turn trail will appear here!</span>`;
    return;
  }

  DOM.historyList.innerHTML = gameState.guessHistory.map(item => {
    let chipClass = 'chip-low';
    let tagText = 'LOW ⬆️';
    if (item.type === 'high') {
      chipClass = 'chip-high';
      tagText = 'HIGH ⬇️';
    } else if (item.type === 'win') {
      chipClass = 'chip-win';
      tagText = 'CORRECT 🎉';
    }

    return `
      <div class="history-chip ${chipClass}">
        <span>#${item.attempt}:</span>
        <strong style="font-size: 1rem;">${item.guess}</strong>
        <span class="chip-tag">${tagText}</span>
      </div>
    `;
  }).reverse().join('');
}

// Sound Button UI update
function updateSoundButtonUI() {
  if (gameState.soundEnabled) {
    DOM.btnSound.innerHTML = `<span>🔊</span> Sound: ON`;
    DOM.btnSound.style.background = '#ffffff';
  } else {
    DOM.btnSound.innerHTML = `<span>🔇</span> Sound: OFF`;
    DOM.btnSound.style.background = '#e2e8f0';
  }
}

// Best Score UI update
function updateBestScoreUI() {
  if (gameState.bestScore !== null) {
    DOM.bestScoreDisplay.textContent = gameState.bestScore;
  } else {
    DOM.bestScoreDisplay.textContent = '-';
  }
}

// Bootstrap on DOM ready
document.addEventListener('DOMContentLoaded', initGame);
