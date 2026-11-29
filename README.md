# ⚡ Neo-Brutalist Number Guessing Game

A vibrant, high-contrast **Neo-Brutalist** UI for your Random Number Guessing Game, inspired by modern design trends (bold `3.5px` black borders, hard drop shadows, punchy pastel accents, retro stars, dynamic pop-up effects, and audio feedback).

Based directly on the core game logic from your [`Main.java`](./Main.java).

---

## 🎨 Design Aesthetic Highlights (Based on Your Examples)
- **High Contrast Borders:** `3.5px` solid black borders across cards, buttons, badges, and inputs.
- **Hard Offset Drop Shadows:** Zero-blur retro shadows (`5px 5px 0px #000`, `8px 8px 0px #000`).
- **Playful Neo-Brutalist Palette:**
  - Background: Pastel Mint Green with graph grid lines
  - Action Buttons: Neon Lime (`#a3e635`) & Cyber Yellow (`#fde047`)
  - Alerts: Bubblegum Pink / Coral (`#fb7185`) for **Too High** & Cyan (`#38bdf8`) for **Too Low**
- **Pop-Up Feedback System:** 
  - Dynamic spring-animated toast cards that bounce onto the screen after every turn.
  - Directional visual cues (⬆️ Shoot Higher / ⬇️ Aim Lower).
  - Grand Victory Modal with full-screen confetti blast when you crack the secret number!
- **8-Bit Retro Sound Effects:** Built with native Web Audio API oscillators (100% offline, zero lag, toggleable mute button).
- **Dynamic Clue Meter:** Visually visualizes the narrowing range between 1 and 100 as you guess.

---

## 🚀 How to Run

### Option 1: Web Frontend (Recommended - Instant Play)
1. Navigate to this folder:
   ```
   C:\Users\Himanshu Jain\OneDrive\Desktop\Himanshu\PROJECTS\JAVA PROJECT FOR PRACTISE
   ```
2. Double-click **`index.html`** to launch it in any web browser (Chrome, Edge, Brave, Firefox, etc.).
3. Enjoy the instant animations, sounds, and neo-brutalist popups!

### Option 2: Java Swing Desktop GUI
If you want to run it natively inside Java (VS Code, IntelliJ, Eclipse, or Command Line):
1. Open this folder in your Java IDE or terminal.
2. Compile and run `GameGUI.java`:
   ```bash
   javac GameGUI.java
   java GameGUI
   ```

### Option 3: Original Console CLI
Your original command-line game logic remains untouched in [`Main.java`](./Main.java):
```bash
javac Main.java
java Main
```

---

## 📁 File Structure
- `index.html` — The main Neo-Brutalist web game page.
- `style.css` — Neo-Brutalist styling rules, animations, and color tokens.
- `app.js` — Game controller, Web Audio synth, confetti engine, and pop-up manager.
- `GameGUI.java` — Java Swing Desktop GUI with matching Neo-Brutalism styling and popups.
- `Main.java` — Your original Java console logic.
