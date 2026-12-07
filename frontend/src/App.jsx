import { useEffect, useMemo, useState } from 'react'
import { Activity, Bot, CarFront, CircleGauge, Clock3, MapPin, Play, RefreshCw, Siren, Upload, Zap } from 'lucide-react'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import api from './api'

const directions = ['NORTH','SOUTH','EAST','WEST']
const initial = { NORTH: 24, SOUTH: 18, EAST: 14, WEST: 9 }
const label = d => d[0] + d.slice(1).toLowerCase()
function App() {
  const [intersections,setIntersections] = useState([])
  const [selected,setSelected] = useState('')
  const [counts,setCounts] = useState(initial)
  const [plan,setPlan] = useState([])
  const [history,setHistory] = useState([])
  const [question,setQuestion] = useState('Summarize the current traffic conditions and suggest improvements.')
  const [answer,setAnswer] = useState('')
  const [busy,setBusy] = useState(false)
  const [notice,setNotice] = useState('')
  const [file,setFile] = useState(null)
  const [visionResult,setVisionResult] = useState(null)
  const total = useMemo(()=>Object.values(counts).reduce((a,b)=>a+Number(b),0),[counts])
  const density = n => n >= 25 ? 'High' : n >= 10 ? 'Medium' : 'Low'

  async function load() {
    try {
      const {data} = await api.get('/intersections')
      setIntersections(data)
      if (!selected && data.length) setSelected(String(data[0].id))
    } catch { setNotice('Cannot reach backend. Start MySQL and Spring Boot, then refresh.') }
  }
  async function loadHistory(id=selected) {
    if (!id) return
    try { const {data}=await api.get(`/traffic/history/${id}`); setHistory(data.slice(0,12)) } catch {}
    try { const {data}=await api.get(`/traffic/latest/${id}`); if(data.length) setPlan(data) } catch {}
  }
  useEffect(()=>{load()},[])
  useEffect(()=>{if(selected) loadHistory(selected)},[selected])
  function changeCount(dir,value) { setCounts(p=>({...p,[dir]:Math.max(0,Math.min(200,Number(value)||0))})) }

  async function saveAndPlan() {
    if(!selected) return
    setBusy(true); setNotice('')
    try {
      for(const direction of directions) {
        const n=Number(counts[direction])
        await api.post('/traffic/observations',{intersectionId:Number(selected),direction,vehicleCount:n,cars:Math.round(n*.65),motorcycles:Math.round(n*.22),buses:Math.round(n*.06),trucks:Math.round(n*.07)})
      }
      const {data}=await api.post(`/traffic/plan/${selected}`)
      setPlan(data); await loadHistory()
      setNotice('Traffic observations saved and adaptive signal plan calculated.')
    } catch(e) { setNotice(e.response?.data?.message || 'Could not save observations. Check backend and database.') }
    finally { setBusy(false) }
  }

  async function runDetection() {
    if(!file || !selected) {setNotice('Choose a traffic video first.');return}
    const form=new FormData(); form.append('file',file)
    setBusy(true)
    try {
      const {data}=await api.post('/vision/detect',form)
      setVisionResult(data)
      if (data.directionCounts) {
        setCounts(data.directionCounts)
        setNotice(`Detection completed in ${data.mode} mode. Direction counts were supplied by the demo service. Review them and calculate the signal plan.`)
      } else {
        setNotice(`Video analysis completed in ${data.mode} mode. ${data.totalVehicles ?? 0} frame-level detections reported. YOLO currently does not assign vehicles to North/South/East/West lanes, so directional counts were not changed.`)
      }
    } catch {setNotice('Detection service unavailable. Start the Python vision service on port 8001.')}
    finally {setBusy(false)}
  }

  async function askAi(e) {
    e.preventDefault(); setBusy(true); setAnswer('')
    try { const {data}=await api.post('/ai/ask',{question:`${question}\nCurrent direction counts: ${JSON.stringify(counts)}. Total vehicles: ${total}.`}); setAnswer(data.answer) }
    catch {setAnswer('AI endpoint unavailable. Check Spring Boot and configure OPENAI_API_KEY for model responses.')}
    finally {setBusy(false)}
  }

  const chartData=directions.map(d=>({direction:label(d),vehicles:Number(counts[d])}))
  const active=intersections.find(i=>String(i.id)===String(selected))
  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand"><div className="brand-icon"><Activity size={22}/></div><div><b>TrafficFlow</b><small>SMART CITY CONTROL</small></div></div>
      <div className="nav-label">WORKSPACE</div>
      <div className="nav-item active"><CircleGauge size={18}/> Overview</div>
      <div className="nav-item"><CarFront size={18}/> Vehicle analytics</div>
      <div className="nav-item"><Siren size={18}/> Signal control</div>
      <div className="nav-item"><Bot size={18}/> AI assistant</div>
      <div className="sidebar-bottom"><div className="status-dot"/> Educational simulation <small>Local development mode</small></div>
    </aside>
    <main className="main">
      <header className="topbar"><div><span className="eyebrow">CITY OPERATIONS / OVERVIEW</span><h1>Traffic Control Center</h1><p>Monitor intersections and optimize signal allocation.</p></div><div className="live-pill"><span/> DASHBOARD</div></header>
      {notice && <div className="notice">{notice}</div>}
      <section className="stats">
        <div className="stat-card"><div className="stat-icon blue"><CarFront/></div><span>Total vehicles</span><strong>{total}</strong><small>Across four directions</small></div>
        <div className="stat-card"><div className="stat-icon violet"><MapPin/></div><span>Intersections</span><strong>{intersections.length || '—'}</strong><small>Configured locations</small></div>
        <div className="stat-card"><div className="stat-icon amber"><Clock3/></div><span>Signal phases</span><strong>{plan.length || 4}</strong><small>Calculated phase allocations</small></div>
        <div className="stat-card"><div className="stat-icon green"><Zap/></div><span>High density lanes</span><strong>{directions.filter(d=>density(counts[d])==='High').length}</strong><small>Based on current counts</small></div>
      </section>
      <section className="content-grid">
        <div className="panel intersection-panel">
          <div className="panel-heading"><div><span className="eyebrow">LIVE MONITOR</span><h2>Intersection overview</h2></div><button className="icon-button" onClick={()=>loadHistory()} title="Refresh"><RefreshCw size={17}/></button></div>
          <div className="select-row"><label>Selected intersection</label><select value={selected} onChange={e=>setSelected(e.target.value)}>{intersections.map(i=><option key={i.id} value={i.id}>{i.name}</option>)}</select></div>
          <div className="intersection-meta"><MapPin size={14}/>{active?.location || 'Waiting for intersection data'}</div>
          <div className="road-grid">
            {directions.map(d=><div className="road-card" key={d}><div className="road-top"><span>{label(d)}</span><span className={`density ${density(counts[d]).toLowerCase()}`}>{density(counts[d])}</span></div><strong>{counts[d]}</strong><small>vehicles detected / entered</small><input aria-label={`${d} vehicle count`} type="range" min="0" max="60" value={counts[d]} onChange={e=>changeCount(d,e.target.value)}/><div className="range-label"><span>0</span><span>60+</span></div></div>)}
          </div>
          <div className="action-row"><button className="primary" disabled={busy || !selected} onClick={saveAndPlan}><Zap size={16}/>{busy?'Working…':'Calculate signal plan'}</button><span className="muted">Demo controls · edit lane counts above</span></div>
        </div>
        <div className="panel">
          <div className="panel-heading"><div><span className="eyebrow">ADAPTIVE CONTROL</span><h2>Recommended signal plan</h2></div><span className="tag">SIMULATED</span></div>
          {plan.length ? <div className="signal-list">{plan.map(p=><div className="signal-row" key={p.direction}><div className="signal-lamp"><i/></div><div className="signal-info"><b>{label(p.direction)}</b><small>{p.vehicleCount} vehicles · {p.density}</small></div><strong>{p.greenSeconds}<small> sec</small></strong></div>)}</div> : <div className="empty">No signal plan yet. Calculate a plan to see recommended green times.</div>}
          <p className="footnote">Green durations are educational recommendations. This app does not operate real traffic signals.</p>
        </div>
      </section>
      <section className="content-grid lower">
        <div className="panel">
          <div className="panel-heading"><div><span className="eyebrow">TRAFFIC DISTRIBUTION</span><h2>Vehicles by direction</h2></div></div>
          <div className="chart-wrap"><ResponsiveContainer width="100%" height="100%"><BarChart data={chartData}><CartesianGrid strokeDasharray="3 3" vertical={false}/><XAxis dataKey="direction"/><YAxis allowDecimals={false}/><Tooltip/><Bar dataKey="vehicles" fill="#4779e8" radius={[6,6,0,0]}/></BarChart></ResponsiveContainer></div>
        </div>
        <div className="panel">
          <div className="panel-heading"><div><span className="eyebrow">COMPUTER VISION</span><h2>Video detection</h2></div><Upload size={18}/></div>
          <label className="upload-box"><Upload size={22}/><b>{file?.name || 'Choose traffic video'}</b><small>MP4, AVI or MOV · local demo</small><input type="file" accept="video/*" onChange={e=>setFile(e.target.files?.[0]||null)}/></label>
          <button className="secondary full" disabled={busy || !file} onClick={runDetection}><Play size={15}/> Run detection service</button>
          {visionResult && <div className="detection-result">
            <b>Last detection: {visionResult.mode || 'unknown'} mode</b>
            <div className="detection-counts">
              <span>Total: {visionResult.totalVehicles ?? 0}</span>
              <span>Cars: {visionResult.counts?.cars ?? 0}</span>
              <span>Motorcycles: {visionResult.counts?.motorcycles ?? 0}</span>
              <span>Buses: {visionResult.counts?.buses ?? 0}</span>
              <span>Trucks: {visionResult.counts?.trucks ?? 0}</span>
            </div>
            {visionResult.note && <small>{visionResult.note}</small>}
          </div>}
          <p className="footnote">YOLO mode reports detections across sampled frames, not unique tracked vehicles or lane directions. Mock mode returns labelled demonstration data.</p>
        </div>
      </section>
      <section className="panel ai-panel">
        <div className="panel-heading"><div><span className="eyebrow">GENERATIVE AI</span><h2>Traffic intelligence assistant</h2></div><div className="ai-chip"><Bot size={15}/> SPRING AI</div></div>
        <form onSubmit={askAi}><input value={question} onChange={e=>setQuestion(e.target.value)} placeholder="Ask about traffic conditions…" /><button className="primary" disabled={busy}><Bot size={16}/> Ask assistant</button></form>
        {answer && <div className="ai-answer">{answer}</div>}
      </section>
      <footer>TrafficFlow · Final-year academic demonstration · *Online indicates dashboard availability, not a live city network.</footer>
    </main>
  </div>
}
export default App
