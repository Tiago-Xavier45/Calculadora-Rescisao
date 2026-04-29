const BASE_URL = import.meta.env.VITE_API_URL + 'rescisao'

/**
 * @param {Object} payload - Dados do formulário
 * @returns {Promise<Object>} - Resposta do backend
 */
export async function calcularRescisao(payload) {
  const response = await fetch(`${BASE_URL}/calcular`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })

  if (!response.ok) {
    const err = await response.json().catch(() => ({}))
    throw new Error(JSON.stringify(err) || `Erro ${response.status}`)
  }

  return response.json()
}
