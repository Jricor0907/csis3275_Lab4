<template>
  <div class="hello-container">
    <h1>Hello World! 🎉</h1>

    <p>Congratulations, you have logged in successfully!</p>

    <div class="button-container">
      <button @click="goBack" class="btn">
        Return to login page
      </button>

      <button @click="openCourseApi" class="btn">
        Open Course API
      </button>

      <button
        @click="fetchCourses"
        class="btn btn-primary"
        :disabled="loading"
      >
        {{ loading ? 'Loading...' : 'Load Courses' }}
      </button>
    </div>

    <h2 v-if="hasSearched">Course List</h2>

    <p v-if="statusMessage" class="status-message">
      {{ statusMessage }}
    </p>

    <table v-if="courses.length > 0" class="course-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Course Code</th>
          <th>Course Title</th>
        </tr>
      </thead>

      <tbody>
        <tr v-for="course in courses" :key="course.id">
          <td>{{ course.id }}</td>
          <td>{{ course.code }}</td>
          <td>{{ course.title }}</td>
        </tr>
      </tbody>
    </table>

    <p v-else-if="hasSearched && !loading && !statusMessage">
      No courses found in the database.
    </p>

    <p v-else-if="!hasSearched">
      Click the button to load courses.
    </p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const courses = ref([])
const loading = ref(false)
const statusMessage = ref('')
const hasSearched = ref(false)

const goBack = () => {
  localStorage.clear()
  router.push('/')
}

const openCourseApi = () => {
  window.open(
    'http://localhost:8080/api/courses',
    '_blank',
    'noopener,noreferrer'
  )
}

const fetchCourses = async () => {
  loading.value = true
  hasSearched.value = true
  statusMessage.value = ''

  try {
    const response = await fetch(
      'http://localhost:8080/api/courses'
    )

    if (response.status === 204) {
      courses.value = []
      statusMessage.value = 'No courses found in the database.'
      return
    }

    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`)
    }

    courses.value = await response.json()

  } catch (error) {
    console.error('Error fetching courses:', error)

    courses.value = []
    statusMessage.value =
      'Failed to load courses. Please check if the backend is running.'

  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.hello-container {
  max-width: 900px;
  margin: 20px auto;
  padding: 40px;
  text-align: center;
  font-family: sans-serif;
}

.button-container {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
  padding: 20px 0;
}

.btn {
  padding: 8px 16px;
  cursor: pointer;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.btn-primary {
  background: #42b883;
  color: white;
  border: none;
}

.btn:disabled {
  opacity: 0.6;
  cursor: wait;
}

.course-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.course-table th,
.course-table td {
  border: 1px solid #ddd;
  padding: 12px;
  text-align: left;
}

.course-table th {
  background-color: #42b883;
  color: white;
}

.course-table tbody tr:nth-child(even) {
  background-color: #f5f5f5;
}

.course-table tbody tr:hover {
  background-color: #e8f5e9;
}

.status-message {
  color: #c62828;
  margin-top: 15px;
}
</style>