import React, { useState } from 'react'
import StudentList from './StudentList'

const BASE_URL = 'http://localhost:8080/students'

function StudentSearch({ onEdit }) {
  const [searchId, setSearchId] = useState('')
  const [searchName, setSearchName] = useState('')
  const [searchDept, setSearchDept] = useState('')
  const [results, setResults] = useState([])
  const [searched, setSearched] = useState(false)

  async function fetchData(url) {
    try {
      const response = await fetch(url)
      if (!response.ok) {
        setResults([])
        return
      }
      const data = await response.json()
      setResults(Array.isArray(data) ? data : [data])
      setSearched(true)
    } catch (error) {
      console.error(error)
    }
  }

  function handleSearchById(e) {
    e.preventDefault()
    if (!searchId) return
    fetchData(`${BASE_URL}/${searchId}`)
  }

  function handleSearchByName(e) {
    e.preventDefault()
    if (!searchName) return
    fetchData(`${BASE_URL}/search?name=${searchName}`)
  }

  function handleFilterByDept(e) {
    e.preventDefault()
    if (!searchDept) return
    fetchData(`${BASE_URL}/department/${searchDept}`)
  }

  function handleRefresh() {
    setResults([])
    setSearched(false)
  }

  return (
    <div>
      <h2>Search Students</h2>

      <form onSubmit={handleSearchById}>
        <label>Search by ID: </label>
        <input
          type="number"
          value={searchId}
          onChange={e => setSearchId(e.target.value)}
          placeholder="Enter student ID"
        />
        <button type="submit">Search</button>
      </form>

      <br />

      <form onSubmit={handleSearchByName}>
        <label>Search by Name: </label>
        <input
          value={searchName}
          onChange={e => setSearchName(e.target.value)}
          placeholder="Enter student name"
        />
        <button type="submit">Search</button>
      </form>

      <br />

      <form onSubmit={handleFilterByDept}>
        <label>Filter by Department: </label>
        <input
          value={searchDept}
          onChange={e => setSearchDept(e.target.value)}
          placeholder="Enter department"
        />
        <button type="submit">Filter</button>
      </form>

      <br />

      {searched && (
        <>
          <h3>Search Results</h3>
          <StudentList students={results} onEdit={onEdit} onRefresh={handleRefresh} />
        </>
      )}
    </div>
  )
}

export default StudentSearch
