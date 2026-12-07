import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

function Home() {
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false)

  const [feedback, setFeedback] = useState({
    name: '',
    email: '',
    feedbackType: 'General Feedback',
    message: ''
  })

  const [feedbackStatus, setFeedbackStatus] = useState({
    loading: false,
    success: '',
    error: ''
  })

  const handleFeedbackChange = (event) => {
    const { name, value } = event.target
    setFeedback((previous) => ({ ...previous, [name]: value }))
  }

  const handleFeedbackSubmit = async (event) => {
    event.preventDefault()

    setFeedbackStatus({ loading: true, success: '', error: '' })

    try {
      const message = await api.submitFeedback(feedback)
      setFeedback({
        name: '',
        email: '',
        feedbackType: 'General Feedback',
        message: ''
      })
      setFeedbackStatus({
        loading: false,
        success: message,
        error: ''
      })
    } catch (error) {
      setFeedbackStatus({
        loading: false,
        success: '',
        error: error.message || 'Unable to submit feedback. Please try again.'
      })
    }
  }

  return (
    <main className="home-page">
      {/* NAVBAR */}
      <nav className="navbar">
        <Link to="/" className="brand">
          <span className="home-logo-mark">CF</span>
          CareerForge
        </Link>

        <button
          type="button"
          className="mobile-menu-toggle"
          aria-label={isMobileMenuOpen ? 'Close navigation menu' : 'Open navigation menu'}
          aria-expanded={isMobileMenuOpen}
          onClick={() => setIsMobileMenuOpen((previous) => !previous)}
        >
          <span></span>
          <span></span>
          <span></span>
        </button>

        <div className={`nav-links ${isMobileMenuOpen ? 'is-open' : ''}`}>
          <a href="#features" onClick={() => setIsMobileMenuOpen(false)}>Features</a>
          <a href="#contact" onClick={() => setIsMobileMenuOpen(false)}>Connect</a>
          <a href="#how-it-works" onClick={() => setIsMobileMenuOpen(false)}>How It Works</a>
          <Link to="/login" onClick={() => setIsMobileMenuOpen(false)}>Login</Link>
          <Link to="/register" className="nav-button" onClick={() => setIsMobileMenuOpen(false)}>Get Started</Link>
        </div>
      </nav>
      {/* HERO */}
      <section className="hero-section">
        <div className="hero-content">
          <span className="home-eyebrow">Your Career. Your Future.</span>

          <h1>
            Don't just dream about your future.
            <span className="home-gradient-text"> Build it.</span>
          </h1>

          <p>
            Your skills deserve to be seen. Your ambitions deserve a direction.
            CareerForge helps you build your profile, explore career paths and
            take meaningful steps towards your professional future.
          </p>

          <div className="home-hero-actions">
            <Link to="/register" className="home-primary-button">
              Create Your Free Profile
            </Link>
            <Link to="/login" className="home-secondary-button">
              Already have an account?
            </Link>
          </div>

          <div className="home-trust-note">
            Start where you are. Build one step at a time.
          </div>
        </div>

        {/* ILLUSTRATIVE DASHBOARD PREVIEW */}
        <div className="home-preview-wrap">
          <div className="home-preview-glow" />

          <div className="home-dashboard-preview">
            <div className="home-preview-topbar">
              <div className="home-preview-brand">
                <span className="home-preview-brand-mark">CF</span>
                CareerForge
              </div>
              <span className="home-preview-label">PRODUCT PREVIEW</span>
            </div>

            <div className="home-preview-welcome">
              <h3>Welcome back, Alex!</h3>
              <p>Here's your career development overview.</p>
            </div>

            <div className="home-preview-stats">
              <div className="home-stat-card">
                <span className="home-stat-label">Profile Completion</span>
                <span className="home-stat-value">85%</span>
                <span className="home-stat-change">Your profile journey</span>
              </div>
              <div className="home-stat-card">
                <span className="home-stat-label">Skills</span>
                <span className="home-stat-value">08</span>
                <span className="home-stat-change">Skills showcased</span>
              </div>
              <div className="home-stat-card">
                <span className="home-stat-label">Projects</span>
                <span className="home-stat-value">04</span>
                <span className="home-stat-change">Projects added</span>
              </div>
            </div>

            <div className="home-preview-main">
              <div className="home-preview-card">
                <h4>Career Progress</h4>
                <p className="home-preview-card-subtitle">Illustrative growth overview</p>
                <div className="home-chart" aria-label="Illustrative career progress chart">
                  <span className="home-chart-bar" style={{ height: '35%' }} />
                  <span className="home-chart-bar" style={{ height: '48%' }} />
                  <span className="home-chart-bar" style={{ height: '42%' }} />
                  <span className="home-chart-bar" style={{ height: '68%' }} />
                  <span className="home-chart-bar" style={{ height: '58%' }} />
                  <span className="home-chart-bar" style={{ height: '82%' }} />
                  <span className="home-chart-bar" style={{ height: '95%' }} />
                </div>
                <div className="home-chart-labels">
                  <span>Jan</span><span>Feb</span><span>Mar</span>
                  <span>Apr</span><span>May</span><span>Jun</span><span>Jul</span>
                </div>
              </div>

              <div className="home-preview-card">
                <h4>Profile Strength</h4>
                <div className="home-profile-score">
                  <span>85%</span>
                </div>
                <div className="home-score-caption">Profile completion</div>
              </div>
            </div>

            <div className="home-preview-bottom">
              <div className="home-preview-card">
                <h4>Your Career Roadmap</h4>
                <div className="home-preview-list">
                  <div className="home-preview-list-item">
                    <span className="home-list-dot" />
                    Build your profile
                  </div>
                  <div className="home-preview-list-item">
                    <span className="home-list-dot" />
                    Develop your skills
                  </div>
                  <div className="home-preview-list-item">
                    <span className="home-list-dot" />
                    Prepare for opportunities
                  </div>
                </div>
              </div>

              <div className="home-preview-card">
                <h4>Keep Growing</h4>
                <div className="home-preview-list">
                  <div className="home-preview-list-item">
                    <span className="home-list-dot" />
                    Explore career paths
                  </div>
                  <div className="home-preview-list-item">
                    <span className="home-list-dot" />
                    Organize achievements
                  </div>
                  <div className="home-preview-list-item">
                    <span className="home-list-dot" />
                    Track your progress
                  </div>
                </div>
              </div>
            </div>

            <p className="home-preview-footnote">
              Illustrative dashboard · Sample data only · Not a live account
            </p>
          </div>
        </div>
      </section>

      {/* CAREER JOURNEY */}
      <section className="home-section" id="career-journey">
        <div className="home-section-heading">
          <span className="home-section-eyebrow">YOUR CAREER JOURNEY</span>
          <h2>Build your future, one step at a time.</h2>
          <p>Every meaningful career starts with a small step. CareerForge helps you keep moving forward.</p>
        </div>

        <div className="home-feature-grid">
          <article className="home-feature-card">
            <div className="home-feature-icon">01</div>
            <h3>Build Your Profile</h3>
            <p>Bring your education, skills, projects and achievements together in one professional profile.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">02</div>
            <h3>Discover Your Direction</h3>
            <p>Explore your interests, understand your strengths and discover possible career paths.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">03</div>
            <h3>Keep Growing</h3>
            <p>Strengthen your skills, work on projects and keep improving your professional journey.</p>
          </article>
        </div>
      </section>

      {/* FEATURES */}
      <section className="home-section" id="features">
        <div className="home-section-heading">
          <span className="home-section-eyebrow">CAREERFORGE FEATURES</span>
          <h2>Everything you need to move forward.</h2>
          <p>Bring your career essentials together and take the next step with confidence.</p>
        </div>

        <div className="home-feature-grid">
          <article className="home-feature-card">
            <div className="home-feature-icon">01</div>
            <h3>Student Profile</h3>
            <p>Organize your education, skills, projects and achievements in one place.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">02</div>
            <h3>Career Assessment</h3>
            <p>Reflect on your interests and strengths to explore suitable career directions.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">03</div>
            <h3>Career Growth</h3>
            <p>Identify skill gaps and focus on the areas that can help you grow professionally.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">04</div>
            <h3>Career Planning</h3>
            <p>Organize your goals and turn your career ambitions into practical next steps.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">05</div>
            <h3>Professional Readiness</h3>
            <p>Present your skills, projects and experience with greater confidence.</p>
          </article>
          <article className="home-feature-card">
            <div className="home-feature-icon">06</div>
            <h3>One Career Platform</h3>
            <p>Keep your profile, career guidance, planning and professional resources together.</p>
          </article>
        </div>
      </section>

      {/* HOW IT WORKS */}
      <div className="home-workflow-section" id="how-it-works">
        <section className="home-section">
          <div className="home-section-heading">
            <span className="home-section-eyebrow">SIMPLE. FOCUSED. YOURS.</span>
            <h2>Your journey begins with one step.</h2>
            <p>You don't need to figure everything out today. Start small and keep moving forward.</p>
          </div>

          <div className="home-workflow-grid">
            <article className="home-workflow-step">
              <span className="home-step-number">STEP 01</span>
              <h3>Create</h3>
              <p>Build your profile by adding your education, skills, projects and achievements.</p>
            </article>
            <article className="home-workflow-step">
              <span className="home-step-number">STEP 02</span>
              <h3>Discover</h3>
              <p>Explore career assessment and guidance to understand paths aligned with your interests.</p>
            </article>
            <article className="home-workflow-step">
              <span className="home-step-number">STEP 03</span>
              <h3>Grow</h3>
              <p>Plan your next steps, strengthen your skills and keep your professional profile updated.</p>
            </article>
          </div>
        </section>
      </div>
      {/* MOTIVATION AND TECHNOLOGY */}
      <section className="home-section home-about-section" id="about">
        <div className="home-about-copy">
          <span className="home-section-eyebrow">A REMINDER FOR YOUR JOURNEY</span>
          <h2>You don't need a perfect beginning. You need a beginning.</h2>
          <p>
            Every professional journey starts somewhere. A skill learned, a
            project completed, a challenge faced or a goal written down.
            Celebrate your progress, stay curious and keep building.
          </p>
          <p>
            CareerForge is built to help students bring those steps together
            and take ownership of their career journey.
          </p>
        </div>

        <div className="home-tech-panel">
          <h3>Built with modern technologies</h3>
          <div className="home-tech-list">
            <span className="home-tech-tag">Java</span>
            <span className="home-tech-tag">Spring Boot</span>
            <span className="home-tech-tag">React</span>
            <span className="home-tech-tag">MySQL</span>
            <span className="home-tech-tag">REST APIs</span>
            <span className="home-tech-tag">JWT Security</span>
          </div>
        </div>
      </section>

      {/* FINAL CTA */}
      <section className="home-cta">
        <h2>Your future is worth investing in.</h2>
        <p>
          Take the first step today. Create your profile, bring your goals
          together and start building the career you want.
        </p>
        <Link to="/register" className="home-primary-button">
          Start Your Career Journey
        </Link>
      </section>

      {/* CONTACT & FEEDBACK */}
      <section className="contact-section" id="contact">
        <div className="contact-container">
          <div className="contact-info">
            <span className="contact-eyebrow">GET IN TOUCH</span>
            <h2>Let's build something meaningful.</h2>
            <p>
              Have a suggestion, found a bug, or want to collaborate?
              I'd love to hear from you. Share your thoughts with CareerForge.
            </p>

            <div className="contact-social-links">
              <a href="mailto:kamleshpurohit034@gmail.com">Email</a>
              <a href="https://github.com/kamleshpurohit14" target="_blank" rel="noreferrer">GitHub</a>
              <a href="https://www.linkedin.com/in/kamlesh-purohit-749245350/" target="_blank" rel="noreferrer">LinkedIn</a>
              <a href="https://kamleshpurohit14.github.io/new-portfolio/" target="_blank" rel="noreferrer">Portfolio</a>
            </div>
          </div>

          <form className="contact-form" onSubmit={handleFeedbackSubmit}>
            <h3>Send us your feedback</h3>

            <div className="contact-form-group">
              <label htmlFor="feedback-name">Your Name</label>
              <input
                id="feedback-name"
                type="text"
                name="name"
                placeholder="Enter your name"
                value={feedback.name}
                onChange={handleFeedbackChange}
                maxLength={100}
                required
              />
            </div>

            <div className="contact-form-group">
              <label htmlFor="feedback-email">Email Address</label>
              <input
                id="feedback-email"
                type="email"
                name="email"
                placeholder="Enter your email"
                value={feedback.email}
                onChange={handleFeedbackChange}
                maxLength={150}
                required
              />
            </div>

            <div className="contact-form-group">
              <label htmlFor="feedback-type">Feedback Type</label>
              <select
                id="feedback-type"
                name="feedbackType"
                value={feedback.feedbackType}
                onChange={handleFeedbackChange}
                required
              >
                <option value="Suggestion">Suggestion</option>
                <option value="Bug Report">Bug Report</option>
                <option value="General Feedback">General Feedback</option>
                <option value="Collaboration">Collaboration</option>
              </select>
            </div>

            <div className="contact-form-group">
              <label htmlFor="feedback-message">Your Message</label>
              <textarea
                id="feedback-message"
                name="message"
                placeholder="Write your message here..."
                value={feedback.message}
                onChange={handleFeedbackChange}
                maxLength={2000}
                rows={5}
                required
              />
            </div>

            {feedbackStatus.success && (
              <p className="feedback-success" role="status">
                {feedbackStatus.success}
              </p>
            )}

            {feedbackStatus.error && (
              <p className="feedback-error" role="alert">
                {feedbackStatus.error}
              </p>
            )}

            <button
              type="submit"
              className="contact-submit-button"
              disabled={feedbackStatus.loading}
            >
              {feedbackStatus.loading ? 'Sending...' : 'Send Feedback'}
            </button>
          </form>
        </div>
      </section>

      {/* FOOTER */}
      <footer className="home-footer home-footer-expanded">
        <div className="home-footer-main">
          <div className="home-footer-column home-footer-about">
            <div className="home-footer-brand">CareerForge</div>
            <p>Your personal career companion. Build your profile, showcase your skills and take the next step towards your future.</p>
          </div>

          <div className="home-footer-column">
            <h4>Product</h4>
            <a href="#features">Student Profile</a>
            <a href="#features">Career Assessment</a>
            <a href="#features">Career Growth</a>
          </div>

          <div className="home-footer-column">
            <h4>Resources</h4>
            <Link to="/resume-builder">Resume Builder</Link>
            <Link to="/career-roadmap">Career Roadmap</Link>
            <Link to="/assessment">Career Assessment</Link>
          </div>

          <div className="home-footer-column">
            <h4>Let's Connect</h4>
            <a href="https://github.com/kamleshpurohit14" target="_blank" rel="noreferrer">GitHub</a>
            <a href="https://www.linkedin.com/in/kamlesh-purohit-749245350/" target="_blank" rel="noreferrer">LinkedIn</a>
            <a href="https://kamleshpurohit14.github.io/new-portfolio/" target="_blank" rel="noreferrer">Portfolio</a>
            <a href="mailto:kamleshpurohit034@gmail.com">Email Me</a>
          </div>
        </div>

        <div className="home-footer-bottom">
          <p>© {new Date().getFullYear()} CareerForge. All rights reserved.</p>
          <p>Designed &amp; Developed by Kamlesh Purohit</p>
          <span>Build your future, one step at a time.</span>
        </div>
      </footer>
    </main>
  )
}

export default Home
