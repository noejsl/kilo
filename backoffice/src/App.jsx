import { useState } from 'react'
import Paquetes from './Paquetes'

// Pide el token y después los datos del usuario
async function iniciarSesion(correo, password) {
  const login = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ correo, password }),
  })
  if (login.status === 401) throw new Error('Correo o contraseña incorrectos')
  if (!login.ok) throw new Error('No hay respuesta del servidor. ¿Está encendido Spring?')
  const { token } = await login.json()

  const yo = await fetch('/api/auth/yo', { headers: { Authorization: `Bearer ${token}` } })
  if (!yo.ok) throw new Error('No se pudieron cargar tus datos')
  const usuario = await yo.json()

  if (usuario.rol !== 'ADMIN' && usuario.rol !== 'PERSONAL') {
    throw new Error('Esta cuenta solo puede usar la app móvil')
  }
  if (usuario.cargo === 'ENTRENADOR') {
    throw new Error('Los entrenadores no tienen acceso')
  }
  return { token, usuario }
}

export default function App() {
  const [sesion, setSesion] = useState(() => JSON.parse(sessionStorage.getItem('sesion')))
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    const datos = new FormData(evento.target)
    setError('')
    setCargando(true)
    try {
      const nueva = await iniciarSesion(datos.get('correo'), datos.get('password'))
      sessionStorage.setItem('sesion', JSON.stringify(nueva))
      setSesion(nueva)
    } catch (e) {
      setError(e.message)
    } finally {
      setCargando(false)
    }
  }

  function salir() {
    sessionStorage.removeItem('sesion')
    setSesion(null)
  }

  if (sesion) {
    const { nombre, rol, cargo } = sesion.usuario
    return (
      <main className="tarjeta panel">
        <h1>Hola, {nombre}</h1>
        <p>{rol === 'ADMIN' ? 'Backoffice de administrador' : `Backoffice de sucursal (${cargo})`}</p>
        <button onClick={salir}>Cerrar sesión</button>
        {rol === 'ADMIN' && <Paquetes token={sesion.token} />}
      </main>
    )
  }

  return (
    <main className="tarjeta">
      <h1>Backoffice</h1>
      <form onSubmit={enviar}>
        <label>
          Correo
          <input name="correo" type="email" required />
        </label>
        <label>
          Contraseña
          <input name="password" type="password" required />
        </label>
        {error && <p className="error">{error}</p>}
        <button disabled={cargando}>{cargando ? 'Entrando…' : 'Iniciar sesión'}</button>
      </form>
    </main>
  )
}