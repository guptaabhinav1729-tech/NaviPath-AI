import { describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { ToastProvider } from '../context/ToastContext';
import { AuthProvider } from '../context/AuthContext';
import { JourneyProvider } from '../context/JourneyContext';
import { AppRouter } from '../routes/AppRouter';
import { authService } from '../services';

function renderWithRoute(initialEntries = ['/']) {
  return render(
    <MemoryRouter initialEntries={initialEntries}>
      <ToastProvider>
        <AuthProvider>
          <JourneyProvider>
            <AppRouter />
          </JourneyProvider>
        </AuthProvider>
      </ToastProvider>
    </MemoryRouter>,
  );
}

describe('Landing page, journey preservation, and authentication guards', () => {
  it('renders all three required primary journey actions on the landing page', async () => {
    vi.spyOn(authService, 'checkHealth').mockResolvedValue({ status: 'UP' });
    vi.spyOn(authService, 'refresh').mockRejectedValue(new Error('No session'));

    renderWithRoute(['/']);

    expect(await screen.findByRole('heading', { name: /From Career Confusion to Career Execution/i })).toBeInTheDocument();
    expect(screen.getAllByRole('button', { name: /Discover My Career/i }).length).toBeGreaterThan(0);
    expect(screen.getAllByRole('button', { name: /Switch My Career/i }).length).toBeGreaterThan(0);
    expect(screen.getAllByRole('button', { name: /Advance My Career/i }).length).toBeGreaterThan(0);
    expect(screen.getByRole('heading', { name: /Human Mentorship Preview/i })).toBeInTheDocument();
  });

  it('preserves selected journey when navigating from Landing to Register', async () => {
    vi.spyOn(authService, 'checkHealth').mockResolvedValue({ status: 'UP' });
    vi.spyOn(authService, 'refresh').mockRejectedValue(new Error('No session'));

    renderWithRoute(['/']);
    const switchButtons = await screen.findAllByRole('button', { name: /Switch My Career/i });
    fireEvent.click(switchButtons[0]);

    expect(await screen.findByRole('heading', { name: /Create your NaviPath AI account/i })).toBeInTheDocument();
    const journeySelect = screen.getByLabelText(/Primary career journey/i);
    expect(journeySelect.value).toBe('SWITCH');
  });

  it('redirects unauthenticated access to protected routes back to login', async () => {
    vi.spyOn(authService, 'checkHealth').mockResolvedValue({ status: 'UP' });
    vi.spyOn(authService, 'refresh').mockRejectedValue(new Error('No session'));

    renderWithRoute(['/dashboard']);

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Sign in to NaviPath AI/i })).toBeInTheDocument();
    });
  });

  it('validates login fields on submit without premature page-load errors', async () => {
    vi.spyOn(authService, 'checkHealth').mockResolvedValue({ status: 'UP' });
    vi.spyOn(authService, 'refresh').mockRejectedValue(new Error('No session'));

    renderWithRoute(['/login']);
    const emailInput = await screen.findByLabelText(/Email address/i);
    expect(emailInput).toHaveAttribute('aria-invalid', 'false');

    fireEvent.click(screen.getByRole('button', { name: /^Sign in$/i }));
    expect(await screen.findByText(/Enter your email address\./i)).toBeInTheDocument();
    expect(emailInput).toHaveAttribute('aria-invalid', 'true');
  });
});
