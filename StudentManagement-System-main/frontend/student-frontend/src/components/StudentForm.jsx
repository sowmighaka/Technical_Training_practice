import React, { useState, useEffect } from 'react'

const BASE_URL = 'http://localhost:8080/students'

const emptyForm = { name: '', email: '', department: '', phone: '' }

function StudentForm({ editStudent, onSave }) {
  const [form, setForm] = useState(emptyForm)

  useEffect(() => {
    if (editStudent) {
      setForm(editStudent)
    } else {
      setForm(emptyForm)
    }
  }, [editStudent])

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()

    const method = editStudent ? 'PUT' : 'POST'
    const url = editStudent ? `${BASE_URL}/${editStudent.id}` : BASE_URL

    try {
      const response = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form)
      })

      if (!response.ok) return

      setForm(emptyForm)
      onSave()
    } catch (error) {
      console.error(error)
    }
  }

  return (
    <div>
      <h2>{editStudent ? 'Edit Student' : 'Add New Student'}</h2>
      <form onSubmit={handleSubmit}>
        <div>
          <label>Name: </label>
          <input name="name" value={form.name} onChange={handleChange} required />
        </div>
        <br />
        <div>
          <label>Email: </label>
          <input name="email" type="email" value={form.email} onChange={handleChange} required />
        </div>
        <br />
        <div>
          <label>Department: </label>
          <input name="department" value={form.department} onChange={handleChange} required />
        </div>
        <br />
        <div>
          <label>Phone: </label>
          <input name="phone" value={form.phone} onChange={handleChange} required />
        </div>
        <br />
        <button type="submit">{editStudent ? 'Update Student' : 'Add Student'}</button>
        {editStudent && (
          <button type="button" onClick={() => { setForm(emptyForm); onSave() }}>
            Cancel
          </button>
        )}
      </form>
    </div>
  )
}

export default StudentForm
