import { useEffect, useState } from 'react'

const fmt = (t) => (t ? new Date(t).toLocaleString() : '-')

export default function App() {
  const [services, setServices] = useState([])
  const [incidents, setIncidents] = useState([])
  const [name, setName] = useState('')
  const [url, setUrl] = useState('')
  const [error, setError] = useState('')
  const [formError, setFormError] = useState('')

  const load = async () => {
    try {
      const [s, i] = await Promise.all([
        fetch('/api/services').then((r) => r.json()),
        fetch('/api/incidents').then((r) => r.json()),
      ])
      setServices(s)
      setIncidents(i)
      setError('')
    } catch (e) {
      setError('Cannot reach the PulseOps backend')
    }
  }

  useEffect(() => {
    load()
    const t = setInterval(load, 5000)
    return () => clearInterval(t)
  }, [])

  const add = async (e) => {
    e.preventDefault()
    if (!name.trim() || !url.trim()) { setFormError('Enter both a service name and a URL'); return }
    await fetch('/api/services', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name: name.trim(), url: /^https?:\/\//i.test(url.trim()) ? url.trim() : 'http://' + url.trim() }),
    })
    setName('')
    setUrl(''); setFormError('')
    load()
  }

  const remove = async (id) => {
    await fetch('/api/services/' + id, { method: 'DELETE' })
    load()
  }

  const up = services.filter((s) => s.status === 'UP').length
  const down = services.filter((s) => s.status === 'DOWN').length
  const open = incidents.filter((i) => i.status === 'OPEN').length

  return (
    <div className="page">
      <h1>PulseOps</h1>
      <p className="sub">Cloud-Native API Monitoring and Incident Management (v2)</p>
      {error && <div className="error">{error}</div>}

      <div className="cards">
        <div className="card"><span>Services</span><b>{services.length}</b></div>
        <div className="card ok"><span>Healthy</span><b>{up}</b></div>
        <div className="card bad"><span>Down</span><b>{down}</b></div>
        <div className="card warn"><span>Open incidents</span><b>{open}</b></div>
      </div>

      <h2>Services</h2>
      <form onSubmit={add} className="form">
        <input placeholder="Service name" value={name} onChange={(e) => setName(e.target.value)} />
        <input placeholder="Health URL (http://...)" value={url} onChange={(e) => setUrl(e.target.value)} />
        <button type="submit">Add service</button>
        {formError && <div className="error inline">{formError}</div>}
      </form>
      <table>
        <thead>
          <tr><th>Name</th><th>URL</th><th>Status</th><th>Response</th><th>Last check</th><th></th></tr>
        </thead>
        <tbody>
          {services.map((s) => (
            <tr key={s.id}>
              <td>{s.name}</td>
              <td>{s.url}</td>
              <td><span className={'badge ' + s.status}>{s.status}</span></td>
              <td>{s.responseTimeMs != null ? s.responseTimeMs + ' ms' : '-'}</td>
              <td>{fmt(s.lastCheckedAt)}</td>
              <td><button className="link" onClick={() => remove(s.id)}>Remove</button></td>
            </tr>
          ))}
        </tbody>
      </table>

      <h2>Incident history</h2>
      <table>
        <thead>
          <tr><th>Service</th><th>Message</th><th>Status</th><th>Opened</th><th>Resolved</th></tr>
        </thead>
        <tbody>
          {incidents.map((i) => (
            <tr key={i.id}>
              <td>{i.serviceName}</td>
              <td>{i.message}</td>
              <td><span className={'badge ' + i.status}>{i.status}</span></td>
              <td>{fmt(i.openedAt)}</td>
              <td>{fmt(i.resolvedAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
