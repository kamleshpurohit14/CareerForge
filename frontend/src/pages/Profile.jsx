import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../services/api'

const API_BASE_URL = 'http://localhost:8080'

function Profile() {
  const navigate = useNavigate()
  const email = localStorage.getItem('email')

  const [studentId, setStudentId] = useState(null)
  const [profilePhotoUrl, setProfilePhotoUrl] = useState('')
  const [photoPreview, setPhotoPreview] = useState('')
  const [photoSaving, setPhotoSaving] = useState(false)

  const [formData, setFormData] = useState({
    fullName: '',
    email: email || '',
    phone: '',
    college: '',
    branch: '',
    semester: '',
    cgpa: '',
    careerGoal: ''
  })

  const [education, setEducation] = useState([])
  const [educationForm, setEducationForm] = useState({
    degree: '',
    institution: '',
    specialization: '',
    passingYear: ''
  })

  const [skills, setSkills] = useState([])
  const [skillForm, setSkillForm] = useState({
    name: '',
    level: ''
  })

  const [projects, setProjects] = useState([])
  const [projectForm, setProjectForm] = useState({
    title: '',
    description: '',
    technologies: '',
    githubUrl: '',
    liveUrl: ''
  })

  const [internships, setInternships] = useState([])
  const [internshipForm, setInternshipForm] = useState({
    companyName: '',
    role: '',
    location: '',
    startDate: '',
    endDate: '',
    description: '',
    technologies: '',
    certificateUrl: ''
  })

  const [certifications, setCertifications] = useState([])
  const [certificationForm, setCertificationForm] = useState({
    name: '',
    issuingOrganization: '',
    issueDate: '',
    credentialId: '',
    credentialUrl: ''
  })

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [educationSaving, setEducationSaving] = useState(false)
  const [skillSaving, setSkillSaving] = useState(false)
  const [projectSaving, setProjectSaving] = useState(false)
  const [improvingDescription, setImprovingDescription] = useState(false)
  const [internshipSaving, setInternshipSaving] = useState(false)
  const [certificationSaving, setCertificationSaving] = useState(false)

  const [editingEducationId, setEditingEducationId] = useState(null)
  const [editingSkillId, setEditingSkillId] = useState(null)
  const [editingProjectId, setEditingProjectId] = useState(null)
  const [editingInternshipId, setEditingInternshipId] = useState(null)
  const [editingCertificationId, setEditingCertificationId] = useState(null)

  useEffect(() => {
    const loadProfile = async () => {
      if (!email) {
        navigate('/login')
        return
      }

      try {
        const student = await api.getStudentByEmail(email)

        setStudentId(student.id)

        setFormData({
          fullName: student.fullName || '',
          email: student.email || email,
          phone: student.phone || '',
          college: student.college || '',
          branch: student.branch || '',
          semester: student.semester ?? '',
          cgpa: student.cgpa ?? '',
          careerGoal: student.careerGoal || ''
        })

        if (student.profilePhotoUrl) {
          const photoUrl = `${API_BASE_URL}${student.profilePhotoUrl}`
          setProfilePhotoUrl(photoUrl)
          setPhotoPreview(photoUrl)
        }

        setEducation(student.education || [])
        setSkills(student.skills || [])

        const studentProjects =
          await api.getProjectsByStudentId(student.id)

        setProjects(studentProjects || [])

        const studentInternships =
          await api.getInternshipsByStudentId(student.id)

        setInternships(studentInternships || [])

        const studentCertifications =
          await api.getCertificationsByStudentId(student.id)

        setCertifications(studentCertifications || [])
      } catch (err) {
        if (!err.message.toLowerCase().includes('student not found')) {
          setError(err.message || 'Failed to load profile')
        }
      } finally {
        setLoading(false)
      }
    }

    loadProfile()
  }, [email, navigate])

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    })
  }

  const handlePhotoChange = async (e) => {
    const file = e.target.files?.[0]

    if (!file) {
      return
    }

    if (!file.type.startsWith('image/')) {
      setError('Please select a valid image file.')
      return
    }

    if (file.size > 5 * 1024 * 1024) {
      setError('Profile photo must be smaller than 5 MB.')
      return
    }

    if (!studentId) {
      setError('Please save your profile before uploading a photo.')
      return
    }

    setError('')

    const previewUrl = URL.createObjectURL(file)
    setPhotoPreview(previewUrl)
    setPhotoSaving(true)

    try {
      const updatedStudent = await api.uploadProfilePhoto(
        studentId,
        file
      )

      if (updatedStudent.profilePhotoUrl) {
        const savedPhotoUrl =
          `${API_BASE_URL}${updatedStudent.profilePhotoUrl}`

        setProfilePhotoUrl(savedPhotoUrl)
        setPhotoPreview(savedPhotoUrl)
      }
    } catch (err) {
      setPhotoPreview(profilePhotoUrl)
      setError(err.message || 'Failed to upload profile photo')
    } finally {
      setPhotoSaving(false)
      URL.revokeObjectURL(previewUrl)
      e.target.value = ''
    }
  }

  const handleEducationChange = (e) => {
    setEducationForm({
      ...educationForm,
      [e.target.name]: e.target.value
    })
  }

  const handleSkillChange = (e) => {
    setSkillForm({
      ...skillForm,
      [e.target.name]: e.target.value
    })
  }

  const handleProjectChange = (e) => {
    setProjectForm({
      ...projectForm,
      [e.target.name]: e.target.value
    })
  }

  const handleImproveProjectDescription = async () => {
    const title = projectForm.title.trim()
    const description = projectForm.description.trim()

    if (!title || !description) {
      setError('Please enter project title and description before using AI.')
      return
    }

    setError('')
    setImprovingDescription(true)

    try {
      const improvedDescription = await api.improveProjectDescription({
        projectName: title,
        description
      })

      if (typeof improvedDescription !== 'string' || !improvedDescription.trim()) {
        throw new Error('AI returned an empty project description.')
      }

      setProjectForm((currentForm) => ({
        ...currentForm,
        description: improvedDescription.trim()
      }))
    } catch (err) {
      setError(err.message || 'Failed to improve project description with AI.')
    } finally {
      setImprovingDescription(false)
    }
  }

  const handleInternshipChange = (e) => {
    setInternshipForm({
      ...internshipForm,
      [e.target.name]: e.target.value
    })
  }

  const handleCertificationChange = (e) => {
    setCertificationForm({
      ...certificationForm,
      [e.target.name]: e.target.value
    })
  }

  /*
   * Save Profile
   *
   * Name + Email are the minimum information shown as required
   * on the frontend.
   *
   * Numeric fields remain null when the user leaves them blank.
   * This prevents blank values from becoming 0.
   */
  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (!formData.fullName.trim()) {
      setError('Please enter your full name.')
      return
    }

    if (!formData.email.trim()) {
      setError('Please enter your email address.')
      return
    }

    setSaving(true)

    try {
      const student = {
        fullName: formData.fullName.trim(),
        email: formData.email.trim(),
        phone: formData.phone.trim(),
        college: formData.college.trim(),
        branch: formData.branch.trim(),
        semester:
          formData.semester === ''
            ? null
            : Number(formData.semester),
        cgpa:
          formData.cgpa === ''
            ? null
            : Number(formData.cgpa),
        careerGoal: formData.careerGoal.trim()
      }

      if (studentId) {
        await api.updateStudent(studentId, student)
      } else {
        const createdStudent = await api.createStudent(student)
        setStudentId(createdStudent.id)
      }

      /*
       * Keep the saved email synchronized.
       * Dashboard uses this email to load the student.
       */
      const currentEmail = localStorage.getItem('email') || ''

      if (currentEmail.toLowerCase() !== student.email.toLowerCase()) {
        const authData = await api.updateEmail(student.email)

        localStorage.setItem('token', authData.token)
        localStorage.setItem('email', authData.email)
        localStorage.setItem('role', authData.role)
      }

      navigate('/dashboard')
    } catch (err) {
      setError(err.message || 'Failed to save profile')
    } finally {
      setSaving(false)
    }
  }

  const handleAddEducation = async () => {
    if (!studentId) {
      setError('Please save your profile before adding education.')
      return
    }

    setError('')
    setEducationSaving(true)

    try {
      const educationData = {
        ...educationForm,
        passingYear:
          educationForm.passingYear === ''
            ? null
            : Number(educationForm.passingYear)
      }

      if (editingEducationId) {
        const updatedEducation = await api.updateEducation(
          editingEducationId,
          educationData
        )

        setEducation(
          education.map((item) =>
            item.id === editingEducationId
              ? updatedEducation
              : item
          )
        )

        setEditingEducationId(null)
      } else {
        const createdEducation = await api.createEducation(
          studentId,
          educationData
        )

        setEducation([...education, createdEducation])
      }

      setEducationForm({
        degree: '',
        institution: '',
        specialization: '',
        passingYear: ''
      })
    } catch (err) {
      setError(err.message || 'Failed to save education')
    } finally {
      setEducationSaving(false)
    }
  }

  const handleEditEducation = (item) => {
    setEditingEducationId(item.id)

    setEducationForm({
      degree: item.degree || '',
      institution: item.institution || '',
      specialization: item.specialization || '',
      passingYear: item.passingYear || ''
    })

    setError('')
  }

  const handleCancelEducationEdit = () => {
    setEditingEducationId(null)

    setEducationForm({
      degree: '',
      institution: '',
      specialization: '',
      passingYear: ''
    })

    setError('')
  }

  const handleDeleteEducation = async (id) => {
    setError('')

    try {
      await api.deleteEducation(id)

      setEducation(
        education.filter((item) => item.id !== id)
      )

      if (editingEducationId === id) {
        handleCancelEducationEdit()
      }
    } catch (err) {
      setError(err.message || 'Failed to delete education')
    }
  }

  const handleAddSkill = async () => {
    if (!studentId) {
      setError('Please save your profile before adding skills.')
      return
    }

    if (!skillForm.name.trim() || !skillForm.level) {
      setError('Please enter skill name and select skill level.')
      return
    }

    setError('')
    setSkillSaving(true)

    try {
      const skillData = {
        name: skillForm.name.trim(),
        level: skillForm.level
      }

      if (editingSkillId) {
        const updatedSkill = await api.updateSkill(
          editingSkillId,
          skillData
        )

        setSkills(
          skills.map((item) =>
            item.id === editingSkillId
              ? updatedSkill
              : item
          )
        )

        setEditingSkillId(null)
      } else {
        const createdSkill = await api.createSkill(
          studentId,
          skillData
        )

        setSkills([...skills, createdSkill])
      }

      setSkillForm({
        name: '',
        level: ''
      })
    } catch (err) {
      setError(err.message || 'Failed to save skill')
    } finally {
      setSkillSaving(false)
    }
  }

  const handleEditSkill = (item) => {
    setEditingSkillId(item.id)

    setSkillForm({
      name: item.name || '',
      level: item.level || ''
    })

    setError('')
  }

  const handleCancelSkillEdit = () => {
    setEditingSkillId(null)

    setSkillForm({
      name: '',
      level: ''
    })

    setError('')
  }

  const handleDeleteSkill = async (id) => {
    setError('')

    try {
      await api.deleteSkill(id)

      setSkills(
        skills.filter((item) => item.id !== id)
      )

      if (editingSkillId === id) {
        handleCancelSkillEdit()
      }
    } catch (err) {
      setError(err.message || 'Failed to delete skill')
    }
  }

  const handleAddProject = async () => {
    if (!studentId) {
      setError('Please save your profile before adding projects.')
      return
    }

    if (
      !projectForm.title.trim() ||
      !projectForm.description.trim()
    ) {
      setError('Please enter project title and description.')
      return
    }

    setError('')
    setProjectSaving(true)

    try {
      const projectData = {
        title: projectForm.title.trim(),
        description: projectForm.description.trim(),
        technologies: projectForm.technologies.trim(),
        githubUrl: projectForm.githubUrl.trim(),
        liveUrl: projectForm.liveUrl.trim()
      }

      if (editingProjectId) {
        const updatedProject = await api.updateProject(
          editingProjectId,
          projectData
        )

        setProjects(
          projects.map((item) =>
            item.id === editingProjectId
              ? updatedProject
              : item
          )
        )

        setEditingProjectId(null)
      } else {
        const createdProject = await api.createProject(
          studentId,
          projectData
        )

        setProjects([...projects, createdProject])
      }

      setProjectForm({
        title: '',
        description: '',
        technologies: '',
        githubUrl: '',
        liveUrl: ''
      })
    } catch (err) {
      setError(err.message || 'Failed to save project')
    } finally {
      setProjectSaving(false)
    }
  }

  const handleEditProject = (item) => {
    setEditingProjectId(item.id)

    setProjectForm({
      title: item.title || '',
      description: item.description || '',
      technologies: item.technologies || '',
      githubUrl: item.githubUrl || '',
      liveUrl: item.liveUrl || ''
    })

    setError('')
  }

  const handleCancelProjectEdit = () => {
    setEditingProjectId(null)

    setProjectForm({
      title: '',
      description: '',
      technologies: '',
      githubUrl: '',
      liveUrl: ''
    })

    setError('')
  }

  const handleDeleteProject = async (id) => {
    setError('')

    try {
      await api.deleteProject(id)

      setProjects(
        projects.filter((item) => item.id !== id)
      )

      if (editingProjectId === id) {
        handleCancelProjectEdit()
      }
    } catch (err) {
      setError(err.message || 'Failed to delete project')
    }
  }

  const handleAddInternship = async () => {
    if (!studentId) {
      setError('Please save your profile before adding internships.')
      return
    }

    if (
      !internshipForm.companyName.trim() ||
      !internshipForm.role.trim()
    ) {
      setError('Please enter company name and internship role.')
      return
    }

    setError('')
    setInternshipSaving(true)

    try {
      const internshipData = {
        companyName: internshipForm.companyName.trim(),
        role: internshipForm.role.trim(),
        location: internshipForm.location.trim(),
        startDate: internshipForm.startDate,
        endDate: internshipForm.endDate,
        description: internshipForm.description.trim(),
        technologies: internshipForm.technologies.trim(),
        certificateUrl: internshipForm.certificateUrl.trim()
      }

      if (editingInternshipId) {
        const updatedInternship = await api.updateInternship(
          editingInternshipId,
          internshipData
        )

        setInternships(
          internships.map((item) =>
            item.id === editingInternshipId
              ? updatedInternship
              : item
          )
        )

        setEditingInternshipId(null)
      } else {
        const createdInternship = await api.createInternship(
          studentId,
          internshipData
        )

        setInternships([
          ...internships,
          createdInternship
        ])
      }

      setInternshipForm({
        companyName: '',
        role: '',
        location: '',
        startDate: '',
        endDate: '',
        description: '',
        technologies: '',
        certificateUrl: ''
      })
    } catch (err) {
      setError(err.message || 'Failed to save internship')
    } finally {
      setInternshipSaving(false)
    }
  }

  const handleEditInternship = (item) => {
    setEditingInternshipId(item.id)

    setInternshipForm({
      companyName: item.companyName || '',
      role: item.role || '',
      location: item.location || '',
      startDate: item.startDate || '',
      endDate: item.endDate || '',
      description: item.description || '',
      technologies: item.technologies || '',
      certificateUrl: item.certificateUrl || ''
    })

    setError('')
  }

  const handleCancelInternshipEdit = () => {
    setEditingInternshipId(null)

    setInternshipForm({
      companyName: '',
      role: '',
      location: '',
      startDate: '',
      endDate: '',
      description: '',
      technologies: '',
      certificateUrl: ''
    })

    setError('')
  }

  const handleDeleteInternship = async (id) => {
    setError('')

    try {
      await api.deleteInternship(id)

      setInternships(
        internships.filter((item) => item.id !== id)
      )

      if (editingInternshipId === id) {
        handleCancelInternshipEdit()
      }
    } catch (err) {
      setError(err.message || 'Failed to delete internship')
    }
  }

  const handleAddCertification = async () => {
    if (!studentId) {
      setError('Please save your profile before adding certifications.')
      return
    }

    if (
      !certificationForm.name.trim() ||
      !certificationForm.issuingOrganization.trim()
    ) {
      setError(
        'Please enter certification name and issuing organization.'
      )
      return
    }

    setError('')
    setCertificationSaving(true)

    try {
      const certificationData = {
        name: certificationForm.name.trim(),
        issuingOrganization:
          certificationForm.issuingOrganization.trim(),
        issueDate: certificationForm.issueDate,
        credentialId: certificationForm.credentialId.trim(),
        credentialUrl: certificationForm.credentialUrl.trim()
      }

      if (editingCertificationId) {
        const updatedCertification =
          await api.updateCertification(
            editingCertificationId,
            certificationData
          )

        setCertifications(
          certifications.map((item) =>
            item.id === editingCertificationId
              ? updatedCertification
              : item
          )
        )

        setEditingCertificationId(null)
      } else {
        const createdCertification =
          await api.createCertification(
            studentId,
            certificationData
          )

        setCertifications([
          ...certifications,
          createdCertification
        ])
      }

      setCertificationForm({
        name: '',
        issuingOrganization: '',
        issueDate: '',
        credentialId: '',
        credentialUrl: ''
      })
    } catch (err) {
      setError(err.message || 'Failed to save certification')
    } finally {
      setCertificationSaving(false)
    }
  }

  const handleEditCertification = (item) => {
    setEditingCertificationId(item.id)

    setCertificationForm({
      name: item.name || '',
      issuingOrganization:
        item.issuingOrganization || '',
      issueDate: item.issueDate || '',
      credentialId: item.credentialId || '',
      credentialUrl: item.credentialUrl || ''
    })

    setError('')
  }

  const handleCancelCertificationEdit = () => {
    setEditingCertificationId(null)

    setCertificationForm({
      name: '',
      issuingOrganization: '',
      issueDate: '',
      credentialId: '',
      credentialUrl: ''
    })

    setError('')
  }

  const handleDeleteCertification = async (id) => {
    setError('')

    try {
      await api.deleteCertification(id)

      setCertifications(
        certifications.filter((item) => item.id !== id)
      )

      if (editingCertificationId === id) {
        handleCancelCertificationEdit()
      }
    } catch (err) {
      setError(
        err.message || 'Failed to delete certification'
      )
    }
  }

  /*
   * Personalized greeting
   */
  const firstName = formData.fullName.trim()
    ? formData.fullName.trim().split(/\s+/)[0]
    : ''

  if (loading) {
    return (
      <main className="profile-page">
        <nav className="dashboard-navbar">
          <Link to="/dashboard" className="brand">
            CareerForge
          </Link>
        </nav>

        <section className="profile-content">
          <div className="profile-heading">
            <span>Student Profile</span>
            <h1>Loading your profile...</h1>
            <p>
              Fetching your information from CareerForge.
            </p>
          </div>
        </section>
      </main>
    )
  }

  return (
    <main className="profile-page">

      <nav className="dashboard-navbar">
        <Link to="/dashboard" className="brand">
          CareerForge
        </Link>

        <Link
          to="/dashboard"
          className="dashboard-logout"
        >
          Dashboard
        </Link>
      </nav>

      <section className="profile-content">

        <div className="profile-heading">
          <span>Student Profile</span>

          <h1>
            Build your professional profile.
          </h1>

          <p>
            Add your personal, academic and career information
            to create your CareerForge profile.
          </p>
        </div>


        {/* =========================
            PERSONALIZED WELCOME
            ========================= */}

        {firstName && (
          <div className="profile-welcome-card">

            <span>CAREERFORGE</span>

            <h2>
              Welcome, {firstName}. Your career journey starts here.
            </h2>

            <p>
              Build your profile, track your growth, and take
              the next step toward your goals with CareerForge.
            </p>

          </div>
        )}


        {/* =========================
            PROFILE PHOTO
            ========================= */}

        <div className="profile-photo-card">

          <div className="profile-photo-preview">

            {photoPreview ? (
              <img
                src={photoPreview}
                alt="Profile"
                className="profile-photo-image"
              />
            ) : (
              <div className="profile-photo-placeholder">
                {formData.fullName
                  ? formData.fullName
                      .charAt(0)
                      .toUpperCase()
                  : 'U'}
              </div>
            )}

          </div>

          <div className="profile-photo-content">

            <span className="profile-photo-label">
              Profile Photo
            </span>

            <h2>
              Add your professional photo.
            </h2>

            <p>
              Upload a clear profile photo that can also be
              used later in your CareerForge resume.
            </p>

            <label className="profile-photo-button">

              {photoSaving
                ? 'Uploading Photo...'
                : 'Choose Photo'}

              <input
                type="file"
                accept="image/*"
                onChange={handlePhotoChange}
                disabled={photoSaving}
                hidden
              />

            </label>

            <span className="profile-photo-hint">
              JPG, PNG or WEBP · Maximum 5 MB
            </span>

          </div>

        </div>


        <form
          onSubmit={handleSubmit}
          className="profile-form"
        >

          {/* =========================
              PERSONAL INFORMATION
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>01</span>

              <div>
                <h2>Personal Information</h2>
                <p>
                  Start with the basics of your profile.
                </p>
              </div>

            </div>

            <div className="profile-form-grid">

              <label>
                Full Name

                <input
                  type="text"
                  name="fullName"
                  value={formData.fullName}
                  onChange={handleChange}
                  placeholder="Enter your full name"
                  required
                />
              </label>

              <label>
                Email Address

                <input
                  type="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  placeholder="you@example.com"
                  required
                />
              </label>

              <label>
                Phone Number

                <input
                  type="tel"
                  name="phone"
                  value={formData.phone}
                  onChange={handleChange}
                  placeholder="Enter your phone number"
                />
              </label>

            </div>

          </div>


          {/* =========================
              ACADEMIC INFORMATION
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>02</span>

              <div>
                <h2>Academic Information</h2>
                <p>
                  Add your current academic details when ready.
                </p>
              </div>

            </div>

            <div className="profile-form-grid">

              <label>
                College

                <input
                  type="text"
                  name="college"
                  value={formData.college}
                  onChange={handleChange}
                  placeholder="Enter your college"
                />
              </label>

              <label>
                Branch

                <input
                  type="text"
                  name="branch"
                  value={formData.branch}
                  onChange={handleChange}
                  placeholder="e.g. Computer Science"
                />
              </label>

              <label>
                Semester

                <select
                  name="semester"
                  value={formData.semester}
                  onChange={handleChange}
                >
                  <option value="">
                    Select semester
                  </option>

                  {[1, 2, 3, 4, 5, 6, 7, 8].map(
                    (semester) => (
                      <option
                        key={semester}
                        value={semester}
                      >
                        Semester {semester}
                      </option>
                    )
                  )}
                </select>
              </label>

              <label>
                CGPA

                <input
                  type="number"
                  name="cgpa"
                  value={formData.cgpa}
                  onChange={handleChange}
                  placeholder="e.g. 8.34"
                  min="0"
                  max="10"
                  step="0.01"
                />
              </label>

            </div>

          </div>


          {/* =========================
              EDUCATION
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>03</span>

              <div>
                <h2>Education</h2>
                <p>
                  Add your educational qualifications.
                </p>
              </div>

            </div>

            {education.length > 0 && (
              <div className="education-list">

                {education.map((item) => (
                  <div
                    key={item.id}
                    className="education-item"
                  >

                    <div>
                      <h3>{item.degree}</h3>
                      <p>{item.institution}</p>

                      <span>
                        {item.specialization} · {item.passingYear}
                      </span>
                    </div>

                    <div className="education-actions">

                      <button
                        type="button"
                        onClick={() =>
                          handleEditEducation(item)
                        }
                        className="education-edit"
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          handleDeleteEducation(item.id)
                        }
                        className="education-delete"
                      >
                        Delete
                      </button>

                    </div>

                  </div>
                ))}

              </div>
            )}

            <div className="profile-form-grid">

              <label>
                Degree

                <input
                  type="text"
                  name="degree"
                  value={educationForm.degree}
                  onChange={handleEducationChange}
                  placeholder="e.g. B.Tech"
                />
              </label>

              <label>
                Institution

                <input
                  type="text"
                  name="institution"
                  value={educationForm.institution}
                  onChange={handleEducationChange}
                  placeholder="Enter institution name"
                />
              </label>

              <label>
                Specialization

                <input
                  type="text"
                  name="specialization"
                  value={educationForm.specialization}
                  onChange={handleEducationChange}
                  placeholder="e.g. Computer Science"
                />
              </label>

              <label>
                Passing Year

                <input
                  type="number"
                  name="passingYear"
                  value={educationForm.passingYear}
                  onChange={handleEducationChange}
                  placeholder="e.g. 2027"
                  min="1950"
                  max="2100"
                />
              </label>

            </div>

            <div className="education-form-actions">

              <button
                type="button"
                onClick={handleAddEducation}
                className="auth-button education-add"
                disabled={educationSaving}
              >
                {educationSaving
                  ? editingEducationId
                    ? 'Updating Education...'
                    : 'Adding Education...'
                  : editingEducationId
                    ? 'Update Education'
                    : 'Add Education'}
              </button>

              {editingEducationId && (
                <button
                  type="button"
                  onClick={handleCancelEducationEdit}
                  className="education-cancel"
                >
                  Cancel Edit
                </button>
              )}

            </div>

          </div>


          {/* =========================
              SKILLS
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>04</span>

              <div>
                <h2>Skills</h2>
                <p>
                  Add your technical and professional skills.
                </p>
              </div>

            </div>

            {skills.length > 0 && (
              <div className="education-list">

                {skills.map((item) => (
                  <div
                    key={item.id}
                    className="education-item"
                  >

                    <div>
                      <h3>{item.name}</h3>
                      <span>{item.level}</span>
                    </div>

                    <div className="education-actions">

                      <button
                        type="button"
                        onClick={() => handleEditSkill(item)}
                        className="education-edit"
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          handleDeleteSkill(item.id)
                        }
                        className="education-delete"
                      >
                        Delete
                      </button>

                    </div>

                  </div>
                ))}

              </div>
            )}

            <div className="profile-form-grid">

              <label>
                Skill Name

                <input
                  type="text"
                  name="name"
                  value={skillForm.name}
                  onChange={handleSkillChange}
                  placeholder="e.g. Java"
                />
              </label>

              <label>
                Skill Level

                <select
                  name="level"
                  value={skillForm.level}
                  onChange={handleSkillChange}
                >
                  <option value="">
                    Select skill level
                  </option>

                  <option value="Beginner">
                    Beginner
                  </option>

                  <option value="Intermediate">
                    Intermediate
                  </option>

                  <option value="Advanced">
                    Advanced
                  </option>

                  <option value="Expert">
                    Expert
                  </option>

                </select>
              </label>

            </div>

            <div className="education-form-actions">

              <button
                type="button"
                onClick={handleAddSkill}
                className="auth-button education-add"
                disabled={skillSaving}
              >
                {skillSaving
                  ? editingSkillId
                    ? 'Updating Skill...'
                    : 'Adding Skill...'
                  : editingSkillId
                    ? 'Update Skill'
                    : 'Add Skill'}
              </button>

              {editingSkillId && (
                <button
                  type="button"
                  onClick={handleCancelSkillEdit}
                  className="education-cancel"
                >
                  Cancel Edit
                </button>
              )}

            </div>

          </div>


          {/* =========================
              PROJECTS
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>05</span>

              <div>
                <h2>Projects</h2>
                <p>
                  Showcase the projects you have built.
                </p>
              </div>

            </div>

            {projects.length > 0 && (
              <div className="education-list">

                {projects.map((item) => (
                  <div
                    key={item.id}
                    className="education-item"
                  >

                    <div>

                      <h3>{item.title}</h3>

                      <p>{item.description}</p>

                      {item.technologies && (
                        <span>
                          {item.technologies}
                        </span>
                      )}

                      <div>

                        {item.githubUrl && (
                          <a
                            href={item.githubUrl}
                            target="_blank"
                            rel="noreferrer"
                          >
                            GitHub
                          </a>
                        )}

                        {item.liveUrl && (
                          <a
                            href={item.liveUrl}
                            target="_blank"
                            rel="noreferrer"
                          >
                            Live Demo
                          </a>
                        )}

                      </div>

                    </div>

                    <div className="education-actions">

                      <button
                        type="button"
                        onClick={() =>
                          handleEditProject(item)
                        }
                        className="education-edit"
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          handleDeleteProject(item.id)
                        }
                        className="education-delete"
                      >
                        Delete
                      </button>

                    </div>

                  </div>
                ))}

              </div>
            )}

            <div className="profile-form-grid">

              <label>
                Project Title

                <input
                  type="text"
                  name="title"
                  value={projectForm.title}
                  onChange={handleProjectChange}
                  placeholder="e.g. CareerForge"
                />
              </label>

              <label>
                Technologies

                <input
                  type="text"
                  name="technologies"
                  value={projectForm.technologies}
                  onChange={handleProjectChange}
                  placeholder="e.g. Java, Spring Boot, React"
                />
              </label>

              <label>
                GitHub URL

                <input
                  type="url"
                  name="githubUrl"
                  value={projectForm.githubUrl}
                  onChange={handleProjectChange}
                  placeholder="https://github.com/username/project"
                />
              </label>

              <label>
                Live Project URL

                <input
                  type="url"
                  name="liveUrl"
                  value={projectForm.liveUrl}
                  onChange={handleProjectChange}
                  placeholder="https://example.com"
                />
              </label>

            </div>

            <label>
              Project Description

              <textarea
                name="description"
                value={projectForm.description}
                onChange={handleProjectChange}
                placeholder="Describe your project"
                rows="5"
              />
            </label>

            <div className="education-form-actions">
              <button
                type="button"
                onClick={handleImproveProjectDescription}
                className="auth-button education-add"
                disabled={improvingDescription || projectSaving}
              >
                {improvingDescription
                  ? 'Improving Description...'
                  : '✨ Improve with AI'}
              </button>
            </div>

            <div className="education-form-actions">

              <button
                type="button"
                onClick={handleAddProject}
                className="auth-button education-add"
                disabled={projectSaving}
              >
                {projectSaving
                  ? editingProjectId
                    ? 'Updating Project...'
                    : 'Adding Project...'
                  : editingProjectId
                    ? 'Update Project'
                    : 'Add Project'}
              </button>

              {editingProjectId && (
                <button
                  type="button"
                  onClick={handleCancelProjectEdit}
                  className="education-cancel"
                >
                  Cancel Edit
                </button>
              )}

            </div>

          </div>


          {/* =========================
              INTERNSHIPS
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>06</span>

              <div>
                <h2>Internships</h2>
                <p>
                  Add your internship and practical experience.
                </p>
              </div>

            </div>

            {internships.length > 0 && (
              <div className="education-list">

                {internships.map((item) => (
                  <div
                    key={item.id}
                    className="education-item"
                  >

                    <div>

                      <h3>{item.role}</h3>

                      <p>{item.companyName}</p>

                      {item.location && (
                        <span>{item.location}</span>
                      )}

                      {(item.startDate || item.endDate) && (
                        <span>
                          {item.startDate || 'N/A'} -{' '}
                          {item.endDate || 'Present'}
                        </span>
                      )}

                      {item.technologies && (
                        <span>
                          {item.technologies}
                        </span>
                      )}

                      {item.description && (
                        <p>{item.description}</p>
                      )}

                      {item.certificateUrl && (
                        <div>
                          <a
                            href={item.certificateUrl}
                            target="_blank"
                            rel="noreferrer"
                          >
                            View Certificate
                          </a>
                        </div>
                      )}

                    </div>

                    <div className="education-actions">

                      <button
                        type="button"
                        onClick={() =>
                          handleEditInternship(item)
                        }
                        className="education-edit"
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          handleDeleteInternship(item.id)
                        }
                        className="education-delete"
                      >
                        Delete
                      </button>

                    </div>

                  </div>
                ))}

              </div>
            )}

            <div className="profile-form-grid">

              <label>
                Company Name

                <input
                  type="text"
                  name="companyName"
                  value={internshipForm.companyName}
                  onChange={handleInternshipChange}
                  placeholder="e.g. Company Name"
                />
              </label>

              <label>
                Role

                <input
                  type="text"
                  name="role"
                  value={internshipForm.role}
                  onChange={handleInternshipChange}
                  placeholder="e.g. Java Development Intern"
                />
              </label>

              <label>
                Location

                <input
                  type="text"
                  name="location"
                  value={internshipForm.location}
                  onChange={handleInternshipChange}
                  placeholder="e.g. Dehradun"
                />
              </label>

              <label>
                Start Date

                <input
                  type="date"
                  name="startDate"
                  value={internshipForm.startDate}
                  onChange={handleInternshipChange}
                />
              </label>

              <label>
                End Date

                <input
                  type="date"
                  name="endDate"
                  value={internshipForm.endDate}
                  onChange={handleInternshipChange}
                />
              </label>

              <label>
                Technologies

                <input
                  type="text"
                  name="technologies"
                  value={internshipForm.technologies}
                  onChange={handleInternshipChange}
                  placeholder="e.g. Java, Spring Boot, MySQL"
                />
              </label>

              <label>
                Certificate URL

                <input
                  type="url"
                  name="certificateUrl"
                  value={internshipForm.certificateUrl}
                  onChange={handleInternshipChange}
                  placeholder="https://example.com/certificate"
                />
              </label>

            </div>

            <label>
              Internship Description

              <textarea
                name="description"
                value={internshipForm.description}
                onChange={handleInternshipChange}
                placeholder="Describe your internship experience"
                rows="5"
              />
            </label>

            <div className="education-form-actions">

              <button
                type="button"
                onClick={handleAddInternship}
                className="auth-button education-add"
                disabled={internshipSaving}
              >
                {internshipSaving
                  ? editingInternshipId
                    ? 'Updating Internship...'
                    : 'Adding Internship...'
                  : editingInternshipId
                    ? 'Update Internship'
                    : 'Add Internship'}
              </button>

              {editingInternshipId && (
                <button
                  type="button"
                  onClick={handleCancelInternshipEdit}
                  className="education-cancel"
                >
                  Cancel Edit
                </button>
              )}

            </div>

          </div>


          {/* =========================
              CERTIFICATIONS
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>07</span>

              <div>
                <h2>Certifications</h2>
                <p>
                  Add your professional certifications and credentials.
                </p>
              </div>

            </div>

            {certifications.length > 0 && (
              <div className="education-list">

                {certifications.map((item) => (
                  <div
                    key={item.id}
                    className="education-item"
                  >

                    <div>

                      <h3>{item.name}</h3>

                      <p>
                        {item.issuingOrganization}
                      </p>

                      {item.issueDate && (
                        <span>
                          Issued: {item.issueDate}
                        </span>
                      )}

                      {item.credentialId && (
                        <span>
                          Credential ID: {item.credentialId}
                        </span>
                      )}

                      {item.credentialUrl && (
                        <div>
                          <a
                            href={item.credentialUrl}
                            target="_blank"
                            rel="noreferrer"
                          >
                            View Credential
                          </a>
                        </div>
                      )}

                    </div>

                    <div className="education-actions">

                      <button
                        type="button"
                        onClick={() =>
                          handleEditCertification(item)
                        }
                        className="education-edit"
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          handleDeleteCertification(item.id)
                        }
                        className="education-delete"
                      >
                        Delete
                      </button>

                    </div>

                  </div>
                ))}

              </div>
            )}

            <div className="profile-form-grid">

              <label>
                Certification Name

                <input
                  type="text"
                  name="name"
                  value={certificationForm.name}
                  onChange={handleCertificationChange}
                  placeholder="e.g. Java Programming Certification"
                />
              </label>

              <label>
                Issuing Organization

                <input
                  type="text"
                  name="issuingOrganization"
                  value={
                    certificationForm.issuingOrganization
                  }
                  onChange={handleCertificationChange}
                  placeholder="e.g. Oracle"
                />
              </label>

              <label>
                Issue Date

                <input
                  type="date"
                  name="issueDate"
                  value={certificationForm.issueDate}
                  onChange={handleCertificationChange}
                />
              </label>

              <label>
                Credential ID

                <input
                  type="text"
                  name="credentialId"
                  value={certificationForm.credentialId}
                  onChange={handleCertificationChange}
                  placeholder="e.g. JAVA-CERT-001"
                />
              </label>

              <label>
                Credential URL

                <input
                  type="url"
                  name="credentialUrl"
                  value={certificationForm.credentialUrl}
                  onChange={handleCertificationChange}
                  placeholder="https://example.com/certificate"
                />
              </label>

            </div>

            <div className="education-form-actions">

              <button
                type="button"
                onClick={handleAddCertification}
                className="auth-button education-add"
                disabled={certificationSaving}
              >
                {certificationSaving
                  ? editingCertificationId
                    ? 'Updating Certification...'
                    : 'Adding Certification...'
                  : editingCertificationId
                    ? 'Update Certification'
                    : 'Add Certification'}
              </button>

              {editingCertificationId && (
                <button
                  type="button"
                  onClick={handleCancelCertificationEdit}
                  className="education-cancel"
                >
                  Cancel Edit
                </button>
              )}

            </div>

          </div>


          {/* =========================
              CAREER GOAL
              ========================= */}

          <div className="profile-section">

            <div className="profile-section-heading">

              <span>08</span>

              <div>
                <h2>Career Goal</h2>
                <p>
                  Tell us where you want your career to go.
                </p>
              </div>

            </div>

            <label>
              Career Goal

              <textarea
                name="careerGoal"
                value={formData.careerGoal}
                onChange={handleChange}
                placeholder="Describe your career goal"
                rows="5"
              />
            </label>

          </div>


          {/* =========================
              ERROR
              ========================= */}

          {error && (
            <p className="auth-error">
              {error}
            </p>
          )}


          {/* =========================
              PROFILE ACTIONS
              ========================= */}

          <div className="profile-actions">

            <Link
              to="/dashboard"
              className="profile-cancel"
            >
              Cancel
            </Link>

            <button
              type="submit"
              className="auth-button"
              disabled={saving}
            >
              {saving
                ? 'Saving Profile...'
                : 'Save Profile'}
            </button>

          </div>

        </form>

      </section>
    </main>
  )
}

export default Profile
