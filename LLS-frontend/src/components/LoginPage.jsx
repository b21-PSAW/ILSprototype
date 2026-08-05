// src/components/LoginPage.jsx
import React, { useState } from 'react';
import './LoginPage.css';
import { Link, useNavigate } from 'react-router-dom';

export default function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async(e) => {
        e.preventDefault();
        try {
          const response = await fetch('http://localhost:8080/api/auth/login', {
              method: 'POST',
              headers: {
                  'Content-Type': 'application/json',
              },
              // 后端需要的是 email 字段，所以我们把 username 传给 email
              body: JSON.stringify({ email: username, password: password }),
          });

          // 如果后端返回了成功响应 (HTTP 状态码 200-299)
          if (response.ok) {
              const data = await response.json(); // 解析后端返回的 token 和 role

              // 保存 token 和用户信息到浏览器
              localStorage.setItem('token', data.token);
              localStorage.setItem('user', JSON.stringify({ username: username, role: data.role.replace('ROLE_', '') })); // 保存用户信息，并去掉 "ROLE_" 前缀

              alert(`Login successful! Welcome!${username}`);

              // 根据后端返回的角色进行跳转
              if (data.role === 'ROLE_TEACHER') {
                  navigate('/teacher', { replace: true });
              } else {
                  navigate('/dashboard', { replace: true });
              }
          } else {
              // 如果后端返回了错误响应 (例如 401)
              const errorData = await response.json();
              alert(errorData.error || 'Login failed. Please check your username and password.');
          }
        } catch (error) {
          // 如果发生了网络错误 (例如后端服务没启动)
          console.error('Login request failed:', error);
          alert('Unable to connect to the server, please try again later.');
        }
        // -- 结束：新的网络请求逻辑 --
  };

  return (
    <div className="login-container">
      <h2>LOGIN</h2>
      <form className="login-form" onSubmit={handleSubmit}>
        <div className="input-group">
          <label htmlFor="username">Username</label>
          <input id="username" value={username} onChange={e=>setUsername(e.target.value)} />
        </div>

        <div className="input-group">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" value={password} onChange={e=>setPassword(e.target.value)} />
        </div>

        <button type="submit" className="login-button">Login</button>
        <div className="form-footer">
          <Link to="/forgot-password">Forgot password?</Link>
          <span>No account yet? <Link to="/register">Register now</Link></span>
        </div>
      </form>
    </div>
  );
}
