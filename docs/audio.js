// Web Audio API synthesizer + 5-level looping BGM manager for Sweet Hop Web Demo

class SweetAudio {
  constructor() {
    this.ctx = null;
    this.muted = false;
    this.unlocked = false;
    this.bgmAudio = null;
    this.currentBgmFile = null;
    this.bgmTargetVolume = 0.26;
    this.marimbaStep = 0;

    document.addEventListener("visibilitychange", () => {
      if (!this.bgmAudio) return;
      if (document.hidden) {
        this.bgmAudio.pause();
      } else if (!this.muted && this.unlocked) {
        this.bgmAudio.play().catch(() => {});
      }
    });
  }

  unlock() {
    if (!this.ctx) {
      const AudioCtx = window.AudioContext || window.webkitAudioContext;
      if (AudioCtx) this.ctx = new AudioCtx();
    }
    if (this.ctx && this.ctx.state === "suspended") {
      this.ctx.resume().catch(() => {});
    }
    this.unlocked = true;
    if (this.bgmAudio && !this.muted && this.bgmAudio.paused) {
      this.bgmAudio.play().catch(() => {});
    }
  }

  toggleMute() {
    this.muted = !this.muted;
    if (this.bgmAudio) {
      this.bgmAudio.muted = this.muted;
      if (!this.muted && this.unlocked && this.bgmAudio.paused) {
        this.bgmAudio.play().catch(() => {});
      }
    }
    return this.muted;
  }

  playBgm(fileName) {
    if (!fileName || this.currentBgmFile === fileName) return;
    this.currentBgmFile = fileName;

    if (this.bgmAudio) {
      const oldAudio = this.bgmAudio;
      oldAudio.pause();
      oldAudio.src = "";
    }

    const audio = new Audio(`assets/audio/${fileName}`);
    audio.loop = true;
    audio.volume = this.bgmTargetVolume;
    audio.muted = this.muted;
    this.bgmAudio = audio;

    if (this.unlocked && !this.muted) {
      audio.play().catch(() => {});
    }
  }

  _tone(freqStart, freqEnd, duration, type = "sine", gainVal = 0.16, delay = 0) {
    if (this.muted || !this.ctx) return;
    const now = this.ctx.currentTime + delay;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freqStart, now);
    if (freqEnd !== freqStart) {
      osc.frequency.exponentialRampToValueAtTime(Math.max(20, freqEnd), now + duration);
    }
    gain.gain.setValueAtTime(0.001, now);
    gain.gain.linearRampToValueAtTime(gainVal, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.0008, now + duration);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start(now);
    osc.stop(now + duration + 0.02);
  }

  _noise(duration, filterFreq = 1200, gainVal = 0.12, delay = 0) {
    if (this.muted || !this.ctx) return;
    const sampleRate = this.ctx.sampleRate;
    const bufferSize = Math.floor(sampleRate * duration);
    const buffer = this.ctx.createBuffer(1, bufferSize, sampleRate);
    const data = buffer.getChannelData(0);
    for (let i = 0; i < bufferSize; i++) {
      data[i] = (Math.random() * 2 - 1) * Math.exp(-i / (bufferSize * 0.45));
    }
    const src = this.ctx.createBufferSource();
    src.buffer = buffer;

    const filter = this.ctx.createBiquadFilter();
    filter.type = "bandpass";
    filter.frequency.value = filterFreq;
    filter.Q.value = 1.6;

    const gain = this.ctx.createGain();
    const now = this.ctx.currentTime + delay;
    gain.gain.setValueAtTime(gainVal, now);
    gain.gain.exponentialRampToValueAtTime(0.001, now + duration);

    src.connect(filter);
    filter.connect(gain);
    gain.connect(this.ctx.destination);
    src.start(now);
  }

  playPop() {
    this._tone(420, 740, 0.11, "sine", 0.16);
  }

  playJump() {
    this._tone(320, 660, 0.16, "triangle", 0.16);
  }

  playButtonClick() {
    this._tone(540, 320, 0.07, "square", 0.08);
    this._noise(0.14, 900, 0.09, 0.05);
  }

  playConveyorFlip() {
    this._tone(240, 390, 0.12, "triangle", 0.12);
    this._tone(390, 310, 0.09, "triangle", 0.09, 0.09);
  }

  playSeesawFlip() {
    this._tone(220, 150, 0.09, "triangle", 0.15);
    this._tone(290, 210, 0.08, "sine", 0.12, 0.06);
  }

  playSpringBoing() {
    this._tone(180, 640, 0.28, "sine", 0.2);
    this._tone(360, 820, 0.22, "triangle", 0.1, 0.05);
  }

  playTrampolineBounce() {
    const scale = [523.25, 587.33, 659.25, 783.99, 880.0, 1046.5];
    const freq = scale[this.marimbaStep % scale.length];
    this.marimbaStep++;
    this._tone(freq, freq * 1.03, 0.22, "sine", 0.2);
    this._tone(freq * 2, freq * 2, 0.09, "triangle", 0.07);
  }

  playElevator() {
    this._tone(330, 523, 0.24, "sine", 0.12);
    this._tone(784, 784, 0.16, "sine", 0.1, 0.22);
  }

  playFerrisChime() {
    const notes = [659.25, 783.99, 987.77, 1318.5];
    notes.forEach((f, i) => this._tone(f, f, 0.18, "sine", 0.1, i * 0.06));
  }

  playCraneRelease() {
    this._tone(520, 380, 0.08, "triangle", 0.14);
    this._tone(680, 880, 0.1, "sine", 0.1, 0.05);
  }

  playOvenTick() {
    this._tone(720, 620, 0.05, "triangle", 0.07);
  }

  playOvenDone() {
    this._tone(587.33, 587.33, 0.14, "sine", 0.18, 0);
    this._tone(880.0, 880.0, 0.3, "sine", 0.22, 0.12);
    this._noise(0.18, 1800, 0.08, 0.08);
  }

  playFrostingSquirt() {
    this._tone(420, 240, 0.18, "sine", 0.16);
    this._noise(0.15, 700, 0.1, 0.02);
  }

  playSprinkles() {
    [987, 1175, 1318, 1568, 1760].forEach((f, i) => {
      this._tone(f, f * 1.02, 0.12, "sine", 0.09, i * 0.045);
    });
  }

  playPipeWhoosh() {
    this._noise(0.35, 1100, 0.14);
    this._tone(320, 920, 0.32, "sine", 0.13);
  }

  playStar() {
    this._tone(880, 1175, 0.14, "sine", 0.16);
    this._tone(1318, 1760, 0.18, "sine", 0.14, 0.08);
  }

  playCrunchBite() {
    this._noise(0.11, 2100, 0.22, 0);
    this._tone(340, 190, 0.08, "triangle", 0.14, 0.01);
    this._noise(0.09, 2600, 0.16, 0.06);
  }

  playYummyGiggle() {
    const notes = [587.33, 739.99, 880.0, 1174.66];
    notes.forEach((f, i) => this._tone(f, f * 1.05, 0.14, "sine", 0.14, i * 0.07));
  }

  playCoin() {
    this._tone(987.77, 1318.5, 0.12, "sine", 0.16);
    this._tone(1318.5, 1975.5, 0.2, "sine", 0.14, 0.06);
  }

  playChaChing() {
    this._tone(1046.5, 1046.5, 0.12, "triangle", 0.18, 0);
    this._tone(1567.98, 1567.98, 0.35, "sine", 0.22, 0.1);
    this._tone(2093.0, 2093.0, 0.4, "sine", 0.16, 0.14);
  }

  playMagicCloud() {
    [523, 659, 784, 1046, 1318].forEach((f, i) => {
      this._tone(f, f * 1.04, 0.22, "sine", 0.12, i * 0.06);
    });
  }
}

window.sweetAudio = new SweetAudio();
