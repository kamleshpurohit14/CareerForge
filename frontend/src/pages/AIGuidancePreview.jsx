import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../services/api'
import './AIGuidancePreview.css'

function AIGuidancePreview() {
  const { reportId } = useParams()

  const email = localStorage.getItem('email')

  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false

    const loadReport = async () => {
      if (!email) {
        setError('Please log in to view this report.')
        setLoading(false)
        return
      }

      try {
        setLoading(true)
        setError('')

        const student = await api.getStudentByEmail(email)
        const history = await api.getAIGuidanceHistory(student.id)

        if (cancelled) return

        const selectedReport = history.find(
          (item) => String(item.id) === String(reportId)
        )

        if (!selectedReport) {
          setError('This AI guidance report could not be found.')
          return
        }

        setReport(selectedReport)
      } catch (err) {
        if (!cancelled) {
          setError(err.message || 'Failed to load AI guidance report.')
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    loadReport()

    return () => {
      cancelled = true
    }
  }, [email, reportId])

  return (
    <div className="ai-report-preview-page">
      <div className="ai-report-preview-container">
        <Link to="/ai-guidance" className="ai-report-back-link">
          ← Back to AI Guidance
        </Link>

        {loading && (
          <div className="ai-report-status">
            Loading your saved report...
          </div>
        )}

        {!loading && error && (
          <div className="ai-report-error">
            {error}
          </div>
        )}

        {!loading && report && (
          <article className="ai-report-document">
            <header className="ai-report-header">
              <span className="ai-report-label">
                CAREERFORGE · AI CAREER NAVIGATOR
              </span>

              <h1>Career Guidance Report</h1>

              <p>
                Generated on{' '}
                {new Date(report.createdAt).toLocaleString()}
              </p>
            </header>

            <div className="ai-report-content">
              {report.guidanceText}
            </div>
          </article>
        )}
      </div>
    </div>
  )
}

export default AIGuidancePreview
