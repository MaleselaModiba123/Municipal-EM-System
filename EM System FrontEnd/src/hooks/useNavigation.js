import { useCallback, useEffect, useState } from 'react'

const currentPath = () => window.location.pathname + window.location.search

export default function useNavigation() {
  const [path, setPath] = useState(currentPath)
  const navigate = useCallback((destination, replace = false) => {
    if (currentPath() !== destination) {
      window.history[replace ? 'replaceState' : 'pushState']({}, '', destination)
    }
    setPath(destination)
    window.scrollTo(0, 0)
  }, [])

  useEffect(() => {
    const handlePopState = () => setPath(currentPath())
    window.addEventListener('popstate', handlePopState)
    return () => window.removeEventListener('popstate', handlePopState)
  }, [])

  return { path, navigate }
}
