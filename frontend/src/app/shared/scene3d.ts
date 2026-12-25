import {
  AfterViewInit,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  OnDestroy,
  input,
  viewChild,
} from '@angular/core';

type ThreeModule = typeof import('three');
type Mode = 'reseau' | 'vague';

const BLEU_CIEL = 0xb0bdd8;
const OR = 0xc8a84b;
const BLEU = 0x5b8be0;

/**
 * Fond animé en Three.js.
 *  - "reseau" : globe de particules et réseau doré (page de connexion) ;
 *  - "vague"  : nappe de points ondulante (bannières des tableaux de bord).
 * Three.js est chargé à la demande ; l'animation s'arrête hors écran, quand l'onglet est caché,
 * et se limite à une image fixe si l'utilisateur a demandé moins d'animations.
 */
@Component({
  selector: 'app-scene3d',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<canvas #toile aria-hidden="true"></canvas>`,
  styles: `
    :host { display: block; pointer-events: none; }
    canvas { display: block; width: 100%; height: 100%; opacity: 0; transition: opacity .8s ease; }
    canvas.pret { opacity: 1; }
  `,
})
export class Scene3d implements AfterViewInit, OnDestroy {
  readonly mode = input<Mode>('reseau');

  private readonly toile = viewChild.required<ElementRef<HTMLCanvasElement>>('toile');
  private nettoyer: (() => void) | null = null;
  private detruit = false;

  async ngAfterViewInit(): Promise<void> {
    let THREE: ThreeModule;
    try {
      THREE = await import('three');
    } catch {
      return; // le dégradé CSS reste affiché
    }
    if (this.detruit) return;
    try {
      this.nettoyer = this.demarrer(THREE, this.toile().nativeElement);
    } catch {
      // WebGL indisponible : on garde le fond CSS
    }
  }

  ngOnDestroy(): void {
    this.detruit = true;
    this.nettoyer?.();
  }

  private demarrer(THREE: ThreeModule, canvas: HTMLCanvasElement): () => void {
    const reduit = matchMedia('(prefers-reduced-motion: reduce)').matches;
    const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true, powerPreference: 'low-power' });
    renderer.setPixelRatio(Math.min(devicePixelRatio, 2));
    renderer.setClearColor(0x000000, 0);

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(55, 1, 0.1, 100);
    const jetables: { dispose(): void }[] = [renderer];
    const disque = this.textureDisque(THREE);
    jetables.push(disque);

    const animer = this.mode() === 'vague'
      ? this.sceneVague(THREE, scene, camera, disque, jetables)
      : this.sceneReseau(THREE, scene, camera, disque, jetables);

    // Taille suivie avec un ResizeObserver
    const parent = canvas.parentElement ?? canvas;
    const redimensionner = () => {
      const l = Math.max(parent.clientWidth, 1);
      const h = Math.max(parent.clientHeight, 1);
      renderer.setSize(l, h, false);
      camera.aspect = l / h;
      camera.updateProjectionMatrix();
      renderer.render(scene, camera);
    };
    const ro = new ResizeObserver(redimensionner);
    ro.observe(parent);
    redimensionner();

    // Parallaxe à la souris
    const souris = { x: 0, y: 0 };
    const surMouvement = (e: PointerEvent) => {
      souris.x = (e.clientX / innerWidth) * 2 - 1;
      souris.y = (e.clientY / innerHeight) * 2 - 1;
    };
    addEventListener('pointermove', surMouvement, { passive: true });

    // Boucle d'animation, suspendue hors écran
    let visible = true;
    const io = new IntersectionObserver(([entree]) => (visible = entree.isIntersecting));
    io.observe(canvas);
    let image = 0;
    let precedent = performance.now();
    const boucle = (t: number) => {
      image = requestAnimationFrame(boucle);
      if (!visible || document.hidden) {
        precedent = t;
        return;
      }
      const dt = Math.min((t - precedent) / 1000, 0.05);
      precedent = t;
      animer(t / 1000, dt, souris);
      renderer.render(scene, camera);
    };
    animer(0, 0, souris);
    renderer.render(scene, camera);
    canvas.classList.add('pret');
    if (!reduit) image = requestAnimationFrame(boucle);

    return () => {
      cancelAnimationFrame(image);
      ro.disconnect();
      io.disconnect();
      removeEventListener('pointermove', surMouvement);
      scene.traverse((o) => {
        const objet = o as { geometry?: { dispose(): void }; material?: { dispose(): void } };
        objet.geometry?.dispose();
        objet.material?.dispose();
      });
      jetables.forEach((j) => j.dispose());
    };
  }

  /** Petit disque flou utilisé comme sprite pour des particules rondes. */
  private textureDisque(THREE: ThreeModule) {
    const c = document.createElement('canvas');
    c.width = c.height = 64;
    const g = c.getContext('2d')!;
    const grad = g.createRadialGradient(32, 32, 0, 32, 32, 32);
    grad.addColorStop(0, 'rgba(255,255,255,1)');
    grad.addColorStop(0.35, 'rgba(255,255,255,.85)');
    grad.addColorStop(1, 'rgba(255,255,255,0)');
    g.fillStyle = grad;
    g.fillRect(0, 0, 64, 64);
    return new THREE.CanvasTexture(c);
  }

  /** Globe de particules, réseau doré et anneau orbital. */
  private sceneReseau(
    THREE: ThreeModule,
    scene: import('three').Scene,
    camera: import('three').PerspectiveCamera,
    disque: import('three').Texture,
    _jetables: { dispose(): void }[],
  ) {
    camera.position.set(0, 0, 10);
    const groupe = new THREE.Group();
    groupe.position.set(3.3, 0.2, 0);
    scene.add(groupe);

    // 1. Sphère de Fibonacci
    const n = 1400;
    const rayon = 3.3;
    const pts = new Float32Array(n * 3);
    const or = Math.PI * (3 - Math.sqrt(5));
    for (let i = 0; i < n; i++) {
      const y = 1 - (i / (n - 1)) * 2;
      const r = Math.sqrt(1 - y * y);
      const th = or * i;
      pts.set([Math.cos(th) * r * rayon, y * rayon, Math.sin(th) * r * rayon], i * 3);
    }
    const geoSphere = new THREE.BufferGeometry();
    geoSphere.setAttribute('position', new THREE.Float32BufferAttribute(pts, 3));
    const sphere = new THREE.Points(geoSphere, new THREE.PointsMaterial({
      color: BLEU_CIEL, size: 0.06, map: disque, transparent: true, opacity: 0.85, depthWrite: false,
    }));
    groupe.add(sphere);

    // 2. Réseau : nœuds aléatoires reliés entre voisins proches
    const noeuds: import('three').Vector3[] = [];
    for (let i = 0; i < 90; i++) {
      noeuds.push(new THREE.Vector3().randomDirection().multiplyScalar(rayon * (0.98 + Math.random() * 0.08)));
    }
    const segments: number[] = [];
    for (let i = 0; i < noeuds.length; i++) {
      for (let j = i + 1; j < noeuds.length; j++) {
        if (noeuds[i].distanceTo(noeuds[j]) < 1.55) segments.push(...noeuds[i].toArray(), ...noeuds[j].toArray());
      }
    }
    const geoLiens = new THREE.BufferGeometry();
    geoLiens.setAttribute('position', new THREE.Float32BufferAttribute(segments, 3));
    groupe.add(new THREE.LineSegments(geoLiens, new THREE.LineBasicMaterial({ color: OR, transparent: true, opacity: 0.42 })));

    const geoNoeuds = new THREE.BufferGeometry().setFromPoints(noeuds);
    groupe.add(new THREE.Points(geoNoeuds, new THREE.PointsMaterial({
      color: OR, size: 0.16, map: disque, transparent: true, depthWrite: false, blending: THREE.AdditiveBlending,
    })));

    // 3. Noyau en fil de fer
    const noyau = new THREE.LineSegments(
      new THREE.WireframeGeometry(new THREE.IcosahedronGeometry(1.7, 1)),
      new THREE.LineBasicMaterial({ color: BLEU, transparent: true, opacity: 0.35 }),
    );
    groupe.add(noyau);

    // 4. Anneau orbital doré
    const m = 600;
    const anneauPts = new Float32Array(m * 3);
    for (let i = 0; i < m; i++) {
      const a = (i / m) * Math.PI * 2;
      const r = 4.6 + (Math.random() - 0.5) * 0.35;
      anneauPts.set([Math.cos(a) * r, (Math.random() - 0.5) * 0.12, Math.sin(a) * r], i * 3);
    }
    const geoAnneau = new THREE.BufferGeometry();
    geoAnneau.setAttribute('position', new THREE.Float32BufferAttribute(anneauPts, 3));
    const anneau = new THREE.Points(geoAnneau, new THREE.PointsMaterial({
      color: OR, size: 0.05, map: disque, transparent: true, opacity: 0.9, depthWrite: false, blending: THREE.AdditiveBlending,
    }));
    anneau.rotation.set(1.15, 0, 0.35);
    groupe.add(anneau);

    // 5. Poussière d'étoiles en arrière-plan
    const k = 500;
    const fond = new Float32Array(k * 3);
    for (let i = 0; i < k; i++) fond.set([(Math.random() - 0.5) * 30, (Math.random() - 0.5) * 18, -6 - Math.random() * 8], i * 3);
    const geoFond = new THREE.BufferGeometry();
    geoFond.setAttribute('position', new THREE.Float32BufferAttribute(fond, 3));
    const poussiere = new THREE.Points(geoFond, new THREE.PointsMaterial({
      color: 0xffffff, size: 0.05, map: disque, transparent: true, opacity: 0.5, depthWrite: false,
    }));
    scene.add(poussiere);

    return (t: number, dt: number, souris: { x: number; y: number }) => {
      groupe.rotation.y += dt * 0.12;
      groupe.rotation.x += (souris.y * 0.25 - groupe.rotation.x) * 0.04;
      groupe.position.y = 0.2 + Math.sin(t * 0.6) * 0.15;
      noyau.rotation.x -= dt * 0.25;
      noyau.rotation.z += dt * 0.18;
      anneau.rotation.z += dt * 0.08;
      poussiere.rotation.z = t * 0.01;
      camera.position.x += (souris.x * 0.6 - camera.position.x) * 0.03;
      camera.lookAt(1.2, 0, 0);
    };
  }

  /** Nappe de points ondulante, du bleu ciel vers l'or. */
  private sceneVague(
    THREE: ThreeModule,
    scene: import('three').Scene,
    camera: import('three').PerspectiveCamera,
    disque: import('three').Texture,
    _jetables: { dispose(): void }[],
  ) {
    camera.position.set(0, 2.6, 7.5);
    camera.lookAt(0, 0, 0);
    const colonnes = 110;
    const lignes = 34;
    const n = colonnes * lignes;
    const pos = new Float32Array(n * 3);
    const couleurs = new Float32Array(n * 3);
    const c1 = new THREE.Color(BLEU_CIEL);
    const c2 = new THREE.Color(OR);
    const tmp = new THREE.Color();
    for (let i = 0; i < colonnes; i++) {
      for (let j = 0; j < lignes; j++) {
        const k = i * lignes + j;
        pos.set([(i / (colonnes - 1) - 0.5) * 22, 0, (j / (lignes - 1) - 0.5) * 7], k * 3);
        tmp.copy(c1).lerp(c2, Math.pow(i / (colonnes - 1), 2.2));
        couleurs.set([tmp.r, tmp.g, tmp.b], k * 3);
      }
    }
    const geo = new THREE.BufferGeometry();
    geo.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    geo.setAttribute('color', new THREE.Float32BufferAttribute(couleurs, 3));
    const nappe = new THREE.Points(geo, new THREE.PointsMaterial({
      size: 0.075, map: disque, vertexColors: true, transparent: true, opacity: 0.9, depthWrite: false,
    }));
    nappe.position.set(2, -0.6, 0);
    scene.add(nappe);
    const attr = geo.getAttribute('position') as import('three').BufferAttribute;

    return (t: number, _dt: number, souris: { x: number; y: number }) => {
      for (let i = 0; i < colonnes; i++) {
        for (let j = 0; j < lignes; j++) {
          const k = i * lignes + j;
          const x = attr.getX(k);
          const z = attr.getZ(k);
          attr.setY(k, Math.sin(x * 0.55 + t * 1.1) * 0.35 + Math.cos(z * 0.9 + t * 0.8) * 0.22 + Math.sin((x + z) * 0.3 + t * 0.5) * 0.18);
        }
      }
      attr.needsUpdate = true;
      nappe.rotation.y = souris.x * 0.08;
      camera.position.y += (2.6 - souris.y * 0.4 - camera.position.y) * 0.03;
      camera.lookAt(0, 0, 0);
    };
  }
}
