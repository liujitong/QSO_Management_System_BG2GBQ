import axios from 'axios';
import { ElMessage } from 'element-plus';

export function postRequest(url, params = {}, successMessage = '', errorMessage = '出现错误 | An error occurred', callback = () => {}) {
  axios.post(url, null, {
    params: params,
    headers: { 'token': localStorage.getItem('token') },
  })
    .then(response => {
      if (response.data.code === '200') {
        if (successMessage) {
          ElMessage({
            message: successMessage,
            type: "success"
          });
        }
        callback();
      } else {
        ElMessage({
          message: errorMessage+":"+ response.data.message,
          type: "error"
        });
      }
    })
    .catch(error => {
      console.error("There was an error with the POST request:", error);
      ElMessage({
        message: errorMessage,
        type: "error"
      });
    });
}

