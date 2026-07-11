const axios = require('axios');

async function testSendCode() {
  try {
    const response = await axios.post('http://localhost:8888/api/auth/send-code', {}, {
      params: {
        phone: '13800138000'
      }
    });
    console.log('响应状态:', response.status);
    console.log('响应数据:', response.data);
  } catch (error) {
    console.error('错误:', error.message);
    if (error.response) {
      console.error('响应数据:', error.response.data);
      console.error('响应状态:', error.response.status);
    }
  }
}

testSendCode();