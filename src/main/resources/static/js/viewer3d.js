// Lazy-loaded Three.js showroom viewer. Only imported when a vehicle detail opens.

export const CAR_COLORS = [
  { name: 'Rouge AutoLoc', hex: '#dc2626' },
  { name: 'Blanc', hex: '#e8edf5' },
  { name: 'Bleu', hex: '#2563eb' },
  { name: 'Vert', hex: '#16a34a' },
  { name: 'Noir', hex: '#0f172a' },
];

let threePromise = null;

function loadThree() {
  if (!threePromise) {
    threePromise = (async () => {
      const THREE = await import('three');
      const { OrbitControls } = await import('three/addons/controls/OrbitControls.js');
      const { RoundedBoxGeometry } = await import('three/addons/geometries/RoundedBoxGeometry.js');
      return { THREE, OrbitControls, RoundedBoxGeometry };
    })();
  }
  return threePromise;
}

const DIMS = {
  CITADINE: { len: 3.8, width: 1.7, bodyH: 0.6, cabinH: 0.55, cabinLen: 1.9, clearance: 0.34, wheelR: 0.33, cabinX: -0.05 },
  BERLINE: { len: 4.6, width: 1.82, bodyH: 0.58, cabinH: 0.5, cabinLen: 2.2, clearance: 0.3, wheelR: 0.34, cabinX: -0.2 },
  SUV: { len: 4.4, width: 1.92, bodyH: 0.78, cabinH: 0.62, cabinLen: 2.3, clearance: 0.42, wheelR: 0.4, cabinX: -0.1 },
  UTILITAIRE: { len: 4.3, width: 1.86, bodyH: 0.85, cabinH: 0.95, cabinLen: 1.7, clearance: 0.36, wheelR: 0.36, cabinX: 0.55 },
};

export async function mountViewer(container, {
  category = 'BERLINE',
  color = '#dc2626',
  reducedMotion = false,
} = {}) {
  const dims = DIMS[category] || DIMS.BERLINE;

  let THREE, OrbitControls, RoundedBoxGeometry;
  try {
    ({ THREE, OrbitControls, RoundedBoxGeometry } = await loadThree());
  } catch {
    container.innerHTML = `<div class="viewer-loading">Aperçu 3D indisponible hors connexion.</div>`;
    return null;
  }

  container.innerHTML = '';
  const width = container.clientWidth || 520;
  const height = container.clientHeight || 360;

  const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
  renderer.setSize(width, height);
  renderer.shadowMap.enabled = true;
  renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.05;
  container.appendChild(renderer.domElement);

  const scene = new THREE.Scene();
  const camera = new THREE.PerspectiveCamera(38, width / height, 0.1, 100);
  camera.position.set(5.6, 2.7, 6.4);

  const controls = new OrbitControls(camera, renderer.domElement);
  controls.target.set(0, 0.55, 0);
  controls.enableDamping = true;
  controls.dampingFactor = 0.07;
  controls.enablePan = false;
  controls.minDistance = 4.5;
  controls.maxDistance = 12;
  controls.maxPolarAngle = Math.PI / 2 - 0.05;
  controls.autoRotate = !reducedMotion;
  controls.autoRotateSpeed = 1.8;

  // ---- lights ----
  scene.add(new THREE.HemisphereLight(0xbcd4ff, 0x0a0f1a, 0.75));

  const key = new THREE.DirectionalLight(0xffffff, 2.4);
  key.position.set(5, 9, 4);
  key.castShadow = true;
  key.shadow.mapSize.set(1024, 1024);
  key.shadow.camera.near = 1;
  key.shadow.camera.far = 26;
  key.shadow.camera.left = -6;
  key.shadow.camera.right = 6;
  key.shadow.camera.top = 6;
  key.shadow.camera.bottom = -6;
  key.shadow.bias = -0.0005;
  scene.add(key);

  const rim = new THREE.DirectionalLight(0x6d8dff, 1.5);
  rim.position.set(-6, 4, -6);
  scene.add(rim);

  const warm = new THREE.PointLight(0xff5533, 18, 22);
  warm.position.set(-2.5, 2, 5);
  scene.add(warm);

  // ---- floor ----
  const ground = new THREE.Mesh(
    new THREE.CircleGeometry(10, 64),
    new THREE.MeshStandardMaterial({ color: 0x0d1526, roughness: 0.95, metalness: 0 }),
  );
  ground.rotation.x = -Math.PI / 2;
  ground.receiveShadow = true;
  ground.position.y = -0.005;
  scene.add(ground);

  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = 256;
  const ctx = canvas.getContext('2d');
  const gradient = ctx.createRadialGradient(128, 128, 10, 128, 128, 128);
  gradient.addColorStop(0, 'rgba(148, 180, 255, 0.25)');
  gradient.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = gradient;
  ctx.fillRect(0, 0, 256, 256);
  const poolTexture = new THREE.CanvasTexture(canvas);
  const pool = new THREE.Mesh(
    new THREE.PlaneGeometry(12, 12),
    new THREE.MeshBasicMaterial({ map: poolTexture, transparent: true, depthWrite: false }),
  );
  pool.rotation.x = -Math.PI / 2;
  pool.position.y = 0.002;
  scene.add(pool);

  // ---- materials ----
  const bodyMat = new THREE.MeshStandardMaterial({ color, metalness: 0.65, roughness: 0.28 });
  const glassMat = new THREE.MeshPhysicalMaterial({
    color: 0x0b1220, metalness: 0.2, roughness: 0.08, transparent: true, opacity: 0.82,
  });
  const darkMat = new THREE.MeshStandardMaterial({ color: 0x111827, roughness: 0.8 });
  const tireMat = new THREE.MeshStandardMaterial({ color: 0x0a0a0a, roughness: 0.95 });
  const rimMat = new THREE.MeshStandardMaterial({ color: 0xd7dde8, metalness: 0.9, roughness: 0.25 });
  const headMat = new THREE.MeshStandardMaterial({
    color: 0xfff6d8, emissive: 0xfff1b8, emissiveIntensity: 1.4, roughness: 0.3,
  });
  const tailMat = new THREE.MeshStandardMaterial({
    color: 0xff2d2d, emissive: 0xff1a1a, emissiveIntensity: 1.1, roughness: 0.4,
  });

  // ---- car ----
  const car = new THREE.Group();
  const bodyY = dims.clearance + dims.bodyH / 2;

  const body = new THREE.Mesh(
    new RoundedBoxGeometry(dims.len, dims.bodyH, dims.width, 4, 0.14),
    bodyMat,
  );
  body.position.y = bodyY;
  body.castShadow = true;
  car.add(body);

  const skirt = new THREE.Mesh(
    new RoundedBoxGeometry(dims.len - 0.3, 0.18, dims.width + 0.02, 3, 0.06),
    darkMat,
  );
  skirt.position.y = dims.clearance + 0.05;
  skirt.castShadow = true;
  car.add(skirt);

  const cabinY = dims.clearance + dims.bodyH + dims.cabinH / 2 - 0.04;
  const cabin = new THREE.Mesh(
    new RoundedBoxGeometry(dims.cabinLen, dims.cabinH, dims.width * 0.84, 4, 0.12),
    bodyMat,
  );
  cabin.position.set(dims.cabinX, cabinY, 0);
  cabin.castShadow = true;
  car.add(cabin);

  const glass = new THREE.Mesh(
    new RoundedBoxGeometry(dims.cabinLen * 0.88, dims.cabinH * 0.52, dims.width * 0.84 + 0.04, 3, 0.08),
    glassMat,
  );
  glass.position.set(dims.cabinX, cabinY + 0.02, 0);
  car.add(glass);

  const roof = new THREE.Mesh(
    new RoundedBoxGeometry(dims.cabinLen * 0.78, 0.08, dims.width * 0.78, 3, 0.05),
    bodyMat,
  );
  roof.position.set(dims.cabinX, cabinY + dims.cabinH / 2, 0);
  roof.castShadow = true;
  car.add(roof);

  // bumpers
  [-1, 1].forEach((side) => {
    const bumper = new THREE.Mesh(
      new RoundedBoxGeometry(0.24, 0.2, dims.width * 0.98, 3, 0.05),
      darkMat,
    );
    bumper.position.set(side * (dims.len / 2 - 0.02), dims.clearance + 0.16, 0);
    bumper.castShadow = true;
    car.add(bumper);
  });

  // wheels
  const wheelGeo = new THREE.CylinderGeometry(dims.wheelR, dims.wheelR, 0.24, 24);
  const hubGeo = new THREE.CylinderGeometry(dims.wheelR * 0.55, dims.wheelR * 0.55, 0.26, 16);
  const axleX = dims.len / 2 - 0.85;
  const axleZ = dims.width / 2 - 0.02;
  [-1, 1].forEach((sx) => {
    [-1, 1].forEach((sz) => {
      const wheel = new THREE.Mesh(wheelGeo, tireMat);
      wheel.rotation.x = Math.PI / 2;
      wheel.position.set(sx * axleX, dims.wheelR, sz * axleZ);
      wheel.castShadow = true;
      car.add(wheel);

      const hub = new THREE.Mesh(hubGeo, rimMat);
      hub.rotation.x = Math.PI / 2;
      hub.position.set(sx * axleX, dims.wheelR, sz * axleZ);
      car.add(hub);
    });
  });

  // lights
  [-1, 1].forEach((side) => {
    const head = new THREE.Mesh(new RoundedBoxGeometry(0.08, 0.1, 0.3, 3, 0.03), headMat);
    head.position.set(dims.len / 2 + 0.01, dims.clearance + dims.bodyH * 0.72, side * dims.width * 0.3);
    car.add(head);

    const tail = new THREE.Mesh(new RoundedBoxGeometry(0.08, 0.1, 0.28, 3, 0.03), tailMat);
    tail.position.set(-dims.len / 2 - 0.01, dims.clearance + dims.bodyH * 0.7, side * dims.width * 0.3);
    car.add(tail);

    const mirror = new THREE.Mesh(new RoundedBoxGeometry(0.18, 0.09, 0.1, 3, 0.03), darkMat);
    mirror.position.set(dims.cabinX + dims.cabinLen / 2 - 0.06, cabinY + 0.05, side * (dims.width / 2 + 0.05));
    car.add(mirror);
  });

  car.position.y = 0;
  scene.add(car);

  // ---- loop ----
  const reduced = reducedMotion || matchMedia('(prefers-reduced-motion: reduce)').matches;
  let raf = 0;
  let running = true;
  const animate = () => {
    raf = requestAnimationFrame(animate);
    controls.update();
    renderer.render(scene, camera);
  };
  const start = () => {
    if (!running) {
      running = true;
      animate();
    }
  };
  const stop = () => {
    running = false;
    cancelAnimationFrame(raf);
  };
  const onVisibility = () => (document.hidden ? stop() : start());
  document.addEventListener('visibilitychange', onVisibility);
  animate();

  const resizeObserver = new ResizeObserver(() => {
    const w = container.clientWidth;
    const h = container.clientHeight;
    if (!w || !h) return;
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
    renderer.setSize(w, h);
  });
  resizeObserver.observe(container);

  return {
    setColor(hex) {
      bodyMat.color.set(hex);
      roof.color.set(hex);
    },
    setAutoRotate(on) {
      controls.autoRotate = on && !reduced;
    },
    reset() {
      camera.position.set(5.6, 2.7, 6.4);
      controls.target.set(0, 0.55, 0);
      controls.update();
    },
    dispose() {
      stop();
      document.removeEventListener('visibilitychange', onVisibility);
      resizeObserver.disconnect();
      controls.dispose();
      scene.traverse((obj) => {
        if (obj.geometry) obj.geometry.dispose();
        if (obj.material) {
          (Array.isArray(obj.material) ? obj.material : [obj.material]).forEach((m) => {
            Object.values(m).forEach((v) => {
              if (v && v.isTexture) v.dispose();
            });
            m.dispose();
          });
        }
      });
      poolTexture.dispose();
      renderer.dispose();
      container.innerHTML = '';
    },
  };
}
