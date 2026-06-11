import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router';
import Layout from '../components/Layout';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Search, SlidersHorizontal, Plus, CheckCircle2, Pencil, Trash2 } from 'lucide-react';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '../components/ui/select';

interface ClosetPageProps {
  onLogout: () => void;
}

interface ClothingItem {
  id: number;
  name: string;
  color: string;
  category: string;
  season: string;
  status: string;
  hasImage: boolean;
}

type NotificationType = 'success' | 'updated' | 'deleted' | null;

export default function ClosetPage({ onLogout }: ClosetPageProps) {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  // Filter states
  const [selectedCategory, setSelectedCategory] = useState('Бүгд');
  const [selectedSeason, setSelectedSeason] = useState('Бүгд улирал');
  const [searchQuery, setSearchQuery] = useState('');

  // Backend data
  const [clothingItems, setClothingItems] = useState<ClothingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Notification (3 төрөл)
  const [notification, setNotification] = useState<NotificationType>(null);

  /* ─────────── Backend-ээс хувцас унших ─────────── */
  useEffect(() => {
    const fetchClothing = async () => {
      try {
        const response = await fetch('/api/clothing', {
          credentials: 'include',
        });

        if (response.status === 401) {
          navigate('/login');
          return;
        }

        const data = await response.json();

        if (response.ok && data.success) {
          setClothingItems(data.clothing);
        } else {
          setError(data.error || 'Хувцасны жагсаалт уншихад алдаа гарлаа');
        }
      } catch (err) {
        console.error('Network error:', err);
        setError('Серверт холбогдох боломжгүй байна');
      } finally {
        setLoading(false);
      }
    };

    fetchClothing();
  }, [navigate]);

  /* ─────────── Notification (3 төрөл) ─────────── */
  useEffect(() => {
    let type: NotificationType = null;
    if (searchParams.get('success') === 'true') type = 'success';
    else if (searchParams.get('updated') === 'true') type = 'updated';
    else if (searchParams.get('deleted') === 'true') type = 'deleted';

    if (type) {
      setNotification(type);
      const timer = setTimeout(() => {
        setNotification(null);
        setSearchParams({});
      }, 3000);
      return () => clearTimeout(timer);
    }
  }, [searchParams, setSearchParams]);

  /* ─────────── Filter logic ─────────── */
  const categories = ['Бүгд', 'TOP', 'BOTTOM', 'SHOES', 'DRESSES', 'OUTERWEAR', 'ACCESSORIES'];
  const categoryLabels: Record<string, string> = {
    'Бүгд': 'Бүгд',
    'TOP': 'Tops',
    'BOTTOM': 'Bottoms',
    'SHOES': 'Shoes',
    'DRESSES': 'Dresses',
    'OUTERWEAR': 'Outerwear',
    'ACCESSORIES': 'Accessories',
  };

  const seasons = ['Бүгд улирал', 'SPRING', 'SUMMER', 'AUTUMN', 'WINTER', 'ALL'];
  const seasonLabels: Record<string, string> = {
    'Бүгд улирал': 'Бүгд улирал',
    'SPRING': 'Spring',
    'SUMMER': 'Summer',
    'AUTUMN': 'Autumn',
    'WINTER': 'Winter',
    'ALL': 'All',
  };

  const filteredItems = clothingItems.filter((item) => {
    if (selectedCategory !== 'Бүгд' && item.category !== selectedCategory) {
      return false;
    }
    if (selectedSeason !== 'Бүгд улирал' && item.season !== selectedSeason) {
      return false;
    }
    if (searchQuery && !item.name.toLowerCase().includes(searchQuery.toLowerCase())) {
      return false;
    }
    return true;
  });

  /* ─────────── Status display ─────────── */
  const statusDisplay = (status: string) => {
    switch (status) {
      case 'AVAILABLE':
        return { label: 'Available', bg: 'bg-green-100', text: 'text-green-700', dot: 'bg-green-500' };
      case 'DIRTY':
        return { label: 'Dirty', bg: 'bg-orange-100', text: 'text-orange-700', dot: 'bg-orange-500' };
      case 'NOT_AVAILABLE':
        return { label: 'Not Available', bg: 'bg-gray-100', text: 'text-gray-700', dot: 'bg-gray-500' };
      default:
        return { label: status, bg: 'bg-gray-100', text: 'text-gray-700', dot: 'bg-gray-500' };
    }
  };

  /* ─────────── Render ─────────── */
  return (
    <Layout onLogout={onLogout}>
      {/* ═══════════ NOTIFICATIONS — 3 төрөл ═══════════ */}
      {notification === 'success' && (
        <div className="fixed top-20 right-8 bg-green-50 border border-green-200 rounded-xl shadow-lg p-4 z-50 animate-in fade-in slide-in-from-top-4 duration-300 flex items-center gap-3">
          <CheckCircle2 className="w-5 h-5 text-green-600 shrink-0" />
          <div>
            <p className="text-sm font-medium text-green-800">
              Хувцас амжилттай нэмэгдлээ
            </p>
            <p className="text-xs text-green-600 mt-0.5">
              Шинэ хувцас таны жагсаалтанд нэмэгдсэн
            </p>
          </div>
        </div>
      )}

      {notification === 'updated' && (
        <div className="fixed top-20 right-8 bg-blue-50 border border-blue-200 rounded-xl shadow-lg p-4 z-50 animate-in fade-in slide-in-from-top-4 duration-300 flex items-center gap-3">
          <Pencil className="w-5 h-5 text-blue-600 shrink-0" />
          <div>
            <p className="text-sm font-medium text-blue-800">
              Хувцас амжилттай шинэчлэгдлээ
            </p>
            <p className="text-xs text-blue-600 mt-0.5">
              Хувцасны мэдээллийг шинэчилсэн
            </p>
          </div>
        </div>
      )}

      {notification === 'deleted' && (
        <div className="fixed top-20 right-8 bg-orange-50 border border-orange-200 rounded-xl shadow-lg p-4 z-50 animate-in fade-in slide-in-from-top-4 duration-300 flex items-center gap-3">
          <Trash2 className="w-5 h-5 text-orange-600 shrink-0" />
          <div>
            <p className="text-sm font-medium text-orange-800">
              Хувцас амжилттай устгагдлаа
            </p>
            <p className="text-xs text-orange-600 mt-0.5">
              Хувцас таны жагсаалтаас хасагдсан
            </p>
          </div>
        </div>
      )}

      <div className="space-y-6">
        <div className="flex items-start justify-between">
          <div>
            <p className="text-xs text-gray-500 uppercase tracking-wide mb-2">
              Хувцасны жагсаалт - {clothingItems.length} ширхэг
            </p>
            <h1 className="text-5xl font-serif">Closet</h1>
          </div>

          <div className="flex gap-3">
            <Button
              className="rounded-full bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white"
              onClick={() => navigate('/clothing/new')}
            >
              <Plus className="w-4 h-4 mr-2" />
              Хувцас нэмэх
            </Button>
          </div>
        </div>

        {/* Search + Sort */}
        <div className="flex gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
            <Input
              placeholder="Хувцасныхаа нэрээр хайх..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-11 h-12 bg-white rounded-full border-gray-300"
            />
          </div>
        </div>

        {/* Category filter */}
        <div className="flex gap-3 flex-wrap">
          {categories.map((category) => (
            <Button
              key={category}
              variant={selectedCategory === category ? 'default' : 'outline'}
              size="sm"
              className={`rounded-full ${
                selectedCategory === category
                  ? 'bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white'
                  : 'bg-white border-gray-300'
              }`}
              onClick={() => setSelectedCategory(category)}
            >
              {categoryLabels[category]}
            </Button>
          ))}
        </div>

        {/* Season filter */}
        <div className="flex gap-3 flex-wrap">
          {seasons.map((season) => (
            <Button
              key={season}
              variant={selectedSeason === season ? 'default' : 'outline'}
              size="sm"
              className={`rounded-full ${
                selectedSeason === season
                  ? 'bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white'
                  : 'bg-white border-gray-300'
              }`}
              onClick={() => setSelectedSeason(season)}
            >
              {seasonLabels[season]}
            </Button>
          ))}
        </div>

        {/* Loading state */}
        {loading && (
          <div className="flex items-center justify-center py-16">
            <div className="text-gray-500 text-sm">Уншиж байна...</div>
          </div>
        )}

        {/* Error state */}
        {!loading && error && (
          <div className="bg-red-50 border-l-4 border-red-500 p-4 rounded-lg">
            <p className="text-sm text-red-700">⚠️ {error}</p>
          </div>
        )}

        {/* Empty state */}
        {!loading && !error && filteredItems.length === 0 && clothingItems.length === 0 && (
          <div className="text-center py-16 bg-[#f9f7f4] rounded-2xl">
            <p className="text-gray-500 mb-4">Та одоогоор ямар ч хувцас оруулаагүй байна</p>
            <Button
              className="rounded-full bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white"
              onClick={() => navigate('/clothing/new')}
            >
              <Plus className="w-4 h-4 mr-2" />
              Эхний хувцасаа нэмэх
            </Button>
          </div>
        )}

        {/* No results from filter */}
        {!loading && !error && filteredItems.length === 0 && clothingItems.length > 0 && (
          <div className="text-center py-12 text-gray-500">
            <p>Шүүлтүүртэй тохирох хувцас олдсонгүй</p>
          </div>
        )}

        {/* Clothing grid */}
        {!loading && !error && filteredItems.length > 0 && (
          <div className="grid grid-cols-4 gap-6">
            {filteredItems.map((item) => {
              const status = statusDisplay(item.status);
              return (
                <div
                  key={item.id}
                  className="bg-white rounded-2xl overflow-hidden border border-gray-100 shadow-sm cursor-pointer hover:shadow-md transition-shadow"
                  onClick={() => navigate(`/clothing/${item.id}`)}
                >
                  <div className="relative">
                    <div
                      className="aspect-[3/4] flex items-center justify-center"
                      style={{
                        backgroundColor: item.color || '#e8dfd5',
                      }}
                    >
                      {item.hasImage ? (
                        <img
                          src={`/api/clothing/image?id=${item.id}`}
                          alt={item.name}
                          className="w-full h-full object-cover"
                        />
                      ) : (
                        <div
                          className="w-full h-full"
                          style={{
                            backgroundImage:
                              'repeating-linear-gradient(45deg, transparent, transparent 10px, rgba(0,0,0,0.05) 10px, rgba(0,0,0,0.05) 20px)',
                          }}
                        />
                      )}
                      <div className="absolute top-3 left-3">
                        <div
                          className={`px-2 py-1 rounded-full text-xs font-medium flex items-center gap-1.5 ${status.bg} ${status.text}`}
                        >
                          <div className={`w-1.5 h-1.5 rounded-full ${status.dot}`} />
                          {status.label}
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="p-4">
                    <h3 className="font-medium mb-1 truncate">{item.name}</h3>
                    <p className="text-xs text-gray-500 uppercase">
                      {categoryLabels[item.category] || item.category} · {seasonLabels[item.season] || item.season}
                    </p>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </Layout>
  );
}