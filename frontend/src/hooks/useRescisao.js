import { useState } from 'react'
import { calcularRescisao } from '../services/rescisaoService'

export function useRescisao() {
  const [resultado, setResultado] = useState(null)
  const [loading, setLoading]     = useState(false)
  const [error, setError]         = useState(null)

  async function calcular(formData) {
    setLoading(true)
    setError(null)
    try {
      const data = await calcularRescisao(formData)
      setResultado(data)
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  return { resultado, loading, error, calcular }
}
