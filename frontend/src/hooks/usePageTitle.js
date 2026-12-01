import { useEffect } from 'react';
import { buildPageTitle } from '../utils/accessibility';

export function usePageTitle(pageTitle) {
  useEffect(() => {
    document.title = buildPageTitle(pageTitle);
  }, [pageTitle]);
}
