import { useState, useEffect, useRef } from 'react';
import { useNavigate, useLocation } from 'react-router';
import { LogOut, User as UserIcon } from 'lucide-react';

interface LayoutProps {
  children: React.ReactNode;
  onLogout: () => void;
}

export default function Layout({ children, onLogout }: LayoutProps) {
  const navigate = useNavigate();
  const location = useLocation();
  const username = localStorage.getItem('wardrobeUser') || 'Мөнхөө';

  // ─────────── User menu dropdown state ───────────
  const [menuOpen, setMenuOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  // ProfilePage-аас хадгалсан зураг байвал унших
  const [faceImage, setFaceImage] = useState<string | null>(null);
  useEffect(() => {
    try {
      const saved = localStorage.getItem('wardrobeAvatar');
      if (saved) {
        const a = JSON.parse(saved);
        if (a.aiModelImage) setFaceImage(a.aiModelImage);
        else if (a.faceImage) setFaceImage(a.faceImage);
      }
    } catch {
      /* ignore */
    }
  }, [menuOpen]);

  // ─────────── Click outside to close ───────────
  useEffect(() => {
    if (!menuOpen) return;
    const handleClickOutside = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setMenuOpen(false);
      }
    };
    const handleEscape = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setMenuOpen(false);
    };
    document.addEventListener('mousedown', handleClickOutside);
    document.addEventListener('keydown', handleEscape);
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
      document.removeEventListener('keydown', handleEscape);
    };
  }, [menuOpen]);

  const navItems = [
    { path: '/dashboard', label: 'Эхлэл' },
    { path: '/clothing', label: 'Хувцасны жагсаалт' },
    { path: '/create', label: 'Outfit бэлдэх' },
    { path: '/profile', label: 'Профайл' },
  ];

  const handleProfileClick = () => {
    setMenuOpen(false);
    navigate('/profile');
  };

  // Username-ны эхний үсэг — fallback avatar-д
  const initial = username.charAt(0).toUpperCase();

  return (
    <div className="min-h-screen bg-[#f5f3f0]">
      <header className="sticky top-0 z-50 bg-white/85 backdrop-blur-md border-b border-gray-200/60">
        <div className="max-w-7xl mx-auto px-8 py-4 flex items-center justify-between">
          <div className="flex items-center gap-8">
            <div className="flex items-center gap-2">
              <div className="w-6 h-6 bg-black rounded-full"></div>
              <span className="text-lg font-semibold mr-50">Wardrobe</span>
            </div>

            <nav className="flex justify-center gap-8">
              {navItems.map((item) => (
                <button
                  key={item.path}
                  onClick={() => navigate(item.path)}
                  className={`text-sm relative pb-1 transition ${
                    location.pathname === item.path
                      ? 'font-medium border-b-2 border-black'
                      : 'text-gray-600 hover:text-black'
                  }`}
                >
                  {item.label}
                </button>
              ))}
            </nav>
          </div>

          {/* ─────────── User menu trigger + dropdown ─────────── */}
          <div className="flex items-center gap-4 relative" ref={menuRef}>
            <span className="text-sm text-gray-600">Сайн уу, {username}</span>

            {/* Avatar trigger */}
            <button
              onClick={() => setMenuOpen((o) => !o)}
              className={`w-9 h-9 rounded-full overflow-hidden flex items-center justify-center text-sm font-medium transition ring-offset-2 ${
                menuOpen
                  ? 'ring-2 ring-[#3d2e1e] ring-offset-white'
                  : 'hover:ring-2 hover:ring-[#3d2e1e]/40 hover:ring-offset-white'
              } ${faceImage ? '' : 'bg-[#d4c5b0]'}`}
              aria-label="Хэрэглэгчийн цэс"
              aria-expanded={menuOpen}
            >
              {faceImage ? (
                <img
                  src={faceImage}
                  alt={username}
                  className="w-full h-full object-cover"
                />
              ) : (
                initial
              )}
            </button>

            {/* Dropdown */}
            {menuOpen && (
              <div className="absolute right-0 top-full mt-3 w-72 rounded-2xl bg-white shadow-lg border border-gray-200/60 overflow-hidden animate-in fade-in slide-in-from-top-2 duration-150">
                {/* Header part — avatar + name */}
                <button
                  onClick={handleProfileClick}
                  className="w-full px-5 py-5 flex items-center gap-4 hover:bg-[#f5f3f0] transition text-left"
                >
                  <div
                    className={`w-14 h-14 rounded-full overflow-hidden flex items-center justify-center text-lg font-medium shrink-0 ${
                      faceImage ? '' : 'bg-[#d4c5b0]'
                    }`}
                  >
                    {faceImage ? (
                      <img
                        src={faceImage}
                        alt={username}
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      initial
                    )}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="text-base font-medium text-[#1a1a1a] truncate">
                      {username}
                    </p>
                    <p className="text-xs text-gray-500 mt-0.5">
                      Профайл харах →
                    </p>
                  </div>
                </button>

                <div className="border-t border-gray-100" />

                <div className="border-t border-gray-100" />

                {/* Logout button */}
                <button
                  onClick={onLogout}
                  className="w-full px-5 py-3 flex items-center gap-3 text-sm text-red-600 hover:bg-red-50 transition"
                >
                  <LogOut className="w-4 h-4" />
                  <span className="font-medium">Гарах</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-8 py-8">{children}</main>
    </div>
  );
}