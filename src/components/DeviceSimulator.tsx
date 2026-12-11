import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  ChevronRight,
  Cpu,
  Layers,
  LayoutGrid,
  RefreshCw,
  Search,
  SlidersHorizontal,
  Sparkles,
  X,
} from 'lucide-react';
import { AnimatePresence, motion } from 'motion/react';

export type FontChoice = 'SYSTEM' | 'GEOMETRIC' | 'MONOSPACE';

export interface PrismUiSettings {
  accentColorHex: string;
  glassBlurStrength: number;
  backgroundAnimationEnabled: boolean;
  backgroundAnimationSpeed: number;
  cornerRoundnessDp: number;
  fontChoice: FontChoice;
  hapticsEnabled: boolean;
  amoledBlackMode: boolean;
}

export const DEFAULT_SETTINGS: PrismUiSettings = {
  accentColorHex: '#7DD3FC',
  glassBlurStrength: 24,
  backgroundAnimationEnabled: true,
  backgroundAnimationSpeed: 1.0,
  cornerRoundnessDp: 24,
  fontChoice: 'GEOMETRIC',
  hapticsEnabled: true,
  amoledBlackMode: false,
};

export const ACCENT_SWATCHES = [
  { hex: '#7DD3FC', name: 'Sky' },
  { hex: '#A78BFA', name: 'Violet' },
  { hex: '#34D399', name: 'Mint' },
  { hex: '#F472B6', name: 'Rose' },
  { hex: '#FBBF24', name: 'Amber' },
  { hex: '#60A5FA', name: 'Cobalt' },
];

type IconKind = 'ADAPTIVE' | 'BITMAP' | 'MONOCHROME_ONLY' | 'FALLBACK_NULL';

interface SimulatedApp {
  label: string;
  packageName: string;
  kind: IconKind;
  bgGradient: [string, string];
  fgColor: string;
  glyph: string;
}

const SIMULATED_APPS: SimulatedApp[] = [
  {
    label: 'Aurora Notes',
    packageName: 'app.aurora.notes',
    kind: 'ADAPTIVE',
    bgGradient: ['#1E293B', '#0F172A'],
    fgColor: '#7DD3FC',
    glyph: 'A',
  },
  {
    label: 'Breeze Weather',
    packageName: 'com.breeze.forecast',
    kind: 'ADAPTIVE',
    bgGradient: ['#0C4A6E', '#1D4ED8'],
    fgColor: '#E0F2FE',
    glyph: 'B',
  },
  {
    label: 'Chroma Camera',
    packageName: 'org.chroma.cam',
    kind: 'ADAPTIVE',
    bgGradient: ['#312E81', '#4C1D95'],
    fgColor: '#F472B6',
    glyph: 'C',
  },
  {
    label: 'Drift Music',
    packageName: 'io.drift.audio',
    kind: 'BITMAP',
    bgGradient: ['#064E3B', '#047857'],
    fgColor: '#6EE7B7',
    glyph: 'D',
  },
  {
    label: 'Echo Mail',
    packageName: 'net.echo.inbox',
    kind: 'ADAPTIVE',
    bgGradient: ['#3B0764', '#701A75'],
    fgColor: '#F0ABFC',
    glyph: 'E',
  },
  {
    label: 'Folio Reader',
    packageName: 'app.folio.epub',
    kind: 'MONOCHROME_ONLY',
    bgGradient: ['#1C202E', '#1C202E'],
    fgColor: '#E2E8F0',
    glyph: 'F',
  },
  {
    label: 'Helios Maps',
    packageName: 'com.helios.nav',
    kind: 'ADAPTIVE',
    bgGradient: ['#14532D', '#15803D'],
    fgColor: '#BEF264',
    glyph: 'H',
  },
  {
    label: 'Kinetix Clock',
    packageName: 'dev.kinetix.clock',
    kind: 'MONOCHROME_ONLY',
    bgGradient: ['#1C202E', '#1C202E'],
    fgColor: '#CBD5E1',
    glyph: 'K',
  },
  {
    label: 'Lumen Gallery',
    packageName: 'org.lumen.photos',
    kind: 'ADAPTIVE',
    bgGradient: ['#7C2D12', '#C2410C'],
    fgColor: '#FDE68A',
    glyph: 'L',
  },
  {
    label: 'Monolith Files',
    packageName: 'app.monolith.fs',
    kind: 'BITMAP',
    bgGradient: ['#1E1B4B', '#312E81'],
    fgColor: '#A5B4FC',
    glyph: 'M',
  },
  {
    label: 'Pulse Health',
    packageName: 'com.pulse.vitals',
    kind: 'ADAPTIVE',
    bgGradient: ['#881337', '#BE123C'],
    fgColor: '#FDA4AF',
    glyph: 'P',
  },
  {
    label: 'Signal Shell',
    packageName: 'sh.signal.term',
    kind: 'FALLBACK_NULL',
    bgGradient: ['#242838', '#242838'],
    fgColor: '#FFFFFF',
    glyph: 'S',
  },
];

type Route = 'main' | 'reflect' | 'settings' | 'others' | 'icons';

interface DeviceSimulatorProps {
  settings: PrismUiSettings;
  onUpdateSettings: (updater: (prev: PrismUiSettings) => PrismUiSettings) => void;
}

export const DeviceSimulator: React.FC<DeviceSimulatorProps> = ({
  settings,
  onUpdateSettings,
}) => {
  const [route, setRoute] = useState<Route>('main');
  const [search, setSearch] = useState('');
  const [selectedApp, setSelectedApp] = useState<SimulatedApp | null>(null);
  const [isScanning, setIsScanning] = useState(false);
  const [hapticPulse, setHapticPulse] = useState(false);

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const phaseRef = useRef(0);

  const triggerHaptic = () => {
    if (!settings.hapticsEnabled) return;
    if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
      navigator.vibrate(8);
    }
    setHapticPulse(true);
    window.setTimeout(() => setHapticPulse(false), 140);
  };

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let frameId = 0;
    let lastTime = performance.now();

    const drawFrame = (now: number) => {
      const dt = Math.min((now - lastTime) / 1000, 0.05);
      lastTime = now;

      if (settings.backgroundAnimationEnabled && !document.hidden) {
        phaseRef.current += dt * settings.backgroundAnimationSpeed * 0.4;
      }

      const w = canvas.width;
      const h = canvas.height;
      ctx.clearRect(0, 0, w, h);

      ctx.fillStyle = settings.amoledBlackMode ? '#000000' : '#070910';
      ctx.fillRect(0, 0, w, h);

      const t = phaseRef.current;
      const alpha = settings.amoledBlackMode ? 0.24 : 0.36;

      const blobs = [
        {
          x: w * (0.28 + 0.16 * Math.sin(t)),
          y: h * (0.24 + 0.12 * Math.cos(t * 0.8)),
          r: w * 0.65,
          color: settings.accentColorHex,
          a: alpha,
        },
        {
          x: w * (0.76 + 0.14 * Math.cos(t * 0.7 + 1.4)),
          y: h * (0.48 + 0.16 * Math.sin(t * 0.6 + 0.9)),
          r: w * 0.58,
          color: '#6366F1',
          a: alpha * 0.85,
        },
        {
          x: w * (0.42 + 0.18 * Math.sin(t * 0.5 + 2.6)),
          y: h * (0.8 + 0.1 * Math.cos(t * 0.9 + 2.1)),
          r: w * 0.54,
          color: '#14B8A6',
          a: alpha * 0.7,
        },
      ];

      for (const blob of blobs) {
        const grad = ctx.createRadialGradient(blob.x, blob.y, 0, blob.x, blob.y, blob.r);
        grad.addColorStop(0, hexWithAlpha(blob.color, blob.a));
        grad.addColorStop(1, 'rgba(0,0,0,0)');
        ctx.fillStyle = grad;
        ctx.beginPath();
        ctx.arc(blob.x, blob.y, blob.r, 0, Math.PI * 2);
        ctx.fill();
      }

      if (settings.backgroundAnimationEnabled) {
        frameId = requestAnimationFrame(drawFrame);
      }
    };

    frameId = requestAnimationFrame(drawFrame);

    const handleVisibility = () => {
      lastTime = performance.now();
    };
    document.addEventListener('visibilitychange', handleVisibility);

    return () => {
      cancelAnimationFrame(frameId);
      document.removeEventListener('visibilitychange', handleVisibility);
    };
  }, [
    settings.accentColorHex,
    settings.amoledBlackMode,
    settings.backgroundAnimationEnabled,
    settings.backgroundAnimationSpeed,
  ]);

  const fontStyle = useMemo<React.CSSProperties>(() => {
    if (settings.fontChoice === 'MONOSPACE') {
      return { fontFamily: 'var(--font-mono)' };
    }
    if (settings.fontChoice === 'SYSTEM') {
      return { fontFamily: 'system-ui, -apple-system, sans-serif' };
    }
    return { fontFamily: 'var(--font-display)' };
  }, [settings.fontChoice]);

  const cardRadius = `${Math.round(settings.cornerRoundnessDp * 0.85)}px`;
  const glassStyle: React.CSSProperties = {
    borderRadius: cardRadius,
    backdropFilter: `blur(${settings.glassBlurStrength}px)`,
    WebkitBackdropFilter: `blur(${settings.glassBlurStrength}px)`,
    background: settings.amoledBlackMode
      ? 'linear-gradient(135deg, rgba(255,255,255,0.08), rgba(255,255,255,0.03))'
      : 'linear-gradient(135deg, rgba(255,255,255,0.13), rgba(255,255,255,0.05))',
    border: '1px solid rgba(255,255,255,0.16)',
  };

  const filteredApps = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return SIMULATED_APPS;
    return SIMULATED_APPS.filter(
      (a) => a.label.toLowerCase().includes(q) || a.packageName.toLowerCase().includes(q),
    );
  }, [search]);

  const navigate = (next: Route) => {
    triggerHaptic();
    setRoute(next);
  };

  const handleRescan = () => {
    triggerHaptic();
    setIsScanning(true);
    window.setTimeout(() => setIsScanning(false), 380);
  };

  return (
    <div className="flex flex-col items-center justify-center">
      <div
        className={`relative w-full max-w-[390px] h-[760px] rounded-[42px] border border-white/15 shadow-2xl overflow-hidden transition-transform duration-150 ${
          hapticPulse ? 'scale-[0.995]' : 'scale-100'
        }`}
        style={fontStyle}
      >
        {/* Background Canvas (60fps drifting blobs) */}
        <canvas
          ref={canvasRef}
          width={390}
          height={760}
          className="absolute inset-0 w-full h-full pointer-events-none"
          style={{ filter: `blur(${Math.max(16, settings.glassBlurStrength * 1.1)}px)` }}
        />

        {/* Status Bar */}
        <div className="relative z-10 flex items-center justify-between px-7 pt-4 pb-2 text-xs text-slate-300/90 select-none">
          <span className="tabular-nums font-medium">3:45</span>
          <div className="w-20 h-5 rounded-full bg-black/70 border border-white/10" />
          <span className="tabular-nums">API 34</span>
        </div>

        {/* Screen Content */}
        <div className="relative z-10 h-[calc(100%-44px)] overflow-y-auto px-5 pb-8">
          <AnimatePresence mode="wait">
            {route === 'main' && (
              <motion.div
                key="main"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -10 }}
                transition={{ duration: 0.18 }}
                className="flex flex-col gap-4 pt-3"
              >
                <div className="pb-2">
                  <h2 className="text-3xl font-semibold tracking-tight text-white">Prism</h2>
                  <p className="text-sm text-slate-300/80 mt-1">On-device icon pack studio</p>
                </div>

                <button
                  type="button"
                  onClick={() => navigate('reflect')}
                  style={glassStyle}
                  className="w-full h-28 px-5 flex items-center gap-4 text-left hover:brightness-110 active:scale-[0.985] transition-all cursor-pointer"
                >
                  <Sparkles
                    className="w-7 h-7 shrink-0"
                    style={{ color: settings.accentColorHex }}
                  />
                  <div>
                    <div className="text-xl font-semibold text-white">Reflect</div>
                    <div className="text-xs text-slate-300/80 mt-0.5">
                      Browse packs and launch the icon studio
                    </div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => navigate('settings')}
                  style={glassStyle}
                  className="w-full h-28 px-5 flex items-center gap-4 text-left hover:brightness-110 active:scale-[0.985] transition-all cursor-pointer"
                >
                  <SlidersHorizontal className="w-7 h-7 shrink-0 text-slate-100" />
                  <div>
                    <div className="text-xl font-semibold text-white">Settings</div>
                    <div className="text-xs text-slate-300/80 mt-0.5">
                      Accent, glass blur, animation, AMOLED black
                    </div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => navigate('others')}
                  style={glassStyle}
                  className="w-full h-28 px-5 flex items-center gap-4 text-left hover:brightness-110 active:scale-[0.985] transition-all cursor-pointer"
                >
                  <Cpu className="w-7 h-7 shrink-0 text-slate-100" />
                  <div>
                    <div className="text-xl font-semibold text-white">Others</div>
                    <div className="text-xs text-slate-300/80 mt-0.5">
                      Updater, share codes, backup and diagnostics
                    </div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => navigate('icons')}
                  style={glassStyle}
                  className="w-full px-5 py-4 mt-1 flex items-center gap-3.5 text-left hover:brightness-110 active:scale-[0.985] transition-all cursor-pointer"
                >
                  <LayoutGrid
                    className="w-6 h-6 shrink-0"
                    style={{ color: settings.accentColorHex }}
                  />
                  <div className="flex-1 min-w-0">
                    <div className="text-base font-medium text-white">Installed App Icons</div>
                    <div className="text-xs text-slate-300/80 truncate">
                      Pipeline steps 1–3: query & extract drawables
                    </div>
                  </div>
                  <ChevronRight className="w-4 h-4 text-slate-400 shrink-0" />
                </button>
              </motion.div>
            )}

            {route === 'icons' && (
              <motion.div
                key="icons"
                initial={{ opacity: 0, y: 12 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -8 }}
                transition={{ duration: 0.18 }}
                className="flex flex-col gap-3 pt-1"
              >
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => navigate('main')}
                    className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-full hover:bg-white/10 text-white cursor-pointer"
                    aria-label="Back to main menu"
                  >
                    <ArrowLeft className="w-5 h-5" />
                  </button>
                  <div className="flex-1 min-w-0">
                    <div className="text-base font-semibold text-white">Installed App Icons</div>
                    <div className="text-xs text-slate-300/80 tabular-nums">
                      {filteredApps.length} launchable activities
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={handleRescan}
                    className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-full hover:bg-white/10 text-white cursor-pointer"
                    aria-label="Refresh app list"
                  >
                    <RefreshCw className={`w-4 h-4 ${isScanning ? 'animate-spin' : ''}`} />
                  </button>
                </div>

                <div className="relative">
                  <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    type="text"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    placeholder="Filter by app name or package"
                    className="w-full bg-white/8 border border-white/15 rounded-2xl pl-10 pr-4 py-2.5 text-sm text-white placeholder:text-slate-400 focus:outline-none focus:border-white/35"
                  />
                </div>

                <div className="grid grid-cols-3 gap-2.5 pt-1">
                  {filteredApps.map((app) => (
                    <button
                      key={app.packageName}
                      type="button"
                      onClick={() => {
                        triggerHaptic();
                        setSelectedApp(app);
                      }}
                      style={glassStyle}
                      className="p-2.5 flex flex-col items-center gap-2 hover:brightness-110 active:scale-95 transition-all cursor-pointer"
                    >
                      <div
                        className="w-12 h-12 rounded-xl flex items-center justify-center text-lg font-semibold shadow-inner"
                        style={{
                          background: `linear-gradient(135deg, ${app.bgGradient[0]}, ${app.bgGradient[1]})`,
                          color: app.fgColor,
                        }}
                      >
                        {app.glyph}
                      </div>
                      <span className="text-[11px] text-slate-100 truncate w-full text-center">
                        {app.label}
                      </span>
                    </button>
                  ))}
                </div>
              </motion.div>
            )}

            {route === 'settings' && (
              <motion.div
                key="settings"
                initial={{ opacity: 0, y: 12 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -8 }}
                transition={{ duration: 0.18 }}
                className="flex flex-col gap-3.5 pt-1"
              >
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => navigate('main')}
                    className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-full hover:bg-white/10 text-white cursor-pointer"
                    aria-label="Back to main menu"
                  >
                    <ArrowLeft className="w-5 h-5" />
                  </button>
                  <div className="text-lg font-semibold text-white">Settings</div>
                </div>

                <div style={glassStyle} className="p-4 space-y-3">
                  <div className="text-sm font-medium text-white">Accent Color</div>
                  <div className="flex items-center gap-2.5 flex-wrap">
                    {ACCENT_SWATCHES.map((swatch) => {
                      const active = settings.accentColorHex === swatch.hex;
                      return (
                        <button
                          key={swatch.hex}
                          type="button"
                          onClick={() => {
                            triggerHaptic();
                            onUpdateSettings((prev) => ({
                              ...prev,
                              accentColorHex: swatch.hex,
                            }));
                          }}
                          aria-label={swatch.name}
                          className={`w-8 h-8 rounded-full transition-transform cursor-pointer ${
                            active ? 'ring-2 ring-white scale-110' : 'opacity-85 hover:opacity-100'
                          }`}
                          style={{ backgroundColor: swatch.hex }}
                        />
                      );
                    })}
                  </div>
                </div>

                <div style={glassStyle} className="p-4 space-y-4">
                  <div>
                    <div className="flex justify-between text-xs mb-1.5">
                      <span className="text-slate-100">Glass Blur Strength</span>
                      <span className="text-slate-300 tabular-nums">
                        {settings.glassBlurStrength} dp
                      </span>
                    </div>
                    <input
                      type="range"
                      min={4}
                      max={48}
                      value={settings.glassBlurStrength}
                      onChange={(e) =>
                        onUpdateSettings((prev) => ({
                          ...prev,
                          glassBlurStrength: Number(e.target.value),
                        }))
                      }
                      className="w-full accent-sky-300 cursor-pointer"
                      style={{ accentColor: settings.accentColorHex }}
                    />
                  </div>

                  <div>
                    <div className="flex justify-between text-xs mb-1.5">
                      <span className="text-slate-100">Corner Roundness</span>
                      <span className="text-slate-300 tabular-nums">
                        {settings.cornerRoundnessDp} dp
                      </span>
                    </div>
                    <input
                      type="range"
                      min={8}
                      max={36}
                      value={settings.cornerRoundnessDp}
                      onChange={(e) =>
                        onUpdateSettings((prev) => ({
                          ...prev,
                          cornerRoundnessDp: Number(e.target.value),
                        }))
                      }
                      className="w-full cursor-pointer"
                      style={{ accentColor: settings.accentColorHex }}
                    />
                  </div>
                </div>

                <div style={glassStyle} className="p-4 space-y-3.5">
                  <ToggleRow
                    label="Background Animation"
                    checked={settings.backgroundAnimationEnabled}
                    accent={settings.accentColorHex}
                    onChange={(v) => {
                      triggerHaptic();
                      onUpdateSettings((prev) => ({ ...prev, backgroundAnimationEnabled: v }));
                    }}
                  />

                  {settings.backgroundAnimationEnabled && (
                    <div>
                      <div className="flex justify-between text-xs mb-1.5">
                        <span className="text-slate-100">Animation Speed</span>
                        <span className="text-slate-300 tabular-nums">
                          {settings.backgroundAnimationSpeed.toFixed(1)}x
                        </span>
                      </div>
                      <input
                        type="range"
                        min={0.2}
                        max={2.5}
                        step={0.1}
                        value={settings.backgroundAnimationSpeed}
                        onChange={(e) =>
                          onUpdateSettings((prev) => ({
                            ...prev,
                            backgroundAnimationSpeed: Number(e.target.value),
                          }))
                        }
                        className="w-full cursor-pointer"
                        style={{ accentColor: settings.accentColorHex }}
                      />
                    </div>
                  )}

                  <ToggleRow
                    label="Haptic Feedback"
                    checked={settings.hapticsEnabled}
                    accent={settings.accentColorHex}
                    onChange={(v) =>
                      onUpdateSettings((prev) => ({ ...prev, hapticsEnabled: v }))
                    }
                  />

                  <ToggleRow
                    label="AMOLED Black Mode"
                    checked={settings.amoledBlackMode}
                    accent={settings.accentColorHex}
                    onChange={(v) => {
                      triggerHaptic();
                      onUpdateSettings((prev) => ({ ...prev, amoledBlackMode: v }));
                    }}
                  />
                </div>

                <div style={glassStyle} className="p-4 space-y-2.5">
                  <div className="text-sm font-medium text-white">Typography</div>
                  <div className="grid grid-cols-3 gap-1.5">
                    {(['SYSTEM', 'GEOMETRIC', 'MONOSPACE'] as FontChoice[]).map((choice) => {
                      const active = settings.fontChoice === choice;
                      return (
                        <button
                          key={choice}
                          type="button"
                          onClick={() => {
                            triggerHaptic();
                            onUpdateSettings((prev) => ({ ...prev, fontChoice: choice }));
                          }}
                          className={`py-2 px-2 rounded-xl text-xs font-medium transition-colors cursor-pointer whitespace-nowrap ${
                            active
                              ? 'bg-white/20 text-white border border-white/30'
                              : 'bg-white/5 text-slate-300 hover:bg-white/10'
                          }`}
                        >
                          {choice === 'SYSTEM'
                            ? 'System'
                            : choice === 'GEOMETRIC'
                              ? 'Geometric'
                              : 'Mono'}
                        </button>
                      );
                    })}
                  </div>
                </div>
              </motion.div>
            )}

            {(route === 'reflect' || route === 'others') && (
              <motion.div
                key={route}
                initial={{ opacity: 0, y: 12 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -8 }}
                transition={{ duration: 0.18 }}
                className="flex flex-col gap-4 pt-1"
              >
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => navigate('main')}
                    className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-full hover:bg-white/10 text-white cursor-pointer"
                    aria-label="Back to main menu"
                  >
                    <ArrowLeft className="w-5 h-5" />
                  </button>
                  <div className="text-lg font-semibold text-white capitalize">{route}</div>
                </div>

                <div style={glassStyle} className="p-5 space-y-3">
                  <div className="text-base font-semibold text-white">Phase 1 Stub</div>
                  <p className="text-sm text-slate-300 leading-relaxed">
                    {route === 'reflect'
                      ? 'The community pack catalog and live icon restyling studio unlock in Phases 2 and 5. Inspect extracted app icons now via the Installed App Icons screen.'
                      : 'The GitHub release updater, 6-character share codes, theme backup/restore, and widget match arrive in Phases 2–6.'}
                  </p>
                  {route === 'reflect' && (
                    <button
                      type="button"
                      onClick={() => navigate('icons')}
                      className="px-4 py-2.5 rounded-xl text-xs font-semibold text-slate-950 cursor-pointer"
                      style={{ backgroundColor: settings.accentColorHex }}
                    >
                      Inspect Installed Icons
                    </button>
                  )}
                </div>
              </motion.div>
            )}
          </AnimatePresence>
        </div>

        {/* Bottom Sheet: Layer Inspection for Pipeline Step 3 */}
        <AnimatePresence>
          {selectedApp && (
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              className="absolute inset-0 z-30 bg-black/60 backdrop-blur-sm flex items-end"
              onClick={() => setSelectedApp(null)}
            >
              <motion.div
                initial={{ y: '100%' }}
                animate={{ y: 0 }}
                exit={{ y: '100%' }}
                transition={{ type: 'spring', damping: 28, stiffness: 320 }}
                onClick={(e) => e.stopPropagation()}
                className="w-full rounded-t-3xl bg-[#101521] border-t border-white/15 p-5 space-y-4"
              >
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <div className="text-lg font-semibold text-white">{selectedApp.label}</div>
                    <div className="text-xs text-slate-400 mt-0.5">
                      {selectedApp.packageName} · {selectedApp.kind}
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setSelectedApp(null)}
                    className="p-1.5 rounded-full hover:bg-white/10 text-slate-300 cursor-pointer"
                    aria-label="Close sheet"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>

                <div className="grid grid-cols-3 gap-3">
                  <LayerCard title="Composited">
                    <div
                      className="w-12 h-12 rounded-xl flex items-center justify-center text-lg font-semibold"
                      style={{
                        background: `linear-gradient(135deg, ${selectedApp.bgGradient[0]}, ${selectedApp.bgGradient[1]})`,
                        color: selectedApp.fgColor,
                      }}
                    >
                      {selectedApp.glyph}
                    </div>
                  </LayerCard>

                  {selectedApp.kind === 'ADAPTIVE' && (
                    <>
                      <LayerCard title="Foreground">
                        <div
                          className="w-12 h-12 rounded-xl border border-white/10 bg-white/5 flex items-center justify-center text-lg font-semibold"
                          style={{ color: selectedApp.fgColor }}
                        >
                          {selectedApp.glyph}
                        </div>
                      </LayerCard>
                      <LayerCard title="Background">
                        <div
                          className="w-12 h-12 rounded-xl"
                          style={{
                            background: `linear-gradient(135deg, ${selectedApp.bgGradient[0]}, ${selectedApp.bgGradient[1]})`,
                          }}
                        />
                      </LayerCard>
                    </>
                  )}

                  {selectedApp.kind === 'MONOCHROME_ONLY' && (
                    <LayerCard title="Monochrome">
                      <div className="w-12 h-12 rounded-xl border border-white/10 bg-white/5 flex items-center justify-center text-lg font-semibold text-white">
                        {selectedApp.glyph}
                      </div>
                    </LayerCard>
                  )}

                  {selectedApp.kind === 'FALLBACK_NULL' && (
                    <LayerCard title="Null Guard">
                      <div className="w-12 h-12 rounded-xl bg-[#242838] flex items-center justify-center text-slate-200">
                        <Layers className="w-5 h-5" />
                      </div>
                    </LayerCard>
                  )}
                </div>
              </motion.div>
            </motion.div>
          )}
        </AnimatePresence>
      </div>
    </div>
  );
};

const ToggleRow: React.FC<{
  label: string;
  checked: boolean;
  accent: string;
  onChange: (checked: boolean) => void;
}> = ({ label, checked, accent, onChange }) => (
  <button
    type="button"
    onClick={() => onChange(!checked)}
    className="w-full flex items-center justify-between text-left cursor-pointer"
  >
    <span className="text-xs text-slate-100">{label}</span>
    <span
      className="w-10 h-6 rounded-full p-0.5 transition-colors flex items-center"
      style={{ backgroundColor: checked ? accent : 'rgba(255,255,255,0.16)' }}
    >
      <span
        className={`w-5 h-5 rounded-full bg-slate-950 transition-transform ${
          checked ? 'translate-x-4' : 'translate-x-0'
        }`}
      />
    </span>
  </button>
);

const LayerCard: React.FC<{ title: string; children: React.ReactNode }> = ({
  title,
  children,
}) => (
  <div className="rounded-2xl bg-white/5 border border-white/10 p-3 flex flex-col items-center gap-2">
    {children}
    <span className="text-[11px] text-slate-300">{title}</span>
  </div>
);

function hexWithAlpha(hex: string, alpha: number): string {
  const clean = hex.replace('#', '');
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}
