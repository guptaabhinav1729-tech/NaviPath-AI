import { lazy, Suspense } from 'react';
import { Route, Routes } from 'react-router-dom';
import { ROUTES } from '../constants/routes';
import { PublicLayout } from '../components/layout/PublicLayout';
import { AppLayout } from '../components/layout/AppLayout';
import { ProtectedRoute } from '../components/auth/ProtectedRoute';
import { LoadingState } from '../components/ui';
import { LandingPage } from '../pages/LandingPage';
import { LoginPage } from '../pages/LoginPage';
import { RegisterPage } from '../pages/RegisterPage';
import { MentorshipPage } from '../pages/MentorshipPage';
import { NotFoundPage } from '../pages/NotFoundPage';

const DashboardPage = lazy(() =>
  import('../pages/DashboardPage').then((m) => ({ default: m.DashboardPage })),
);
const OnboardingPage = lazy(() =>
  import('../pages/OnboardingPage').then((m) => ({ default: m.OnboardingPage })),
);
const AssessmentPage = lazy(() =>
  import('../pages/AssessmentPage').then((m) => ({ default: m.AssessmentPage })),
);
const DiscoveryPage = lazy(() =>
  import('../pages/DiscoveryPage').then((m) => ({ default: m.DiscoveryPage })),
);
const TransitionPage = lazy(() =>
  import('../pages/TransitionPage').then((m) => ({ default: m.TransitionPage })),
);
const LearningHubPage = lazy(() =>
  import('../pages/LearningHubPage').then((m) => ({ default: m.LearningHubPage })),
);
const RoadmapPage = lazy(() =>
  import('../pages/RoadmapPage').then((m) => ({ default: m.RoadmapPage })),
);
const PassportPage = lazy(() =>
  import('../pages/PassportPage').then((m) => ({ default: m.PassportPage })),
);

function ProtectedAppView({ children }) {
  return (
    <ProtectedRoute>
      <AppLayout>
        <Suspense fallback={<LoadingState label="Loading workspace view..." />}>{children}</Suspense>
      </AppLayout>
    </ProtectedRoute>
  );
}

export function AppRouter() {
  return (
    <Routes>
      {/* Public routes */}
      <Route
        path={ROUTES.HOME}
        element={
          <PublicLayout>
            <LandingPage />
          </PublicLayout>
        }
      />
      <Route
        path={ROUTES.LOGIN}
        element={
          <PublicLayout>
            <LoginPage />
          </PublicLayout>
        }
      />
      <Route
        path={ROUTES.REGISTER}
        element={
          <PublicLayout>
            <RegisterPage />
          </PublicLayout>
        }
      />
      <Route
        path={ROUTES.MENTORSHIP}
        element={
          <PublicLayout>
            <MentorshipPage />
          </PublicLayout>
        }
      />

      {/* Protected workspace routes */}
      <Route path={ROUTES.DASHBOARD} element={<ProtectedAppView><DashboardPage /></ProtectedAppView>} />
      <Route path={ROUTES.ONBOARDING} element={<ProtectedAppView><OnboardingPage /></ProtectedAppView>} />
      <Route path={ROUTES.ASSESSMENT} element={<ProtectedAppView><AssessmentPage /></ProtectedAppView>} />
      <Route path={ROUTES.DISCOVERY} element={<ProtectedAppView><DiscoveryPage /></ProtectedAppView>} />
      <Route path={ROUTES.TRANSITION} element={<ProtectedAppView><TransitionPage /></ProtectedAppView>} />
      <Route path={ROUTES.LEARNING_HUB} element={<ProtectedAppView><LearningHubPage /></ProtectedAppView>} />
      <Route path={ROUTES.ROADMAP} element={<ProtectedAppView><RoadmapPage /></ProtectedAppView>} />
      <Route path={ROUTES.PASSPORT} element={<ProtectedAppView><PassportPage /></ProtectedAppView>} />

      <Route
        path="*"
        element={
          <PublicLayout>
            <NotFoundPage />
          </PublicLayout>
        }
      />
    </Routes>
  );
}
