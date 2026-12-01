import { useContext } from 'react';
import { JourneyContext } from '../context/contexts';

export function useJourney() {
  const ctx = useContext(JourneyContext);
  if (!ctx) {
    throw new Error('useJourney must be used inside JourneyProvider');
  }
  return ctx;
}
