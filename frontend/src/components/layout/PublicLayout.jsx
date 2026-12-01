import { Navbar } from './Navbar';
import { Footer } from './Footer';

export function PublicLayout({ children }) {
  return (
    <div className="flex min-h-dvh flex-col bg-slate-50">
      <Navbar />
      <main id="main-content" tabIndex={-1} className="flex-1 outline-none">
        {children}
      </main>
      <Footer />
    </div>
  );
}
