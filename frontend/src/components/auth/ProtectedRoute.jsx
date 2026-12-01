import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { ROUTES } from '../../constants/routes';
import { LoadingState } from '../ui';

export function ProtectedRoute({ children }) {
  const { isAuthenticated, isBootstrapping, selectedJourney } = useAuth();
  const location = useLocation();

  if (isBootstrapping) {
    return (
      <div className="mx-auto max-w-4xl px-4 py-12">
        <LoadingState label="Restoring your NaviPath session..." />
      </div>
    );
  }

  if (!isAuthenticated) {
    const params = new URLSearchParams(location.search);
    const journeyParam = params.get('journey') || selectedJourney;
    const targetQuery = journeyParam ? `?journey=${encodeURIComponent(journeyParam)}` : '';
    return (
      <Navigate
        to={`${ROUTES.LOGIN}${targetQuery}`}
        replace
        state={{ from: `${location.pathname}${location.search}` }}
      />
    );
  }

  return children;
}
