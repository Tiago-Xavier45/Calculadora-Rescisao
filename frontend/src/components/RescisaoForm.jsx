import { useState } from 'react'
import styles from './RescisaoForm.module.css'

const TIPOS = [
  { value: 'SEM_JUSTA_CAUSA', label: 'Sem justa causa' },
  { value: 'POR_JUSTA_CAUSA', label: 'Por justa causa' },
  { value: 'ACORDO_MUTUO',    label: 'Acordo mútuo' },
  { value: 'PEDIDO_DEMISSAO', label: 'Pedido de demissão' },
]

const AVISOS = [
  { value: 'TRABALHADO',  label: 'Trabalhado' },
  { value: 'INDENIZADO',  label: 'Indenizado' },
  { value: 'SEM_AVISO',   label: 'Sem aviso' },
]

const initialState = {
  tipoRescisao: 'SEM_JUSTA_CAUSA',
  tipoAviso: 'INDENIZADO',
  dataAdmissao: '',
  dataDemissao: new Date().toISOString().split('T')[0],
  salarioBruto: '',
  feriasvencidas: 0,
  bancoHoras: 0,
  horasExtras: 0,
}

export default function RescisaoForm({ onSubmit, loading }) {
  const [form, setForm] = useState(initialState)

  function set(field, value) {
    setForm(prev => ({ ...prev, [field]: value }))
  }

  function handleSubmit(e) {
    e.preventDefault()
    onSubmit({
      ...form,
      salarioBruto:    parseFloat(form.salarioBruto),
      feriasvencidas:  parseInt(form.feriasvencidas),
      bancoHoras:      parseFloat(form.bancoHoras),
      horasExtras:     parseFloat(form.horasExtras),
    })
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit}>

      <fieldset className={styles.fieldset}>
        <legend className={styles.legend}>Tipo de rescisão</legend>
        <div className={styles.toggleGroup}>
          {TIPOS.map(t => (
            <button
              key={t.value}
              type="button"
              className={`${styles.toggle} ${form.tipoRescisao === t.value ? styles.active : ''}`}
              onClick={() => set('tipoRescisao', t.value)}
            >
              {t.label}
            </button>
          ))}
        </div>
      </fieldset>

      <fieldset className={styles.fieldset}>
        <legend className={styles.legend}>Dados do contrato</legend>
        <div className={styles.grid2}>
          <label className={styles.label}>
            Data de admissão
            <input type="date" value={form.dataAdmissao}
              onChange={e => set('dataAdmissao', e.target.value)} required />
          </label>
          <label className={styles.label}>
            Data de demissão
            <input type="date" value={form.dataDemissao}
              onChange={e => set('dataDemissao', e.target.value)} required />
          </label>
          <label className={styles.label}>
            Salário bruto (R$)
            <input type="number" min="0.01" step="0.01" placeholder="0,00"
              value={form.salarioBruto}
              onChange={e => set('salarioBruto', e.target.value)} required />
          </label>
          <label className={styles.label}>
            Aviso prévio
            <select value={form.tipoAviso} onChange={e => set('tipoAviso', e.target.value)}>
              {AVISOS.map(a => <option key={a.value} value={a.value}>{a.label}</option>)}
            </select>
          </label>
        </div>
      </fieldset>

      <fieldset className={styles.fieldset}>
        <legend className={styles.legend}>Informações adicionais</legend>
        <div className={styles.grid3}>
          <label className={styles.label}>
            Férias vencidas (dias)
            <input type="number" min="0" max="30" value={form.feriasvencidas}
              onChange={e => set('feriasvencidas', e.target.value)} />
          </label>
          <label className={styles.label}>
            Banco de horas (h)
            <input type="number" min="0" value={form.bancoHoras}
              onChange={e => set('bancoHoras', e.target.value)} />
          </label>
          <label className={styles.label}>
            Horas extras (h)
            <input type="number" min="0" value={form.horasExtras}
              onChange={e => set('horasExtras', e.target.value)} />
          </label>
        </div>
      </fieldset>

      <button className={styles.submitBtn} type="submit" disabled={loading}>
        {loading ? 'Calculando...' : 'Calcular rescisão →'}
      </button>
    </form>
  )
}
