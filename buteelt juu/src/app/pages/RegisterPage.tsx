
import { useState } from 'react';
import { useNavigate } from 'react-router';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';

interface RegisterPageProps {
  onRegister: (username: string) => void;
}

export default function RegisterPage({ onRegister }: RegisterPageProps) {
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!username || !password) {
      setError('Бүх талбарыг бөглөнө үү');
      return;
    }
    if (password !== confirmPassword) {
      setError('Нууц үг таарахгүй байна');
      return;
    }

    setLoading(true);

    try {
      const response = await fetch('/api/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify({
          username,
          password,
          passwordConfirm: confirmPassword
        })
      });

      const data = await response.json();

      if (response.ok && data.success) {
        onRegister(data.user.username);
        navigate('/dashboard');
      } else {
        setError(data.error || 'Бүртгүүлэхэд алдаа гарлаа');
      }
    } catch (err) {
      console.error('Network error:', err);
      setError('Серверт холбогдох боломжгүй байна');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#f5f3f0] flex">
      <div className="w-1/2 bg-[#1a1a1a] text-white p-16 flex flex-col justify-between">
        <div>
          <div className="flex items-center gap-2 mb-32">
            <div className="w-6 h-6 bg-white rounded-full"></div>
            <span className="text-lg font-semibold">Wardrobe</span>
          </div>

          <div className="max-w-md">
            <p className="text-xs text-gray-400 mb-4 uppercase tracking-wider">Хувцаслалт төлөвлөх систем</p>
            <h1 className="text-6xl font-serif mb-6">
              Өглөөбүр<br />
              <em className="text-gray-400">"юу өмсөх вэ?"</em><br />
              гэж бодохгүй.
            </h1>
            <p className="text-gray-400 leading-relaxed">
              Хувцасныхаа жагсаалтыг цахим хэлбэрээр удирдан,<br />
              өдрийн хувцаслалтаа 1-2 минутад бэлдээрэй.
            </p>
          </div>
        </div>

      </div>

      <div className="w-1/2 p-16 flex items-center justify-center">
        <div className="w-full max-w-md">
          <div className="flex gap-8 mb-12 text-sm">
            <button
              onClick={() => navigate('/login')}
              className="text-gray-400"
            >
              Login · /login
            </button>
            <button className="text-gray-900 font-medium border-b-2 border-gray-900 pb-1">
              Register · /register
            </button>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            <div>
              <p className="text-2xl font-serif mb-2">Бүртгүүлэх</p>
            </div>

            {/* Error banner */}
            {error && (
              <div className="bg-red-50 border-l-4 border-red-500 p-3 text-sm text-red-700">
                ⚠️ {error}
              </div>
            )}

            <div className="space-y-4">
              <div>
                <Label htmlFor="new-username-login" className="text-xs text-gray-600 uppercase tracking-wide">
                  Хэрэглэгчийн нэр
                </Label>
                <Input
                  id="new-username-login"
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="username1"
                  className="mt-2 bg-white border-gray-300 rounded-lg h-12"
                  required
                  disabled={loading}
                />
              </div>

              <div>
                <Label htmlFor="new-password" className="text-xs text-gray-600 uppercase tracking-wide">
                  Нууц үг
                </Label>
                <Input
                  id="new-password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="mt-2 bg-white border-gray-300 rounded-lg h-12"
                  required
                />
              </div>

              <div>
                <Label htmlFor="confirm-password" className="text-xs text-gray-600 uppercase tracking-wide">
                  Нууц үгээ баталгаажуулах
                </Label>
                <Input
                  id="confirm-password"
                  type="password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  placeholder="••••••••"
                  className="mt-2 bg-white border-gray-300 rounded-lg h-12"
                  required
                />
              </div>
            </div>

            <Button
              type="submit"
              disabled={loading}
              className="w-full bg-[#1a1a1a] hover:bg-[#2a2a2a] text-white h-12 rounded-full text-sm"
            >
              {loading ? 'Бүртгэгдэж байна...' : 'Бүртгэл үүсгэх →'}
            </Button>

            <div className="pt-4">
              <p className="text-xs text-gray-500 text-center">
                Бүртгэлтэй юу?{' '}
                <button
                  type="button"
                  onClick={() => navigate('/login')}
                  className="underline text-gray-700"
                >
                  Нэвтрэх
                </button>
              </p>
            </div>
          </form>

          <div className="mt-12 pt-8 border-t border-gray-200">
            <p className="text-xs text-gray-400 text-center">
              © ENCRYPT · SESSION 30 MIN · SQL SAFE
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
