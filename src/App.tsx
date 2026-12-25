import { useEffect, useState } from 'react';
import {
  Archive,
  BookOpen,
  CheckCircle2,
  Download,
  FileArchive,
  FileCode2,
  FolderOpen,
  Layers,
  Palette,
  Terminal,
} from 'lucide-react';

interface DistFile {
  name: string;
  size: number;
}

interface DistManifest {
  zip: { name: string; size: number; url: string } | null;
  jars: DistFile[];
  sources: DistFile[];
  javadoc: DistFile[];
  examples: DistFile[];
  documentation: DistFile[];
}

type TabKey = 'artifacts' | 'docs' | 'verification';
type BucketKey = 'jars' | 'sources' | 'javadoc' | 'examples';

function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

const JDK_MATRIX = [
  {
    jdk: 'JDK 17 (Temurin 17.0.21.1+2)',
    bytecode: 'Java 17 (class v61)',
    build: 'BUILD SUCCESS (18 módulos)',
    tests: '2.415 executados • 0 falhas • 0 erros (54 headless/visual ignorados)',
  },
  {
    jdk: 'JDK 21 (Temurin 21.0.13.1+2-LTS)',
    bytecode: 'Java 17 (class v61)',
    build: 'BUILD SUCCESS (18 módulos)',
    tests: '2.316 executados • 0 falhas • 0 erros (+ PaletteBeanInfoVerificationTest)',
  },
  {
    jdk: 'JDK 26 (Temurin 26.0.2.1+1)',
    bytecode: 'Java 17 (class v61)',
    build: 'BUILD SUCCESS (18 módulos)',
    tests: '578 executados (core, plaf, flatlaf, action, autocomplete, beaninfo) • 0 falhas',
  },
];

const HIGHLIGHTS = [
  {
    icon: Layers,
    title: 'Maven Multimódulo + Wrapper',
    desc: '18 módulos compilando com maven.compiler.release=17, Enforcer [17,), swingx-all sombreado e ./mvnw pronto.',
  },
  {
    icon: Palette,
    title: 'FlatLaf Opcional (swingx-flatlaf)',
    desc: 'Suporte a FlatLightLaf, FlatDarkLaf, FlatIntelliJLaf e FlatDarculaLaf com troca de tema em tempo real.',
  },
  {
    icon: FolderOpen,
    title: 'NetBeans Palette & Eclipse IDE',
    desc: 'Manifesto Java-Bean corrigido, 16+ BeanInfos revisados/criados, ícones 16x16/32x32 e nb-configuration.xml portável.',
  },
  {
    icon: FileCode2,
    title: 'Calendário java.time + Demos',
    desc: 'LocalDate/LocalDateTime em JXDatePicker e JXMonthView + EnterpriseTableDemo, ChartOfAccountsTreeTableDemo e ModernShowcaseDemo.',
  },
];

export function App() {
  const [manifest, setManifest] = useState<DistManifest | null>(null);
  const [activeTab, setActiveTab] = useState<TabKey>('artifacts');
  const [activeBucket, setActiveBucket] = useState<BucketKey>('jars');
  const [selectedDoc, setSelectedDoc] = useState<string>('README-PT-BR.md');
  const [docContent, setDocContent] = useState<string>('Carregando documentação...');

  useEffect(() => {
    fetch('/api/dist-manifest')
      .then((res) => (res.ok ? res.json() : null))
      .then((data: DistManifest | null) => {
        if (data) setManifest(data);
      })
      .catch(() => setManifest(null));
  }, []);

  useEffect(() => {
    if (activeTab !== 'docs') return;
    setDocContent('Carregando documento...');
    fetch(`/api/doc/${encodeURIComponent(selectedDoc)}`)
      .then((res) => (res.ok ? res.text() : 'Documento não encontrado.'))
      .then((text) => setDocContent(text))
      .catch(() => setDocContent('Não foi possível ler o documento selecionado.'));
  }, [activeTab, selectedDoc]);

  const bucketFiles = manifest ? manifest[activeBucket] : [];

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl flex-col gap-6 px-6 py-8 md:flex-row md:items-center md:justify-between">
          <div>
            <div className="mb-2 flex items-center gap-2 text-xs font-semibold tracking-wider text-blue-700 uppercase">
              <span>Java Swing Library</span>
              <span className="text-slate-300">/</span>
              <span>v2.3-SNAPSHOT</span>
              <span className="text-slate-300">/</span>
              <span>JDK 17 • 21 • 26</span>
            </div>
            <h1 className="text-2xl font-bold tracking-tight text-slate-950 md:text-3xl">
              SwingX Modern — Central de Distribuição &amp; Documentação
            </h1>
            <p className="mt-2 max-w-2xl text-sm text-slate-600">
              Biblioteca Java Swing multimódulo modernizada para Apache NetBeans, Eclipse IDE,
              Windows, Linux e FlatLaf, preservando 100% de compatibilidade com{' '}
              <code className="rounded bg-slate-100 px-1.5 py-0.5 font-mono text-xs text-slate-800">
                org.jdesktop.swingx
              </code>
              .
            </p>
          </div>

          {manifest?.zip && (
            <a
              href={manifest.zip.url}
              download={manifest.zip.name}
              className="inline-flex shrink-0 items-center justify-center gap-2.5 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
            >
              <Archive className="h-4 w-4" />
              <span>Baixar Projeto Completo (.zip)</span>
              <span className="rounded bg-blue-500/80 px-1.5 py-0.5 font-mono text-xs">
                {formatBytes(manifest.zip.size)}
              </span>
            </a>
          )}
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-8 px-6 py-8">
        <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {HIGHLIGHTS.map((item) => {
            const Icon = item.icon;
            return (
              <div
                key={item.title}
                className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs"
              >
                <Icon className="mb-3 h-5 w-5 text-blue-600" />
                <h2 className="text-sm font-semibold text-slate-900">{item.title}</h2>
                <p className="mt-1.5 text-xs leading-relaxed text-slate-600">{item.desc}</p>
              </div>
            );
          })}
        </section>

        <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
          <div className="flex flex-wrap border-b border-slate-200 bg-slate-50/70 px-4">
            <button
              type="button"
              onClick={() => setActiveTab('artifacts')}
              className={`inline-flex items-center gap-2 border-b-2 px-4 py-3.5 text-sm font-medium transition ${
                activeTab === 'artifacts'
                  ? 'border-blue-600 text-blue-700'
                  : 'border-transparent text-slate-600 hover:text-slate-900'
              }`}
            >
              <FileArchive className="h-4 w-4" />
              <span>Artefatos (dist/)</span>
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('docs')}
              className={`inline-flex items-center gap-2 border-b-2 px-4 py-3.5 text-sm font-medium transition ${
                activeTab === 'docs'
                  ? 'border-blue-600 text-blue-700'
                  : 'border-transparent text-slate-600 hover:text-slate-900'
              }`}
            >
              <BookOpen className="h-4 w-4" />
              <span>Documentação ({manifest?.documentation.length ?? 12})</span>
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('verification')}
              className={`inline-flex items-center gap-2 border-b-2 px-4 py-3.5 text-sm font-medium transition ${
                activeTab === 'verification'
                  ? 'border-blue-600 text-blue-700'
                  : 'border-transparent text-slate-600 hover:text-slate-900'
              }`}
            >
              <CheckCircle2 className="h-4 w-4" />
              <span>Matriz JDK 17 / 21 / 26</span>
            </button>
          </div>

          {activeTab === 'artifacts' && (
            <div className="p-6">
              <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                <div className="flex flex-wrap gap-2">
                  {(
                    [
                      ['jars', `Biblioteca JARs (${manifest?.jars.length ?? 0})`],
                      ['sources', `Sources JARs (${manifest?.sources.length ?? 0})`],
                      ['javadoc', `Javadoc JARs (${manifest?.javadoc.length ?? 0})`],
                      ['examples', `Demos JARs (${manifest?.examples.length ?? 0})`],
                    ] as [BucketKey, string][]
                  ).map(([key, label]) => (
                    <button
                      key={key}
                      type="button"
                      onClick={() => setActiveBucket(key)}
                      className={`rounded-lg px-3.5 py-2 text-xs font-semibold transition ${
                        activeBucket === key
                          ? 'bg-slate-900 text-white'
                          : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
                      }`}
                    >
                      {label}
                    </button>
                  ))}
                </div>
                <span className="font-mono text-xs text-slate-500">
                  dist/{activeBucket}/
                </span>
              </div>

              <div className="divide-y divide-slate-100 rounded-lg border border-slate-200">
                {bucketFiles.length === 0 ? (
                  <div className="p-6 text-center text-sm text-slate-500">
                    Carregando artefatos gerados em dist/{activeBucket}/...
                  </div>
                ) : (
                  bucketFiles.map((file) => (
                    <div
                      key={file.name}
                      className="flex items-center justify-between gap-4 px-4 py-3 hover:bg-slate-50"
                    >
                      <div className="min-w-0">
                        <p className="truncate font-mono text-sm font-medium text-slate-900">
                          {file.name}
                        </p>
                        <p className="text-xs text-slate-500">{formatBytes(file.size)}</p>
                      </div>
                      <a
                        href={`/downloads/${activeBucket}/${encodeURIComponent(file.name)}`}
                        download={file.name}
                        className="inline-flex shrink-0 items-center gap-1.5 rounded-md border border-slate-200 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 transition hover:border-blue-300 hover:text-blue-700"
                      >
                        <Download className="h-3.5 w-3.5" />
                        <span>Baixar</span>
                      </a>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}

          {activeTab === 'docs' && (
            <div className="grid min-h-[460px] md:grid-cols-[240px_1fr]">
              <aside className="border-b border-slate-200 bg-slate-50/50 p-3 md:border-r md:border-b-0">
                <div className="space-y-1">
                  {(manifest?.documentation ?? []).map((doc) => (
                    <button
                      key={doc.name}
                      type="button"
                      onClick={() => setSelectedDoc(doc.name)}
                      className={`block w-full truncate rounded-md px-3 py-2 text-left font-mono text-xs transition ${
                        selectedDoc === doc.name
                          ? 'bg-blue-50 font-semibold text-blue-700'
                          : 'text-slate-700 hover:bg-slate-100'
                      }`}
                    >
                      {doc.name}
                    </button>
                  ))}
                </div>
              </aside>
              <div className="overflow-x-auto p-6">
                <div className="mb-3 flex items-center justify-between border-b border-slate-100 pb-3">
                  <span className="font-mono text-sm font-semibold text-slate-900">
                    {selectedDoc}
                  </span>
                  <a
                    href={`/downloads/documentation/${encodeURIComponent(selectedDoc)}`}
                    download={selectedDoc}
                    className="inline-flex items-center gap-1.5 text-xs font-medium text-blue-600 hover:text-blue-800"
                  >
                    <Download className="h-3.5 w-3.5" />
                    <span>Baixar arquivo</span>
                  </a>
                </div>
                <pre className="whitespace-pre-wrap font-mono text-xs leading-relaxed text-slate-700">
                  {docContent}
                </pre>
              </div>
            </div>
          )}

          {activeTab === 'verification' && (
            <div className="space-y-6 p-6">
              <div className="overflow-x-auto rounded-lg border border-slate-200">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 text-xs font-semibold text-slate-600 uppercase">
                    <tr>
                      <th className="px-4 py-3">JDK Testado</th>
                      <th className="px-4 py-3">Bytecode</th>
                      <th className="px-4 py-3">Compilação</th>
                      <th className="px-4 py-3">Testes JUnit 5 (-Pheadless)</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-xs">
                    {JDK_MATRIX.map((row) => (
                      <tr key={row.jdk} className="hover:bg-slate-50">
                        <td className="px-4 py-3 font-mono font-medium text-slate-900">
                          {row.jdk}
                        </td>
                        <td className="px-4 py-3 font-mono text-slate-700">{row.bytecode}</td>
                        <td className="px-4 py-3 font-medium text-emerald-700">{row.build}</td>
                        <td className="px-4 py-3 text-slate-700">{row.tests}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="rounded-lg border border-slate-200 bg-slate-950 p-4 text-slate-100">
                <div className="mb-2 flex items-center gap-2 text-xs font-semibold text-slate-400">
                  <Terminal className="h-4 w-4" />
                  <span>Comandos rápidos de build local (Windows &amp; Linux)</span>
                </div>
                <pre className="overflow-x-auto font-mono text-xs leading-relaxed text-emerald-300">
{`# Linux / macOS
./scripts/build-linux.sh

# Windows
scripts\\build-windows.bat

# Maven Wrapper direto (JDK 17, 21 ou 26)
./mvnw clean package`}
                </pre>
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

export default App;
