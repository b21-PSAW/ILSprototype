import React, { useState } from 'react';
import './RegisterPage.css';
import { Link, useNavigate } from 'react-router-dom';

function RegisterPage() {
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [role, setRole] = useState('STUDENT'); // 默认角色为学生
    const navigate = useNavigate();

    // 2. 替换为全新的、能发送网络请求的 handleSubmit 函数
    const handleRegisterSubmit = async (event) => {
        event.preventDefault();

        // 3. 新增：前端密码验证
        if (password !== confirmPassword) {
            alert("Passwords do not match!");
            return; // 阻止提交
        }

        try {
            const response = await fetch('http://localhost:8080/api/auth/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                // 4. 发送后端需要的字段：email, password, role
                body: JSON.stringify({ email, password,name,role }),
            });

            if (response.ok) {
                // 注册成功
                alert("Registration successful! You can now log in.");
                navigate('/login'); // 跳转到登录页面
            } else {
                // 处理后端返回的错误（例如：邮箱已存在）
                const errorData = await response.json();
                alert(`Registration failed:${errorData.error}`);
            }
        } catch (error) {
            // 处理网络错误
            console.error('Registration request failed:', error);
            alert('Could not connect to the server. Please try again later.');
        }
    };

    return (
        <div className="register-container"> {/* 使用 register-container 样式 */}
            <h2>REGISTER</h2>
            <form className="register-form" onSubmit={handleRegisterSubmit}>
                <div className="input-group">
                    <label htmlFor="email">Email</label>
                    <input
                        type="email" id="email" name="email"
                        placeholder="Please enter your email" required
                        value={email} onChange={(e) => setEmail(e.target.value)}
                    />
                </div>

                <div className="input-group">
                    <label htmlFor="username">Username</label>
                    <input
                        type="text" id="username" name="username"
                        placeholder="Please enter your username" required
                        value={name} onChange={(e) => setName(e.target.value)}
                    />
                </div>

                <div className="input-group">
                    <label htmlFor="password">Password</label>
                    <input
                        type="password" id="password" name="password"
                        placeholder="Please enter your password" required
                        value={password} onChange={(e) => setPassword(e.target.value)}
                    />
                </div>
                <div className="input-group">
                    <label htmlFor="confirmPassword">Confirm Password</label>
                    <input
                        type="password" id="confirmPassword" name="confirmPassword"
                        placeholder="Please confirm your password" required
                        value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)}
                    />
                </div>

                {/* 6. 角色选择的UI */}
                <div className="input-group">
                    <label>Register as</label>
                    <div style={{ display: 'flex', gap: 20, marginTop: '8px' }}>
                        <label style={{ fontWeight: 'normal' }}>
                            <input type="radio" name="role" value="STUDENT"
                                   checked={role === 'STUDENT'} onChange={() => setRole('STUDENT')}
                            /> Student
                        </label>
                        <label style={{ fontWeight: 'normal' }}>
                            <input type="radio" name="role" value="TEACHER"
                                   checked={role === 'TEACHER'} onChange={() => setRole('TEACHER')}
                            /> Teacher
                        </label>
                    </div>
                </div>

                <button type="submit" className="register-button">Register</button>
                <div className="form-footer register-footer">
                    <span>Already have an account? <Link to="/login">Login now</Link></span>
                </div>
            </form>
        </div>
    );
}

export default RegisterPage;