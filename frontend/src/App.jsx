import RescisaoForm from './components/RescisaoForm'
import ResultadoRescisao from './components/ResultadoRescisao'
import { useRescisao } from './hooks/useRescisao'
import styles from './App.module.css'

export default function App() {
  const { resultado, loading, error, calcular } = useRescisao()

  return (
    <div className={styles.page}>
      <header className={styles.header}>
        <h1 className={styles.logo}>Rescisão<span>CLT</span></h1>
        <p className={styles.tagline}>Cálculo automático conforme a CLT — Lei nº 13.467/2017</p>
      </header>

      <main className={styles.main}>
        <section className={styles.formSection}>
          <RescisaoForm onSubmit={calcular} loading={loading} />
          {error && (
            <div className={styles.errorBox}>
              <strong>Erro:</strong> {error}
            </div>
          )}
        </section>

        {resultado && (
          <section className={styles.resultSection}>
            <ResultadoRescisao data={resultado} />
          </section>
        )}
      </main>

      <footer className={styles.footer}>
        Valores estimados. Consulte um advogado trabalhista para orientação específica.
      </footer>
    </div>
  )
}
