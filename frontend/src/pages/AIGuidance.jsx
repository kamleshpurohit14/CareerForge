import { Link, useNavigate } from 'react-router-dom'
import './AIGuidance.css';
import { useEffect, useState } from 'react'
import './AIGuidance.css';
import { api } from '../services/api'
import './AIGuidance.css';

function AIGuidance() {
  const navigate = useNavigate()

  const email = localStorage.getItem('email')

  const [student, setStudent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [aiResponse, setAiResponse] = useState('')
  const [aiLoading, setAiLoading] = useState(false)
  const [aiError, setAiError] = useState('')
  const [guidanceHistory, setGuidanceHistory] = useState([])
  const [selectedGuidanceId, setSelectedGuidanceId] = useState(null)

  useEffect(() => {
    const loadStudent = async () => {
      if (!email) {
        navigate('/login')
        return
      }

      try {
        const studentData = await api.getStudentByEmail(email)
        setStudent(studentData)

        setAiLoading(true)
        setAiError('')

        // First, check previously saved reports.
        try {
          const history = await api.getAIGuidanceHistory(studentData.id)

          setGuidanceHistory(history)

          if (history.length > 0) {
            setAiResponse(history[0].guidanceText)
            setSelectedGuidanceId(history[0].id)
            return
          }
        } catch (historyError) {
          setAiError('Unable to load saved AI guidance history. Please try again.')
          return
        }

        // Generate new guidance only if no saved report exists.
        try {
          const guidance = await api.getAIGuidance(studentData.id)
          setAiResponse(guidance)

          // Load the newly saved report from the database.
          try {
            const updatedHistory = await api.getAIGuidanceHistory(studentData.id)
            setGuidanceHistory(updatedHistory)

            if (updatedHistory.length > 0) {
              setSelectedGuidanceId(updatedHistory[0].id)
            }
          } catch (historyError) {
            // Keep the generated guidance visible.
          }
        } catch (err) {
          setAiError(
            err.message || 'Failed to generate AI career guidance'
          )
        }
      } catch (err) {
        setError(err.message || 'Failed to load career profile')
      } finally {
        setAiLoading(false)
        setLoading(false)
      }
    }

    loadStudent()
  }, [email, navigate])

  /* =========================
     REFRESH AI GUIDANCE
     ========================= */

  const handleRefreshAI = async () => {
    if (!student?.id) {
      return
    }

    try {
      setAiLoading(true)
      setAiError('')

      const guidance = await api.getAIGuidance(student.id)
      setAiResponse(guidance)

      // Reload saved reports after successful generation.
      const updatedHistory = await api.getAIGuidanceHistory(student.id)
      setGuidanceHistory(updatedHistory)

      if (updatedHistory.length > 0) {
        setSelectedGuidanceId(updatedHistory[0].id)
      }
    } catch (err) {
      setAiError(
        err.message || 'Failed to refresh AI career guidance'
      )
    } finally {
      setAiLoading(false)
    }
  }
  /* =========================
     STUDENT DATA
     ========================= */

  const studentName =
    student?.fullName?.trim() || 'Student'

  const skills = student?.skills || []

  const hasSkill = (skillName) =>
    skills.some(
      (skill) =>
        skill?.name
          ?.toLowerCase()
          .includes(skillName.toLowerCase())
    )

  /*
   * Temporary profile-strength calculation.
   *
   * These values are calculated from the student's
   * actual saved skills.
   */
  const calculateSkillStrength = (skillName) => {
    const skill = skills.find(
      (item) =>
        item?.name
          ?.toLowerCase()
          .includes(skillName.toLowerCase())
    )

    if (!skill) {
      return 0
    }

    const level = skill.level?.toLowerCase()

    if (level?.includes('advanced')) {
      return 90
    }

    if (level?.includes('intermediate')) {
      return 70
    }

    if (level?.includes('beginner')) {
      return 40
    }

    /*
     * If the skill exists but no recognized level is stored,
     * do not invent a percentage. Show 0 until the skill
     * level is actually assessed.
     */
    return 0
  }

  const javaStrength = calculateSkillStrength('java')
  const dsaStrength = calculateSkillStrength('dsa')
  const sqlStrength = calculateSkillStrength('sql')
  const oopStrength = calculateSkillStrength('oop')

  /* =========================
     CAREER DIRECTION
     ========================= */

  const assessment = student?.careerAssessment

  const preferredRole =
    assessment?.preferredRole?.trim()

  const preferredDomain =
    assessment?.preferredDomain?.trim()

  const careerGoal =
    student?.careerGoal?.trim()

  let careerDirection = 'Software Development'

  if (preferredRole) {
    careerDirection = preferredRole
  } else if (careerGoal) {
    careerDirection = careerGoal
  } else if (preferredDomain) {
    careerDirection = preferredDomain
  }

  /* =========================
     DYNAMIC PROFILE MESSAGE
     ========================= */

  const projectCount =
    student?.projects?.length || 0

  const skillCount =
    skills.length

  const assessmentScore =
    assessment?.assessmentScore

  /* =========================
     LOADING STATE
     ========================= */

  if (loading) {
    return (
      <main className="ai-guidance-page">

        <nav className="ai-guidance-navbar">

          <Link
            to="/dashboard"
            className="brand"
          >
            CareerForge
          </Link>

          <span className="ai-guidance-nav-label">
            AI Career Guidance
          </span>

        </nav>

        <section className="ai-guidance-content">

          <div className="dashboard-card">

            <h2>
              Loading your career profile...
            </h2>

            <p>
              Fetching your skills, projects and assessment data.
            </p>

          </div>

        </section>

      </main>
    )
  }

  /* =========================
     ERROR STATE
     ========================= */

  if (error) {
    return (
      <main className="ai-guidance-page">

        <nav className="ai-guidance-navbar">

          <Link
            to="/dashboard"
            className="brand"
          >
            CareerForge
          </Link>

          <span className="ai-guidance-nav-label">
            AI Career Guidance
          </span>

        </nav>

        <section className="ai-guidance-content">

          <div className="dashboard-card">

            <h2>
              Unable to load career profile
            </h2>

            <p>
              {error}
            </p>

            <Link
              to="/dashboard"
              className="ai-guidance-back"
            >
              {"\u2190"}
            </Link>

          </div>

        </section>

      </main>
    )
  }

  return (
    <main className="ai-guidance-page">

      {/* =========================
          NAVBAR
          ========================= */}

      <nav className="ai-guidance-navbar">

        <Link
          to="/dashboard"
          className="brand"
        >
          CareerForge
        </Link>

        <span className="ai-guidance-nav-label">
          AI Career Guidance
        </span>

      </nav>


      {/* =========================
          MAIN CONTENT
          ========================= */}

      <section className="ai-guidance-content">

        {/* =========================
            HEADER
            ========================= */}

        <div className="ai-guidance-header">

          <span className="ai-guidance-eyebrow">
            AI CAREER NAVIGATOR
          </span>

          <h1>
            Hey {studentName} {"\u{1F44B}"}
          </h1>

          <p>
            Here's your personalized career direction based on
            your profile, skills, projects and career assessment.
          </p>

        </div>


        {/* =========================
            CAREER OVERVIEW
            ========================= */}

        <section className="ai-guidance-overview">

          {/* Career Direction */}

          <article className="ai-guidance-card ai-career-direction">

            <div className="ai-career-icon">
              {"\u2726"}
            </div>

            <span className="ai-guidance-card-label">
              CAREER DIRECTION
            </span>

            <h2>
              {careerDirection}
            </h2>

            <p>
              Your current CareerForge profile contains{' '}
              {skillCount} skill{skillCount !== 1 ? 's' : ''} and{' '}
              {projectCount} project{projectCount !== 1 ? 's' : ''}.
              {assessmentScore !== undefined &&
                assessmentScore !== null &&
                ` Your assessment score is ${assessmentScore}/100.`}
            </p>

          </article>


          {/* Profile Strength */}

          <article className="ai-guidance-card ai-profile-strength">

            <span className="ai-guidance-card-label">
              PROFILE STRENGTH
            </span>


            {/* Java */}

            <div className="ai-skill-row">

              <div className="ai-skill-meta">

                <span>
                  Java
                </span>

                <strong>
                  {javaStrength}%
                </strong>

              </div>

              <div className="ai-skill-bar">

                <div
                  className="ai-skill-fill"
                  style={{
                    width: `${javaStrength}%`
                  }}
                />

              </div>

            </div>


            {/* DSA */}

            <div className="ai-skill-row">

              <div className="ai-skill-meta">

                <span>
                  DSA
                </span>

                <strong>
                  {dsaStrength}%
                </strong>

              </div>

              <div className="ai-skill-bar">

                <div
                  className="ai-skill-fill"
                  style={{
                    width: `${dsaStrength}%`
                  }}
                />

              </div>

            </div>


            {/* SQL */}

            <div className="ai-skill-row">

              <div className="ai-skill-meta">

                <span>
                  SQL
                </span>

                <strong>
                  {sqlStrength}%
                </strong>

              </div>

              <div className="ai-skill-bar">

                <div
                  className="ai-skill-fill"
                  style={{
                    width: `${sqlStrength}%`
                  }}
                />

              </div>

            </div>


            {/* OOP */}

            <div className="ai-skill-row">

              <div className="ai-skill-meta">

                <span>
                  OOP
                </span>

                <strong>
                  {oopStrength}%
                </strong>

              </div>

              <div className="ai-skill-bar">

                <div
                  className="ai-skill-fill"
                  style={{
                    width: `${oopStrength}%`
                  }}
                />

              </div>

            </div>

          </article>

        </section>


        {/* =========================
            AI CAREER ANALYSIS
            ========================= */}

        <section className="ai-analysis-card">

          <div className="ai-analysis-heading">

            <div className="ai-analysis-icon">
              {"\u2726"}
            </div>

            <div>

              <h2>
                AI Career Analysis
              </h2>

              <p>
                Personalized career guidance generated by
                Gemini using your CareerForge profile.
              </p>

            </div>

          </div>


          {/* Gemini Response */}

          <div className="ai-analysis-section">

            <h3>Gemini Career Insight</h3>

            {aiLoading && (
              <p>Gemini is analyzing your career profile...</p>
            )}

            {aiResponse && (
              <div style={{ whiteSpace: 'pre-wrap', lineHeight: '1.7' }}>
                {aiResponse}
              </div>
            )}

            {!aiLoading && aiError && !aiResponse && (
              <div className="ai-motivation-fallback">

                <div className="motivation-eyebrow">A LITTLE MOTIVATION</div>

                <h2>Every expert was once a beginner.</h2>

                <p>
                  Every journey starts with a single step. Every skill takes practice. Every dream takes determination.
                </p>

                <h3>Remember This:</h3>

                <p>
                  Every successful developer was once a beginner who didn't know where to start.
                </p>

                <p>
                  Every big achievement began with a small step. Every expert made mistakes, and every success story had moments of doubt.
                </p>

                <h3>
                  You don't need to have everything figured out today. You just need the courage to keep moving forward.
                </h3>

                <h3>Your Growth Journey {"\u{1F680}"}</h3>

                <p>Every small step takes you closer to your goals.</p>

                <div className="motivation-growth-graph" aria-label="Illustrative upward growth graph">
                  <svg viewBox="0 0 600 180" role="img" aria-hidden="true">
                    <defs>
                      <linearGradient id="growthFill" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="#38bdf8" stopOpacity="0.35" />
                        <stop offset="100%" stopColor="#38bdf8" stopOpacity="0.02" />
                      </linearGradient>
                    </defs>
                    <path d="M20 155 L120 135 L220 118 L320 88 L420 65 L570 15 L570 165 L20 165 Z" fill="url(#growthFill)" />
                    <path d="M20 155 L120 135 L220 118 L320 88 L420 65 L570 15" fill="none" stroke="#38bdf8" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
                    <path d="M548 17 L570 15 L564 38" fill="none" stroke="#38bdf8" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
                    {[20,120,220,320,420,570].map((x, i) => (
                      <circle key={x} cx={x} cy={[155,135,118,88,65,15][i]} r="5" fill="#38bdf8" />
                    ))}
                  </svg>
                </div>

                <h3>Keep learning, keep building, and keep moving forward.</h3>

                <p>
                  Your next opportunity starts with what you do today. Don't compare your beginning with someone else's success. Focus on your progress, trust your journey, and never stop improving.
                </p>

                <h2>Dream Big. Learn Daily. Build Fearlessly. {"\u{1F680}"}</h2>

                <p>
                  Your journey is unique. Your progress matters. And your future is still yours to create.
                </p>

                <h3>
                  Don't wait for the perfect opportunity. Build yourself into the opportunity.
                </h3>

                <small className="motivation-ai-notice">
                  AI insights are temporarily unavailable. Your profile and saved progress are safe. Please try again shortly.
                </small>

              </div>
            )}

            {!aiLoading && !aiError && !aiResponse && (
              <p>No AI guidance generated yet.</p>
            )}

            {guidanceHistory.length > 0 && (
              <div className="ai-guidance-history">
                <h3>Previous Guidance Reports</h3>

                <div className="ai-history-list">
                  {guidanceHistory.map((report) => (
                    <button
                      key={report.id}
                      type="button"
                      className={`ai-history-item ${
                        selectedGuidanceId === report.id ? 'active' : ''
                      }`}
                      disabled={aiLoading}
                      onClick={() => {
                        navigate(`/ai-guidance/${report.id}`)
                      }}
                    >
                      <span>Career Guidance Report</span>
                      <span className="ai-history-view-label">
                        View Report →
                      </span>
                      <small>
                        {new Date(report.createdAt).toLocaleString()}
                      </small>
                    </button>
                  ))}
                </div>
              </div>
            )}

          </div>

          {/* =========================
              PROFILE BASED ANALYSIS
              ========================= */}

          <div className="ai-analysis-grid">

            {/* Strengths */}

            <div className="ai-analysis-section">

              <h3>
                Current Strengths
              </h3>

              <ul className="ai-analysis-list">

                {hasSkill('java') && (
                  <li>
                    Java and object-oriented programming foundation
                  </li>
                )}

                {hasSkill('dsa') && (
                  <li>
                    DSA and problem-solving foundation
                  </li>
                )}

                {hasSkill('sql') && (
                  <li>
                    SQL and database fundamentals
                  </li>
                )}

                {projectCount > 0 && (
                  <li>
                    Hands-on project development experience
                  </li>
                )}

                {!hasSkill('java') &&
                  !hasSkill('dsa') &&
                  !hasSkill('sql') &&
                  projectCount === 0 && (
                    <li>
                      Start adding skills and projects to build
                      your career profile.
                    </li>
                  )}

              </ul>

            </div>


            {/* Focus Next */}

            <div className="ai-analysis-section">

              <h3>
                Focus Next
              </h3>

              <ul className="ai-analysis-list">

                {!hasSkill('spring boot') && (
                  <li>
                    Spring Boot and backend development
                  </li>
                )}

                {!hasSkill('rest') && (
                  <li>
                    REST APIs and API integration
                  </li>
                )}

                {!hasSkill('react') && (
                  <li>
                    React and modern frontend development
                  </li>
                )}

                {!hasSkill('git') && (
                  <li>
                    Git and GitHub workflow
                  </li>
                )}

              </ul>

            </div>

          </div>


          {/* =========================
              ROADMAP
              ========================= */}

          <div className="ai-roadmap">

            <h3>
              Recommended Roadmap
            </h3>

            <div className="ai-roadmap-list">

              <div className="ai-roadmap-item">

                <span className="ai-roadmap-number">
                  01
                </span>

                <strong>
                  Spring Boot
                </strong>

                <span className="ai-roadmap-arrow">
                  {"\u2192"}
                </span>

              </div>


              <div className="ai-roadmap-item">

                <span className="ai-roadmap-number">
                  02
                </span>

                <strong>
                  REST APIs
                </strong>

                <span className="ai-roadmap-arrow">
                  {"\u2192"}
                </span>

              </div>


              <div className="ai-roadmap-item">

                <span className="ai-roadmap-number">
                  03
                </span>

                <strong>
                  Full Stack Project
                </strong>

                <span className="ai-roadmap-arrow">
                  {"\u2192"}
                </span>

              </div>


              <div className="ai-roadmap-item">

                <span className="ai-roadmap-number">
                  04
                </span>

                <strong>
                  Interview Preparation
                </strong>

              </div>

            </div>

          </div>


          {/* =========================
              ACTION
              ========================= */}

          <div className="ai-guidance-actions">

            <button
              type="button"
              className="ai-refresh-button"
              onClick={handleRefreshAI}
              disabled={aiLoading}
            >
              {aiLoading
                ? 'Generating AI Guidance...'
                : 'Refresh AI Guidance'}
            </button>

          </div>

        </section>


        {/* =========================
            BACK TO DASHBOARD
            ========================= */}

        <Link
          to="/dashboard"
          className="ai-guidance-back"
        >
          {"\u2190"}
        </Link>

      </section>

    </main>
  )
}

export default AIGuidance





