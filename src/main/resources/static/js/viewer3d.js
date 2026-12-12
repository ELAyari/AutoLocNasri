// Realistic showroom viewer: CC0 GLB car models with HDRI studio lighting.
// Lazy-loaded only when a vehicle detail opens.

const MODELS = {
  CITADINE: 'assets/models/citadine.glb',
  BERLINE: 'assets/models/berline.glb',
  SUV: 'assets/models/suv.glb',
  UTILITAIRE: 'assets/models/utilitaire.glb',
};

const TARGET_LENGTH = { CITADINE: 3.9, BERLINE: 4.7, SUV: 4.5, UTILITAIRE: 4.5 };

let depsPromise = null;

function loadDeps() {
  if (!depsPromise) {
    depsPromise = (async () => {
      const THREE = await import('three');
      const { OrbitControls } = await import('three/addons/controls/OrbitControls.js');
      const { GLTFLoader } = await import('three/addons/loaders/GLTFLoader.js');
      const { RGBELoader } = await import('three/addons/loaders/RGBELoader.js');
      return { THREE, OrbitControls, GLTFLoader, RGBELoader };
    })();
  }
  return depsPromise;
}

export async function mountViewer(container, {
  category = 'BERLINE',
  reducedMotion = false,
} = {}) {
  let THREE, OrbitControls, GLTFLoader, RGBELoader;
  try {
    ({ THREE, OrbitControls, GLTFLoader, RGBELoader } = await loadDeps());
  } catch {
    container.innerHTML = '<div class="viewer-loading">Aperçu 3D indisponible hors connexion.</div>';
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
  renderer.toneMappingExposure = 1.1;
  container.appendChild(renderer.domElement);

  const scene = new THREE.Scene();
  const camera = new THREE.PerspectiveCamera(35, width / height, 0.1, 100);

  const controls = new OrbitControls(camera, renderer.domElement);
  controls.enableDamping = true;
  controls.dampingFactor = 0.07;
  controls.enablePan = false;
  controls.maxPolarAngle = Math.PI / 2 - 0.04;
  controls.autoRotate = !reducedMotion;
  controls.autoRotateSpeed = 1.5;

  // ---- HDRI studio reflections ----
  let envRT = null;
  try {
    const hdr = await new RGBELoader().loadAsync(new URL('assets/hdri/studio.hdr', document.baseURI).href);
    const pmrem = new THREE.PMREMGenerator(renderer);
    envRT = pmrem.fromEquirectangular(hdr);
    scene.environment = envRT.texture;
    scene.environmentIntensity = 1.05;
    hdr.dispose();
    pmrem.dispose();
  } catch {
    /* the lights below still make the scene readable */
  }

  // ---- lights (shadow + fill; reflections come from the HDRI) ----
  scene.add(new THREE.HemisphereLight(0xbcd4ff, 0x0a0f1a, 0.55));

  const key = new THREE.DirectionalLight(0xffffff, 2.1);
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

  const rim = new THREE.DirectionalLight(0x6d8dff, 1.2);
  rim.position.set(-6, 4, -6);
  scene.add(rim);

  // ---- floor ----
  const ground = new THREE.Mesh(
    new THREE.CircleGeometry(10, 64),
    new THREE.MeshStandardMaterial({ color: 0x0d1526, roughness: 0.9, metalness: 0.05 }),
  );
  ground.rotation.x = -Math.PI / 2;
  ground.receiveShadow = true;
  ground.position.y = -0.005;
  scene.add(ground);

  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = 256;
  const ctx = canvas.getContext('2d');
  const gradient = ctx.createRadialGradient(128, 128, 10, 128, 128, 128);
  gradient.addColorStop(0, 'rgba(148, 180, 255, 0.22)');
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

  // ---- car ----
  let car = null;
  try {
    const gltf = await new GLTFLoader().loadAsync(new URL(MODELS[category] || MODELS.BERLINE, document.baseURI).href);
    car = gltf.scene;
    car.traverse((node) => {
      if (!node.isMesh) return;
      node.castShadow = true;
      node.receiveShadow = true;
      if (node.material) node.material.envMapIntensity = 1.2;
    });

    const box = new THREE.Box3().setFromObject(car);
    const size = box.getSize(new THREE.Vector3());
    const scale = TARGET_LENGTH[category] / Math.max(size.x, size.z, 0.001);
    car.scale.setScalar(scale);
    box.setFromObject(car);
    const center = box.getCenter(new THREE.Vector3());
    car.position.set(-center.x, -box.min.y, -center.z);
    scene.add(car);
  } catch {
    container.innerHTML = '<div class="viewer-loading">Modèle 3D indisponible.</div>';
  }

  // ---- framing ----
  let homePosition;
  let homeTarget;
  if (car) {
    const box = new THREE.Box3().setFromObject(car);
    const size = box.getSize(new THREE.Vector3());
    const length = Math.max(size.x, size.z);
    homeTarget = new THREE.Vector3(0, size.y * 0.45, 0);
    homePosition = new THREE.Vector3(length * 1.05, length * 0.5, length * 1.35);
    controls.minDistance = length * 0.9;
    controls.maxDistance = length * 2.8;
  } else {
    homeTarget = new THREE.Vector3(0, 0.6, 0);
    homePosition = new THREE.Vector3(5.5, 2.5, 6.5);
    controls.minDistance = 4;
    controls.maxDistance = 12;
  }
  controls.target.copy(homeTarget);
  camera.position.copy(homePosition);
  controls.update();

  // ---- loop ----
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
    setAutoRotate(on) {
      controls.autoRotate = Boolean(on);
    },
    reset() {
      camera.position.copy(homePosition);
      controls.target.copy(homeTarget);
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
      envRT?.dispose();
      renderer.dispose();
      container.innerHTML = '';
    },
  };
}
