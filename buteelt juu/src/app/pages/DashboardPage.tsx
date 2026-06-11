import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';
import Layout from '../components/Layout';
import { Button } from '../components/ui/button';
import { Card } from '../components/ui/card';
import { Sparkles, Trash2, X, User as UserIcon } from 'lucide-react';

interface DashboardPageProps {
  onLogout: () => void;
}

type UICategory = 'outerwear' | 'tops' | 'bottoms' | 'shoes' | 'accessories';
type BackendSlot = 'OUTERWEAR' | 'TOP' | 'BOTTOM' | 'SHOES' | 'ACCESSORIES';

const SLOT_TO_UI: Record<BackendSlot, UICategory> = {
  OUTERWEAR: 'outerwear',
  TOP: 'tops',
  BOTTOM: 'bottoms',
  SHOES: 'shoes',
  ACCESSORIES: 'accessories',
};

interface BackendOutfitItem {
  id: number;
  clothingId: number;
  slot: BackendSlot;
}

interface BackendOutfit {
  id: number;
  name: string;
  date: string | null;
  createdAt: string;
  items: BackendOutfitItem[];
}

interface ClothingItem {
  id: number;
  name: string;
  color: string;
  category: string;
  hasImage: boolean;
}

export default function DashboardPage({ onLogout }: DashboardPageProps) {
  const navigate = useNavigate();
  const username = localStorage.getItem('wardrobeUser') || 'хэрэглэгч';

  /* ─────────── State ─────────── */
  const [outfits, setOutfits] = useState<BackendOutfit[]>([]);
  const [allClothing, setAllClothing] = useState<ClothingItem[]>([]);
  const [loading, setLoading] = useState(true);

  // ⬇⬇⬇ ШИНЭ — Avatar image URL ⬇⬇⬇
  const [avatarImageUrl, setAvatarImageUrl] = useState<string | null>(null);

  // Устгах modal + notification
  const [outfitToDelete, setOutfitToDelete] = useState<BackendOutfit | null>(null);
  const [deleting, setDeleting] = useState(false);
  const [showDeletedNotification, setShowDeletedNotification] = useState(false);

  const stripePattern = {
    backgroundImage:
      'repeating-linear-gradient(45deg, transparent, transparent 8px, rgba(0,0,0,0.045) 8px, rgba(0,0,0,0.045) 9px)',
  };

  /* ─────────── Backend-ээс өгөгдөл унших ─────────── */
  const fetchData = async () => {
    try {
      // ⬇⬇⬇ 3-н endpoint зэрэг ⬇⬇⬇
      const [outfitsResp, clothingResp, avatarResp] = await Promise.all([
        fetch('/api/outfit?recent=6', { credentials: 'include' }),
        fetch('/api/clothing', { credentials: 'include' }),
        fetch('/api/avatar', { credentials: 'include' }),
      ]);

      if (outfitsResp.status === 401 || clothingResp.status === 401 || avatarResp.status === 401) {
        navigate('/login');
        return;
      }

      const outfitsData = await outfitsResp.json();
      const clothingData = await clothingResp.json();
      const avatarData = await avatarResp.json();

      if (outfitsData.success) setOutfits(outfitsData.outfits);
      if (clothingData.success) setAllClothing(clothingData.clothing);

      // ⬇⬇⬇ Avatar байвал URL setлэх ⬇⬇⬇
      if (avatarData.success && avatarData.avatar?.hasImage) {
        setAvatarImageUrl(`/api/avatar/image?t=${Date.now()}`);
      }
    } catch (err) {
      console.error('Dashboard fetch error:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [navigate]);

  /* ─────────── Outfit устгах ─────────── */
  const handleDeleteClick = (outfit: BackendOutfit, e: React.MouseEvent) => {
    e.stopPropagation();
    setOutfitToDelete(outfit);
  };

  const handleDeleteConfirm = async () => {
    if (!outfitToDelete) return;

    setDeleting(true);
    try {
      const response = await fetch(`/api/outfit?id=${outfitToDelete.id}`, {
        method: 'DELETE',
        credentials: 'include',
      });

      const data = await response.json();
      if (response.ok && data.success) {
        setOutfits((prev) => prev.filter((o) => o.id !== outfitToDelete.id));
        setOutfitToDelete(null);

        setShowDeletedNotification(true);
        setTimeout(() => setShowDeletedNotification(false), 3000);
      } else {
        alert(data.error || 'Устгахад алдаа гарлаа');
      }
    } catch (err) {
      console.error('Delete error:', err);
      alert('Серверт холбогдох боломжгүй');
    } finally {
      setDeleting(false);
    }
  };

  const handleDeleteCancel = () => {
    setOutfitToDelete(null);
  };

  /* ─────────── Helpers ─────────── */
  const getClothingById = (id: number): ClothingItem | undefined => {
    return allClothing.find((c) => c.id === id);
  };

  const getOutfitSlot = (outfit: BackendOutfit, cat: UICategory): ClothingItem | null => {
    const targetSlot = Object.entries(SLOT_TO_UI).find(([_, ui]) => ui === cat)?.[0] as BackendSlot;
    const item = outfit.items.find((i) => i.slot === targetSlot);
    if (!item) return null;
    return getClothingById(item.clothingId) || null;
  };

  const formatDate = (dateStr: string | null): { day: string; date: string; month: string } => {
    if (!dateStr) return { day: '—', date: '—', month: '—' };
    const d = new Date(dateStr);
    const dayLabels = ['НЯМ', 'ДА', 'МЯ', 'ЛХ', 'ПҮ', 'БА', 'БЯМ'];
    return {
      day: dayLabels[d.getDay()],
      date: String(d.getDate()).padStart(2, '0'),
      month: String(d.getMonth() + 1).padStart(2, '0'),
    };
  };

  const slotPositions: Array<{
    cat: UICategory;
    style: React.CSSProperties;
    short?: string;
  }> = [
    { cat: 'accessories', style: { top: '4%', right: '-15%' }, short: 'ACC' },
    { cat: 'outerwear', style: { top: '22%', left: '-18%' } },
    { cat: 'tops', style: { top: '42%', right: '-15%' } },
    { cat: 'bottoms', style: { top: '62%', left: '-15%' } },
    { cat: 'shoes', style: { top: '80%', right: '-10%' } },
  ];

  const slotShortLabels: Record<UICategory, string> = {
    outerwear: 'OUTR',
    tops: 'TOPS',
    bottoms: 'BTM',
    shoes: 'SHOE',
    accessories: 'ACC',
  };

  const recentClothing = allClothing.slice(0, 5);

  return (
    <Layout onLogout={onLogout}>
      {/* DELETE NOTIFICATION */}
      {showDeletedNotification && (
        <div className="fixed top-20 right-8 bg-orange-50 border border-orange-200 rounded-xl shadow-lg p-4 z-50 animate-in fade-in slide-in-from-top-4 duration-300 flex items-center gap-3">
          <Trash2 className="w-5 h-5 text-orange-600 shrink-0" />
          <div>
            <p className="text-sm font-medium text-orange-800">Outfit амжилттай устгагдлаа</p>
            <p className="text-xs text-orange-600 mt-0.5">Outfit таны жагсаалтаас хасагдсан</p>
          </div>
        </div>
      )}

      {/* DELETE CONFIRMATION MODAL */}
      {outfitToDelete && (
        <div
          className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4"
          onClick={handleDeleteCancel}
        >
          <div className="bg-white rounded-2xl p-6 max-w-md w-full shadow-2xl" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-3 mb-4">
              <div className="w-10 h-10 rounded-full bg-red-100 flex items-center justify-center">
                <Trash2 className="w-5 h-5 text-red-600" />
              </div>
              <h3 className="text-lg font-serif">Outfit устгах уу?</h3>
            </div>
            <p className="text-sm text-gray-600 mb-6">
              <span className="font-medium text-gray-900">"{outfitToDelete.name || 'Нэргүй'}"</span> outfit-ыг устгахад итгэлтэй байна уу? Энэ үйлдлийг буцаах боломжгүй.
            </p>
            <div className="flex gap-3 justify-end">
              <Button variant="outline" className="rounded-full" onClick={handleDeleteCancel} disabled={deleting}>
                <X className="w-4 h-4 mr-2" />
                Цуцлах
              </Button>
              <Button
                className="rounded-full bg-red-600 hover:bg-red-700 text-white"
                onClick={handleDeleteConfirm}
                disabled={deleting}
              >
                <Trash2 className="w-4 h-4 mr-2" />
                {deleting ? 'Устгаж байна...' : 'Тийм, устгах'}
              </Button>
            </div>
          </div>
        </div>
      )}

      <div className="space-y-8">
        {/* Heading */}
        <div className="flex items-start justify-between">
          <div>
            <h1 className="text-5xl font-serif mb-2">
              Сайн уу, <em className="font-serif italic">{username}.</em>
            </h1>
          </div>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-4 gap-6">
          {[
            { num: String(allClothing.length), label: 'хувцас', sub: 'бүртгэгдсэн' },
            { num: String(outfits.length), label: 'outfit', sub: 'хадгалсан' },
            { num: String(allClothing.filter((c) => c.hasImage).length), label: 'зурагтай', sub: 'хувцас' },
            {
              num: allClothing.length > 0
                ? `${Math.round((allClothing.filter((c) => c.hasImage).length / allClothing.length) * 100)}%`
                : '0%',
              label: 'дүүргэлт',
              sub: 'CLOSET',
            },
          ].map((s, i) => (
            <Card key={i} className="bg-[#e8dfd5] rounded-3xl p-6 border-none shadow-sm">
              <div className="text-5xl font-serif mb-2">{s.num}</div>
              <div className="text-xs text-gray-600 uppercase tracking-wide">{s.label}</div>
              <div className="text-xs text-gray-500">{s.sub}</div>
            </Card>
          ))}
        </div>

        {/* ═══════════ ХАДГАЛСАН OUTFIT-УУД ═══════════ */}
        <div>
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-2xl font-serif">Хадгалсан outfit-ууд</h2>
            {outfits.length > 0 && (
              <Button
                className="rounded-full bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white"
                onClick={() => navigate('/create')}
              >
                <Sparkles className="w-4 h-4 mr-2" />
                Шинэ Outfit
              </Button>
            )}
          </div>

          {loading ? (
            <div className="text-center py-12 text-sm text-gray-500">Уншиж байна...</div>
          ) : outfits.length === 0 ? (
            <div className="text-center py-16 bg-[#f9f7f4] rounded-3xl">
              <p className="text-gray-500 mb-4">Та одоогоор ямар ч outfit хадгалаагүй байна</p>
              <Button
                className="rounded-full bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white"
                onClick={() => navigate('/create')}
              >
                <Sparkles className="w-4 h-4 mr-2" />
                Эхний Outfit-оо үүсгэх
              </Button>
            </div>
          ) : (
            <div className="grid grid-cols-3 gap-6">
              {outfits.slice(0, 6).map((outfit) => {
                const itemCount = outfit.items.length;

                return (
                  <Card
                    key={outfit.id}
                    onClick={() => navigate(`/outfits/${outfit.id}`)}
                    className="bg-white rounded-3xl p-6 border-none shadow-sm hover:shadow-md transition cursor-pointer group relative"
                  >
                    {/* Header */}
                    <div className="flex items-center justify-between mb-5">
                      <div className="inline-flex items-center gap-2 bg-[#f5efe6] rounded-full px-3 py-1 text-[10px] text-gray-700"></div>
                      <span className="text-xs text-gray-500">{itemCount} зүйл</span>
                    </div>

                    {/* ⬇⬇⬇ Mini arch with AVATAR background ⬇⬇⬇ */}
                    <div className="flex items-center justify-center py-6">
                      {/* Outer container — overflow VISIBLE для slot pills */}
                      <div className="relative w-[180px] h-[240px]">
                        {/* Inner clip — arch shape + avatar */}
                        <div
                          className="absolute inset-0 rounded-t-[90px] bg-[#ebe2d2] group-hover:bg-[#e0d4c0] transition overflow-hidden"
                          style={!avatarImageUrl ? stripePattern : undefined}
                        >
                          {avatarImageUrl ? (
                            <>
                              <img
                                src={avatarImageUrl}
                                alt="Avatar"
                                className="absolute inset-0 w-full h-full object-cover"
                              />
                              <div className="absolute inset-0 bg-gradient-to-b from-transparent via-transparent to-black/10 pointer-events-none" />
                            </>
                          ) : (
                            <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
                              <UserIcon className="w-6 h-6 text-[#3d2e1e]/50" strokeWidth={1.5} />
                            </div>
                          )}
                        </div>

                        {/* Slot pills — гадагшаа цухуйна, avatar-ийн дээр */}
                        {slotPositions.map((s) => {
                          const clothing = getOutfitSlot(outfit, s.cat);
                          const isFilled = !!clothing;
                          return (
                            <div
                              key={s.cat}
                              style={s.style}
                              className={`absolute w-16 h-16 rounded-full bg-white shadow-md flex items-center justify-center text-[8px] font-medium uppercase tracking-wider overflow-hidden border-2 border-white z-10 ${
                                isFilled ? 'text-[#3d2e1e]' : 'text-gray-300'
                              }`}
                            >
                              {clothing && clothing.hasImage ? (
                                <img
                                  src={`/api/clothing/image?id=${clothing.id}`}
                                  alt={clothing.name}
                                  className="w-full h-full object-cover"
                                />
                              ) : clothing ? (
                                <div
                                  className="w-full h-full"
                                  style={{ backgroundColor: clothing.color || '#ebe2d2' }}
                                />
                              ) : (
                                slotShortLabels[s.cat]
                              )}
                            </div>
                          );
                        })}
                      </div>
                    </div>

                    {/* Outfit name + DELETE icon */}
                    <div className="mt-4 pt-4 border-t border-gray-100 flex items-end justify-between">
                      <div className="flex-1 min-w-0">
                        <p className="text-[10px] text-gray-400 uppercase tracking-[0.18em] mb-1">Outfit</p>
                        <p className="font-serif text-lg text-[#1a1a1a] truncate">{outfit.name || 'Нэргүй'}</p>
                      </div>

                      <button
                        onClick={(e) => handleDeleteClick(outfit, e)}
                        className="ml-3 w-9 h-9 rounded-full bg-gray-50 hover:bg-red-50 hover:text-red-600 flex items-center justify-center text-gray-400 transition shrink-0"
                        title="Outfit устгах"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </Card>
                );
              })}
            </div>
          )}
        </div>

        {/* Recent clothing + zövlömj */}
        <div className="grid grid-cols-2 gap-6">
          <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
            <div className="flex items-center justify-between mb-4">
              <div className="text-xs text-gray-500 uppercase tracking-wide">Сүүлд нэмсэн хувцас</div>
              <button
                onClick={() => navigate('/clothing')}
                className="text-xs text-gray-500 hover:text-[#3d2e1e] underline"
              >
                Бүгд харах
              </button>
            </div>

            {recentClothing.length === 0 ? (
              <div className="text-center py-8 text-sm text-gray-500">Хувцас алга</div>
            ) : (
              <div className="grid grid-cols-5 gap-3">
                {recentClothing.map((item) => (
                  <div
                    key={item.id}
                    onClick={() => navigate(`/clothing/${item.id}`)}
                    className="aspect-square rounded-xl flex items-center justify-center relative cursor-pointer hover:opacity-80 transition overflow-hidden"
                    style={{ backgroundColor: item.color || '#e8dfd5' }}
                  >
                    {item.hasImage ? (
                      <img
                        src={`/api/clothing/image?id=${item.id}`}
                        alt={item.name}
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      <span className="text-[10px] text-gray-700 text-center px-1 font-medium">{item.name}</span>
                    )}
                  </div>
                ))}
              </div>
            )}
          </Card>

          <Card className="bg-[#e8dfd5] rounded-2xl p-6 border-none shadow-sm">
            <div className="text-xs text-gray-500 uppercase tracking-wide mb-4">Зөвлөмж</div>
            <div className="mb-4">
              <div className="text-lg font-serif mb-1">Өнөөдөр 16° · бага зэрэг сэрүүн</div>
              <p className="text-sm text-gray-700">Нимгэн trench эсвэл linen blazer-тэй уялдсан гутал тохирно.</p>
            </div>
            <div className="flex flex-wrap gap-2">
              {['Linen blazer', 'Wide-leg jean', 'Loafer'].map((tag) => (
                <div key={tag} className="px-3 py-1 bg-[#d4c5b0] rounded-full text-xs">
                  {tag}
                </div>
              ))}
            </div>
          </Card>
        </div>
      </div>
    </Layout>
  );
}