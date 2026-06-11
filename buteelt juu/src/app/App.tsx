import { BrowserRouter, Routes, Route, Navigate } from 'react-router';
import { useState } from 'react';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import ClosetPage from './pages/ClosetPage';
import AddClothingPage from './pages/AddClothingPage';
import ClothingDetailPage from './pages/ClothingDetailPage';
import OutfitCreationPage from './pages/OutfitCreationPage';
import ProfilePage from './pages/ProfilePage';
import { AuthProvider } from './pages/contexts/AuthContext';

export default function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(() => {
    return localStorage.getItem('wardrobeUser') !== null;
  });

  const handleLogin = (username: string) => {
    localStorage.setItem('wardrobeUser', username);
    setIsAuthenticated(true);
  };

  const handleLogout = async () => {
    // 1. Backend session устгах
    try {
      await fetch('/api/logout', {
        method: 'POST',
        credentials: 'include',
      });
    } catch (err) {
      console.error('Logout error:', err);
    }
    
    // 2. Frontend state цэвэрлэх
    localStorage.removeItem('wardrobeUser');
    localStorage.removeItem('wardrobeAvatar');
    setIsAuthenticated(false);
    // navigate хэрэггүй — isAuthenticated false болсны дараа Route автоматаар /login руу шилжинэ
  };

  return (
    <AuthProvider>
    <BrowserRouter>
      <Routes>
        <Route
          path="/login"
          element={
            isAuthenticated ? (
              <Navigate to="/dashboard" replace />
            ) : (
              <LoginPage onLogin={handleLogin} />
            )
          }
        />
        <Route
          path="/register"
          element={
            isAuthenticated ? (
              <Navigate to="/dashboard" replace />
            ) : (
              <RegisterPage onRegister={handleLogin} />
            )
          }
        />
        <Route
          path="/dashboard"
          element={
            isAuthenticated ? (
              <DashboardPage onLogout={handleLogout} />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
        <Route
          path="/clothing"
          element={
            isAuthenticated ? (
              <ClosetPage onLogout={handleLogout} />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
        <Route
          path="/clothing/new"
          element={
            isAuthenticated ? (
              <AddClothingPage onLogout={handleLogout} />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
        <Route
          path="/clothing/:id"
          element={
            isAuthenticated ? (
              <ClothingDetailPage onLogout={handleLogout} />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
        <Route
          path="/create"
          element={
            isAuthenticated ? (
              <OutfitCreationPage onLogout={handleLogout} />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
        <Route
          path="/profile"
          element={
            isAuthenticated ? (
              <ProfilePage onLogout={handleLogout} />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
        <Route path="/" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
</AuthProvider>
  );
}