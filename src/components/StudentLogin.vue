<template>
  <div class="login-container">
    <div class="edit-form">
      <h4>Login</h4>

      <form @submit.prevent="login">
        <div>
          <label for="userId">User ID:</label>
          <input
            id="userId"
            v-model="studentLoginRequest.userId"
            type="text"
            autocomplete="username"
            :disabled="loggingIn"
            required
          />
        </div>

        <div>
          <label for="password">Password:</label>
          <input
            id="password"
            v-model="studentLoginRequest.password"
            type="password"
            autocomplete="current-password"
            :disabled="loggingIn"
            required
          />
        </div>

        <div class="role-selector">
          <label>
            <input
              type="radio"
              name="role"
              value="STUDENT"
              v-model="studentLoginRequest.role"
            />
            Student
          </label>

          <label>
            <input
              type="radio"
              name="role"
              value="FACULTY"
              v-model="studentLoginRequest.role"
            />
            Faculty
          </label>
        </div>

        <div class="button-group">
          <button type="submit" :disabled="loggingIn">
            {{ loggingIn ? "Logging in..." : "Login" }}
          </button>

          <button
            type="button"
            :disabled="loggingIn"
            @click="openCreateModal"
          >
            Create
          </button>
        </div>
      </form>

      <p v-if="message" class="error" role="alert">
        {{ message }}
      </p>
    </div>

    <div v-if="showModal" class="modal-overlay">
      <div
        class="modal-card"
        role="dialog"
        aria-modal="true"
        aria-labelledby="registration-title"
      >
        <h4 id="registration-title">Create Student Account</h4>

        <form @submit.prevent="submitRegistration">
          <div>
            <label for="newStudentId">Student ID:</label>
            <input
              id="newStudentId"
              v-model="newStudent.studentId"
              autocomplete="username"
              :disabled="registering"
              required
            />
          </div>

          <div>
            <label for="newPassword">Password:</label>
            <input
              id="newPassword"
              v-model="newStudent.password"
              type="password"
              autocomplete="new-password"
              :disabled="registering"
              required
            />
          </div>

          <div>
            <label for="newName">Full Name:</label>
            <input
              id="newName"
              v-model="newStudent.name"
              autocomplete="name"
              :disabled="registering"
              required
            />
          </div>

          <div>
            <label for="newEmail">Email:</label>
            <input
              id="newEmail"
              v-model="newStudent.email"
              type="email"
              autocomplete="email"
              :disabled="registering"
              required
            />
          </div>

          <p v-if="registrationMessage" class="error" role="alert">
            {{ registrationMessage }}
          </p>

          <div class="button-group">
            <button type="submit" :disabled="registering">
              {{ registering ? "Saving..." : "Submit" }}
            </button>

            <button
              type="button"
              :disabled="registering"
              @click="closeCreateModal"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import LoginService from "../services/LoginService";

export default {
  name: "StudentLogin",

  data() {
    return {
      studentLoginRequest: {
        userId: "",
        password: "",
        role: "STUDENT"
      },

      message: "",
      registrationMessage: "",
      showModal: false,
      loggingIn: false,
      registering: false,

      newStudent: {
        studentId: "",
        password: "",
        name: "",
        email: ""
      }
    };
  },

  methods: {
    getErrorMessage(error, fallbackMessage) {
      if (error.response) {
        const data = error.response.data;

        if (typeof data === "string" && data.trim()) {
          return data;
        }

        return data?.message || fallbackMessage;
      }

      if (error.request) {
        return "Cannot connect to the server.";
      }

      return error.message || fallbackMessage;
    },

    async login() {
      if (this.loggingIn) return;

      this.message = "";
      this.loggingIn = true;

      try {
        const response = await LoginService.login(
          this.studentLoginRequest
        );

        const resData = response.data;

        if (!resData || resData.status !== "success") {
          this.message = "Login failed.";
          return;
        }

        const currentRole = resData.role;
        const currentUserId = resData.userId;

        localStorage.setItem("userId", currentUserId);
        localStorage.setItem("userRole", currentRole);
        localStorage.setItem("sid", currentUserId);

        alert("Login success! Role: " + currentRole);

        if (currentRole === "FACULTY") {
          await this.$router.push("/faculty");
        } else {
          await this.$router.push({ name: "hello-world" });
        }

      } catch (error) {
        console.error("Login failed:", error);

        this.studentLoginRequest.password = "";

        this.message = this.getErrorMessage(
          error,
          "Login failed, check credentials."
        );

      } finally {
        this.loggingIn = false;
      }
    },

    openCreateModal() {
      this.message = "";
      this.registrationMessage = "";
      this.showModal = true;
    },

    closeCreateModal() {
      this.showModal = false;
      this.registrationMessage = "";

      this.newStudent = {
        studentId: "",
        password: "",
        name: "",
        email: ""
      };
    },

    async submitRegistration() {
      if (this.registering) return;

      this.registrationMessage = "";
      this.registering = true;

      try {
        await LoginService.register(this.newStudent);

        this.studentLoginRequest.userId =
          this.newStudent.studentId;

        this.studentLoginRequest.password = "";
        this.studentLoginRequest.role = "STUDENT";

        this.closeCreateModal();

        alert("Account created. You can now log in.");

      } catch (error) {
        console.error("Registration failed:", error);

        this.registrationMessage = this.getErrorMessage(
          error,
          "Unable to create the student account."
        );

      } finally {
        this.registering = false;
      }
    }
  }
};
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  box-sizing: border-box;
  background: #e8eef5;
}

.edit-form,
.modal-card {
  width: 320px;
  max-width: 100%;
  padding: 25px;
  box-sizing: border-box;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15);
}

.edit-form div,
.modal-card div {
  margin-bottom: 12px;
}

label {
  display: block;
  margin-bottom: 5px;
}

input {
  width: 100%;
  box-sizing: border-box;
  padding: 8px;
}

.role-selector {
  display: flex;
  gap: 20px;
  margin: 15px 0;
}

.role-selector label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.role-selector input {
  width: auto;
  margin: 0;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

button {
  flex: 1;
  padding: 8px;
  cursor: pointer;
}

button:disabled {
  opacity: 0.6;
  cursor: wait;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  overflow-y: auto;
  background: rgba(0, 0, 0, 0.5);
}

.modal-card {
  max-height: 90vh;
  overflow-y: auto;
}

.error {
  color: #c62828;
  overflow-wrap: anywhere;
}
</style>