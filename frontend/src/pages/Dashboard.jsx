
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useEffect, useRef, useState } from 'react'
import { api } from '../services/api'


function AnimatedNumber({ value, suffix = '' }) {
  const [displayValue, setDisplayValue] = useState(0)
  const frameRef = useRef(null)

  useEffect(() => {
    const target = Number(value) || 0
    const startValue = displayValue
    const duration = 900
    let startTime = null

    if (frameRef.current) {
      cancelAnimationFrame(frameRef.current)
    }

    const animate = (timestamp) => {
      if (startTime === null) startTime = timestamp

      const progress = Math.min(
        (timestamp - startTime) / duration,
        1
      )

      const easedProgress = 1 - Math.pow(1 - progress, 3)

      setDisplayValue(
        Math.round(
          startValue + (target - startValue) * easedProgress
        )
      )

      if (progress < 1) {
        frameRef.current = requestAnimationFrame(animate)
      }
    }

    frameRef.current = requestAnimationFrame(animate)

    return () => {
      if (frameRef.current) {
        cancelAnimationFrame(frameRef.current)
      }
    }
  }, [value])

  return <>{displayValue}{suffix}</>
}

function Dashboard() {
  const navigate = useNavigate()
  const location = useLocation()
  const email = localStorage.getItem('email')

  const [student, setStudent] = useState(null)
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [mobileSidebarOpen, setMobileSidebarOpen] = useState(false)
  const [projects, setProjects] = useState([])
  const [certifications, setCertifications] = useState([])
  const [internships, setInternships] = useState([])
  const [savedResumes, setSavedResumes] = useState([])
  const [recommendations, setRecommendations] = useState(null)
  const [recommendationsLoading, setRecommendationsLoading] = useState(false)
  const [recommendationsError, setRecommendationsError] = useState('')
  const [resumesError, setResumesError] = useState('')
  const [deletingResumeId, setDeletingResumeId] = useState(null)
  const [deleteError, setDeleteError] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    const loadDashboard = async () => {
      if (!email || !localStorage.getItem('token')) {
        navigate('/login')
        return
      }

      try {
        const studentData = await api.getStudentByEmail(email)
        if (!active) return

        setStudent(studentData)

        const [studentProjects, studentCertifications, studentInternships] =
          await Promise.all([
            api.getProjectsByStudentId(studentData.id),
            api.getCertificationsByStudentId(studentData.id),
            api.getInternshipsByStudentId(studentData.id)
          ])

        if (!active) return

        setProjects(studentProjects || [])
        setCertifications(studentCertifications || [])
        setInternships(studentInternships || [])
      } catch (err) {
        if (active) {
          setError(err.message || 'Failed to load dashboard')
        }
      } finally {
        if (active) setLoading(false)
      }
    }

    loadDashboard()

    return () => {
      active = false
    }
  }, [email, navigate])

  // Load personalized job recommendations after the student profile is loaded
  useEffect(() => {
    let active = true

    const loadRecommendations = async () => {
      if (!student?.id || !localStorage.getItem('token')) return

      setRecommendationsLoading(true)
      setRecommendationsError('')

      try {
        const data = await api.getRecommendations(student.id)
        if (active) {
          setRecommendations(data)
        }
      } catch (err) {
        if (active) {
          setRecommendationsError(
            err.message || 'Could not load job recommendations'
          )
        }
      } finally {
        if (active) {
          setRecommendationsLoading(false)
        }
      }
    }

    loadRecommendations()

    return () => {
      active = false
    }
  }, [student?.id])

  useEffect(() => {
    let active = true

    const loadSavedResumes = async () => {
      if (!email || !localStorage.getItem('token')) return

      try {
        const resumes = await api.getMyResumes()

        if (active) {
          setSavedResumes(Array.isArray(resumes) ? resumes : [])
          setResumesError('')
        }
      } catch (err) {
        if (active) {
          setResumesError(
            err.message || 'Could not load saved resumes'
          )
        }
      }
    }

    loadSavedResumes()

    return () => {
      active = false
    }
  }, [email])

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('email')
    localStorage.removeItem('role')
    navigate('/login')
  }

  const handleDeleteResume = async (resume) => {
    const resumeName =
      resume.fullName?.trim() || `Resume #${resume.id}`

    const confirmed = window.confirm(
      `Are you sure you want to delete "${resumeName}"? This action cannot be undone.`
    )

    if (!confirmed) return

    setDeletingResumeId(resume.id)
    setDeleteError('')

    try {
      await api.deleteResume(resume.id)

      setSavedResumes((currentResumes) =>
        currentResumes.filter((item) => item.id !== resume.id)
      )
    } catch (err) {
      setDeleteError(
        err.message || 'Failed to delete resume. Please try again.'
      )
    } finally {
      setDeletingResumeId(null)
    }
  }

  const educationCount = student?.education?.length || 0
  const skillsCount = student?.skills?.length || 0
  const projectsCount = projects.length
  const certificationsCount = certifications.length
  const internshipsCount = internships.length

  const careerProgressMetrics = [
    { label: 'Skills', value: skillsCount, target: 15, color: '#6366F1' },
    { label: 'Projects', value: projectsCount, target: 3, color: '#0D9488' },
    { label: 'Certifications', value: certificationsCount, target: 4, color: '#D97706' },
    { label: 'Internships', value: internshipsCount, target: 2, color: '#DB2777' }
  ].map((item) => ({
    ...item,
    progress: Math.min(100, Math.round((item.value / item.target) * 100))
  }))

  const personalFields = [
    student?.fullName,
    student?.phone,
    student?.college,
    student?.branch,
    student?.semester,
    student?.cgpa
  ]

  const completedPersonalFields = personalFields.filter(
    (field) =>
      field !== null &&
      field !== undefined &&
      String(field).trim() !== ''
  ).length

  const personalCompletion =
    (completedPersonalFields / personalFields.length) * 30

  const educationCompletion = educationCount > 0 ? 15 : 0
  const skillsCompletion = skillsCount > 0 ? 15 : 0
  const projectsCompletion = projectsCount > 0 ? 15 : 0
  const certificationsCompletion =
    certificationsCount > 0 ? 10 : 0

  const careerGoalCompletion =
    student?.careerGoal &&
    String(student.careerGoal).trim() !== ''
      ? 15
      : 0

  const profileCompletion = Math.round(
    personalCompletion +
      educationCompletion +
      skillsCompletion +
      projectsCompletion +
      certificationsCompletion +
      careerGoalCompletion
  )

  const isProfileNotCreated =
    error && error.toLowerCase().includes('student not found')

  const formatDate = (dateValue) => {
    if (!dateValue) return 'Date unavailable'

    const date = new Date(dateValue)

    if (Number.isNaN(date.getTime())) return 'Date unavailable'

    return date.toLocaleDateString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    })
  }

  return (
    <main className="dashboard-page">
      {mobileSidebarOpen && (
        <button
          type="button"
          className="sidebar-overlay"
          aria-label="Close navigation menu"
          onClick={() => setMobileSidebarOpen(false)}
        />
      )}

      <aside className={`dashboard-sidebar ${sidebarCollapsed ? 'collapsed' : ''} ${mobileSidebarOpen ? 'mobile-open' : ''}`}>
        <div className="sidebar-brand">
          <Link to="/dashboard" onClick={() => setMobileSidebarOpen(false)}>
            <span className="sidebar-brand-icon">C</span>
            {!sidebarCollapsed && <span>CareerForge</span>}
          </Link>
          <button
            type="button"
            className="sidebar-collapse-btn"
            onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
            aria-label="Toggle sidebar"
          >
            {sidebarCollapsed ? '›' : '‹'}
          </button>
        </div>

        <nav className="sidebar-navigation">
          <p className="sidebar-section-label">WORKSPACE</p>

          <Link to="/dashboard" className={location.pathname === '/dashboard' ? 'active' : ''} onClick={() => setMobileSidebarOpen(false)}>
            <span>⌂</span>{!sidebarCollapsed && <span>Dashboard</span>}
          </Link>

          <Link to="/profile" className={location.pathname === '/profile' ? 'active' : ''} onClick={() => setMobileSidebarOpen(false)}>
            <span>♙</span>{!sidebarCollapsed && <span>My Profile</span>}
          </Link>

          <Link to="/assessment" className={location.pathname === '/assessment' ? 'active' : ''} onClick={() => setMobileSidebarOpen(false)}>
            <span>◎</span>{!sidebarCollapsed && <span>Career Assessment</span>}
          </Link>

          <button type="button" onClick={() => {
            document.getElementById('job-recommendations')?.scrollIntoView({ behavior: 'smooth' })
            setMobileSidebarOpen(false)
          }}>
            <span>✧</span>{!sidebarCollapsed && <span>Career Match</span>}
          </button>

          <Link to="/ai-guidance" className={location.pathname === '/ai-guidance' ? 'active' : ''} onClick={() => setMobileSidebarOpen(false)}>
            <span>✦</span>{!sidebarCollapsed && <span>AI Guidance</span>}
          </Link>

          <p className="sidebar-section-label secondary">CAREER TOOLS</p>

          <Link to="/resume-builder" className={location.pathname === '/resume-builder' ? 'active' : ''} onClick={() => setMobileSidebarOpen(false)}>
            <span>▤</span>{!sidebarCollapsed && <span>Resume Builder</span>}
          </Link>

          <Link to="/career-roadmap" className={location.pathname === '/career-roadmap' ? 'active' : ''} onClick={() => setMobileSidebarOpen(false)}>
            <span>⌁</span>{!sidebarCollapsed && <span>Career Roadmap</span>}
          </Link>

          <button type="button" onClick={() => {
            document.getElementById('saved-resumes')?.scrollIntoView({ behavior: 'smooth' })
            setMobileSidebarOpen(false)
          }}>
            <span>▣</span>{!sidebarCollapsed && <span>Saved Resumes</span>}
          </button>
        </nav>

        <div className="sidebar-bottom">
          <button type="button" onClick={handleLogout}>
            <span>↪</span>{!sidebarCollapsed && <span>Logout</span>}
          </button>
        </div>
      </aside>

      <nav className="dashboard-navbar">
        <button
          type="button"
          className="mobile-menu-btn"
          onClick={() => setMobileSidebarOpen(true)}
          aria-label="Open navigation menu"
        >
          ☰
        </button>

        <Link to="/dashboard" className="brand">CareerForge</Link>

        <div className="dashboard-navbar-actions">
          <Link to="/profile" className="dashboard-avatar" aria-label="Open profile">
            {student?.profilePhotoUrl ? (
              <img
                src={`${(import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api').replace(/\/api\/?$/, '')}${student.profilePhotoUrl}`}
                alt="Profile"
              />
            ) : (
              <span>♙</span>
            )}
          </Link>
          <button onClick={handleLogout} className="dashboard-logout">
            Logout
          </button>
        </div>
      </nav>

      <section className="dashboard-content">
        <div className="dashboard-welcome">
  <span>YOUR PERSONAL CAREER SPACE</span>
  <h1>
    Hey, {student?.fullName?.trim()?.split(/\s+/)[0] || 'there'}! 👋
  </h1>
  <p className="dashboard-tagline">Shape your career, one step at a time.</p>
  <p className="dashboard-welcome-message">
    Your career journey is unique. Keep learning, keep building,
    and make every day count.
  </p>
  <p className="dashboard-welcome-subtitle">
    Small steps every day lead to big achievements.
  </p>
</div>

        {loading && (
          <div className="dashboard-card">
            <h2>Loading dashboard...</h2>
            <p>Fetching your latest career profile data.</p>
          </div>
        )}

        {!loading && isProfileNotCreated && (
          <div className="dashboard-card dashboard-empty-state">
            <div className="dashboard-card-top">
              <span>PROFILE</span>
            </div>

            <h2>Complete your CareerForge profile</h2>
            <p>
              Your account is ready, but your student profile
              hasn't been set up yet.
            </p>
            <p>
              Add your education, skills, projects and career
              goals to get started.
            </p>

            <Link to="/profile">Open Profile â†’</Link>
          </div>
        )}

        {!loading && error && !isProfileNotCreated && (
          <div className="dashboard-card">
            <h2>Unable to load dashboard</h2>
            <p>{error}</p>
            <Link to="/profile">Open Profile â†’</Link>
          </div>
        )}

        {!loading && !error && (
          <>
            <div className="dashboard-grid">
              <article className="dashboard-card profile-card">
                <div className="dashboard-card-top">
                  <span>01</span>
                  <span>Profile</span>
                </div>
                <h2>Complete your profile</h2>
                <p>
                  Add your education, skills, projects and
                  achievements to build a strong student profile.
                </p>
                <Link to="/profile">View Profile â†’</Link>
              </article>

              <article className="dashboard-card">
                <div className="dashboard-card-top">
                  <span>02</span>
                  <span>Assessment</span>
                </div>
                <h2>Discover your direction</h2>
                <p>
                  Take the career assessment to understand your
                  strengths and explore suitable paths.
                </p>
                <Link to="/assessment">Take Assessment â†’</Link>
              </article>

              <article className="dashboard-card">
                <div className="dashboard-card-top">
                  <span>03</span>
                  <span>Growth</span>
                </div>
                <h2>Track your progress</h2>
                <p>
                  Keep improving your skills and projects as you
                  work toward your career goals.
                </p>
                <Link to="/profile">View Progress â†’</Link>
              </article>

              <article className="dashboard-card">
                <div className="dashboard-card-top">
                  <span>04</span>
                  <span>AI Guidance</span>
                </div>
                <h2>Get AI career guidance</h2>
                <p>
                  Get personalized career insights based on your
                  profile, skills, projects and assessment.
                </p>
                <Link to="/ai-guidance">Explore AI Guidance â†’</Link>
              </article>

              <article className="dashboard-card">
                <div className="dashboard-card-top">
                  <span>05</span>
                  <span>Resume Builder</span>
                </div>
                <h2>Build your professional resume</h2>
                <p>
                  Create a professional resume using your
                  CareerForge profile, skills, projects and
                  achievements.
                </p>
                <Link to="/resume-builder">Build Resume â†’</Link>
              </article>

              <article className="dashboard-card">
                <div className="dashboard-card-top">
                  <span>06</span>
                  <span>Job Recommendations</span>
                </div>
                <h2>Explore suitable career roles</h2>
                <p>
                  Discover career paths and skills to learn based
                  on your profile and career assessment.
                </p>
                <a href="#job-recommendations">View Recommendations â†“</a>
              </article>
            </div>

            <section className="dashboard-stats">
              <div className="profile-completion-stat">
                <span>Profile Completion</span>

                <div className="profile-completion-ring">
                  <svg viewBox="0 0 120 120" role="img"
                    aria-label={`Profile completion: ${profileCompletion}%`}>
                    <circle
                      className="profile-ring-track"
                      cx="60"
                      cy="60"
                      r="46"
                    />
                    <circle
                      className="profile-ring-value"
                      cx="60"
                      cy="60"
                      r="46"
                      strokeDasharray={`${(Math.min(100, Math.max(0, Number(profileCompletion) || 0)) / 100) * 289} 289`}
                    />
                  </svg>

                  <div className="profile-ring-center">
                    <strong>
                      <AnimatedNumber value={profileCompletion} suffix="%" />
                    </strong>
                    <small>Complete</small>
                  </div>
                </div>

                <small className="profile-progress-label">Your profile progress</small>
              </div>
              <div>
                <span>Skills Added</span>
                <strong><AnimatedNumber value={skillsCount} /></strong>
              </div>
              <div>
                <span>Projects</span>
                <strong><AnimatedNumber value={projectsCount} /></strong>
              </div>
              <div>
                <span>Certifications</span>
                <strong><AnimatedNumber value={certificationsCount} /></strong>
              </div>
              <div>
                <span>Internships</span>
                <strong><AnimatedNumber value={internshipsCount} /></strong>
              </div>
            </section>

            {/* Career Progress Overview */}
            <section className="career-progress-section">
              <div className="career-progress-heading">
                <div>
                  <span>YOUR DEVELOPMENT</span>
                  <h2>Career Progress Overview</h2>
                  <p>Track your progress towards your career goals.</p>
                </div>
              </div>

              <div className="career-progress-grid">
                {careerProgressMetrics.map((item) => (
                  <div className="career-progress-card" key={item.label}>
                    <div className="career-progress-ring">
                      <svg viewBox="0 0 120 120" role="img"
                        aria-label={`${item.label}: ${item.progress}% complete`}>
                        <circle
                          className="career-ring-track"
                          cx="60"
                          cy="60"
                          r="46"
                        />
                        <circle
                          className="career-ring-value"
                          cx="60"
                          cy="60"
                          r="46"
                          style={{
                            stroke: item.color,
                            "--ring-progress": `${(item.progress / 100) * 289} 289`
                          }}
                        />
                      </svg>
                      <div className="career-ring-center">
                        <strong>{item.progress}%</strong>
                        <span>Progress</span>
                      </div>
                    </div>

                    <h3>{item.label}</h3>
                    <p>{item.value} / {item.target} {item.label === 'Skills' ? 'skills' : item.label.toLowerCase()}</p>
                  </div>
                ))}
              </div>
            </section>

            {/* Job Recommendations */}
            <section
              className="dashboard-saved-resumes"
              id="job-recommendations"
            >
              <div className="saved-resumes-heading">
                <div>
                  <span className="saved-resumes-eyebrow">
                    CAREER MATCH
                  </span>
                  <h2>Your Job Recommendations</h2>
                  <p>
                    Career paths and skills suggested from your current profile.
                  </p>
                </div>
              </div>

              {recommendationsLoading && (
                <div className="dashboard-card">
                  <h3>Finding suitable career paths...</h3>
                  <p>Checking your profile and assessment details.</p>
                </div>
              )}

              {!recommendationsLoading && recommendationsError && (
                <div className="dashboard-card" role="alert">
                  <h3>Recommendations unavailable</h3>
                  <p>{recommendationsError}</p>
                  <button
                    type="button"
                    className="saved-resume-create"
                    onClick={() => {
                      if (student?.id) {
                        setRecommendationsError('')
                        setRecommendationsLoading(true)
                        api.getRecommendations(student.id)
                          .then(setRecommendations)
                          .catch((err) =>
                            setRecommendationsError(
                              err.message || 'Could not load job recommendations'
                            )
                          )
                          .finally(() => setRecommendationsLoading(false))
                      }
                    }}
                  >
                    Try Again
                  </button>
                </div>
              )}

              {!recommendationsLoading &&
                !recommendationsError &&
                recommendations && (
                  <div className="saved-resumes-grid">
                    <article className="dashboard-card saved-resume-card">
                      <div className="dashboard-card-top">
                        <span>YOUR PRIMARY MATCH</span>
                      </div>
                      <h3>{recommendations.primaryCareer || 'Software Developer'}</h3>
                      <p>{recommendations.reason || 'Based on your current profile.'}</p>
                    </article>

                    <article className="dashboard-card saved-resume-card">
                      <div className="dashboard-card-top">
                        <span>RECOMMENDED CAREERS</span>
                      </div>
                      {Array.isArray(recommendations.recommendedCareers) &&
                      recommendations.recommendedCareers.length > 0 ? (
                        <ul>
                          {recommendations.recommendedCareers.map((career) => (
                            <li key={career}>{career}</li>
                          ))}
                        </ul>
                      ) : (
                        <p>No career roles available yet.</p>
                      )}
                    </article>

                    <article className="dashboard-card saved-resume-card">
                      <div className="dashboard-card-top">
                        <span>SKILLS TO LEARN</span>
                      </div>
                      {Array.isArray(recommendations.recommendedSkills) &&
                      recommendations.recommendedSkills.length > 0 ? (
                        <ul>
                          {recommendations.recommendedSkills.map((skill) => (
                            <li key={skill}>{skill}</li>
                          ))}
                        </ul>
                      ) : (
                        <p>No skill suggestions available.</p>
                      )}
                    </article>

                    <article className="dashboard-card saved-resume-card">
                      <div className="dashboard-card-top">
                        <span>YOUR SKILL GAPS</span>
                      </div>
                      {Array.isArray(recommendations.skillGaps) &&
                      recommendations.skillGaps.length > 0 ? (
                        <ul>
                          {recommendations.skillGaps.map((skill) => (
                            <li key={skill}>{skill}</li>
                          ))}
                        </ul>
                      ) : (
                        <p>Great! No skill gaps were identified by the current rules.</p>
                      )}
                    </article>
                  </div>
                )}

              {!recommendationsLoading &&
                !recommendationsError &&
                !recommendations && (
                  <div className="dashboard-card">
                    <h3>Recommendations not available yet</h3>
                    <p>
                      Complete your profile and career assessment to get more
                      relevant suggestions.
                    </p>
                  </div>
                )}
            </section>

            {/* My Saved Resumes */}
            <section className="dashboard-saved-resumes" id="saved-resumes">
              <div className="saved-resumes-heading">
                <div>
                  <span className="saved-resumes-eyebrow">
                    YOUR DOCUMENTS
                  </span>
                  <h2>My Saved Resumes</h2>
                  <p>
                    Find the resumes you have saved to CareerForge.
                  </p>
                </div>

                <Link
                  to="/resume-builder"
                  className="saved-resume-create"
                >
                  + Create Resume
                </Link>
              </div>

              {resumesError && (
                <div className="dashboard-card">
                  <p role="alert">{resumesError}</p>
                  <button
                    type="button"
                    className="saved-resume-create"
                    onClick={() => window.location.reload()}
                  >
                    Try Again
                  </button>
                </div>
              )}

              {deleteError && (
                <div className="dashboard-card" role="alert">
                  <p>{deleteError}</p>
                  <button
                    type="button"
                    className="saved-resume-create"
                    onClick={() => setDeleteError('')}
                  >
                    Dismiss
                  </button>
                </div>
              )}

              {!resumesError && savedResumes.length === 0 && (
                <div className="dashboard-card dashboard-empty-state">
                  <h3>No saved resumes yet</h3>
                  <p>
                    Create your resume and use Save Resume to keep
                    a copy in your CareerForge account.
                  </p>
                  <Link to="/resume-builder">
                    Create Your First Resume â†’
                  </Link>
                </div>
              )}

              {!resumesError && savedResumes.length > 0 && (
                <div className="saved-resumes-grid">
                  {savedResumes.map((resume) => (
                    <article
                      className="dashboard-card saved-resume-card"
                      key={resume.id}
                    >
                      <div className="saved-resume-icon">
                        <span>PDF</span>
                      </div>

                      <div className="saved-resume-details">
                        <h3>
                          {resume.fullName?.trim() ||
                            `Resume #${resume.id}`}
                        </h3>

                        <p>
                          {resume.degree?.trim() ||
                            'Professional Resume'}
                        </p>

                        <span className="saved-resume-date">
                          Saved: {formatDate(resume.createdAt)}
                        </span>
                      </div>

                      <div className="saved-resume-actions">
                        <button
                          type="button"
                          className="saved-resume-open"
                          disabled={deletingResumeId !== null}
                          onClick={() =>
                            navigate('/resume-builder', {
                              state: { resumeId: resume.id }
                            })
                          }
                        >
                          Open Resume â†’
                        </button>

                        <button
                          type="button"
                          className="saved-resume-delete"
                          disabled={deletingResumeId !== null}
                          onClick={() => handleDeleteResume(resume)}
                        >
                          {deletingResumeId === resume.id
                            ? 'Deleting...'
                            : 'Delete'}
                        </button>
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </section>
          </>
        )}
      </section>
    </main>
  )
}

export default Dashboard



