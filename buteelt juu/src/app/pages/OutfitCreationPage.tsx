import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';
import Layout from '../components/Layout';
import { Button } from '../components/ui/button';
import { Card } from '../components/ui/card';
import { Input } from '../components/ui/input';
import {
  Snowflake,
  Pencil,
  X,
  Sparkles,
  Check,
  Plus,
  User as UserIcon,
} from 'lucide-react';

interface OutfitCreationPageProps {
  onLogout: () => void;
}

type UICategory = 'tops' | 'bottoms' | 'shoes' | 'outerwear' | 'accessories';
type BackendCategory = 'TOP' | 'BOTTOM' | 'SHOES' | 'OUTERWEAR' | 'ACCESSORIES';

const UI_TO_BACKEND: Record<UICategory, BackendCategory> = {
  tops: 'TOP',
  bottoms: 'BOTTOM',
  shoes: 'SHOES',
  outerwear: 'OUTERWEAR',
  accessories: 'ACCESSORIES',
};

const BACKEND_TO_UI: Record<BackendCategory, UICategory> = {
  TOP: 'tops',
  BOTTOM: 'bottoms',
  SHOES: 'shoes',
  OUTERWEAR: 'outerwear',
  ACCESSORIES: 'accessories',
};

interface ClothingItem {
  id: number;
  name: string;
  color: string;
  category: BackendCategory;
  season: string;
  status: string;
  hasImage: boolean;
}

interface WeatherDay {
  date: string;
  temperature: number;
  temperatureMin: number;
  temperatureMax: number;
  weatherCode: number;
  condition: string;
  windSpeed: number;
  humidity: number;
  city: string;
  advice?: string;
}

export default function OutfitCreationPage({ onLogout }: OutfitCreationPageProps) {
  const navigate = useNavigate();

  /* ─────────── State ─────────── */
  const today = new Date();
  const [selectedDate, setSelectedDate] = useState<Date>(new Date());
  const [activeTab, setActiveTab] = useState<UICategory>('tops');

  const [selectedItems, setSelectedItems] = useState<Record<UICategory, number | null>>({
    outerwear: null,
    tops: null,
    bottoms: null,
    shoes: null,
    accessories: null,
  });

  const [outfitName, setOutfitName] = useState('Outfit-ийн нэр');
  const [showNameInput, setShowNameInput] = useState(false);

  const [allClothing, setAllClothing] = useState<ClothingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const [avatarImageUrl, setAvatarImageUrl] = useState<string | null>(null);

  const [weeklyWeather, setWeeklyWeather] = useState<WeatherDay[]>([]);
  const [weatherLoading, setWeatherLoading] = useState(true);

  /* ─────────── Backend-аас Avatar + Clothing + Weather зэрэг унших ─────────── */
  useEffect(() => {
    const fetchData = async () => {
      try {
        const [clothingResp, avatarResp, weatherResp] = await Promise.all([
          fetch('/api/clothing', { credentials: 'include' }),
          fetch('/api/avatar', { credentials: 'include' }),
          fetch('/api/weather', { credentials: 'include' }),
        ]);

        if (clothingResp.status === 401 || avatarResp.status === 401) {
          navigate('/login');
          return;
        }

        // Clothing
        const clothingData = await clothingResp.json();
        if (clothingResp.ok && clothingData.success) {
          setAllClothing(clothingData.clothing);
        } else {
          setError(clothingData.error || 'Хувцас уншихад алдаа гарлаа');
        }

        // Avatar
        const avatarData = await avatarResp.json();
        if (avatarResp.ok && avatarData.success && avatarData.avatar?.hasImage) {
          setAvatarImageUrl(`/api/avatar/image?t=${Date.now()}`);
        }

        // Weather
        const weatherData = await weatherResp.json();
        if (weatherResp.ok && weatherData.success) {
          setWeeklyWeather(weatherData.weeklyWeather);
        }
      } catch (err) {
        console.error(err);
        setError('Серверт холбогдох боломжгүй');
      } finally {
        setLoading(false);
        setWeatherLoading(false);
      }
    };
    fetchData();
  }, [navigate]);

  /* ─────────── Days жагсаалт (өнөөдрөөс эхэлсэн 7 хоног) ─────────── */
  const days = (() => {
    const result: { label: string; date: number; fullDate: Date }[] = [];
    const labelMap = ['Ня', 'Да', 'Мя', 'Лх', 'Пү', 'Ба', 'Бя'];

    for (let i = 0; i < 7; i++) {
      const d = new Date(today);
      d.setDate(today.getDate() + i);
      result.push({
        label: labelMap[d.getDay()],
        date: d.getDate(),
        fullDate: d,
      });
    }
    return result;
  })();

  const slotOrder: UICategory[] = ['outerwear', 'tops', 'bottoms', 'shoes', 'accessories'];
  const slotLabels: Record<UICategory, string> = {
    outerwear: 'OUTERWEAR',
    tops: 'TOPS',
    bottoms: 'BOTTOMS',
    shoes: 'SHOES',
    accessories: 'ACCESSORIES',
  };
  const tabLabels: Record<UICategory, string> = {
    tops: 'Tops',
    bottoms: 'Bottoms',
    shoes: 'Shoes',
    outerwear: 'Outerwear',
    accessories: 'Acc',
  };

  const filledCount = Object.values(selectedItems).filter((v) => v !== null).length;

  const stripePattern = {
    backgroundImage:
      'repeating-linear-gradient(45deg, transparent, transparent 8px, rgba(0,0,0,0.045) 8px, rgba(0,0,0,0.045) 9px)',
  };

  /* ─────────── Хэрэглэгчийн сонголт ─────────── */
  const handleSelect = (category: UICategory, clothingId: number) => {
    setSelectedItems((prev) => ({
      ...prev,
      [category]: prev[category] === clothingId ? null : clothingId,
    }));
  };

  const getSelectedItem = (category: UICategory): ClothingItem | null => {
    const id = selectedItems[category];
    if (!id) return null;
    return allClothing.find((c) => c.id === id) || null;
  };

  const getItemsByCategory = (category: UICategory): ClothingItem[] => {
    const backendCat = UI_TO_BACKEND[category];
    return allClothing.filter((c) => c.category === backendCat);
  };

  /* ─────────── Outfit хадгалах ─────────── */
  const handleSave = async () => {
    if (filledCount === 0) {
      alert('Хамгийн багадаа 1 хувцас сонгоно уу');
      return;
    }

    setSaving(true);
    try {
      const dateStr = selectedDate.toISOString().split('T')[0];

      const items = slotOrder
        .filter((cat) => selectedItems[cat] !== null)
        .map((cat) => ({
          clothingId: selectedItems[cat],
          slot: UI_TO_BACKEND[cat],
        }));

      const response = await fetch('/api/outfit', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          name: outfitName,
          date: dateStr,
          items,
        }),
      });

      const data = await response.json();
      if (response.ok && data.success) {
        navigate('/dashboard?outfit_created=true');
      } else {
        alert(data.error || 'Outfit хадгалахад алдаа гарлаа');
      }
    } catch (err) {
      console.error(err);
      alert('Серверт холбогдох боломжгүй');
    } finally {
      setSaving(false);
    }
  };

  const handleClear = () => {
    setSelectedItems({
      outerwear: null,
      tops: null,
      bottoms: null,
      shoes: null,
      accessories: null,
    });
  };

  const handleRandom = () => {
    const newSelection: Record<UICategory, number | null> = {
      outerwear: null,
      tops: null,
      bottoms: null,
      shoes: null,
      accessories: null,
    };
    slotOrder.forEach((cat) => {
      const items = getItemsByCategory(cat);
      if (items.length > 0) {
        const random = items[Math.floor(Math.random() * items.length)];
        newSelection[cat] = random.id;
      }
    });
    setSelectedItems(newSelection);
  };

  const slotPositions: Array<{
    cat: UICategory;
    style: React.CSSProperties;
    short?: string;
  }> = [
      { cat: 'accessories', style: { top: '4%', right: '-15%' }, short: 'ACC' },
      { cat: 'outerwear', style: { top: '20%', left: '-18%' } },
      { cat: 'tops', style: { top: '40%', right: '-15%' } },
      { cat: 'bottoms', style: { top: '60%', left: '-15%' } },
      { cat: 'shoes', style: { top: '80%', right: '-10%' } },
    ];

  /* ─────────── Weather helper-ууд ─────────── */
  const getSelectedDayWeather = (): WeatherDay | null => {
    const dateStr = selectedDate.toISOString().split('T')[0];
    return weeklyWeather.find((w) => w.date === dateStr) || null;
  };

  const getWeatherIcon = (code: number): string => {
    if (code === 0) return '☀️';
    if (code === 1 || code === 2) return '🌤️';
    if (code === 3) return '☁️';
    if (code === 45 || code === 48) return '🌫️';
    if (code >= 51 && code <= 57) return '🌦️';
    if (code >= 61 && code <= 67) return '🌧️';
    if (code >= 71 && code <= 77) return '❄️';
    if (code >= 80 && code <= 82) return '⛈️';
    if (code >= 85 && code <= 86) return '🌨️';
    if (code === 95 || code === 96 || code === 99) return '⛈️';
    return '🌡️';
  };

  const currentDayWeather = getSelectedDayWeather();
  const isToday = selectedDate.toDateString() === today.toDateString();

  return (
    <Layout onLogout={onLogout}>
      <div className="grid grid-cols-[260px_1fr_360px] gap-6 min-h-[calc(100vh-120px)]">
        {/* ─────────── LEFT SIDEBAR ─────────── */}
        <aside className="space-y-7">
          <div>
            <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em] mb-3">
              Outfit бэлдэх
            </p>
            <h1 className="text-[40px] leading-[1.05] font-serif text-[#1a1a1a]">
              Хэрхэн
              <br />
              хувцаслах вэ?
            </h1>
          </div>

          <div>
            <div className="flex items-center justify-between mb-3">
              <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em]">
                Өнөөдрөөс хойш 7 хоног
              </p>
            </div>
            <div className="grid grid-cols-7 gap-1">
              {days.map((d) => {
                const active = selectedDate.toDateString() === d.fullDate.toDateString();
                const isFirstDay = d.fullDate.toDateString() === today.toDateString();
                return (
                  <button
                    key={d.fullDate.toISOString()}
                    onClick={() => setSelectedDate(d.fullDate)}
                    className={`flex flex-col items-center py-2 rounded-lg transition relative ${active ? 'bg-black text-white' : 'text-gray-700 hover:bg-white'
                      }`}
                  >
                    <span
                      className={`text-[9px] uppercase tracking-wider ${active ? 'opacity-80' : 'text-gray-400'
                        }`}
                    >
                      {d.label}
                    </span>
                    <span className="text-base font-medium mt-0.5">{d.date}</span>
                    {isFirstDay && !active && (
                      <span className="absolute bottom-0.5 w-1 h-1 rounded-full bg-[#3d2e1e]" />
                    )}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Weather card — DYNAMIC */}
          <Card className="bg-white rounded-2xl p-5 border-none shadow-sm space-y-4">
            <div className="flex items-center justify-between text-[10px] uppercase tracking-[0.22em] text-gray-500">
              <span className="flex items-center gap-1.5">
                <Snowflake className="w-3 h-3" />
                Цаг агаар
              </span>
              <span>{currentDayWeather?.city || 'Улаанбаатар'}</span>
            </div>

            {weatherLoading ? (
              <div className="py-4 text-center text-xs text-gray-400">
                Уншиж байна...
              </div>
            ) : currentDayWeather ? (
              <>
                <div className="flex items-baseline gap-2">
                  <span className="text-4xl leading-none">
                    {getWeatherIcon(currentDayWeather.weatherCode)}
                  </span>
                  {isToday ? (
                    <>
                      <span className="text-[56px] leading-none font-serif text-[#1a1a1a]">
                        {Math.round(currentDayWeather.temperature)}°
                      </span>
                      <span className="text-xs text-gray-500">
                        / {Math.round(currentDayWeather.temperatureMin)}° шөнө
                      </span>
                    </>
                  ) : (
                    <>
                      <span className="text-[36px] leading-none font-serif text-[#1a1a1a]">
                        {Math.round(currentDayWeather.temperatureMax)}°
                      </span>
                      <span className="text-xs text-gray-500">
                        / {Math.round(currentDayWeather.temperatureMin)}° шөнө
                      </span>
                    </>
                  )}
                </div>

                <p className="text-xs text-gray-600 leading-relaxed">
                  {currentDayWeather.condition}
                  {isToday && currentDayWeather.windSpeed > 0 && (
                    <> · салхи {Math.round(currentDayWeather.windSpeed)} м/с</>
                  )}
                  {isToday && currentDayWeather.humidity > 0 && (
                    <> · чийгшил {currentDayWeather.humidity}%</>
                  )}
                </p>

                {isToday && currentDayWeather.advice && (
                  <div className="bg-[#d9c4a8] rounded-lg px-3 py-2.5 text-xs text-[#3d2e1e] leading-relaxed">
                    {currentDayWeather.advice}
                  </div>
                )}

                {!isToday && (
                  <div className="bg-[#f5efe6] rounded-lg px-3 py-2.5 text-[10px] text-gray-500 leading-relaxed">
                    Forecast — тухайн өдрийн max/min температур
                  </div>
                )}
              </>
            ) : (
              <div className="py-4 text-center text-xs text-gray-400">
                Цаг агаар авч чадсангүй
              </div>
            )}
          </Card>
        </aside>

        {/* ═══════════ CENTER CANVAS ═══════════ */}
        <section className="flex flex-col">
          <div className="flex items-center justify-between mb-6">

            {showNameInput ? (
              <Input
                value={outfitName}
                onChange={(e) => setOutfitName(e.target.value)}
                onBlur={() => setShowNameInput(false)}
                onKeyDown={(e) => e.key === 'Enter' && setShowNameInput(false)}
                placeholder="Outfit нэр"
                autoFocus
                maxLength={50}
                className="w-64 h-9 rounded-full text-sm"
              />
            ) : (
              <button
                onClick={() => setShowNameInput(true)}
                className="inline-flex items-center gap-2 bg-white border border-gray-200 rounded-full px-4 py-2 text-sm hover:bg-gray-50 transition"
              >
                <Pencil className="w-3.5 h-3.5" />
                {outfitName}
              </button>
            )}
          </div>

          <div className="flex-1 relative flex items-center justify-center">
            <div className="relative w-[420px] h-[580px]">
              <div
                className="absolute inset-0 rounded-t-[240px] bg-[#ebe2d2] overflow-hidden"
                style={!avatarImageUrl ? stripePattern : undefined}
              >
                {avatarImageUrl ? (
                  <>
                    <img
                      src={avatarImageUrl}
                      alt="Your avatar"
                      className="absolute inset-0 w-full h-full object-cover"
                    />
                    <div className="absolute inset-0 bg-gradient-to-b from-transparent via-transparent to-black/10 pointer-events-none" />
                  </>
                ) : (
                  <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
                    <div className="w-16 h-16 rounded-full bg-white/60 flex items-center justify-center mb-2">
                      <UserIcon className="w-8 h-8 text-[#3d2e1e]/55" strokeWidth={1.5} />
                    </div>
                    <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em] text-center px-4">
                      Profile-аас AI model<br />үүсгэж тохируулна уу
                    </p>
                  </div>
                )}
              </div>

              {slotPositions.map((s) => {
                const text = s.short ?? slotLabels[s.cat];
                const isFilled = !!selectedItems[s.cat];
                const item = getSelectedItem(s.cat);
                return (
                  <button
                    key={s.cat}
                    onClick={() => setActiveTab(s.cat)}
                    style={s.style}
                    className={`absolute w-[110px] h-[110px] rounded-full bg-white shadow-lg flex items-center justify-center text-[10px] font-medium uppercase tracking-wider transition hover:scale-105 overflow-hidden border-2 border-white z-10 ${isFilled ? 'text-[#3d2e1e]' : 'text-gray-400'
                      }`}
                  >
                    {item && item.hasImage ? (
                      <img
                        src={`/api/clothing/image?id=${item.id}`}
                        alt={item.name}
                        className="w-full h-full object-cover"
                      />
                    ) : item ? (
                      <div
                        className="w-full h-full flex items-center justify-center"
                        style={{ backgroundColor: item.color || '#ebe2d2' }}
                      >
                        <span className="text-white text-[10px] uppercase tracking-wider drop-shadow font-medium">
                          {item.name.length > 8 ? item.name.slice(0, 7) + '…' : item.name}
                        </span>
                      </div>
                    ) : (
                      text
                    )}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="flex items-center justify-center gap-3 pt-6">
            <Button
              variant="outline"
              className="rounded-full bg-white border-gray-200 px-5 hover:bg-gray-50"
              onClick={handleClear}
            >
              <X className="w-4 h-4 mr-2" />
              Цэвэрлэх
            </Button>
            <Button
              className="rounded-full bg-[#1f1810] hover:bg-[#100800] text-white px-5"
              onClick={handleRandom}
              disabled={allClothing.length === 0}
            >
              <Sparkles className="w-4 h-4 mr-2" />
              Санамсаргүйгээр
            </Button>
            <Button
              className="rounded-full bg-[#5a3e25] hover:bg-[#4a2e15] text-white px-5"
              onClick={handleSave}
              disabled={saving || filledCount === 0}
            >
              <Check className="w-4 h-4 mr-2" />
              {saving ? 'Хадгалж байна...' : 'Outfit хадгалах'}
            </Button>
          </div>
        </section>

        {/* ─────────── RIGHT SIDEBAR ─────────── */}
        <aside className="space-y-5">
          <div>
            <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em] mb-1">
              Outfit бүрэлдэхүүн
            </p>
            <p className="text-lg font-medium">
              5 slot ·{' '}
              <span className="text-gray-500 font-normal">
                {filledCount}/5 бөглөгдсөн
              </span>
            </p>
          </div>

          <div className="grid grid-cols-5 gap-1.5">
            {slotOrder.map((cat) => {
              const item = getSelectedItem(cat);
              const isActive = activeTab === cat;
              const isEmpty = !item;

              return (
                <button
                  key={cat}
                  onClick={() => setActiveTab(cat)}
                  className="text-center group"
                >
                  <div
                    className={`aspect-square rounded-xl flex items-center justify-center mb-1.5 transition overflow-hidden ${isActive ? 'ring-2 ring-[#3d2e1e] ring-offset-1 ring-offset-[#f5efe6]' : ''
                      } ${isEmpty
                        ? 'bg-white border border-dashed border-gray-300'
                        : ''
                      }`}
                    style={
                      isEmpty
                        ? {}
                        : item?.hasImage
                          ? {}
                          : { backgroundColor: item?.color || '#ebe2d2' }
                    }
                  >
                    {isEmpty ? (
                      <Plus className="w-4 h-4 text-gray-400" />
                    ) : item.hasImage ? (
                      <img
                        src={`/api/clothing/image?id=${item.id}`}
                        alt={item.name}
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      <span className="text-[8px] font-medium uppercase tracking-wider text-gray-700 px-1 text-center leading-tight">
                        {item.name}
                      </span>
                    )}
                  </div>
                  <p
                    className={`text-[8px] uppercase tracking-wider ${isActive ? 'text-[#3d2e1e] font-medium' : 'text-gray-500'
                      }`}
                  >
                    {slotLabels[cat]}
                  </p>
                </button>
              );
            })}
          </div>

          <div className="flex gap-1.5 overflow-x-auto -mx-1 px-1">
            {slotOrder.map((cat) => (
              <button
                key={cat}
                onClick={() => setActiveTab(cat)}
                className={`px-3.5 py-1.5 rounded-full text-xs whitespace-nowrap transition ${activeTab === cat
                    ? 'bg-black text-white'
                    : 'bg-white border border-gray-200 text-gray-700 hover:bg-gray-50'
                  }`}
              >
                {tabLabels[cat]}
              </button>
            ))}
          </div>

          {loading ? (
            <div className="text-center py-8 text-sm text-gray-500">Уншиж байна...</div>
          ) : error ? (
            <div className="text-center py-8 text-sm text-red-600">{error}</div>
          ) : (
            <div className="grid grid-cols-2 gap-3 max-h-[640px] overflow-y-auto pr-1">
              {getItemsByCategory(activeTab).length === 0 ? (
                <div className="col-span-2 text-center py-8 text-xs text-gray-500">
                  {tabLabels[activeTab]} ангилалд хувцас алга.
                  <br />
                  Эхлээд хувцас нэмнэ үү.
                </div>
              ) : (
                getItemsByCategory(activeTab).map((item) => {
                  const isSelected = selectedItems[activeTab] === item.id;
                  return (
                    <div key={item.id} className="space-y-1.5">
                      <button
                        onClick={() => handleSelect(activeTab, item.id)}
                        className="relative aspect-square w-full rounded-2xl flex items-center justify-center transition hover:opacity-90 overflow-hidden"
                        style={{
                          backgroundColor: item.color || '#ebe2d2',
                        }}
                      >
                        {item.hasImage ? (
                          <img
                            src={`/api/clothing/image?id=${item.id}`}
                            alt={item.name}
                            className="w-full h-full object-cover"
                          />
                        ) : (
                          <span className="text-[11px] font-medium uppercase tracking-wider text-gray-700">
                            {item.name}
                          </span>
                        )}
                        {isSelected && (
                          <span className="absolute top-2 right-2 w-5 h-5 rounded-full bg-[#3d2e1e] flex items-center justify-center shadow-sm">
                            <Check className="w-3 h-3 text-white" strokeWidth={3} />
                          </span>
                        )}
                      </button>
                      <p className="text-xs text-gray-600 truncate">{item.name}</p>
                    </div>
                  );
                })
              )}
            </div>
          )}
        </aside>
      </div>
    </Layout>
  );
}