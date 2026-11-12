import { useCallback, useEffect, useState } from 'react'
import { request } from '../services/api.js'
export default function useResource(path, { keepPreviousData = false } = {}) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [version, setVersion] = useState(0)
  const refresh = useCallback(() => setVersion((value) => value + 1), [])
  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    if (!keepPreviousData) setData(null)
    request(path)
      .then((result) => {
        if (active) setData(result)
      })
      .catch((err) => {
        if (active) {
          setError(err.message)
          setData(null)
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [path, version, keepPreviousData])
  return { data, error, loading, refresh }
}
