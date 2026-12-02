import React from 'react'

const BASE_URL = 'http://localhost:8080/students'

function StudentList({ students, onEdit, onRefresh }) {

  async function handleDelete(id) {
    try {
      const response = await fetch(`${BASE_URL}/${id}`, { method: 'DELETE' })
      if (!response.ok) return
      onRefresh()
    } catch (error) {
      console.error(error)
    }
  }

  if (students.length === 0) {
    return <p>No students found.</p>
  }

  return (
    <div>
      <table border="1" cellPadding="8" cellSpacing="0">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Department</th>
            <th>Phone</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {students.map(student => (
            <tr key={student.id}>
              <td>{student.id}</td>
              <td>{student.name}</td>
              <td>{student.email}</td>
              <td>{student.department}</td>
              <td>{student.phone}</td>
              <td>
                <button onClick={() => onEdit(student)}>Edit</button>
                &nbsp;
                <button onClick={() => handleDelete(student.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default StudentList
