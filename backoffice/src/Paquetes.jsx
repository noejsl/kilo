import { useEffect, useState } from 'react'
import { api } from './api'

export default function Paquetes({ token }) {
  const [sucursales, setSucursales] = useState([])
  const [idSucursal, setIdSucursal] = useState('')
  const [catalogo, setCatalogo] = useState([])
  const [ofertas, setOfertas] = useState([])
  const [version, setVersion] = useState(0) // al cambiar, se recargan las listas
  const [mensaje, setMensaje] = useState('')
  const [editando, setEditando] = useState(null) // paquete base que se está editando

  useEffect(() => {
    api('/sucursales')
      .then((lista) => {
        setSucursales(lista)
        setIdSucursal(lista[0]?.idSucursal ?? '')
      })
      .catch((e) => setMensaje(e.message))
  }, [])

  useEffect(() => {
    api('/paquetes/catalogo', token).then(setCatalogo).catch((e) => setMensaje(e.message))
  }, [token, version])

  useEffect(() => {
    if (!idSucursal) return
    api(`/paquetes?idSucursal=${idSucursal}`).then(setOfertas).catch((e) => setMensaje(e.message))
  }, [idSucursal, version])

  async function ejecutar(accion) {
    setMensaje('')
    try {
      await accion()
      setVersion((v) => v + 1)
      setMensaje('Guardado')
      return true
    } catch (e) {
      setMensaje(e.message)
      return false
    }
  }

  async function guardar(evento, enviar) {
    evento.preventDefault()
    const formulario = evento.target
    if (await ejecutar(() => enviar(new FormData(formulario)))) {
      formulario.reset()
      setEditando(null)
    }
  }

  function borrar(pregunta, ruta) {
    if (window.confirm(pregunta)) ejecutar(() => api(ruta, token, undefined, 'DELETE'))
  }

  const cambiarPrecio = (d, id) =>
    api(`/paquetes/sucursales/${id}`, token, {
      precio: Number(d.get('precio')),
      precioEstudiante: d.get('precioEstudiante') ? Number(d.get('precioEstudiante')) : null,
    }, 'PUT')

  const guardarPaquete = (d) =>
    api(editando ? `/paquetes/${editando.idPaquete}` : '/paquetes', token, {
      nombre: d.get('nombre'),
      duracion: d.get('duracion'),
      maxIntegrantes: Number(d.get('maxIntegrantes')),
      incluyeEntrenador: d.get('incluyeEntrenador') === 'on',
      beneficios: d.get('beneficios'),
    }, editando ? 'PUT' : 'POST')

  const ponerPrecio = (d) =>
    api(`/paquetes/${d.get('idPaquete')}/sucursales`, token, {
      idSucursal: Number(idSucursal),
      precio: Number(d.get('precio')),
      precioEstudiante: d.get('precioEstudiante') ? Number(d.get('precioEstudiante')) : null,
    })

  return (
    <section>
      {mensaje && (
        <p role="alert" className={mensaje === 'Guardado' ? 'aviso' : 'aviso fallo'} onClick={() => setMensaje('')}>
          {mensaje}
        </p>
      )}

      <h2>{editando ? `Editar ${editando.nombre}` : 'Nuevo paquete'}</h2>
      <form key={editando?.idPaquete ?? 'nuevo'} onSubmit={(e) => guardar(e, guardarPaquete)}>
        <input name="nombre" placeholder="Nombre" defaultValue={editando?.nombre} required />
        <select name="duracion" defaultValue={editando?.duracion ?? 'MENSUAL'}>
          <option value="DIARIO">Un día</option>
          <option value="SEMANAL">Semanal</option>
          <option value="MENSUAL">Mensual</option>
          <option value="TRIMESTRAL">Trimestral</option>
          <option value="ANUAL">Anual</option>
        </select>
        <label>Máximo de integrantes<input name="maxIntegrantes" type="number" min="1" defaultValue={editando?.maxIntegrantes ?? 1} required /></label>
        <label className="casilla"><input name="incluyeEntrenador" type="checkbox" defaultChecked={editando?.incluyeEntrenador} /> Incluye entrenador</label>
        <input name="beneficios" placeholder="Beneficios" defaultValue={editando?.beneficios ?? ''} />
        <button>{editando ? 'Guardar cambios' : 'Crear paquete'}</button>
        {editando && <button type="button" onClick={() => setEditando(null)}>Cancelar</button>}
      </form>

      <h2>Paquetes base</h2>
      <table>
        <thead><tr><th>Nombre</th><th>Duración</th><th>Personas</th><th></th></tr></thead>
        <tbody>
          {catalogo.map((p) => (
            <tr key={p.idPaquete}>
              <td>{p.nombre}</td><td>{p.duracion}</td><td>{p.maxIntegrantes}</td>
              <td>
                <button onClick={() => setEditando(p)}>Editar</button>{' '}
                <button className="peligro" onClick={() => borrar(`¿Eliminar ${p.nombre} de todas las sucursales?`, `/paquetes/${p.idPaquete}`)}>Eliminar</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <h2>Precios por sucursal</h2>
      <select value={idSucursal} onChange={(e) => setIdSucursal(e.target.value)}>
        {sucursales.map((s) => <option key={s.idSucursal} value={s.idSucursal}>{s.nombre}</option>)}
      </select>
      <form onSubmit={(e) => guardar(e, ponerPrecio)}>
        <select name="idPaquete" required>
          {catalogo.map((p) => <option key={p.idPaquete} value={p.idPaquete}>{p.nombre} ({p.duracion})</option>)}
        </select>
        <input name="precio" type="number" min="1" step="0.01" placeholder="Precio" required />
        <input name="precioEstudiante" type="number" min="1" step="0.01" placeholder="Precio estudiante (opcional)" />
        <button>Ofrecer en esta sucursal</button>
      </form>

      <table>
        <thead><tr><th>Paquete</th><th>Precio</th><th>Estudiante</th><th></th></tr></thead>
        <tbody>
          {ofertas.map((o) => {
            const id = o.idPaqueteSucursal
            const form = `oferta-${id}`
            return (
              <tr key={`${id}-${o.precio}-${o.precioEstudiante}`}>
                <td>{o.nombre} ({o.duracion})</td>
                <td><input form={form} name="precio" type="number" min="1" step="0.01" defaultValue={o.precio} required /></td>
                <td><input form={form} name="precioEstudiante" type="number" min="1" step="0.01" defaultValue={o.precioEstudiante ?? ''} /></td>
                <td>
                  <form id={form} className="fila" onSubmit={(e) => { e.preventDefault(); const d = new FormData(e.target); ejecutar(() => cambiarPrecio(d, id)) }}>
                    <button>Guardar</button>
                    <button type="button" className="peligro" onClick={() => borrar(`¿Quitar ${o.nombre} de esta sucursal?`, `/paquetes/sucursales/${id}`)}>Quitar</button>
                  </form>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </section>
  )
}