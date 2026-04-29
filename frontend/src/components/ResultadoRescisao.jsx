import styles from './ResultadoRescisao.module.css'

const brl = v => v?.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' }) ?? 'R$ 0,00'

const LINHAS = [
  { key: 'saldoSalario',             label: 'Saldo de salário' },
  { key: 'avisoPrevioIndenizado',    label: 'Aviso prévio indenizado' },
  { key: 'feriasProporcionais',      label: 'Férias proporcionais' },
  { key: 'tercoFeriasProporcionais', label: '1/3 de férias proporcionais' },
  { key: 'feriasVencidas',           label: 'Férias vencidas' },
  { key: 'tercoFeriasVencidas',      label: '1/3 de férias vencidas' },
  { key: 'decimoTerceiroProporcional', label: '13º salário proporcional' },
  { key: 'multaFgts',                label: 'Multa FGTS' },
  { key: 'horasExtras',              label: 'Horas extras' },
  { key: 'bancoHoras',               label: 'Saldo banco de horas' },
]

const DESCONTOS = [
  { key: 'descontoInss', label: 'INSS' },
  { key: 'descontoIrrf', label: 'IRRF' },
]

export default function ResultadoRescisao({ data }) {
  if (!data) return null

  const { anosServico, mesesServico, diasServico } = data

  return (
    <div className={styles.wrapper}>
      <h2 className={styles.title}>Resumo da rescisão</h2>
      <p className={styles.periodo}>
        Tempo de serviço: <strong>{anosServico}a {mesesServico}m {diasServico}d</strong>
      </p>

      <div className={styles.metricsGrid}>
        <div className={styles.metric}>
          <span className={styles.mlabel}>Total bruto</span>
          <span className={styles.mvalue}>{brl(data.totalBruto)}</span>
        </div>
        <div className={styles.metric}>
          <span className={styles.mlabel}>Descontos</span>
          <span className={`${styles.mvalue} ${styles.neg}`}>{brl(data.totalDescontos)}</span>
        </div>
        <div className={`${styles.metric} ${styles.highlight}`}>
          <span className={styles.mlabel}>Total líquido</span>
          <span className={`${styles.mvalue} ${styles.big}`}>{brl(data.totalLiquido)}</span>
        </div>
        <div className={styles.metric}>
          <span className={styles.mlabel}>FGTS acumulado (est.)</span>
          <span className={styles.mvalue}>{brl(data.fgtsAcumuladoEstimado)}</span>
        </div>
      </div>

      <div className={styles.card}>
        <p className={styles.sectionLabel}>Verbas rescisórias</p>
        {LINHAS.map(({ key, label }) =>
          data[key] > 0 ? (
            <div className={styles.row} key={key}>
              <span className={styles.rowLabel}>{label}</span>
              <span className={`${styles.rowValue} ${styles.pos}`}>{brl(data[key])}</span>
            </div>
          ) : null
        )}
        <div className={styles.divider} />
        <p className={styles.sectionLabel} style={{ marginTop: '1rem' }}>Descontos</p>
        {DESCONTOS.map(({ key, label }) =>
          data[key] > 0 ? (
            <div className={styles.row} key={key}>
              <span className={styles.rowLabel}>— {label}</span>
              <span className={`${styles.rowValue} ${styles.neg}`}>− {brl(data[key])}</span>
            </div>
          ) : null
        )}
        <div className={styles.totalRow}>
          <span>Total líquido a receber</span>
          <span className={styles.totalValue}>{brl(data.totalLiquido)}</span>
        </div>
      </div>

      <div className={styles.flagsRow}>
        <Flag ok={data.podeSacarFgts} label="Pode sacar o FGTS" />
        <Flag ok={data.temDireitoSeguroDesemprego} label="Direito ao seguro-desemprego" />
        {data.percentualMultaFgts > 0 && (
          <span className={styles.flagNeutral}>
            Multa FGTS: {data.percentualMultaFgts}%
          </span>
        )}
      </div>
    </div>
  )
}

function Flag({ ok, label }) {
  return (
    <span className={ok ? styles.flagOk : styles.flagNo}>
      {ok ? '✓' : '✗'} {label}
    </span>
  )
}
