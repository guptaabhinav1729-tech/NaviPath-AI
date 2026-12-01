import { useEffect, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import { Compass, FlaskConical, LogOut, Menu, Server, ServerOff, X } from 'lucide-react';
import { ROUTES } from '../../constants/routes';
import { useAuth } from '../../hooks/useAuth';
import { Badge, Button } from '../ui';

const PUBLIC_NAV_ITEMS = [
  { to: ROUTES.HOME, label: 'Home' },
  { to: ROUTES.MENTORSHIP, label: 'Mentorship' },
];

const APP_NAV_ITEMS = [
  { to: ROUTES.DASHBOARD, label: 'Dashboard' },
  { to: ROUTES.ONBOARDING, label: 'Onboarding' },
  { to: ROUTES.ASSESSMENT, label: 'RIASEC' },
  { to: ROUTES.DISCOVERY, label: 'Discovery' },
  { to: ROUTES.TRANSITION, label: 'Transition' },
  { to: ROUTES.LEARNING_HUB, label: 'Learning Hub' },
  { to: ROUTES.ROADMAP, label: 'Roadmap' },
  { to: ROUTES.PASSPORT, label: 'Passport' },
  { to: ROUTES.MENTORSHIP, label: 'Mentorship' },
];

export function Navbar() {
  const { isAuthenticated, isFixtureMode, backendStatus, user, logout } = useAuth();
  const [openMenuPath, setOpenMenuPath] = useState(null);
  const location = useLocation();
  const navigate = useNavigate();

  const mobileMenuOpen = openMenuPath === location.pathname;

  useEffect(() => {
    if (!mobileMenuOpen) return undefined;
    const onKeyDown = (event) => {
      if (event.key === 'Escape') {
        setOpenMenuPath(null);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [mobileMenuOpen]);

  const navItems = isAuthenticated ? APP_NAV_ITEMS : PUBLIC_NAV_ITEMS;

  const handleLogout = async () => {
    navigate(ROUTES.HOME, { replace: true });
    await logout();
  };

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200 bg-white/95 backdrop-blur-sm">
      <a href="#main-content" className="skip-link visually-hidden">
        Skip to main content
      </a>

      <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-2 px-4 py-2.5 sm:px-6 lg:flex-nowrap">
        <Link
          to={isAuthenticated ? ROUTES.DASHBOARD : ROUTES.HOME}
          className="inline-flex shrink-0 items-center gap-2 rounded-lg py-1 pr-2 font-bold text-slate-950 no-underline"
        >
          <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-slate-900 text-sky-400">
            <Compass className="h-5 w-5" aria-hidden="true" />
          </span>
          <span className="text-base tracking-tight sm:text-lg">NaviPath AI</span>
        </Link>

        <div className="flex shrink-0 items-center gap-1.5 sm:gap-2 lg:order-3">
          {isFixtureMode ? (
            <Badge tone="amber" icon={FlaskConical} className="hidden sm:inline-flex">
              Fixture Preview
            </Badge>
          ) : backendStatus === 'up' ? (
            <Badge tone="teal" icon={Server} className="hidden sm:inline-flex">
              API Online
            </Badge>
          ) : (
            <Badge tone="slate" icon={ServerOff} className="hidden sm:inline-flex">
              API Offline
            </Badge>
          )}

          {isAuthenticated ? (
            <div className="hidden items-center gap-2 sm:flex">
              <span className="max-w-36 truncate text-xs font-medium text-slate-600">
                {user?.fullName || user?.email}
              </span>
              <Button variant="outline" size="sm" icon={LogOut} onClick={handleLogout}>
                Sign out
              </Button>
            </div>
          ) : (
            <div className="hidden items-center gap-2 sm:flex">
              <Link
                to={ROUTES.LOGIN}
                className="inline-flex min-h-10 items-center rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm font-semibold text-slate-900 hover:bg-slate-50"
              >
                Log in
              </Link>
              <Link
                to={ROUTES.REGISTER}
                className="inline-flex min-h-10 items-center rounded-xl bg-sky-700 px-3.5 py-2 text-sm font-semibold text-white hover:bg-sky-800"
              >
                Get started
              </Link>
            </div>
          )}

          <button
            type="button"
            onClick={() =>
              setOpenMenuPath((prev) => (prev === location.pathname ? null : location.pathname))
            }
            aria-expanded={mobileMenuOpen}
            aria-controls="primary-navigation-list"
            className="inline-flex min-h-11 min-w-11 items-center justify-center gap-1.5 rounded-xl border border-slate-300 bg-white px-3 text-sm font-semibold text-slate-900 hover:bg-slate-50 lg:hidden"
          >
            {mobileMenuOpen ? (
              <X className="h-5 w-5" aria-hidden="true" />
            ) : (
              <Menu className="h-5 w-5" aria-hidden="true" />
            )}
            <span>Menu</span>
          </button>
        </div>

        {/* Single semantic navigation landmark across mobile & desktop (modern-web-guidance: navbar) */}
        <nav
          aria-label="Primary"
          className={`${
            mobileMenuOpen ? 'block' : 'hidden'
          } w-full border-t border-slate-200 pt-3 lg:order-2 lg:block lg:w-auto lg:border-t-0 lg:pt-0`}
        >
          <ul
            id="primary-navigation-list"
            className="flex flex-col gap-1 lg:flex-row lg:items-center lg:gap-0.5 xl:gap-1"
          >
            {navItems.map((item) => (
              <li key={item.to}>
                <NavLink
                  to={item.to}
                  end={item.to === ROUTES.HOME}
                  className={({ isActive }) =>
                    `block whitespace-nowrap rounded-lg px-3 py-2 text-sm transition-colors lg:px-2 lg:py-1.5 lg:text-xs xl:px-3 xl:py-2 xl:text-sm ${
                      isActive
                        ? 'border-l-4 border-sky-700 bg-sky-50 font-bold text-sky-900 lg:border-b-2 lg:border-l-0'
                        : 'font-medium text-slate-700 hover:bg-slate-100 hover:text-slate-950'
                    }`
                  }
                >
                  {item.label}
                </NavLink>
              </li>
            ))}

            <li className="mt-2 flex flex-wrap items-center gap-2 border-t border-slate-200 pt-3 sm:hidden">
              {isAuthenticated ? (
                <Button variant="outline" size="sm" icon={LogOut} onClick={handleLogout} className="w-full">
                  Sign out
                </Button>
              ) : (
                <>
                  <Link
                    to={ROUTES.LOGIN}
                    className="inline-flex min-h-11 flex-1 items-center justify-center rounded-xl border border-slate-300 bg-white px-4 text-sm font-semibold text-slate-900"
                  >
                    Log in
                  </Link>
                  <Link
                    to={ROUTES.REGISTER}
                    className="inline-flex min-h-11 flex-1 items-center justify-center rounded-xl bg-sky-700 px-4 text-sm font-semibold text-white"
                  >
                    Get started
                  </Link>
                </>
              )}
            </li>
          </ul>
        </nav>
      </div>
    </header>
  );
}
