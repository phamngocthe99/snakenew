export class SnakeGame {
  constructor(canvas, { onScore, onLevelUp, onGameOver, onTurn }) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.GRID = 20;
    this.TILE = canvas.width / this.GRID;

    this.onScore = onScore;
    this.onLevelUp = onLevelUp;
    this.onGameOver = onGameOver;
    this.onTurn = onTurn;

    // Cấu hình giới hạn cấp độ & độ to của rắn
    this.MAX_LEVEL = 6;          // Cấp độ tối đa
    this.POINTS_PER_LEVEL = 30;  // Cứ 30 điểm (3 mồi) lên 1 cấp
    this.MIN_INTERVAL = 145;     // Giới hạn tốc độ nhanh nhất (145ms/bước để vẫn kịp nói L/N)
    this.MAX_THICKNESS = 1.75;   // Giới hạn độ phình to tối đa (gấp 1.75 lần kích thước gốc)

    this.snake = [];
    this.dir = { x: 1, y: 0 };
    this.turnQueue = [];
    this.food = { x: 14, y: 10 };
    this.score = 0;
    this.level = 1;
    this.eatenCount = 0;
    this.isRunning = false;
    this.baseInterval = 250;
    this.stepInterval = 250;
    this.lastStep = 0;
  }

  start(baseSpeedMs) {
    this.baseInterval = baseSpeedMs;
    this.stepInterval = baseSpeedMs;
    this.snake = [{ x: 10, y: 10 }, { x: 9, y: 10 }, { x: 8, y: 10 }];
    this.dir = { x: 1, y: 0 };
    this.turnQueue = [];
    this.score = 0;
    this.level = 1;
    this.eatenCount = 0;

    this.onScore(0);
    this.onLevelUp?.(this.level, this.MAX_LEVEL, false);
    this.#spawnFood();
    this.isRunning = true;
    this.lastStep = performance.now();
    requestAnimationFrame((t) => this.#loop(t));
  }

  queueTurn(side) {
    if (!this.isRunning || this.turnQueue.length >= 2) return;
    this.turnQueue.push(side);
    this.onTurn?.(side);
  }

  #loop(now) {
    if (!this.isRunning) return;
    if (now - this.lastStep >= this.stepInterval) {
      this.#step();
      this.lastStep = now;
    }
    this.#draw();
    requestAnimationFrame((t) => this.#loop(t));
  }

  #step() {
    if (this.turnQueue.length > 0) {
      const turn = this.turnQueue.shift();
      this.dir = turn === 'L'
        ? { x: this.dir.y, y: -this.dir.x }
        : { x: -this.dir.y, y: this.dir.x };
    }

    // Xuyên qua 4 cạnh tường bằng Modulo
    const head = {
      x: (((this.snake[0].x + this.dir.x) % this.GRID) + this.GRID) % this.GRID,
      y: (((this.snake[0].y + this.dir.y) % this.GRID) + this.GRID) % this.GRID
    };

    if (this.snake.some(s => s.x === head.x && s.y === head.y)) {
      this.isRunning = false;
      this.onGameOver(this.score);
      return;
    }

    this.snake.unshift(head);

    if (head.x === this.food.x && head.y === this.food.y) {
      this.score += 10;
      this.eatenCount += 1;
      this.onScore(this.score);
      this.#updateLevel();
      this.#spawnFood();
    } else {
      this.snake.pop();
    }
  }

  #updateLevel() {
    const calculatedLevel = Math.floor(this.score / this.POINTS_PER_LEVEL) + 1;
    const clampedLevel = Math.min(this.MAX_LEVEL, calculatedLevel);

    if (clampedLevel > this.level) {
      this.level = clampedLevel;
      // Giảm thời gian mỗi bước theo cấp độ, nhưng không thấp hơn MIN_INTERVAL
      const speedReduction = (this.level - 1) * 22;
      this.stepInterval = Math.max(this.MIN_INTERVAL, this.baseInterval - speedReduction);
      this.onLevelUp?.(this.level, this.MAX_LEVEL, true);
    }
  }

  #spawnFood() {
    while (true) {
      const f = {
        x: Math.floor(Math.random() * this.GRID),
        y: Math.floor(Math.random() * this.GRID)
      };
      if (!this.snake.some(s => s.x === f.x && s.y === f.y)) {
        this.food = f;
        break;
      }
    }
  }

  #draw() {
    const { ctx, canvas, TILE } = this;
    ctx.fillStyle = '#030712';
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    // Lưới mờ
    ctx.strokeStyle = 'rgba(255,255,255,0.03)';
    for (let i = 1; i < this.GRID; i++) {
      ctx.beginPath();
      ctx.moveTo(i * TILE, 0); ctx.lineTo(i * TILE, canvas.height);
      ctx.moveTo(0, i * TILE); ctx.lineTo(canvas.width, i * TILE);
      ctx.stroke();
    }

    // Mồi
    ctx.fillStyle = '#f43f5e';
    ctx.beginPath();
    ctx.arc(this.food.x * TILE + TILE / 2, this.food.y * TILE + TILE / 2, TILE * 0.36, 0, Math.PI * 2);
    ctx.fill();

    // Tính hệ số phình to của rắn theo số mồi đã ăn (tăng dần từ 1.0 lên tối đa MAX_THICKNESS)
    const growthScale = Math.min(this.MAX_THICKNESS, 1 + this.eatenCount * 0.045);
    const baseRadius = TILE * 0.28; // Bán kính khởi đầu mảnh mai

    // Vẽ rắn từ đuôi lên đầu để đầu luôn đè lên trên đẹp mắt
    for (let idx = this.snake.length - 1; idx >= 0; idx--) {
      const seg = this.snake[idx];
      const cx = seg.x * TILE + TILE / 2;
      const cy = seg.y * TILE + TILE / 2;

      // Phần đầu và nửa thân trước béo nhất, phần đuôi thuôn nhỏ dần tự nhiên
      const taper = 1 - (idx / (this.snake.length + 2)) * 0.35;
      const radius = baseRadius * growthScale * taper;

      ctx.fillStyle = idx === 0 ? '#38bdf8' : '#10b981';
      ctx.beginPath();
      ctx.arc(cx, cy, radius, 0, Math.PI * 2);
      ctx.fill();

      // Vẽ mắt trên đầu rắn
      if (idx === 0) {
        ctx.fillStyle = '#030712';
        const eyeOffset = radius * 0.45;
        const leftEyeX = cx + this.dir.x * (radius * 0.3) + this.dir.y * eyeOffset;
        const leftEyeY = cy + this.dir.y * (radius * 0.3) - this.dir.x * eyeOffset;
        const rightEyeX = cx + this.dir.x * (radius * 0.3) - this.dir.y * eyeOffset;
        const rightEyeY = cy + this.dir.y * (radius * 0.3) + this.dir.x * eyeOffset;

        ctx.beginPath();
        ctx.arc(leftEyeX, leftEyeY, 2.2, 0, Math.PI * 2);
        ctx.arc(rightEyeX, rightEyeY, 2.2, 0, Math.PI * 2);
        ctx.fill();
      }
    }

    // Nhãn L↺ (trái) và N↻ (phải) tự động đẩy ra xa theo độ béo của đầu rắn
    const h = this.snake[0];
    if (!h) return;
    const cx = h.x * TILE + TILE / 2;
    const cy = h.y * TILE + TILE / 2;
    const labelDist = baseRadius * growthScale + 13;

    ctx.font = 'bold 12px sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#facc15';
    ctx.fillText('L↺', cx + this.dir.y * labelDist, cy - this.dir.x * labelDist);
    ctx.fillStyle = '#f472b6';
    ctx.fillText('N↻', cx - this.dir.y * labelDist, cy + this.dir.x * labelDist);
  }
}