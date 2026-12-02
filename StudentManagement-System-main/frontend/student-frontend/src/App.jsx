import React, { useState, useEffect } from 'react'
import StudentForm from './components/StudentForm'
import StudentList from './components/StudentList'
import StudentSearch from './components/StudentSearch'

const BASE_URL = 'http://localhost:8080/students'

function App() {
  const [students, setStudents] = useState([])
  const [editStudent, setEditStudent] = useState(null)

  useEffect(() => {
    loadStudents()
  }, [])

  async function loadStudents() {
    try {
      const response = await fetch(BASE_URL)
      if (!response.ok) return
      const data = await response.json()
      setStudents(data)
    } catch (error) {
      console.error(error)
    }
  }

  function handleEdit(student) {
    setEditStudent(student)
    window.scrollTo(0, 0)
  }

  function handleSave() {
    setEditStudent(null)
    loadStudents()
  }

  return (
    <div>
      <h1>Student Management System</h1>
      <hr />

      <StudentForm editStudent={editStudent} onSave={handleSave} />
      <hr />

      <h2>All Students</h2>
      <button onClick={loadStudents}>Refresh List</button>
      <br /><br />
      <StudentList students={students} onEdit={handleEdit} onRefresh={loadStudents} />
      <hr />

      <StudentSearch onEdit={handleEdit} />
    </div>
  )
}

export default App
