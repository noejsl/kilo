// Llama a Spring: con "datos" hace POST; el método se puede cambiar (PUT, DELETE)
export async function api(ruta, token, datos, metodo = datos ? 'POST' : 'GET') {
  const respuesta = await fetch('/api' + ruta, {
    method: metodo,
    headers: {
      ...(datos && { 'Content-Type': 'application/json' }),
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: datos && JSON.stringify(datos),
  })
  if (respuesta.status === 401) throw new Error('Tu sesión venció. Cierra sesión y vuelve a entrar.')
  if (!respuesta.ok) {
    const problema = await respuesta.json().catch(() => ({}))
    throw new Error(problema.detail ?? `El servidor respondió ${respuesta.status}`)
  }
  return respuesta.status === 204 ? null : respuesta.json()
}