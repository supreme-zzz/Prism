import { useEffect, useState } from 'react';
import { CodeExplorer } from './components/CodeExplorer';
import {
  DEFAULT_SETTINGS,
  DeviceSimulator,
  type PrismUiSettings,
} from './components/DeviceSimulator';

const STORAGE_KEY = 'prism_phase1_ui_settings';

export default function App() {
  const [settings, setSettings] = useState<PrismUiSettings>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        return { ...DEFAULT_SETTINGS, ...JSON.parse(saved) };
      }
    } catch {
      // Ignore storage read errors
    }
    return DEFAULT_SETTINGS;
  });

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage write errors
    }
  }, [settings]);

  const [activeTab, setActiveTab] = useState<'workspace' | 'architecture'>('workspace');

  return (
    <div className="min-h-screen bg-[#07090F] text-slate-100 flex flex-col">
      {/* 3-Zone Top Bar */}
      <header className="border-b border-white/10 px-6 py-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between gap-8">
          <span className="text-lg font-bold tracking-tight text-white whitespace-nowrap shrink-0 font-display">
            Prism Studio
          </span>

          <nav className="flex items-center gap-6 text-sm font-medium text-slate-400">
            <button
              type="button"
              onClick={() => setActiveTab('workspace')}
              className={`whitespace-nowrap shrink-0 transition-colors cursor-pointer ${
                activeTab === 'workspace' ? 'text-white' : 'hover:text-slate-200'
              }`}
            >
              Phase 1 Workspace
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('architecture')}
              className={`whitespace-nowrap shrink-0 transition-colors cursor-pointer ${
                activeTab === 'architecture' ? 'text-white' : 'hover:text-slate-200'
              }`}
            >
              Pipeline Scope
            </button>
          </nav>

          <button
            type="button"
            onClick={() => setSettings(DEFAULT_SETTINGS)}
            className="px-4 py-2 text-xs font-medium rounded-lg bg-white/10 hover:bg-white/15 text-white transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            Reset Theme
          </button>
        </div>
      </header>

      <main className="flex-1 max-w-7xl w-full mx-auto px-6 py-8">
        {activeTab === 'workspace' ? (
          <div className="space-y-8">
            <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
              <div className="space-y-1.5 max-w-2xl">
                <h1 className="text-3xl font-semibold tracking-tight text-white text-balance">
                  Phase 1: Foundation, Settings & App Icon Discovery
                </h1>
                <p className="text-sm text-slate-400 leading-relaxed">
                  Interactive Compose preview alongside the repo-root Kotlin &amp; Gradle project.
                  Test live glass blur, accent color, AMOLED mode, and Pipeline Steps 1–3 icon
                  extraction.
                </p>
              </div>
              <div className="text-xs text-slate-400 flex items-center gap-2 shrink-0">
                <span>Kotlin + Jetpack Compose</span>
                <span aria-hidden="true">·</span>
                <span className="tabular-nums">minSdk 31 / targetSdk 34</span>
                <span aria-hidden="true">·</span>
                <span>On-Device</span>
              </div>
            </div>

            <div className="grid grid-cols-1 xl:grid-cols-[410px_1fr] gap-8 items-start">
              <DeviceSimulator settings={settings} onUpdateSettings={setSettings} />
              <CodeExplorer />
            </div>
          </div>
        ) : (
          <div className="max-w-4xl space-y-6">
            <div className="space-y-2">
              <h1 className="text-3xl font-semibold tracking-tight text-white">
                Phase 1 Architecture & Build Roadmap
              </h1>
              <p className="text-sm text-slate-400">
                Each pipeline stage lives in its own isolated, testable class under{' '}
                <code className="text-slate-200">com.prism.studio.pipeline</code>.
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <RoadmapCard
                phase="Phase 1 (Implemented)"
                detail="Gradle setup, QUERY_ALL_PACKAGES & REQUEST_INSTALL_PACKAGES gate, PackageManager launchable app discovery, Adaptive/Bitmap/Monochrome/Null Drawable extraction, DataStore UI Settings, 60fps lifecycle-paused glass backdrop, SharedTransitionLayout navigation, and Compose Icon Grid."
              />
              <RoadmapCard
                phase="Phase 2 (Next)"
                detail="theme.json configuration, ColorMatrix filtering, PorterDuffXfermode masking, RenderEffect + RenderNode lighting, 256x256 PNG rasterization, live studio sliders, and PRSM#A ShareCode."
              />
              <RoadmapCard
                phase="Phase 3"
                detail="appfilter.xml mapping, launcher AndroidManifest.xml declaration, template icon pack APK resource patching, and ZipOutputStream unsigned APK packaging."
              />
              <RoadmapCard
                phase="Phase 4–6"
                detail="apksig v1+v2+v3 signing with private KeyStore, PackageInstaller session install, installed pack detection & appfilter preview, GitHub catalog & updater, and extras."
              />
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

function RoadmapCard({ phase, detail }: { phase: string; detail: string }) {
  return (
    <div className="rounded-2xl border border-white/10 bg-[#0C101B] p-6 space-y-2">
      <h2 className="text-base font-semibold text-white">{phase}</h2>
      <p className="text-sm text-slate-400 leading-relaxed">{detail}</p>
    </div>
  );
}
