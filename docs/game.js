// Sweet Hop — Complete 5-Level HTML5 Canvas Web Demo
// Uses the exact 15 3D clay sprites, 5 BGM tracks, and 5-level geometry from the Android app.

(() => {
  const canvas = document.getElementById("gameCanvas");
  const ctx = canvas.getContext("2d");
  const audio = window.sweetAudio;

  // =========================================================================
  // 1. SPRITE ATLAS PRELOADER
  // =========================================================================
  const SPRITE_FILES = [
    "pastry_raw_dough.png",
    "pastry_gingerbread.png",
    "pastry_purple_donut.png",
    "pastry_pink_piglet.png",
    "pastry_berry_cupcake.png",
    "customer_piglet.png",
    "customer_bunny.png",
    "customer_bear.png",
    "customer_fox.png",
    "prop_baking_oven.png",
    "prop_cash_register.png",
    "bg_bakery_plum.jpg",
    "bg_bunny_garden.jpg",
    "bg_gingerbread_workshop.jpg",
    "bg_space_chocolate.jpg"
  ];

  const sprites = {};
  SPRITE_FILES.forEach((name) => {
    const img = new Image();
    img.src = `assets/sprites/${name}`;
    sprites[name] = img;
  });

  function spriteReady(name) {
    const img = sprites[name];
    return img && img.complete && img.naturalWidth > 0 ? img : null;
  }

  function drawSpriteFit(name, cx, cy, maxW, maxH, bottomY = null) {
    const img = spriteReady(name);
    if (!img) return null;
    const scale = Math.min(maxW / img.naturalWidth, maxH / img.naturalHeight);
    const w = img.naturalWidth * scale;
    const h = img.naturalHeight * scale;
    const x = cx - w * 0.5;
    const y = bottomY !== null ? bottomY - h : cy - h * 0.5;
    ctx.drawImage(img, x, y, w, h);
    return { x, y, w, h };
  }

  function drawBackdropParallax(name, parallaxPx) {
    const img = spriteReady(name);
    if (!img) {
      ctx.fillStyle = "#3c2345";
      ctx.fillRect(0, 0, STOREFRONT_WIDTH, STOREFRONT_HEIGHT);
      return;
    }
    const scale = Math.max(STOREFRONT_WIDTH / img.naturalWidth, STOREFRONT_HEIGHT / img.naturalHeight) * 1.04;
    const drawW = img.naturalWidth * scale;
    const drawH = img.naturalHeight * scale;
    const topY = (STOREFRONT_HEIGHT - drawH) * 0.5;
    let startX = parallaxPx % drawW;
    if (startX > 0) startX -= drawW;
    for (let x = startX; x < STOREFRONT_WIDTH + 4; x += drawW) {
      ctx.drawImage(img, x, topY, drawW + 2, drawH);
    }
  }

  function drawWarmVignette(alpha = 0.28) {
    const g = ctx.createRadialGradient(
      STOREFRONT_WIDTH * 0.5,
      STOREFRONT_HEIGHT * 0.48,
      STOREFRONT_WIDTH * 0.25,
      STOREFRONT_WIDTH * 0.5,
      STOREFRONT_HEIGHT * 0.5,
      STOREFRONT_WIDTH * 0.72
    );
    g.addColorStop(0, "rgba(0,0,0,0)");
    g.addColorStop(1, `rgba(28, 14, 34, ${alpha})`);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, STOREFRONT_WIDTH, STOREFRONT_HEIGHT);
  }

  // =========================================================================
  // 2. CAMERA
  // =========================================================================
  const camera = {
    x: 0,
    y: 0,
    viewH: STOREFRONT_HEIGHT / FACTORY_CAMERA_ZOOM,
    viewW: STOREFRONT_WIDTH / FACTORY_CAMERA_ZOOM,
    scale: FACTORY_CAMERA_ZOOM,
    lookX: 78,
    lookY: 0,
    snap(tx, ty) {
      this.lookX = 78;
      this.lookY = 0;
      this.x = clamp(tx - this.viewW * 0.36, 0, FACTORY_WORLD_WIDTH - this.viewW);
      this.y = clamp(ty - this.viewH * 0.56, 0, FACTORY_WORLD_HEIGHT - this.viewH);
    },
    follow(tx, ty, vx, vy, dt, inPipe) {
      const desiredX = inPipe ? clamp(vx * 0.12, -75, 95) : clamp(vx * 0.38 + 68, -55, 155);
      const desiredY = inPipe ? clamp(vy * 0.12, -65, 65) : clamp(vy * 0.09, -50, 45);
      const ll = 1 - Math.exp(-4.2 * dt);
      this.lookX += (desiredX - this.lookX) * ll;
      this.lookY += (desiredY - this.lookY) * ll;

      const ax = inPipe ? 0.5 : 0.38;
      const ay = inPipe ? 0.5 : 0.58;
      const targetX = clamp(tx + this.lookX - this.viewW * ax, 0, FACTORY_WORLD_WIDTH - this.viewW);
      const targetY = clamp(ty + this.lookY - this.viewH * ay, 0, FACTORY_WORLD_HEIGHT - this.viewH);
      const fl = 1 - Math.exp(-(inPipe ? 5.5 : 4.6) * dt);
      this.x += (targetX - this.x) * fl;
      this.y += (targetY - this.y) * fl;
    },
    screenToWorld(sx, sy) {
      return { x: this.x + sx / this.scale, y: this.y + sy / this.scale };
    }
  };

  // =========================================================================
  // 3. GAME STATE
  // =========================================================================
  const state = {
    act: "STOREFRONT", // STOREFRONT | FACTORY | DELIVERY
    time: 0,
    levelIdx: 0,
    orderIdx: 0,
    selectedChar: "DONUT",
    baked: false,
    frosting: null,
    topping: null,

    // Storefront entry chute animation
    chuteAnim: 0,
    chuteActive: false,

    // Factory physics
    pastry: {
      x: 125,
      y: 760,
      vx: 0,
      vy: 0,
      rot: 0,
      onGround: false,
      squashX: 1,
      squashY: 1,
      checkpointX: 125,
      checkpointY: 760,
      idleTimer: 0
    },
    levelState: null,

    // Pipe travel
    pipeTravel: null,

    // Magic cloud rescue & help
    helpTarget: null,
    helpTimer: 0,
    lastHelpTap: -10,
    cloudRescue: null,

    // Particles
    particles: [],
    royalSparkles: Array.from({ length: 28 }, () => ({
      x: Math.random() * STOREFRONT_WIDTH,
      y: Math.random() * STOREFRONT_HEIGHT,
      r: 2 + Math.random() * 3.5,
      sp: 12 + Math.random() * 24,
      ph: Math.random() * Math.PI * 2
    })),

    // Delivery & Checkout (Act 3)
    delivery: {
      dropProgress: 0,
      biteCount: 0,
      biteTimer: 0,
      autoBiteDone: false,
      eatingBounce: 0,
      coins: [],
      flyingCoins: [],
      coinsCollected: 0,
      registerBounce: 0,
      bellPulse: 0,
      receiptProgress: 0,
      checkoutComplete: false
    }
  };

  function clamp(v, min, max) {
    return Math.max(min, Math.min(max, v));
  }

  function dist(x1, y1, x2, y2) {
    return Math.hypot(x1 - x2, y1 - y2);
  }

  function currentLevel() {
    return LEVELS[state.levelIdx];
  }

  function currentOrder() {
    return CUSTOMER_ORDERS[state.orderIdx % CUSTOMER_ORDERS.length];
  }

  // =========================================================================
  // 4. PARTICLES
  // =========================================================================
  function spawnParticles(x, y, count, opts = {}) {
    const colors = opts.colors || ["#FFE066", "#FF86AA", "#B57BFF", "#63D6B8", "#FFFFFF"];
    for (let i = 0; i < count; i++) {
      const ang = (opts.angleMin ?? 0) + Math.random() * ((opts.angleMax ?? Math.PI * 2) - (opts.angleMin ?? 0));
      const spd = (opts.speedMin ?? 45) + Math.random() * ((opts.speedMax ?? 190) - (opts.speedMin ?? 45));
      state.particles.push({
        x,
        y,
        vx: Math.cos(ang) * spd,
        vy: Math.sin(ang) * spd - (opts.upBoost ?? 40),
        size: (opts.sizeMin ?? 4) + Math.random() * ((opts.sizeMax ?? 9) - (opts.sizeMin ?? 4)),
        color: colors[Math.floor(Math.random() * colors.length)],
        life: 0,
        maxLife: (opts.lifeMin ?? 0.5) + Math.random() * ((opts.lifeMax ?? 1.0) - (opts.lifeMin ?? 0.5)),
        shape: opts.shape || "circle",
        gravity: opts.gravity ?? 260,
        world: opts.world ?? (state.act === "FACTORY")
      });
    }
  }

  // =========================================================================
  // 5. SCENE INITIALIZERS
  // =========================================================================
  function enterStorefront(keepLevel = true) {
    state.act = "STOREFRONT";
    state.chuteActive = false;
    state.chuteAnim = 0;
    state.baked = false;
    state.frosting = null;
    state.topping = null;
    state.helpTarget = null;
    state.cloudRescue = null;
    state.particles = [];
    if (!keepLevel) {
      state.levelIdx = currentOrder().levelIndex;
    }
    state.selectedChar = currentOrder().character;
    audio.playBgm("bgm_bakery.mp3");
  }

  function startFactoryLevel(levelIdx = state.levelIdx) {
    state.levelIdx = levelIdx;
    const lvl = currentLevel();
    state.act = "FACTORY";
    state.baked = false;
    state.frosting = null;
    state.topping = null;
    state.pipeTravel = null;
    state.helpTarget = null;
    state.helpTimer = 0;
    state.cloudRescue = null;
    state.particles = [];

    state.pastry = {
      x: lvl.spawnX,
      y: lvl.spawnY,
      vx: 75,
      vy: 0,
      rot: 0,
      onGround: false,
      squashX: 1,
      squashY: 1,
      checkpointX: lvl.spawnX,
      checkpointY: lvl.spawnY,
      idleTimer: 0
    };

    state.levelState = {
      conveyors: lvl.conveyors.map((c) => ({ ...c, dir: c.startsRight ? 1 : -1, offset: 0 })),
      stations: lvl.stations.map((s) => ({
        ...s,
        state: "IDLE", // IDLE | ACTIVE | DONE
        timer: 0,
        tickAccum: 0,
        wiggle: 0
      })),
      trampolines: lvl.trampolines.map((t) => ({ ...t, bounceAnim: 0 })),
      buttons: lvl.buttons.map((b) => ({ ...b, pressed: false, pressAnim: 0 })),
      gates: lvl.gates.map((g) => ({ ...g, open: false, openProgress: 0 })),
      elevators: lvl.elevators.map((e) => ({
        ...e,
        y: e.startAtTop ? e.topY : e.bottomY,
        targetAtTop: e.startAtTop,
        waiting: false
      })),
      springPlungers: lvl.springPlungers.map((sp) => ({ ...sp, comp: 0, waiting: false })),
      seesaws: lvl.seesaws.map((ss) => ({
        ...ss,
        tiltRight: ss.initialTiltRight,
        angle: (ss.initialTiltRight ? 1 : -1) * (ss.maxAngleDeg * Math.PI) / 180
      })),
      ferrisWheels: lvl.ferrisWheels.map((fw) => ({
        ...fw,
        angle: 0,
        boostTimer: 0,
        carryingBucket: -1,
        releaseCooldown: 0
      })),
      cranes: lvl.cranes.map((cr) => ({
        ...cr,
        x: (cr.railMinX + cr.railMaxX) * 0.5,
        dir: 1,
        holding: false,
        releaseCooldown: 0,
        swing: 0
      })),
      stars: lvl.stars.map((st) => ({ ...st, collected: false })),
      pipeCooldown: 0
    };

    camera.snap(lvl.spawnX, lvl.spawnY);
    audio.playBgm(lvl.bgm);
  }

  function enterDelivery() {
    state.act = "DELIVERY";
    state.particles = [];
    state.delivery = {
      dropProgress: 0,
      biteCount: 0,
      biteTimer: 0.9,
      autoBiteDone: false,
      eatingBounce: 0,
      coins: [
        { x: 560, y: 495, collected: false, bob: 0 },
        { x: 640, y: 485, collected: false, bob: 1.4 },
        { x: 720, y: 495, collected: false, bob: 2.8 }
      ],
      flyingCoins: [],
      coinsCollected: 0,
      registerBounce: 0,
      bellPulse: 0,
      receiptProgress: 0,
      checkoutComplete: false
    };
    audio.playBgm("bgm_bakery.mp3");
    audio.playPipeWhoosh();
  }

  // =========================================================================
  // 6. PIPE SPLINE HELPER
  // =========================================================================
  function evalPipePoint(points, t) {
    if (points.length === 1) return { x: points[0][0], y: points[0][1] };
    const segs = points.length - 1;
    const scaled = clamp(t, 0, 1) * segs;
    const i = Math.min(Math.floor(scaled), segs - 1);
    const lt = scaled - i;

    const p0 = points[Math.max(0, i - 1)];
    const p1 = points[i];
    const p2 = points[i + 1];
    const p3 = points[Math.min(points.length - 1, i + 2)];

    const t2 = lt * lt;
    const t3 = t2 * lt;
    const x =
      0.5 *
      (2 * p1[0] +
        (-p0[0] + p2[0]) * lt +
        (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * t2 +
        (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * t3);
    const y =
      0.5 *
      (2 * p1[1] +
        (-p0[1] + p2[1]) * lt +
        (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * t2 +
        (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * t3);
    return { x, y };
  }

  // =========================================================================
  // 7. SMART HELP & MAGIC CLOUD RESCUE
  // =========================================================================
  function findNextHelpTarget() {
    const ls = state.levelState;
    const p = state.pastry;
    if (!ls) return null;

    const candidates = [];
    ls.stations.forEach((s) => {
      if (s.state !== "DONE") candidates.push({ x: s.x, y: (s.topY + s.floorY) * 0.5, label: s.type });
    });
    ls.buttons.forEach((b) => {
      const gate = ls.gates.find((g) => g.id === b.targetId);
      if (gate && !gate.open) candidates.push({ x: b.centerX, y: b.centerY, label: "BUTTON" });
    });
    ls.elevators.forEach((e) => {
      if (Math.abs(p.x - (e.x + e.width * 0.5)) < 260) {
        candidates.push({ x: e.x + e.width * 0.5, y: e.y - 25, label: "ELEVATOR" });
      }
    });
    ls.springPlungers.forEach((sp) => {
      if (sp.x + sp.width > p.x - 80) candidates.push({ x: sp.x + sp.width * 0.5, y: sp.y, label: "SPRING" });
    });
    ls.seesaws.forEach((ss) => {
      if (ss.pivotX + ss.halfLength > p.x - 80) candidates.push({ x: ss.pivotX, y: ss.pivotY, label: "SEESAW" });
    });
    ls.ferrisWheels.forEach((fw) => {
      if (fw.centerX + fw.radius > p.x - 80) candidates.push({ x: fw.centerX, y: fw.centerY, label: "FERRIS" });
    });
    ls.cranes.forEach((cr) => {
      if (cr.holding || cr.railMaxX > p.x - 80) candidates.push({ x: cr.x, y: cr.railY + cr.cableLength, label: "CRANE" });
    });

    if (candidates.length === 0) return null;
    candidates.sort((a, b) => dist(p.x, p.y, a.x, a.y) - dist(p.x, p.y, b.x, b.y));
    return candidates[0];
  }

  function triggerHelpOrRescue() {
    const now = state.time;
    const isSecondTap = now - state.lastHelpTap < 4.0 && state.helpTimer > 0;
    state.lastHelpTap = now;

    if (!isSecondTap) {
      state.helpTarget = findNextHelpTarget();
      state.helpTimer = 4.5;
      audio.playPop();
      return;
    }

    // Second tap -> Magic Cloud Rescue! Carry pastry safely forward to next platform or pipe
    const lvl = currentLevel();
    const p = state.pastry;
    let targetX = Math.min(p.x + 360, FACTORY_WORLD_WIDTH - 140);
    let targetY = p.y - 110;

    // Prefer next platform or pipe intake ahead
    const aheadPipe = lvl.vacuumPipes.find((vp) => vp.points[0][0] > p.x + 60 && vp.points[0][0] < p.x + 620);
    const aheadPlat = lvl.platforms.find((pl) => pl.x + pl.width * 0.5 > p.x + 140);
    if (aheadPipe) {
      targetX = aheadPipe.points[0][0];
      targetY = aheadPipe.points[0][1];
    } else if (aheadPlat) {
      targetX = aheadPlat.x + Math.min(120, aheadPlat.width * 0.45);
      targetY = aheadPlat.y - CHARACTER_RADIUS - 16;
    }

    // Release from any active crane or wheel
    if (state.levelState) {
      state.levelState.cranes.forEach((c) => (c.holding = false));
      state.levelState.ferrisWheels.forEach((fw) => (fw.carryingBucket = -1));
    }

    state.cloudRescue = {
      startX: p.x,
      startY: p.y,
      targetX,
      targetY,
      t: 0,
      duration: 1.05
    };
    state.helpTimer = 0;
    audio.playMagicCloud();
    spawnParticles(p.x, p.y, 16, { colors: ["#FFFFFF", "#FFE066", "#E0CCFF"], world: true });
  }

  // =========================================================================
  // 8. UPDATE LOOP
  // =========================================================================
  function update(dt) {
    state.time += dt;

    // Update particles
    for (let i = state.particles.length - 1; i >= 0; i--) {
      const pt = state.particles[i];
      pt.life += dt;
      if (pt.life >= pt.maxLife) {
        state.particles.splice(i, 1);
        continue;
      }
      pt.vy += pt.gravity * dt;
      pt.x += pt.vx * dt;
      pt.y += pt.vy * dt;
    }

    // Royal level sparkles
    state.royalSparkles.forEach((sp) => {
      sp.y -= sp.sp * dt;
      if (sp.y < -10) {
        sp.y = STOREFRONT_HEIGHT + 10;
        sp.x = Math.random() * STOREFRONT_WIDTH;
      }
    });

    if (state.act === "STOREFRONT") {
      if (state.chuteActive) {
        state.chuteAnim += dt * 1.9;
        if (state.chuteAnim >= 1) {
          startFactoryLevel(state.levelIdx);
        }
      }
      return;
    }

    if (state.act === "DELIVERY") {
      updateDelivery(dt);
      return;
    }

    updateFactory(dt);
  }

  function updateDelivery(dt) {
    const d = state.delivery;
    if (d.dropProgress < 1) {
      d.dropProgress = Math.min(1, d.dropProgress + dt * 1.7);
      if (d.dropProgress >= 1) {
        audio.playPop();
        spawnParticles(470, 465, 16, { world: false });
      }
      return;
    }

    // Auto 3-bite eating celebration upon delivery
    if (!d.autoBiteDone) {
      d.biteTimer -= dt;
      if (d.biteTimer <= 0) {
        triggerCustomerBite();
        if (d.biteCount >= 3) {
          d.autoBiteDone = true;
        } else {
          d.biteTimer = 0.55;
        }
      }
    }

    d.eatingBounce = Math.max(0, d.eatingBounce - dt * 3.2);
    d.registerBounce = Math.max(0, d.registerBounce - dt * 3.5);
    d.bellPulse = Math.max(0, d.bellPulse - dt * 2.2);

    if (d.checkoutComplete && d.receiptProgress < 1) {
      d.receiptProgress = Math.min(1, d.receiptProgress + dt * 2.4);
    }

    // Flying coins arc into cash register (935, 360)
    for (let i = d.flyingCoins.length - 1; i >= 0; i--) {
      const fc = d.flyingCoins[i];
      fc.t += dt * 2.2;
      if (fc.t >= 1) {
        d.flyingCoins.splice(i, 1);
        d.coinsCollected++;
        d.registerBounce = 1;
        d.bellPulse = 1;
        spawnParticles(935, 340, 14, { colors: ["#FFE066", "#FFF7D6", "#FF9EBB"], world: false });
        if (d.coinsCollected >= 3 && !d.checkoutComplete) {
          d.checkoutComplete = true;
          audio.playChaChing();
          spawnParticles(935, 290, 42, {
            speedMin: 90,
            speedMax: 320,
            upBoost: 160,
            lifeMax: 1.8,
            shape: "confetti",
            world: false
          });
        } else {
          audio.playCoin();
        }
      }
    }
  }

  function triggerCustomerBite() {
    const d = state.delivery;
    d.biteCount = Math.min(3, d.biteCount + 1);
    d.eatingBounce = 1;
    audio.playCrunchBite();
    spawnParticles(470, 455, 10, {
      colors: ["#E8B87D", "#A97CF5", "#FF86AA", "#FFE066"],
      speedMin: 50,
      speedMax: 150,
      upBoost: 90,
      world: false
    });
    spawnParticles(310, 260, 4, {
      colors: ["#FF5D8F", "#FF9EBB"],
      speedMin: 20,
      speedMax: 70,
      upBoost: 110,
      gravity: -35,
      shape: "heart",
      world: false
    });
    if (d.biteCount === 3) {
      setTimeout(() => audio.playYummyGiggle(), 140);
    }
  }

  function updateFactory(dt) {
    const lvl = currentLevel();
    const ls = state.levelState;
    const p = state.pastry;

    // Animate passive contraptions
    ls.conveyors.forEach((c) => {
      c.offset = (c.offset + c.dir * c.speed * dt) % 36;
    });
    ls.trampolines.forEach((t) => {
      t.bounceAnim = Math.max(0, t.bounceAnim - dt * 4);
    });
    ls.buttons.forEach((b) => {
      b.pressAnim = Math.max(0, b.pressAnim - dt * 4);
    });
    ls.gates.forEach((g) => {
      const target = g.open ? 1 : 0;
      g.openProgress += (target - g.openProgress) * Math.min(1, dt * 8);
    });
    ls.springPlungers.forEach((sp) => {
      sp.comp = Math.max(0, sp.comp - dt * 4.5);
    });
    ls.seesaws.forEach((ss) => {
      const targetAngle = (ss.tiltRight ? 1 : -1) * (ss.maxAngleDeg * Math.PI) / 180;
      ss.angle += (targetAngle - ss.angle) * Math.min(1, dt * 8);
    });
    ls.elevators.forEach((e) => {
      const targetY = e.targetAtTop ? e.topY : e.bottomY;
      const dy = targetY - e.y;
      if (Math.abs(dy) > 1) {
        const step = Math.sign(dy) * Math.min(Math.abs(dy), 185 * dt);
        e.y += step;
        if (e.waiting) {
          p.y = e.y - CHARACTER_RADIUS;
        }
      }
    });
    ls.ferrisWheels.forEach((fw) => {
      fw.boostTimer = Math.max(0, fw.boostTimer - dt);
      fw.releaseCooldown = Math.max(0, fw.releaseCooldown - dt);
      const speedMult = fw.boostTimer > 0 ? 1.85 : 1.0;
      fw.angle += fw.angularSpeed * speedMult * dt;
    });
    ls.cranes.forEach((cr) => {
      cr.releaseCooldown = Math.max(0, cr.releaseCooldown - dt);
      cr.x += cr.dir * cr.speed * dt;
      if (cr.x >= cr.railMaxX) {
        cr.x = cr.railMaxX;
        cr.dir = -1;
      } else if (cr.x <= cr.railMinX) {
        cr.x = cr.railMinX;
        cr.dir = 1;
      }
      cr.swing = Math.sin(state.time * 4.2) * 0.12 * cr.dir;
    });

    ls.pipeCooldown = Math.max(0, ls.pipeCooldown - dt);
    if (state.helpTimer > 0) state.helpTimer = Math.max(0, state.helpTimer - dt);

    // Squash & stretch recovery
    p.squashX += (1 - p.squashX) * Math.min(1, dt * 10);
    p.squashY += (1 - p.squashY) * Math.min(1, dt * 10);

    // 1. Magic Cloud Rescue override
    if (state.cloudRescue) {
      const cr = state.cloudRescue;
      cr.t += dt / cr.duration;
      const ease = cr.t < 0.5 ? 2 * cr.t * cr.t : 1 - Math.pow(-2 * cr.t + 2, 2) / 2;
      p.x = cr.startX + (cr.targetX - cr.startX) * ease;
      p.y = cr.startY + (cr.targetY - cr.startY) * ease - Math.sin(ease * Math.PI) * 90;
      p.vx = 90;
      p.vy = 0;
      if (cr.t >= 1) {
        state.cloudRescue = null;
        p.checkpointX = p.x;
        p.checkpointY = p.y;
        spawnParticles(p.x, p.y, 12, { colors: ["#FFFFFF", "#FFE066"], world: true });
      }
      camera.follow(p.x, p.y, p.vx, p.vy, dt, false);
      return;
    }

    // 2. Vacuum Pipe travel override
    if (state.pipeTravel) {
      const pt = state.pipeTravel;
      pt.t += dt / pt.pipe.duration;
      const pos = evalPipePoint(pt.pipe.points, pt.t);
      const prevX = p.x;
      const prevY = p.y;
      p.x = pos.x;
      p.y = pos.y;
      p.vx = (p.x - prevX) / Math.max(dt, 0.001);
      p.vy = (p.y - prevY) / Math.max(dt, 0.001);
      p.rot += dt * 7;

      if (Math.random() < 0.45) {
        spawnParticles(p.x, p.y, 1, { colors: ["#FFFFFF", "#FFE066", "#E0CCFF"], speedMax: 45, gravity: 0, world: true });
      }

      if (pt.t >= 1) {
        const finishedPipe = pt.pipe;
        state.pipeTravel = null;
        ls.pipeCooldown = 0.65;
        if (finishedPipe.isShopDelivery) {
          enterDelivery();
          return;
        }
        p.vx = finishedPipe.exitVx ?? 165;
        p.vy = finishedPipe.exitVy ?? -80;
        p.checkpointX = p.x;
        p.checkpointY = p.y;
        audio.playPop();
      }
      camera.follow(p.x, p.y, p.vx, p.vy, dt, true);
      return;
    }

    // 3. Active Baking Oven hold
    const activeOven = ls.stations.find((s) => s.type === "OVEN" && s.state === "ACTIVE");
    if (activeOven) {
      activeOven.timer += dt;
      activeOven.tickAccum += dt;
      activeOven.wiggle = Math.sin(state.time * 24) * 0.07;
      p.x = activeOven.x;
      p.y = activeOven.floorY - CHARACTER_RADIUS;
      p.vx = 0;
      p.vy = 0;
      if (activeOven.tickAccum >= 0.35) {
        activeOven.tickAccum = 0;
        audio.playOvenTick();
        spawnParticles(activeOven.x + 42, activeOven.topY - 8, 2, {
          colors: ["#FFFFFF", "#FFF4DE"],
          speedMin: 15,
          speedMax: 45,
          upBoost: 95,
          gravity: -40,
          world: true
        });
      }
      if (activeOven.timer >= 1.65) {
        finishOven(activeOven);
      }
      camera.follow(p.x, p.y, 60, 0, dt, false);
      return;
    }

    // 4. Held by Overhead Crane
    const activeCrane = ls.cranes.find((c) => c.holding);
    if (activeCrane) {
      p.x = activeCrane.x + Math.sin(activeCrane.swing) * activeCrane.cableLength;
      p.y = activeCrane.railY + activeCrane.cableLength + 18;
      p.vx = activeCrane.dir * activeCrane.speed;
      p.vy = 0;
      // Gentle auto-release near right end so a toddler never gets stuck holding forever
      if (activeCrane.x >= activeCrane.railMaxX - 16) {
        activeCrane.holding = false;
        activeCrane.releaseCooldown = 1.1;
        p.vx = 110;
        p.vy = -40;
        audio.playCraneRelease();
      }
      camera.follow(p.x, p.y, p.vx, p.vy, dt, false);
      return;
    }

    // 5. Carried by Ferris Wheel bucket
    const activeWheel = ls.ferrisWheels.find((fw) => fw.carryingBucket >= 0);
    if (activeWheel) {
      const bAngle = activeWheel.angle + (activeWheel.carryingBucket * Math.PI) / 2;
      p.x = activeWheel.centerX + Math.cos(bAngle) * activeWheel.radius;
      p.y = activeWheel.centerY + Math.sin(bAngle) * activeWheel.radius - 14;
      p.vx = 0;
      p.vy = 0;
      // Release cleanly at upper-right balcony
      const normAngle = ((bAngle % (Math.PI * 2)) + Math.PI * 2) % (Math.PI * 2);
      if (normAngle > Math.PI * 1.62 && normAngle < Math.PI * 1.9) {
        activeWheel.carryingBucket = -1;
        activeWheel.releaseCooldown = 1.4;
        p.vx = 205;
        p.vy = -210;
        audio.playPop();
      }
      camera.follow(p.x, p.y, 120, -40, dt, false);
      return;
    }

    // 6. Standard 2D physics
    const gravity = 1120 * lvl.gravityScale;
    p.vy += gravity * dt;

    // Check waiting states (Frosting Press, Topping Carousel, Elevator, Spring Plunger)
    let waitingAtInteractive = false;

    ls.stations.forEach((s) => {
      if (s.state === "IDLE" && Math.abs(p.x - s.x) < 42 && Math.abs(p.y - (s.floorY - CHARACTER_RADIUS)) < 48) {
        if (s.type === "OVEN") {
          s.state = "ACTIVE";
          s.timer = 0;
          audio.playOvenTick();
          waitingAtInteractive = true;
        } else {
          // Frosting press or topping carousel: pause politely until tapped
          p.x += (s.x - p.x) * Math.min(1, dt * 10);
          p.vx *= 0.7;
          waitingAtInteractive = true;
        }
      }
    });

    ls.elevators.forEach((e) => {
      const onElev = p.x >= e.x - 10 && p.x <= e.x + e.width + 10 && Math.abs(p.y + CHARACTER_RADIUS - e.y) < 28;
      if (onElev && !e.targetAtTop) {
        e.waiting = true;
        p.x += (e.x + e.width * 0.5 - p.x) * Math.min(1, dt * 6);
        p.vx *= 0.75;
        waitingAtInteractive = true;
      } else if (onElev && e.targetAtTop && Math.abs(e.y - e.topY) < 6) {
        e.waiting = false;
        p.vx = Math.max(p.vx, 145);
      } else {
        e.waiting = false;
      }
    });

    ls.springPlungers.forEach((sp) => {
      const onPad = p.x >= sp.x - 10 && p.x <= sp.x + sp.width + 10 && Math.abs(p.y + CHARACTER_RADIUS - sp.y) < 30;
      if (onPad && p.vy >= -20) {
        sp.waiting = true;
        p.x += (sp.x + sp.width * 0.5 - p.x) * Math.min(1, dt * 8);
        p.y = sp.y - CHARACTER_RADIUS;
        p.vx = 0;
        p.vy = 0;
        p.onGround = true;
        waitingAtInteractive = true;
      } else {
        sp.waiting = false;
      }
    });

    // Gentle forward roll on ground so pastry flows naturally through the factory
    if (p.onGround && !waitingAtInteractive) {
      const targetVx = 148;
      p.vx += (targetVx - p.vx) * Math.min(1, dt * 3.8);
    }

    p.x += p.vx * dt;
    p.y += p.vy * dt;
    p.rot += (p.vx * dt) / CHARACTER_RADIUS;
    p.onGround = false;

    // Platform collisions
    lvl.platforms.forEach((pl) => {
      if (p.x >= pl.x - 16 && p.x <= pl.x + pl.width + 16) {
        if (p.vy >= 0 && p.y + CHARACTER_RADIUS >= pl.y && p.y + CHARACTER_RADIUS <= pl.y + 42) {
          if (p.vy > 220) {
            p.squashX = 1.24;
            p.squashY = 0.78;
          }
          p.y = pl.y - CHARACTER_RADIUS;
          p.vy = 0;
          p.onGround = true;
          p.checkpointX = clamp(p.x, pl.x + 40, pl.x + pl.width - 40);
          p.checkpointY = pl.y - CHARACTER_RADIUS - 6;
        }
      }
    });

    // Conveyor collisions
    ls.conveyors.forEach((c) => {
      if (p.x >= c.x - 14 && p.x <= c.x + c.width + 14) {
        if (p.vy >= 0 && p.y + CHARACTER_RADIUS >= c.y && p.y + CHARACTER_RADIUS <= c.y + 42) {
          p.y = c.y - CHARACTER_RADIUS;
          p.vy = 0;
          p.onGround = true;
          p.vx = c.dir * c.speed;
        }
      }
    });

    // Elevator floor collisions
    ls.elevators.forEach((e) => {
      if (p.x >= e.x - 12 && p.x <= e.x + e.width + 12) {
        if (p.vy >= 0 && p.y + CHARACTER_RADIUS >= e.y && p.y + CHARACTER_RADIUS <= e.y + 40) {
          p.y = e.y - CHARACTER_RADIUS;
          p.vy = 0;
          p.onGround = true;
        }
      }
    });

    // Seesaw collisions
    ls.seesaws.forEach((ss) => {
      const dx = p.x - ss.pivotX;
      if (Math.abs(dx) <= ss.halfLength + 14) {
        const surfY = ss.pivotY + Math.tan(ss.angle) * dx;
        if (p.vy >= -20 && p.y + CHARACTER_RADIUS >= surfY - 10 && p.y + CHARACTER_RADIUS <= surfY + 34) {
          p.y = surfY - CHARACTER_RADIUS;
          p.vy = 0;
          p.onGround = true;
          p.vx += Math.sin(ss.angle) * 620 * dt;
          p.vx = clamp(p.vx, -240, 260);
        }
      }
    });

    // Closed Airlock Gate collision
    ls.gates.forEach((g) => {
      if (g.openProgress < 0.55) {
        const gateTop = g.baseY - g.height;
        if (p.y + CHARACTER_RADIUS > gateTop && p.y - CHARACTER_RADIUS < g.baseY) {
          if (p.x + CHARACTER_RADIUS > g.x && p.x < g.x + g.width * 0.5) {
            p.x = g.x - CHARACTER_RADIUS;
            p.vx = -20;
          }
        }
      }
    });

    // Trampolines & Marshmallow cushions
    ls.trampolines.forEach((tr) => {
      if (p.x >= tr.x - 16 && p.x <= tr.x + tr.width + 16) {
        if (p.vy >= 0 && p.y + CHARACTER_RADIUS >= tr.y - 8 && p.y + CHARACTER_RADIUS <= tr.y + 38) {
          p.y = tr.y - CHARACTER_RADIUS;
          p.vx = tr.launchVx;
          p.vy = tr.launchVy;
          p.squashX = 0.78;
          p.squashY = 1.28;
          tr.bounceAnim = 1;
          audio.playTrampolineBounce();
          spawnParticles(p.x, tr.y, 10, { colors: ["#FFE066", "#FF86AA", "#FFFFFF"], world: true });
        }
      }
    });

    // Ferris wheel bucket pickup
    ls.ferrisWheels.forEach((fw) => {
      if (fw.carryingBucket < 0 && fw.releaseCooldown <= 0) {
        for (let b = 0; b < 4; b++) {
          const bAngle = fw.angle + (b * Math.PI) / 2;
          const bx = fw.centerX + Math.cos(bAngle) * fw.radius;
          const by = fw.centerY + Math.sin(bAngle) * fw.radius;
          if (dist(p.x, p.y, bx, by) < 76 && by > fw.centerY + 25) {
            fw.carryingBucket = b;
            audio.playFerrisChime();
            break;
          }
        }
      }
    });

    // Crane auto-grab
    ls.cranes.forEach((cr) => {
      if (!cr.holding && cr.releaseCooldown <= 0) {
        const clawX = cr.x + Math.sin(cr.swing) * cr.cableLength;
        const clawY = cr.railY + cr.cableLength;
        if (dist(p.x, p.y, clawX, clawY) < cr.grabRadius) {
          cr.holding = true;
          audio.playPop();
        }
      }
    });

    // Vacuum pipe intake
    if (ls.pipeCooldown <= 0) {
      for (const vp of lvl.vacuumPipes) {
        const intake = vp.points[0];
        if (dist(p.x, p.y, intake[0], intake[1]) < 78) {
          state.pipeTravel = { pipe: vp, t: 0 };
          audio.playPipeWhoosh();
          spawnParticles(intake[0], intake[1], 14, { colors: ["#FFFFFF", "#E0CCFF", "#FFE066"], world: true });
          break;
        }
      }
    }

    // Collect floating stars
    ls.stars.forEach((st) => {
      if (!st.collected && dist(p.x, p.y, st.x, st.y) < 62) {
        st.collected = true;
        audio.playStar();
        spawnParticles(st.x, st.y, 14, { colors: ["#FFE066", "#FFF7D6", "#FFFFFF"], world: true });
      }
    });

    // Soft anti-stuck auto-help after 10s idle
    if (Math.hypot(p.vx, p.vy) < 18) {
      p.idleTimer += dt;
      if (p.idleTimer > 10 && state.helpTimer <= 0) {
        state.helpTarget = findNextHelpTarget();
        state.helpTimer = 5;
        p.idleTimer = 4;
      }
    } else {
      p.idleTimer = 0;
    }

    // Soft cloud recovery if fallen below safe zone
    if (p.y > lvl.minSafeY || p.x < -80 || p.x > FACTORY_WORLD_WIDTH + 80) {
      p.x = p.checkpointX;
      p.y = p.checkpointY - 35;
      p.vx = 80;
      p.vy = -120;
      audio.playMagicCloud();
      spawnParticles(p.x, p.y, 14, { colors: ["#FFFFFF", "#E0CCFF"], world: true });
    }

    camera.follow(p.x, p.y, p.vx, p.vy, dt, false);
  }

  function finishOven(oven) {
    oven.state = "DONE";
    oven.wiggle = 0;
    state.baked = true;
    state.pastry.vx = 185;
    state.pastry.vy = -210;
    state.pastry.squashX = 0.8;
    state.pastry.squashY = 1.25;
    audio.playOvenDone();
    spawnParticles(oven.x, oven.floorY - 40, 22, {
      colors: ["#FFE066", "#FF86AA", "#FFFFFF", "#B57BFF"],
      speedMax: 220,
      world: true
    });
  }

  // =========================================================================
  // 9. POINTER INPUT (TOUCH + MOUSE)
  // =========================================================================
  function getCanvasPos(ev) {
    const rect = canvas.getBoundingClientRect();
    const clientX = ev.touches ? ev.touches[0].clientX : ev.clientX;
    const clientY = ev.touches ? ev.touches[0].clientY : ev.clientY;
    return {
      x: ((clientX - rect.left) / rect.width) * STOREFRONT_WIDTH,
      y: ((clientY - rect.top) / rect.height) * STOREFRONT_HEIGHT
    };
  }

  function handlePointerDown(ev) {
    ev.preventDefault();
    audio.unlock();
    const { x, y } = getCanvasPos(ev);

    // Global top-right Mute toggle (1216, 48, r=32)
    if (dist(x, y, 1216, 48) < 38) {
      audio.toggleMute();
      return;
    }

    if (state.act === "STOREFRONT") {
      handleStorefrontTap(x, y);
    } else if (state.act === "DELIVERY") {
      handleDeliveryTap(x, y);
    } else {
      handleFactoryTap(x, y);
    }
  }

  function handleStorefrontTap(x, y) {
    // Level 1–5 pills (centered at top)
    for (let i = 0; i < 5; i++) {
      const bx = 480 + i * 74;
      const by = 48;
      if (dist(x, y, bx, by) < 30) {
        state.levelIdx = i;
        state.orderIdx = i;
        state.selectedChar = CUSTOMER_ORDERS[i].character;
        audio.playPop();
        return;
      }
    }

    // Bottom dock pastry picker buttons
    CHARACTER_LIST.forEach((ch, i) => {
      const bx = 265 + i * 118;
      const by = 626;
      if (dist(x, y, bx, by) < 48) {
        state.selectedChar = ch.id;
        audio.playPop();
        spawnParticles(bx, by, 8, { colors: [ch.color, "#FFFFFF"], world: false });
      }
    });

    // Bake! button (775..1045, 584..668)
    if (x >= 760 && x <= 1060 && y >= 572 && y <= 676 && !state.chuteActive) {
      state.chuteActive = true;
      state.chuteAnim = 0;
      audio.playPipeWhoosh();
      spawnParticles(910, 624, 18, { colors: ["#63D6B8", "#FFE066", "#FFFFFF"], world: false });
      return;
    }

    // Tap customer for friendly bounce
    if (dist(x, y, 365, 360) < 115) {
      audio.playYummyGiggle();
      spawnParticles(365, 280, 6, { colors: ["#FF5D8F", "#FFE066"], shape: "heart", gravity: -30, world: false });
    }
  }

  function handleDeliveryTap(x, y) {
    const d = state.delivery;

    // Replay & Next Customer buttons after checkout
    if (d.checkoutComplete) {
      // Replay (385..595, 590..666)
      if (x >= 380 && x <= 600 && y >= 584 && y <= 672) {
        audio.playPop();
        startFactoryLevel(state.levelIdx);
        return;
      }
      // Next Customer (650..910, 590..666)
      if (x >= 645 && x <= 915 && y >= 584 && y <= 672) {
        audio.playPop();
        state.orderIdx = (state.orderIdx + 1) % CUSTOMER_ORDERS.length;
        state.levelIdx = currentOrder().levelIndex;
        enterStorefront(true);
        return;
      }
    }

    // Tap coins or cash register to collect next available coin
    let tappedCoin = false;
    d.coins.forEach((c) => {
      if (!c.collected && dist(x, y, c.x, c.y) < 46) {
        c.collected = true;
        d.flyingCoins.push({ sx: c.x, sy: c.y, t: 0 });
        tappedCoin = true;
      }
    });
    if (tappedCoin) return;

    // Tap cash register directly -> pulls next uncollected coin!
    if (dist(x, y, 935, 395) < 130) {
      const nextCoin = d.coins.find((c) => !c.collected);
      if (nextCoin) {
        nextCoin.collected = true;
        d.flyingCoins.push({ sx: nextCoin.x, sy: nextCoin.y, t: 0 });
      } else {
        d.registerBounce = 1;
        d.bellPulse = 1;
        audio.playChaChing();
      }
      return;
    }

    // Tap customer or pastry on plate -> extra joyful eating bite!
    if (dist(x, y, 345, 355) < 120 || dist(x, y, 470, 455) < 75) {
      triggerCustomerBite();
    }
  }

  function handleFactoryTap(sx, sy) {
    // Top HUD buttons:
    // Home (56, 48)
    if (dist(sx, sy, 56, 48) < 34) {
      audio.playPop();
      enterStorefront(true);
      return;
    }
    // Refresh (132, 48)
    if (dist(sx, sy, 132, 48) < 34) {
      audio.playPop();
      startFactoryLevel(state.levelIdx);
      return;
    }
    // Smart Help & Magic Cloud Rescue (1134, 48)
    if (dist(sx, sy, 1134, 48) < 38) {
      triggerHelpOrRescue();
      return;
    }

    const w = camera.screenToWorld(sx, sy);
    const ls = state.levelState;
    const p = state.pastry;

    // If traveling in pipe -> sprinkle sparkle particles!
    if (state.pipeTravel) {
      audio.playStar();
      spawnParticles(p.x, p.y, 12, { colors: ["#FFE066", "#FFFFFF", "#B57BFF"], world: true });
      return;
    }

    // 1. If held by crane -> release gently anywhere on screen!
    const heldCrane = ls.cranes.find((c) => c.holding);
    if (heldCrane) {
      heldCrane.holding = false;
      heldCrane.releaseCooldown = 1.0;
      p.vx = heldCrane.dir * heldCrane.speed * 0.8 + 40;
      p.vy = -30;
      audio.playCraneRelease();
      return;
    }

    // 2. Tap Stations (Oven speed-up, Frosting Press, Topping Carousel)
    for (const s of ls.stations) {
      if (Math.abs(w.x - s.x) < 115 && w.y >= s.topY - 40 && w.y <= s.floorY + 30) {
        if (s.type === "OVEN" && s.state === "ACTIVE") {
          finishOven(s);
          return;
        }
        if (s.type === "FROSTING_PRESS" && s.state !== "DONE") {
          s.state = "DONE";
          state.frosting = s.frostingColor;
          p.vx = 165;
          p.vy = -120;
          audio.playFrostingSquirt();
          const fc = FROSTING_COLORS[s.frostingColor];
          spawnParticles(s.x, s.floorY - 65, 22, { colors: [fc.color, fc.highlight, "#FFFFFF"], world: true });
          return;
        }
        if (s.type === "TOPPING_CAROUSEL" && s.state !== "DONE") {
          s.state = "DONE";
          state.topping = s.toppingType;
          p.vx = 165;
          p.vy = -120;
          audio.playSprinkles();
          const tp = TOPPING_TYPES[s.toppingType];
          spawnParticles(s.x, s.floorY - 85, 24, { colors: [tp.color, "#FFE066", "#FF86AA", "#FFFFFF"], world: true });
          return;
        }
      }
    }

    // 3. Tap Arcade Buttons or Gates
    for (const b of ls.buttons) {
      const gate = ls.gates.find((g) => g.id === b.targetId);
      const hitBtn = dist(w.x, w.y, b.centerX, b.centerY) < 92;
      const hitGate = gate && Math.abs(w.x - (gate.x + gate.width * 0.5)) < 85 && w.y >= gate.baseY - gate.height - 25 && w.y <= gate.baseY + 25;
      if (hitBtn || hitGate) {
        b.pressed = !b.pressed;
        b.pressAnim = 1;
        if (gate) gate.open = !gate.open;
        audio.playButtonClick();
        spawnParticles(b.centerX, b.centerY, 10, { colors: ["#63D6B8", "#FFE066"], world: true });
        return;
      }
    }

    // 4. Tap Elevators
    for (const e of ls.elevators) {
      if (w.x >= e.x - 55 && w.x <= e.x + e.width + 55 && w.y >= e.topY - 70 && w.y <= e.bottomY + 70) {
        e.targetAtTop = !e.targetAtTop;
        audio.playElevator();
        return;
      }
    }

    // 5. Tap Spring Plungers
    for (const sp of ls.springPlungers) {
      if (dist(w.x, w.y, sp.x + sp.width * 0.5, sp.y) < 105) {
        sp.comp = 1;
        audio.playSpringBoing();
        if (sp.waiting || dist(p.x, p.y, sp.x + sp.width * 0.5, sp.y) < 115) {
          sp.waiting = false;
          p.vx = sp.launchVx;
          p.vy = sp.launchVy;
          p.squashX = 0.76;
          p.squashY = 1.3;
          spawnParticles(sp.x + sp.width * 0.5, sp.y, 14, { colors: ["#FFE066", "#FF86AA", "#FFFFFF"], world: true });
        }
        return;
      }
    }

    // 6. Tap Cookie Seesaws
    for (const ss of ls.seesaws) {
      if (dist(w.x, w.y, ss.pivotX, ss.pivotY) < ss.halfLength + 45) {
        ss.tiltRight = !ss.tiltRight;
        audio.playSeesawFlip();
        return;
      }
    }

    // 7. Tap Reversible Conveyors
    for (const c of ls.conveyors) {
      if (w.x >= c.x - 30 && w.x <= c.x + c.width + 30 && Math.abs(w.y - c.y) < 75) {
        c.dir *= -1;
        audio.playConveyorFlip();
        return;
      }
    }

    // 8. Tap Ferris Wheels
    for (const fw of ls.ferrisWheels) {
      if (dist(w.x, w.y, fw.centerX, fw.centerY) < fw.radius + 55) {
        fw.boostTimer = 2.0;
        audio.playFerrisChime();
        spawnParticles(fw.centerX, fw.centerY, 10, { colors: ["#FFE066", "#B57BFF"], world: true });
        return;
      }
    }

    // 9. Tap Trampolines for manual bounce boost
    for (const tr of ls.trampolines) {
      if (w.x >= tr.x - 30 && w.x <= tr.x + tr.width + 30 && Math.abs(w.y - tr.y) < 80) {
        tr.bounceAnim = 1;
        audio.playTrampolineBounce();
        if (dist(p.x, p.y, tr.x + tr.width * 0.5, tr.y) < 140) {
          p.vx = tr.launchVx;
          p.vy = tr.launchVy;
        }
        return;
      }
    }

    // 10. Tap Pastry to hop!
    if (dist(w.x, w.y, p.x, p.y) < 92 && (p.onGround || Math.abs(p.vy) < 120)) {
      p.vy = -440;
      p.vx = Math.max(p.vx, 145);
      p.squashX = 0.8;
      p.squashY = 1.24;
      audio.playJump();
      spawnParticles(p.x, p.y + 30, 8, { colors: ["#FFFFFF", "#FFE066"], world: true });
      return;
    }

    // 11. Tap anywhere else -> delightful starlight sparkle!
    spawnParticles(w.x, w.y, 8, { colors: ["#FFE066", "#FFFFFF", "#E0CCFF"], speedMax: 110, gravity: 40, world: true });
  }

  canvas.addEventListener("pointerdown", handlePointerDown);

  // =========================================================================
  // 10. RENDERING HELPERS
  // =========================================================================
  function roundRect(x, y, w, h, r) {
    ctx.beginPath();
    ctx.roundRect(x, y, w, h, r);
  }

  function drawWalnutPlank(x, y, w, h = 34) {
    // Open brass mounting brackets underneath (lets 3D diorama shine through!)
    const bracketXs = w > 260 ? [x + 36, x + w * 0.5, x + w - 36] : [x + 28, x + w - 28];
    bracketXs.forEach((bx) => {
      ctx.strokeStyle = "#C9963B";
      ctx.lineWidth = 6;
      ctx.lineCap = "round";
      ctx.beginPath();
      ctx.moveTo(bx, y + h - 4);
      ctx.lineTo(bx, y + h + 32);
      ctx.moveTo(bx - 14, y + h + 28);
      ctx.lineTo(bx + 14, y + h + 28);
      ctx.stroke();

      ctx.fillStyle = "#F0CA74";
      ctx.beginPath();
      ctx.arc(bx, y + h + 8, 3.5, 0, Math.PI * 2);
      ctx.fill();
    });

    // Drop shadow
    ctx.fillStyle = "rgba(25, 12, 20, 0.34)";
    roundRect(x + 3, y + 6, w, h, 12);
    ctx.fill();

    // Dark walnut wood plank body
    const g = ctx.createLinearGradient(0, y, 0, y + h);
    g.addColorStop(0, "#8B5A3C");
    g.addColorStop(0.28, "#6E432A");
    g.addColorStop(1, "#4B2B1A");
    ctx.fillStyle = g;
    roundRect(x, y, w, h, 12);
    ctx.fill();

    // Beveled top highlight
    ctx.fillStyle = "rgba(255, 224, 185, 0.32)";
    roundRect(x + 6, y + 3, w - 12, 6, 4);
    ctx.fill();

    // Dark cocoa outline
    ctx.strokeStyle = "#361D11";
    ctx.lineWidth = 3.5;
    roundRect(x, y, w, h, 12);
    ctx.stroke();
  }

  function drawGlassPipe(pipe) {
    const pts = [];
    for (let i = 0; i <= 36; i++) {
      pts.push(evalPipePoint(pipe.points, i / 36));
    }

    ctx.save();
    ctx.lineCap = "round";
    ctx.lineJoin = "round";

    // Outer glass shadow
    ctx.beginPath();
    pts.forEach((pt, idx) => (idx === 0 ? ctx.moveTo(pt.x, pt.y) : ctx.lineTo(pt.x, pt.y)));
    ctx.strokeStyle = "rgba(30, 15, 45, 0.28)";
    ctx.lineWidth = 86;
    ctx.stroke();

    // Glass body
    ctx.strokeStyle = pipe.isBubbleTube
      ? "rgba(182, 220, 255, 0.34)"
      : pipe.isCandyCane
      ? "rgba(255, 232, 232, 0.42)"
      : "rgba(232, 245, 255, 0.32)";
    ctx.lineWidth = 76;
    ctx.stroke();

    // Candy cane stripes for Level 3
    if (pipe.isCandyCane) {
      ctx.setLineDash([18, 22]);
      ctx.strokeStyle = "rgba(235, 78, 94, 0.48)";
      ctx.lineWidth = 66;
      ctx.stroke();
      ctx.setLineDash([]);
    }

    // Crisp double white specular reflection ribbons
    ctx.strokeStyle = "rgba(255, 255, 255, 0.65)";
    ctx.lineWidth = 8;
    ctx.beginPath();
    pts.forEach((pt, idx) => (idx === 0 ? ctx.moveTo(pt.x - 14, pt.y - 14) : ctx.lineTo(pt.x - 14, pt.y - 14)));
    ctx.stroke();

    ctx.strokeStyle = "rgba(255, 255, 255, 0.32)";
    ctx.lineWidth = 4;
    ctx.beginPath();
    pts.forEach((pt, idx) => (idx === 0 ? ctx.moveTo(pt.x + 16, pt.y + 12) : ctx.lineTo(pt.x + 16, pt.y + 12)));
    ctx.stroke();

    // Heavy bolted brass flange rings at intake and exit
    [pts[0], pts[pts.length - 1]].forEach((endPt, idx) => {
      const nextPt = idx === 0 ? pts[2] : pts[pts.length - 3];
      const ang = Math.atan2(nextPt.y - endPt.y, nextPt.x - endPt.x);
      ctx.save();
      ctx.translate(endPt.x, endPt.y);
      ctx.rotate(ang);
      ctx.fillStyle = "#C9963B";
      ctx.strokeStyle = "#5B3C11";
      ctx.lineWidth = 3;
      roundRect(-12, -46, 24, 92, 8);
      ctx.fill();
      ctx.stroke();
      // Bolts
      ctx.fillStyle = "#FFE49E";
      [-32, 0, 32].forEach((by) => {
        ctx.beginPath();
        ctx.arc(0, by, 4, 0, Math.PI * 2);
        ctx.fill();
      });
      ctx.restore();
    });

    ctx.restore();
  }

  function drawClayPastry(cx, cy, charId, isBaked, frostingId, toppingId, scale = 1, rot = 0, sqX = 1, sqY = 1) {
    const spriteName = isBaked ? CHARACTER_TYPES[charId].sprite : "pastry_raw_dough.png";
    const drawSize = CHARACTER_RADIUS * 2 * 1.45 * scale;

    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(rot);
    const breath = 1 + Math.sin(state.time * 4.2) * 0.025;
    ctx.scale(sqX * breath, sqY / breath);

    const drawn = drawSpriteFit(spriteName, 0, 0, drawSize, drawSize);
    if (!drawn) {
      ctx.fillStyle = isBaked ? CHARACTER_TYPES[charId].color : "#F5E4C8";
      ctx.beginPath();
      ctx.arc(0, 0, drawSize * 0.42, 0, Math.PI * 2);
      ctx.fill();
    }

    // Clean, non-obscuring upper-rim translucent glaze shimmer
    if (frostingId && isBaked) {
      const fc = FROSTING_COLORS[frostingId];
      ctx.save();
      ctx.globalAlpha = 0.52;
      ctx.fillStyle = fc.color;
      ctx.beginPath();
      ctx.arc(0, -drawSize * 0.14, drawSize * 0.34, Math.PI * 1.08, Math.PI * 1.92);
      ctx.closePath();
      ctx.fill();
      ctx.globalAlpha = 0.85;
      ctx.fillStyle = fc.highlight;
      ctx.beginPath();
      ctx.ellipse(-drawSize * 0.12, -drawSize * 0.32, drawSize * 0.1, drawSize * 0.035, -0.25, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }

    // Crisp crown-arc sprinkles/toppings (never covering the 3D clay eyes/mouth!)
    if (toppingId && isBaked) {
      const tp = TOPPING_TYPES[toppingId];
      const crownAngles = [-2.25, -1.85, -1.57, -1.28, -0.9];
      crownAngles.forEach((a, idx) => {
        const rx = Math.cos(a) * drawSize * 0.38;
        const ry = Math.sin(a) * drawSize * 0.38 - drawSize * 0.04;
        ctx.fillStyle = idx % 2 === 0 ? tp.color : "#FFE066";
        ctx.strokeStyle = "rgba(45,20,40,0.45)";
        ctx.lineWidth = 1.5;
        ctx.beginPath();
        ctx.arc(rx, ry, 5.2 * scale, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
      });
    }

    ctx.restore();
  }

  function drawHudCircleButton(cx, cy, r, bg, border, icon, glow = false) {
    ctx.save();
    if (glow) {
      ctx.shadowColor = "#FFE066";
      ctx.shadowBlur = 16 + Math.sin(state.time * 5) * 6;
    }
    ctx.fillStyle = bg;
    ctx.strokeStyle = border;
    ctx.lineWidth = 3.5;
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.fill();
    ctx.stroke();
    ctx.shadowBlur = 0;

    ctx.font = `${Math.round(r * 0.92)}px sans-serif`;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillStyle = "#FFFFFF";
    ctx.fillText(icon, cx, cy + 2);
    ctx.restore();
  }

  function drawParticles(worldMode) {
    state.particles.forEach((pt) => {
      if (pt.world !== worldMode) return;
      const alpha = 1 - pt.life / pt.maxLife;
      ctx.save();
      ctx.globalAlpha = clamp(alpha, 0, 1);
      ctx.fillStyle = pt.color;
      if (pt.shape === "heart") {
        ctx.font = `${Math.round(pt.size * 2.5)}px sans-serif`;
        ctx.textAlign = "center";
        ctx.fillText("♥", pt.x, pt.y);
      } else if (pt.shape === "confetti") {
        ctx.translate(pt.x, pt.y);
        ctx.rotate(pt.life * 8);
        ctx.fillRect(-pt.size * 0.6, -pt.size * 0.35, pt.size * 1.2, pt.size * 0.7);
      } else {
        ctx.beginPath();
        ctx.arc(pt.x, pt.y, pt.size, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.restore();
    });
  }

  // =========================================================================
  // 11. RENDER STOREFRONT (ACT 1 & ACT 3)
  // =========================================================================
  function renderStorefront(isDelivery) {
    drawBackdropParallax("bg_bakery_plum.jpg", 0);
    drawWarmVignette(0.24);

    // Ceiling delivery glass pipe
    ctx.save();
    ctx.fillStyle = "rgba(225, 245, 255, 0.36)";
    ctx.fillRect(435, 0, 70, 145);
    ctx.fillStyle = "rgba(255,255,255,0.6)";
    ctx.fillRect(448, 0, 10, 140);
    ctx.fillStyle = "#C9963B";
    ctx.strokeStyle = "#5B3C11";
    ctx.lineWidth = 3;
    roundRect(422, 130, 96, 22, 8);
    ctx.fill();
    ctx.stroke();
    ctx.restore();

    // Customer behind walnut counter
    const ord = currentOrder();
    const cust = CUSTOMER_TYPES[ord.customer];
    const bob = Math.sin(state.time * 3.2) * 5;
    const eatJump = isDelivery ? Math.sin(state.delivery.eatingBounce * Math.PI) * 28 : 0;
    drawSpriteFit(cust.sprite, 345, 345 + bob - eatJump, 245, 255);

    // Walnut Storefront Counter
    drawWalnutPlank(75, 488, 1130, 44);
    ctx.fillStyle = "rgba(58, 34, 22, 0.88)";
    roundRect(105, 532, 1070, 188, 12);
    ctx.fill();

    // Cash Register (with squash bounce, bell chime arcs & curly receipt!)
    const d = state.delivery;
    const regBounce = isDelivery ? Math.sin(d.registerBounce * Math.PI) * 0.14 : 0;
    ctx.save();
    ctx.translate(935, 488);
    ctx.scale(1 + regBounce, 1 - regBounce * 0.8);
    drawSpriteFit("prop_cash_register.png", 0, 0, 235, 235, 10);

    // Curly paper receipt sprouting from top-left slot
    if (isDelivery && d.receiptProgress > 0) {
      const rh = 68 * d.receiptProgress;
      ctx.fillStyle = "#FFFDF6";
      ctx.strokeStyle = "#D4C5A9";
      ctx.lineWidth = 2;
      roundRect(-70, -215 - rh, 36, rh, 6);
      ctx.fill();
      ctx.stroke();
      ctx.strokeStyle = "#9C6BE8";
      ctx.beginPath();
      ctx.moveTo(-62, -205 - rh * 0.6);
      ctx.lineTo(-42, -205 - rh * 0.6);
      ctx.stroke();
    }

    // Golden chime arcs near right-side brass bell
    if (isDelivery && d.bellPulse > 0) {
      ctx.strokeStyle = `rgba(255, 224, 102, ${d.bellPulse})`;
      ctx.lineWidth = 4;
      for (let i = 1; i <= 2; i++) {
        ctx.beginPath();
        ctx.arc(92, -130, 16 + i * 14 * (1.2 - d.bellPulse * 0.4), -0.7, 0.7);
        ctx.stroke();
      }
    }
    ctx.restore();

    if (!isDelivery) {
      // Order speech bubble showing 3D clay pastry!
      ctx.save();
      ctx.fillStyle = "rgba(255, 250, 244, 0.96)";
      ctx.strokeStyle = "#5A3825";
      ctx.lineWidth = 4;
      roundRect(475, 165, 225, 145, 28);
      ctx.fill();
      ctx.stroke();

      drawClayPastry(548, 238, ord.character, true, ord.frosting, ord.topping, 0.78);

      // Frosting color dot + topping badge
      const fc = FROSTING_COLORS[ord.frosting];
      ctx.fillStyle = fc.color;
      ctx.strokeStyle = "#5A3825";
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.arc(645, 212, 20, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();

      ctx.fillStyle = TOPPING_TYPES[ord.topping].color;
      ctx.beginPath();
      ctx.arc(645, 266, 18, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();
      ctx.font = "18px sans-serif";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      ctx.fillStyle = "#FFF";
      ctx.fillText("★", 645, 267);
      ctx.restore();

      // Top Level 1–5 selector pills
      for (let i = 0; i < 5; i++) {
        const bx = 480 + i * 74;
        const by = 48;
        const active = i === state.levelIdx;
        ctx.save();
        ctx.fillStyle = active ? LEVELS[i].badgeColor : "rgba(255,255,255,0.88)";
        ctx.strokeStyle = active ? "#FFE066" : "#5A3825";
        ctx.lineWidth = active ? 4 : 2.5;
        ctx.beginPath();
        ctx.arc(bx, by, active ? 28 : 23, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
        ctx.fillStyle = active ? "#FFFFFF" : "#4B2B1A";
        ctx.font = `800 ${active ? 22 : 18}px sans-serif`;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText(String(i + 1), bx, by + 1);
        ctx.restore();
      }

      // Sweet Hop title badge
      ctx.save();
      ctx.fillStyle = "rgba(255, 248, 240, 0.94)";
      ctx.strokeStyle = "#6E432A";
      ctx.lineWidth = 3;
      roundRect(36, 22, 210, 52, 26);
      ctx.fill();
      ctx.stroke();
      ctx.fillStyle = "#5D34A8";
      ctx.font = "800 24px sans-serif";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      ctx.fillText("Sweet Hop", 141, 49);
      ctx.restore();

      // Bottom Pastry Picker + Bake! dock
      ctx.save();
      ctx.fillStyle = "rgba(255, 248, 240, 0.94)";
      ctx.strokeStyle = "#C9963B";
      ctx.lineWidth = 4;
      roundRect(185, 560, 910, 132, 30);
      ctx.fill();
      ctx.stroke();

      CHARACTER_LIST.forEach((ch, i) => {
        const bx = 265 + i * 118;
        const by = 626;
        const sel = state.selectedChar === ch.id;
        ctx.fillStyle = sel ? "#EFE3FF" : "#FFFDF9";
        ctx.strokeStyle = sel ? "#8B5CF6" : "#D4BFA8";
        ctx.lineWidth = sel ? 4.5 : 2.5;
        ctx.beginPath();
        ctx.arc(bx, by, 44, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
        drawSpriteFit(ch.sprite, bx, by, 72, 72);
      });

      // Pulsing Bake! button
      const pulse = 1 + Math.sin(state.time * 5.2) * 0.035;
      ctx.save();
      ctx.translate(910, 626);
      ctx.scale(pulse, pulse);
      const bg = ctx.createLinearGradient(-130, -40, 130, 40);
      bg.addColorStop(0, "#49C59B");
      bg.addColorStop(1, "#2CA58D");
      ctx.fillStyle = bg;
      ctx.strokeStyle = "#1E6F5C";
      ctx.lineWidth = 4;
      roundRect(-135, -42, 270, 84, 42);
      ctx.fill();
      ctx.stroke();
      ctx.fillStyle = "#FFFFFF";
      ctx.font = "800 32px sans-serif";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      ctx.fillText("🔥 Bake!", 0, 2);
      ctx.restore();
      ctx.restore();

      // Chute drop animation when Bake clicked
      if (state.chuteActive) {
        const py = 540 - state.chuteAnim * 120 + Math.pow(state.chuteAnim, 2) * 320;
        const px = 910 + state.chuteAnim * 240;
        drawClayPastry(px, py, state.selectedChar, false, null, null, 0.9, state.chuteAnim * 6);
      }
    } else {
      // ACT 3: Porcelain Plate + Delivered Clay Pastry + Eating Bites + Coins!
      ctx.fillStyle = "#FFFDF9";
      ctx.strokeStyle = "#D4C5A9";
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.ellipse(470, 488, 72, 16, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();

      const dropY = 140 + d.dropProgress * 305;
      const biteScale = Math.max(0.55, 1 - d.biteCount * 0.14);
      const biteBounce = 1 + Math.sin(d.eatingBounce * Math.PI) * 0.16;
      drawClayPastry(470, dropY, state.selectedChar, true, state.frosting, state.topping, 1.05 * biteScale * biteBounce);

      // Shimmering gold coins on counter
      d.coins.forEach((c) => {
        if (c.collected) return;
        const cy = c.y + Math.sin(state.time * 4.5 + c.bob) * 6;
        ctx.save();
        ctx.fillStyle = "#FFD147";
        ctx.strokeStyle = "#A36B12";
        ctx.lineWidth = 3.5;
        ctx.beginPath();
        ctx.arc(c.x, cy, 24, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
        ctx.fillStyle = "#FFF5B8";
        ctx.font = "800 20px sans-serif";
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText("★", c.x, cy + 1);
        ctx.restore();
      });

      // Flying coins arcing into register
      d.flyingCoins.forEach((fc) => {
        const fx = fc.sx + (935 - fc.sx) * fc.t;
        const fy = fc.sy + (360 - fc.sy) * fc.t - Math.sin(fc.t * Math.PI) * 140;
        ctx.fillStyle = "#FFD147";
        ctx.strokeStyle = "#A36B12";
        ctx.lineWidth = 3;
        ctx.beginPath();
        ctx.arc(fx, fy, 20, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
      });

      // Prompt badge or Replay / Next Customer buttons
      if (!d.checkoutComplete) {
        ctx.save();
        ctx.fillStyle = "rgba(255, 248, 240, 0.94)";
        ctx.strokeStyle = "#C9963B";
        ctx.lineWidth = 3;
        roundRect(410, 588, 460, 68, 34);
        ctx.fill();
        ctx.stroke();
        ctx.fillStyle = "#5A3825";
        ctx.font = "800 24px sans-serif";
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText("Tap the gold coins or register! 🪙", 640, 623);
        ctx.restore();
      } else {
        // Replay button
        ctx.save();
        ctx.fillStyle = "#8B5CF6";
        ctx.strokeStyle = "#5D34A8";
        ctx.lineWidth = 4;
        roundRect(385, 590, 210, 74, 37);
        ctx.fill();
        ctx.stroke();
        ctx.fillStyle = "#FFF";
        ctx.font = "800 26px sans-serif";
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText("🔄 Replay", 490, 628);

        // Next Customer button
        ctx.fillStyle = "#3BB28E";
        ctx.strokeStyle = "#1E6F5C";
        roundRect(650, 590, 260, 74, 37);
        ctx.fill();
        ctx.stroke();
        ctx.fillStyle = "#FFF";
        ctx.fillText("Next Order ➜", 780, 628);
        ctx.restore();
      }
    }

    // Mute button
    drawHudCircleButton(1216, 48, 28, "rgba(255,248,240,0.92)", "#5A3825", audio.muted ? "🔇" : "🔊");
    drawParticles(false);
  }

  // =========================================================================
  // 12. RENDER FACTORY (ACT 2)
  // =========================================================================
  function renderFactory() {
    const lvl = currentLevel();
    const ls = state.levelState;
    const p = state.pastry;

    // 1. Parallax 3D diorama backdrop (0.25f horizontal scroll)
    drawBackdropParallax(lvl.backdrop, -camera.x * 0.25 * camera.scale);

    // Level 5 royal purple tint + drifting golden sparkles
    if (lvl.theme === "ROYAL") {
      ctx.fillStyle = "rgba(104, 48, 178, 0.24)";
      ctx.fillRect(0, 0, STOREFRONT_WIDTH, STOREFRONT_HEIGHT);
      state.royalSparkles.forEach((sp) => {
        ctx.fillStyle = `rgba(255, 224, 118, ${0.45 + 0.45 * Math.sin(state.time * 3 + sp.ph)})`;
        ctx.beginPath();
        ctx.arc(sp.x, sp.y, sp.r, 0, Math.PI * 2);
        ctx.fill();
      });
    }

    drawWarmVignette(0.26);

    // 2. World-space camera transform
    ctx.save();
    ctx.scale(camera.scale, camera.scale);
    ctx.translate(-camera.x, -camera.y);

    // Vacuum pipes
    lvl.vacuumPipes.forEach((vp) => drawGlassPipe(vp));

    // Entry chute
    ctx.fillStyle = "rgba(235, 248, 255, 0.35)";
    ctx.fillRect(lvl.entryChuteX - 36, lvl.entryChuteTopY, 72, 165);
    ctx.fillStyle = "#C9963B";
    roundRect(lvl.entryChuteX - 44, lvl.entryChuteTopY + 150, 88, 20, 6);
    ctx.fill();

    // Platforms (2.5D dark walnut planks + open brass brackets)
    lvl.platforms.forEach((pl) => drawWalnutPlank(pl.x, pl.y, pl.width, 34));

    // Reversible Conveyors
    ls.conveyors.forEach((c) => {
      ctx.fillStyle = "#4A3A54";
      ctx.strokeStyle = "#291D30";
      ctx.lineWidth = 3.5;
      roundRect(c.x, c.y, c.width, c.height, 16);
      ctx.fill();
      ctx.stroke();

      ctx.fillStyle = "#FFE066";
      ctx.font = "800 20px sans-serif";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      const arrow = c.dir > 0 ? "▶" : "◀";
      for (let rx = c.x + 26; rx < c.x + c.width - 18; rx += 42) {
        const ax = rx + ((c.offset * 0.5) % 20);
        ctx.fillText(arrow, clamp(ax, c.x + 18, c.x + c.width - 18), c.y + c.height * 0.52);
      }
    });

    // Cookie Seesaws
    ls.seesaws.forEach((ss) => {
      // Brass pivot base
      ctx.fillStyle = "#C9963B";
      ctx.strokeStyle = "#5B3C11";
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.moveTo(ss.pivotX - 24, ss.pivotY + 42);
      ctx.lineTo(ss.pivotX + 24, ss.pivotY + 42);
      ctx.lineTo(ss.pivotX, ss.pivotY);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();

      ctx.save();
      ctx.translate(ss.pivotX, ss.pivotY);
      ctx.rotate(ss.angle);
      ctx.fillStyle = "#D99C63";
      ctx.strokeStyle = "#5A3825";
      ctx.lineWidth = 3.5;
      roundRect(-ss.halfLength, -14, ss.halfLength * 2, 28, 12);
      ctx.fill();
      ctx.stroke();
      ctx.restore();
    });

    // Ferris Wheels
    ls.ferrisWheels.forEach((fw) => {
      ctx.strokeStyle = "#C9963B";
      ctx.lineWidth = 8;
      ctx.beginPath();
      ctx.arc(fw.centerX, fw.centerY, fw.radius, 0, Math.PI * 2);
      ctx.stroke();

      for (let i = 0; i < 4; i++) {
        const a = fw.angle + (i * Math.PI) / 2;
        const bx = fw.centerX + Math.cos(a) * fw.radius;
        const by = fw.centerY + Math.sin(a) * fw.radius;
        ctx.strokeStyle = "#E5B95C";
        ctx.lineWidth = 5;
        ctx.beginPath();
        ctx.moveTo(fw.centerX, fw.centerY);
        ctx.lineTo(bx, by);
        ctx.stroke();

        ctx.fillStyle = "#8B5CF6";
        ctx.strokeStyle = "#48267E";
        ctx.lineWidth = 3;
        roundRect(bx - 30, by - 10, 60, 26, 10);
        ctx.fill();
        ctx.stroke();
      }
      ctx.fillStyle = "#FFE066";
      ctx.beginPath();
      ctx.arc(fw.centerX, fw.centerY, 16, 0, Math.PI * 2);
      ctx.fill();
    });

    // Elevators
    ls.elevators.forEach((e) => {
      // Brass vertical guide rails
      ctx.strokeStyle = "rgba(201, 150, 59, 0.7)";
      ctx.lineWidth = 8;
      ctx.beginPath();
      ctx.moveTo(e.x + 18, e.topY - 20);
      ctx.lineTo(e.x + 18, e.bottomY + 30);
      ctx.moveTo(e.x + e.width - 18, e.topY - 20);
      ctx.lineTo(e.x + e.width - 18, e.bottomY + 30);
      ctx.stroke();

      drawWalnutPlank(e.x, e.y, e.width, e.thickness);
      ctx.fillStyle = "#FFE066";
      ctx.font = "800 18px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(e.targetAtTop ? "▼" : "▲", e.x + e.width * 0.5, e.y + 22);
    });

    // Buttons + Wires + Airlock Gates
    ls.buttons.forEach((b) => {
      if (b.wirePoints && b.wirePoints.length > 1) {
        ctx.strokeStyle = b.pressed ? "#63D6B8" : "#C9963B";
        ctx.lineWidth = 5;
        ctx.beginPath();
        b.wirePoints.forEach((pt, idx) => (idx === 0 ? ctx.moveTo(pt[0], pt[1]) : ctx.lineTo(pt[0], pt[1])));
        ctx.stroke();
      }
      const scale = 1 - b.pressAnim * 0.14;
      ctx.save();
      ctx.translate(b.centerX, b.centerY);
      ctx.scale(scale, scale);
      ctx.fillStyle = b.pressed ? "#63D6B8" : "#FF6B8B";
      ctx.strokeStyle = "#FFFFFF";
      ctx.lineWidth = 5;
      ctx.beginPath();
      ctx.arc(0, 0, 34, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();
      ctx.restore();
    });

    ls.gates.forEach((g) => {
      const lift = g.openProgress * (g.height - 16);
      const gy = g.baseY - g.height - lift;
      ctx.fillStyle = g.open ? "#63D6B8" : "#C9963B";
      ctx.strokeStyle = "#4B2B1A";
      ctx.lineWidth = 3.5;
      roundRect(g.x, gy, g.width, g.height, 10);
      ctx.fill();
      ctx.stroke();
    });

    // Trampolines & Marshmallow Cushions
    ls.trampolines.forEach((tr) => {
      const sq = tr.bounceAnim * 10;
      ctx.fillStyle = tr.isMarshmallowCushion ? "#FFF0F6" : "#F3B65B";
      ctx.strokeStyle = tr.isMarshmallowCushion ? "#FF86AA" : "#8B5A2B";
      ctx.lineWidth = 3.5;
      roundRect(tr.x, tr.y + sq, tr.width, 28 - sq * 0.4, 14);
      ctx.fill();
      ctx.stroke();
    });

    // Spring Plungers
    ls.springPlungers.forEach((sp) => {
      const comp = sp.comp * 16;
      ctx.strokeStyle = "#D9A74A";
      ctx.lineWidth = 6;
      ctx.beginPath();
      ctx.moveTo(sp.x + 24, sp.y + 30);
      ctx.lineTo(sp.x + sp.width - 24, sp.y + 18 + comp * 0.5);
      ctx.lineTo(sp.x + 24, sp.y + 8 + comp);
      ctx.stroke();

      ctx.fillStyle = "#FF6B8B";
      ctx.strokeStyle = "#7D233D";
      ctx.lineWidth = 3.5;
      roundRect(sp.x, sp.y + comp, sp.width, 22, 10);
      ctx.fill();
      ctx.stroke();
    });

    // Overhead Claw Cranes
    ls.cranes.forEach((cr) => {
      ctx.strokeStyle = "#C9963B";
      ctx.lineWidth = 10;
      ctx.beginPath();
      ctx.moveTo(cr.railMinX - 20, cr.railY);
      ctx.lineTo(cr.railMaxX + 20, cr.railY);
      ctx.stroke();

      const clawX = cr.x + Math.sin(cr.swing) * cr.cableLength;
      const clawY = cr.railY + cr.cableLength;
      ctx.strokeStyle = "#E8D5B7";
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.moveTo(cr.x, cr.railY);
      ctx.lineTo(clawX, clawY);
      ctx.stroke();

      ctx.fillStyle = "#8B5CF6";
      ctx.strokeStyle = "#48267E";
      ctx.lineWidth = 3;
      roundRect(cr.x - 24, cr.railY - 14, 48, 28, 8);
      ctx.fill();
      ctx.stroke();

      // Claw prongs
      ctx.strokeStyle = "#D9A74A";
      ctx.lineWidth = 6;
      ctx.beginPath();
      ctx.arc(clawX, clawY + 12, 26, Math.PI * 1.1, Math.PI * 1.9);
      ctx.stroke();
    });

    // Baking Oven, Frosting Press & Topping Carousel Stations
    ls.stations.forEach((s) => {
      if (s.type === "OVEN") {
        ctx.save();
        ctx.translate(s.x, s.floorY);
        ctx.scale(1 + s.wiggle, 1 - s.wiggle * 0.8);
        drawSpriteFit("prop_baking_oven.png", 0, 0, 185, 195, 6);
        if (s.state === "ACTIVE") {
          const glowAlpha = 0.35 + Math.sin(state.time * 12) * 0.2;
          const g = ctx.createRadialGradient(0, -76, 6, 0, -76, 56);
          g.addColorStop(0, `rgba(255, 215, 90, ${glowAlpha + 0.35})`);
          g.addColorStop(1, "rgba(255, 160, 40, 0)");
          ctx.fillStyle = g;
          ctx.beginPath();
          ctx.arc(0, -76, 56, 0, Math.PI * 2);
          ctx.fill();
        }
        ctx.restore();
      } else if (s.type === "FROSTING_PRESS") {
        const fc = FROSTING_COLORS[s.frostingColor];
        ctx.fillStyle = fc.color;
        ctx.strokeStyle = fc.dark;
        ctx.lineWidth = 4;
        roundRect(s.x - 52, s.topY, 104, 118, 22);
        ctx.fill();
        ctx.stroke();
        // Nozzle
        ctx.fillStyle = "#C9963B";
        roundRect(s.x - 16, s.topY + 114, 32, 34, 8);
        ctx.fill();
        // Glowing tap badge
        if (s.state !== "DONE") {
          ctx.fillStyle = "#FFF";
          ctx.font = "800 22px sans-serif";
          ctx.textAlign = "center";
          ctx.fillText("TAP", s.x, s.topY + 66);
        }
      } else if (s.type === "TOPPING_CAROUSEL") {
        const tp = TOPPING_TYPES[s.toppingType];
        ctx.fillStyle = "#FFF7EB";
        ctx.strokeStyle = "#8B5A3C";
        ctx.lineWidth = 4;
        roundRect(s.x - 58, s.topY + 14, 116, 95, 24);
        ctx.fill();
        ctx.stroke();
        ctx.fillStyle = tp.color;
        ctx.font = "800 28px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText(s.state === "DONE" ? "✓" : "★", s.x, s.topY + 72);
      }
    });

    // Collectible Stars
    ls.stars.forEach((st) => {
      if (st.collected) return;
      const sy = st.y + Math.sin(state.time * 4 + st.x) * 8;
      ctx.save();
      ctx.font = "44px sans-serif";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      ctx.shadowColor = "#FFE066";
      ctx.shadowBlur = 14;
      ctx.fillText("⭐", st.x, sy);
      ctx.restore();
    });

    // Soft contact shadow under pastry
    if (!state.pipeTravel && !ls.stations.some((s) => s.type === "OVEN" && s.state === "ACTIVE")) {
      ctx.fillStyle = "rgba(25, 12, 30, 0.28)";
      ctx.beginPath();
      ctx.ellipse(p.x, p.y + CHARACTER_RADIUS * 1.05, 36, 10, 0, 0, Math.PI * 2);
      ctx.fill();

      // Magic Cloud under pastry during rescue
      if (state.cloudRescue) {
        ctx.fillStyle = "rgba(255,255,255,0.95)";
        ctx.beginPath();
        ctx.arc(p.x - 24, p.y + 38, 22, 0, Math.PI * 2);
        ctx.arc(p.x, p.y + 34, 28, 0, Math.PI * 2);
        ctx.arc(p.x + 24, p.y + 38, 22, 0, Math.PI * 2);
        ctx.fill();
      }

      // 3D Clay Pastry!
      drawClayPastry(p.x, p.y, state.selectedChar, state.baked, state.frosting, state.topping, 1, p.rot, p.squashX, p.squashY);
    }

    // Smart Help pulsing golden ring + bouncing pointing hand!
    if (state.helpTimer > 0 && state.helpTarget) {
      const ht = state.helpTarget;
      const r = 56 + Math.sin(state.time * 8) * 10;
      ctx.save();
      ctx.strokeStyle = "#FFE066";
      ctx.lineWidth = 6;
      ctx.beginPath();
      ctx.arc(ht.x, ht.y, r, 0, Math.PI * 2);
      ctx.stroke();

      const handY = ht.y - r - 24 + Math.sin(state.time * 9) * 10;
      ctx.font = "44px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText("👇", ht.x, handY);
      ctx.restore();
    }

    drawParticles(true);
    ctx.restore();

    // 3. Factory Top HUD (Home, Refresh, Level Pill, Smart Help, Mute)
    drawHudCircleButton(56, 48, 28, "rgba(255,248,240,0.92)", "#5A3825", "🏠");
    drawHudCircleButton(132, 48, 28, "rgba(255,248,240,0.92)", "#5A3825", "🔄");

    ctx.save();
    ctx.fillStyle = "rgba(255, 248, 240, 0.9)";
    ctx.strokeStyle = lvl.badgeColor;
    ctx.lineWidth = 3;
    roundRect(184, 24, 250, 48, 24);
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = "#4B2B1A";
    ctx.font = "800 20px sans-serif";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(`Level ${lvl.index} · ${lvl.title}`, 309, 49);
    ctx.restore();

    drawHudCircleButton(1134, 48, 31, "#FFE066", "#A36B12", "💡", true);
    drawHudCircleButton(1216, 48, 28, "rgba(255,248,240,0.92)", "#5A3825", audio.muted ? "🔇" : "🔊");
  }

  // =========================================================================
  // 13. MAIN LOOP
  // =========================================================================
  let lastTs = performance.now();
  function loop(ts) {
    const dt = Math.min(0.04, (ts - lastTs) / 1000);
    lastTs = ts;

    update(dt);
    ctx.clearRect(0, 0, STOREFRONT_WIDTH, STOREFRONT_HEIGHT);

    if (state.act === "STOREFRONT") {
      renderStorefront(false);
    } else if (state.act === "DELIVERY") {
      renderStorefront(true);
    } else {
      renderFactory();
    }

    requestAnimationFrame(loop);
  }

  enterStorefront(false);
  requestAnimationFrame(loop);
})();
