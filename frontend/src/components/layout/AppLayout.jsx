import { Navbar } from './Navbar';
import { Footer } from './Footer';
import { useAuth } from '../../hooks/useAuth';
import { FixtureModeBanner } from '../ui';

export function AppLayout({ children }) {
  const { isFixtureMode } = useAuth();

  return (
    <div className="flex min-h-dvh flex-col bg-slate-50">
      <Navbar />
      <main id="main-content" tabIndex={-1} className="mx-auto w-full max-w-7xl flex-1 px-4 py-6 outline-none sm:px-6 sm:py-8">
        {isFixtureMode ? (
          <div className="mb-6">
            <FixtureModeBanner />
          </div>
        ) : null}
        {children}
      </main>
      <Footer />
    </div>
  );
}
