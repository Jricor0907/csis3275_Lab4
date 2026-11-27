import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

class LoginService {

  login(studentLoginRequest) {
    return axios.post(`${API_URL}/login`, studentLoginRequest);
  }

  register(student) {
    return axios.post(`${API_URL}/register`, student);
  }

}

export default new LoginService();