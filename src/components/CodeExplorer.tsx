import React, { useMemo, useState } from 'react';
import { Check, Copy, FileCode2, FolderTree } from 'lucide-react';

const rawProjectFiles = import.meta.glob(
  [
    '/settings.gradle.kts',
    '/build.gradle.kts',
    '/README.md',
    '/SETUP.md',
    '/.gitignore',
    '/.github/workflows/*.yml',
    '/gradle/libs.versions.toml',
    '/app/**/*.{kt,kts,xml,pro}',
  ],
  {
    query: '?raw',
    import: 'default',
    eager: true,
  },
) as Record<string, string>;

interface ProjectFile {
  path: string;
  shortName: string;
  group: string;
  content: string;
}

function groupForPath(path: string): string {
  if (path.includes('/pipeline/')) return 'Pipeline (Steps 1–3)';
  if (path.includes('/ui/')) return 'Compose UI & Theme';
  if (path.includes('/data/') || path.endsWith('MainActivity.kt') || path.endsWith('PrismApp.kt')) {
    return 'App & State';
  }
  return 'Gradle, Manifest & Docs';
}

export const CodeExplorer: React.FC = () => {
  const files = useMemo<ProjectFile[]>(() => {
    return Object.entries(rawProjectFiles)
      .map(([fullPath, content]) => {
        const cleanPath = fullPath.replace(/^\//, '');
        const parts = cleanPath.split('/');
        return {
          path: cleanPath,
          shortName: parts[parts.length - 1],
          group: groupForPath(cleanPath),
          content,
        };
      })
      .sort((a, b) => a.path.localeCompare(b.path));
  }, []);

  const [selectedPath, setSelectedPath] = useState<string>(() => {
    const step1 = files.find((f) => f.shortName === 'PermissionGate.kt');
    return step1?.path ?? files[0]?.path ?? '';
  });
  const [copied, setCopied] = useState(false);

  const activeFile = files.find((f) => f.path === selectedPath) ?? files[0];

  const groupedFiles = useMemo(() => {
    const groups = new Map<string, ProjectFile[]>();
    const order = [
      'Pipeline (Steps 1–3)',
      'Compose UI & Theme',
      'App & State',
      'Gradle, Manifest & Docs',
    ];
    order.forEach((g) => groups.set(g, []));
    files.forEach((file) => {
      const list = groups.get(file.group) ?? [];
      list.push(file);
      groups.set(file.group, list);
    });
    return Array.from(groups.entries()).filter(([, list]) => list.length > 0);
  }, [files]);

  const handleCopy = async () => {
    if (!activeFile) return;
    await navigator.clipboard.writeText(activeFile.content);
    setCopied(true);
    window.setTimeout(() => setCopied(false), 1600);
  };

  return (
    <div className="rounded-2xl border border-white/10 bg-[#0C101B] overflow-hidden flex flex-col h-[760px]">
      <div className="flex items-center justify-between px-5 py-3.5 border-b border-white/10 bg-white/[0.02]">
        <div className="flex items-center gap-2.5 min-w-0">
          <FolderTree className="w-4 h-4 text-sky-300 shrink-0" />
          <span className="text-sm font-medium text-white truncate">
            {activeFile ? activeFile.path : 'Phase 1 Source'}
          </span>
        </div>
        <button
          type="button"
          onClick={handleCopy}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-medium bg-white/8 hover:bg-white/14 text-slate-200 transition-colors cursor-pointer shrink-0 whitespace-nowrap"
        >
          {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
          {copied ? 'Copied' : 'Copy file'}
        </button>
      </div>

      <div className="flex-1 min-h-0 grid grid-cols-1 md:grid-cols-[240px_1fr]">
        {/* File Tree */}
        <aside className="border-b md:border-b-0 md:border-r border-white/10 overflow-y-auto p-3 space-y-4 bg-black/20">
          {groupedFiles.map(([groupName, groupList]) => (
            <div key={groupName} className="space-y-1">
              <div className="px-2 py-1 text-[11px] font-medium text-slate-400">
                {groupName}
              </div>
              {groupList.map((file) => {
                const isActive = file.path === activeFile?.path;
                return (
                  <button
                    key={file.path}
                    type="button"
                    onClick={() => setSelectedPath(file.path)}
                    title={file.path}
                    className={`w-full flex items-center gap-2 px-2.5 py-1.5 rounded-lg text-left text-xs transition-colors cursor-pointer ${
                      isActive
                        ? 'bg-sky-400/15 text-sky-200'
                        : 'text-slate-300 hover:bg-white/5 hover:text-white'
                    }`}
                  >
                    <FileCode2 className="w-3.5 h-3.5 shrink-0 opacity-75" />
                    <span className="truncate">{file.shortName}</span>
                  </button>
                );
              })}
            </div>
          ))}
        </aside>

        {/* Source Viewer */}
        <div className="overflow-auto p-5 bg-[#080B13]">
          <pre className="text-xs leading-6 text-slate-200 font-mono whitespace-pre">
            <code>{activeFile?.content ?? ''}</code>
          </pre>
        </div>
      </div>
    </div>
  );
};
