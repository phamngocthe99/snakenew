export class VoiceController {
  constructor({ onCommand, onWord, onStatus, onVolume }) {
    this.onCommand = onCommand;
    this.onWord = onWord;
    this.onStatus = onStatus;
    this.onVolume = onVolume;
    this.recognition = null;
    this.isRunning = false;
    this.processedWords = 0;
  }

  async start() {
    this.isRunning = true;
    this.#startMeter();
    this.#startSpeech();
  }

  stop() {
    this.isRunning = false;
    if (this.recognition) {
      try { this.recognition.stop(); } catch (_) {}
    }
  }

  async #startMeter() {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
      const source = audioCtx.createMediaStreamSource(stream);
      const analyser = audioCtx.createAnalyser();
      analyser.fftSize = 256;
      source.connect(analyser);
      const data = new Uint8Array(analyser.frequencyBinCount);

      const tick = () => {
        if (!this.isRunning) { this.onVolume(0); return; }
        analyser.getByteFrequencyData(data);
        const avg = data.reduce((a, b) => a + b, 0) / data.length;
        this.onVolume(Math.min(100, Math.round(avg * 2.5)));
        requestAnimationFrame(tick);
      };
      tick();
    } catch {
      this.onStatus('⚠️ Không mở được Micro (Dùng nút L/N bên dưới)');
    }
  }

  #startSpeech() {
    const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRec) {
      this.onStatus('❌ Trình duyệt chưa hỗ trợ Web Speech API');
      return;
    }

    this.recognition = new SpeechRec();
    this.recognition.lang = 'vi-VN';
    this.recognition.continuous = true;
    this.recognition.interimResults = true;

    this.recognition.onstart = () => this.onStatus('🎤 Đang nghe giọng nói (vi-VN)...');

    this.recognition.onresult = (event) => {
      const res = event.results[event.resultIndex];
      const words = res[0].transcript.trim().toLowerCase().split(/\s+/);

      for (let i = this.processedWords; i < words.length; i++) {
        const cleanWord = words[i].replace(/[^a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]/g, '');
        if (!cleanWord) continue;

        this.onWord(cleanWord);
        if (cleanWord.startsWith('l')) {
          this.onCommand('L');
          this.processedWords = i + 1;
        } else if (cleanWord.startsWith('n')) {
          this.onCommand('N');
          this.processedWords = i + 1;
        }
      }
      if (res.isFinal) this.processedWords = 0;
    };

    this.recognition.onend = () => {
      if (this.isRunning) {
        this.processedWords = 0;
        try { this.recognition.start(); } catch (_) {}
      }
    };

    try { this.recognition.start(); } catch (_) {}
  }
}