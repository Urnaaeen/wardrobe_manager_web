import { useState } from 'react';
import { useNavigate } from 'react-router';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { Checkbox } from '../components/ui/checkbox';

interface LoginPageProps {
  onLogin: (username: string) => void;
}

export default function LoginPage({ onLogin }: LoginPageProps) {
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [rememberMe, setRememberMe] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    if (!username || !password) {
      setError('Бүх талбарыг бөглөнө үү');
      return;
    }

    setLoading(true);

    try {
      const response = await fetch('/api/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify({
          username,
          password
        })
      });

      const data = await response.json();

      if (response.ok && data.success) {
        // ✅ Login амжилттай
        onLogin(data.user.username);
        navigate('/dashboard');
      } else {
        // ❌ Login алдаа
        setError(data.error || 'Нэвтрэхэд алдаа гарлаа');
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
            <button className="text-gray-900 font-medium border-b-2 border-gray-900 pb-1">
              Login · /login
            </button>
            <button
              onClick={() => navigate('/register')}
              className="text-gray-400"
            >
              Register · /register
            </button>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            <div>
              <p className="text-2xl font-serif mb-2">Тавтай морил.</p>
              <p className="text-sm text-gray-500 mb-8">Бүртгэлээрээ нэвтрэх үү.</p>
            </div>

            {/* Error banner */}
            {error && (
              <div className="bg-red-50 border-l-4 border-red-500 p-3 text-sm text-red-700">
                ⚠️ {error}
              </div>
            )}

            <div className="space-y-4">
              <div>
                <Label htmlFor="username" className="text-xs text-gray-600 uppercase tracking-wide">
                  хэрэглэгчийн нэр
                </Label>
                <Input
                  id="username"
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="munkhoo"
                  className="mt-2 bg-white border-gray-300 rounded-lg h-12"
                  required
                  disabled={loading}
                  maxLength={50}
                />
              </div>

              <div>
                <Label htmlFor="password" className="text-xs text-gray-600 uppercase tracking-wide">
                  нууц үг
                </Label>
                <Input
                  id="password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="mt-2 bg-white border-gray-300 rounded-lg h-12"
                  required
                  disabled={loading}
                  maxLength={100}
                />
              </div>
            </div>

            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Checkbox
                  id="remember"
                  checked={rememberMe}
                  onCheckedChange={(checked) => setRememberMe(checked as boolean)}
                  disabled={loading}
                />
                <Label htmlFor="remember" className="text-sm text-gray-600 cursor-pointer">
                  Намайг сана
                </Label>
              </div>
              <button type="button" className="text-sm text-gray-600 underline">
                Нууц үг мартсан?
              </button>
            </div>

            <Button
              type="submit"
              disabled={loading}
              className="w-full bg-[#1a1a1a] hover:bg-[#2a2a2a] text-white h-12 rounded-full text-sm"
            >
              {loading ? 'Нэвтэрч байна...' : 'Нэвтрэх →'}
            </Button>

            <div className="pt-4">
              <p className="text-xs text-gray-500 text-center">
                Шинэ хэрэглэгч үү?{' '}
                <button
                  type="button"
                  onClick={() => navigate('/register')}
                  className="underline text-gray-700"
                >
                  Бүртгэл үүсгэх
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