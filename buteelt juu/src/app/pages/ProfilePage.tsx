import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router';
import Layout from '../components/Layout';
import { Button } from '../components/ui/button';
import { Card } from '../components/ui/card';
import {
  Check,
  X,
  Lightbulb,
  Plus,
  Sparkles,
  User as UserIcon,
  Trash2,
} from 'lucide-react';

interface ProfilePageProps {
  onLogout: () => void;
}

export default function ProfilePage({ onLogout }: ProfilePageProps) {
  const navigate = useNavigate();
  const fileInputRef = useRef<HTMLInputElement>(null);

  /* ─────────── State ─────────── */
  const [faceImage, setFaceImage] = useState<string | null>(null);
  const [selectedBodyType, setSelectedBodyType] = useState('average');
  const [selectedHeight, setSelectedHeight] = useState('h-165-175');
  const [selectedWeight, setSelectedWeight] = useState('w-60-70');
  const [selectedSkinTone, setSelectedSkinTone] = useState('S-03');
  const [selectedHairShape, setSelectedHairShape] = useState('straight');
  const [selectedHairLength, setSelectedHairLength] = useState('shoulder');
  const [selectedHairColor, setSelectedHairColor] = useState('black');

  // AI generated model image
  const [aiModelImage, setAiModelImage] = useState<string | null>(null);
  const [isGenerating, setIsGenerating] = useState(false);
  const [generateError, setGenerateError] = useState<string | null>(null);

  // ⬇⬇⬇ ШИНЭ — save state ⬇⬇⬇
  const [isSaving, setIsSaving] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);
  const [hasExistingAvatar, setHasExistingAvatar] = useState(false);

  // ─────────── Нууц үг солих ───────────
  const [pwCurrent, setPwCurrent] = useState('');
  const [pwNew, setPwNew] = useState('');
  const [pwConfirm, setPwConfirm] = useState('');
  const [pwSaving, setPwSaving] = useState(false);
  const [pwMsg, setPwMsg] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  /* ─────────── Data ─────────── */
  const bodyTypes = [
    { id: 'athletic', short: 'ATH', label: 'Алим', en: 'Apple', image: '/body-types/apple.jpg' },
    { id: 'slim', short: 'SLM', label: 'Элсэн цаг', en: 'Hourglass', image: '/body-types/hourglass.jpg' },
    { id: 'average', short: 'AVG', label: 'Дөрвөлжин', en: 'Rectangle', image: '/body-types/rectangle.jpg' },
    { id: 'curvy', short: 'CRV', label: 'Лийр', en: 'Pear', image: '/body-types/pear.jpg' },
    { id: 'muscular', short: 'MSC', label: 'Гурвалжин', en: 'Triangle', image: '/body-types/triangle.jpg' },
  ];

  const heights = [
    { id: 'h-lt-155', label: '< 155 см' },
    { id: 'h-155-165', label: '155-165 см' },
    { id: 'h-165-175', label: '165-175 см' },
    { id: 'h-175-185', label: '175-185 см' },
    { id: 'h-gt-185', label: '> 185 см' },
  ];

  const weights = [
    { id: 'w-lt-50', label: '< 50 кг' },
    { id: 'w-50-60', label: '50-60 кг' },
    { id: 'w-60-70', label: '60-70 кг' },
    { id: 'w-70-80', label: '70-80 кг' },
    { id: 'w-80-90', label: '80-90 кг' },
    { id: 'w-gt-90', label: '> 90 кг' },
  ];

  const skinTones = [
    { id: 'S-01', label: 'Fair', color: '#F5E6D3' },
    { id: 'S-02', label: 'Light', color: '#E8D4BE' },
    { id: 'S-03', label: 'Medium', color: '#D4C5B0' },
    { id: 'S-04', label: 'Tan', color: '#C4A582' },
    { id: 'S-05', label: 'Olive', color: '#B8936D' },
    { id: 'S-06', label: 'Brown', color: '#8B6F47' },
    { id: 'S-07', label: 'Dark', color: '#5C3D1F' },
    { id: 'S-08', label: 'Deep', color: '#3D2818' },
  ];

  const hairShapes = [
    { id: 'straight', label: 'Шулуун' },
    { id: 'wavy', label: 'Долгионтсон' },
    { id: 'curly', label: 'Буржгар' },
    { id: 'coily', label: 'Хатуу буржгар' },
  ];

  const hairLengths = [
    { id: 'very-short', label: 'Маш богино' },
    { id: 'short', label: 'Богино' },
    { id: 'shoulder', label: 'Мөр хүртэл' },
    { id: 'long', label: 'Урт' },
    { id: 'very-long', label: 'Маш урт' },
  ];

  const hairColors = [
    { id: 'black', label: 'Хар', color: '#1a1a1a' },
    { id: 'soft-black', label: 'Зөөлөн хар', color: '#2d2520' },
    { id: 'dark-brown', label: 'Хар хүрэн', color: '#3d2818' },
    { id: 'brown', label: 'Хүрэн', color: '#5c3d1f' },
    { id: 'auburn', label: 'Шар хүрэн', color: '#8b5a2b' },
    { id: 'caramel', label: 'Карамел', color: '#a67c52' },
    { id: 'honey', label: 'Зөгийн бал', color: '#c9a16b' },
    { id: 'blonde', label: 'Шаргал', color: '#d4a574' },
    { id: 'platinum', label: 'Платин', color: '#e8d4be' },
    { id: 'ash-blonde', label: 'Үнсэн шаргал', color: '#cdb898' },
    { id: 'copper', label: 'Зэс', color: '#b8693d' },
    { id: 'red', label: 'Улаан', color: '#a64a2c' },
    { id: 'burgundy', label: 'Бургунди', color: '#6e1f2a' },
    { id: 'pink', label: 'Ягаан', color: '#d97a9a' },
    { id: 'rose', label: 'Сарнай', color: '#c45a7a' },
    { id: 'lavender', label: 'Лавендер', color: '#9b7bb8' },
    { id: 'purple', label: 'Нил', color: '#5b3a7a' },
    { id: 'blue', label: 'Цэнхэр', color: '#3b5a9a' },
    { id: 'navy', label: 'Хар цэнхэр', color: '#1f2a5c' },
    { id: 'teal', label: 'Цэнхэр ногоон', color: '#2d6e6e' },
    { id: 'green', label: 'Ногоон', color: '#3d6e3a' },
    { id: 'gray', label: 'Саарал', color: '#9c9c9c' },
    { id: 'silver', label: 'Мөнгөлөг', color: '#c4c4c4' },
    { id: 'white', label: 'Цагаан', color: '#f0ebe2' },
  ];

  const stripePattern = {
    backgroundImage:
      'repeating-linear-gradient(45deg, transparent, transparent 8px, rgba(0,0,0,0.045) 8px, rgba(0,0,0,0.045) 9px)',
  };

  /* ─────────── Derived ─────────── */
  const currentSkinTone = skinTones.find((t) => t.id === selectedSkinTone);
  const currentBodyType = bodyTypes.find((b) => b.id === selectedBodyType);
  const currentHeight = heights.find((h) => h.id === selectedHeight);
  const currentWeight = weights.find((w) => w.id === selectedWeight);
  const currentHairShape = hairShapes.find((s) => s.id === selectedHairShape);
  const currentHairLength = hairLengths.find((l) => l.id === selectedHairLength);
  const currentHairColor = hairColors.find((c) => c.id === selectedHairColor);

  /* ─────────── Helper — Backend-аас label-аар React id-г олох ─────────── */
  const findBodyTypeIdByEn = (en: string) => bodyTypes.find((b) => b.en === en)?.id;
  const findHeightIdByLabel = (label: string) => heights.find((h) => h.label === label)?.id;
  const findWeightIdByLabel = (label: string) => weights.find((w) => w.label === label)?.id;
  const findSkinToneIdByLabel = (label: string) => skinTones.find((t) => t.label === label)?.id;
  const findHairShapeIdByLabel = (label: string) => hairShapes.find((s) => s.label === label)?.id;
  const findHairLengthIdByLabel = (label: string) => hairLengths.find((l) => l.label === label)?.id;
  const findHairColorIdByLabel = (label: string) => hairColors.find((c) => c.label === label)?.id;

  /* ═══════════ DB-аас Avatar ачаалах ═══════════ */
  useEffect(() => {
    const loadAvatar = async () => {
      try {
        const response = await fetch('/api/avatar', {
          credentials: 'include',
        });

        if (response.status === 401) {
          navigate('/login');
          return;
        }

        const data = await response.json();
        if (response.ok && data.success && data.avatar) {
          // Backend-ээс ирсэн label/en утгаас React id-г олно
          const a = data.avatar;
          setHasExistingAvatar(true);

          if (a.bodyType) {
            const id = findBodyTypeIdByEn(a.bodyType);
            if (id) setSelectedBodyType(id);
          }
          if (a.height) {
            const id = findHeightIdByLabel(a.height);
            if (id) setSelectedHeight(id);
          }
          if (a.weight) {
            const id = findWeightIdByLabel(a.weight);
            if (id) setSelectedWeight(id);
          }
          if (a.skinTone) {
            const id = findSkinToneIdByLabel(a.skinTone);
            if (id) setSelectedSkinTone(id);
          }
          if (a.hairShape) {
            const id = findHairShapeIdByLabel(a.hairShape);
            if (id) setSelectedHairShape(id);
          }
          if (a.hairLength) {
            const id = findHairLengthIdByLabel(a.hairLength);
            if (id) setSelectedHairLength(id);
          }
          if (a.hairColor) {
            const id = findHairColorIdByLabel(a.hairColor);
            if (id) setSelectedHairColor(id);
          }

          // AI зураг — backend-ээс stream-аар авна
          if (a.hasImage) {
            // cache-busting query param — image хэзээ ч stale болохгүй
            setAiModelImage(`/api/avatar/image?t=${Date.now()}`);
          }
        }
      } catch (err) {
        console.error('Avatar load error:', err);
      }
    };

    loadAvatar();
  }, [navigate]);

  /* ─────────── Handlers ─────────── */
  const handleFaceUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 5 * 1024 * 1024) {
      alert('Файлын хэмжээ 5Мб-аас бага байх ёстой');
      return;
    }
    const reader = new FileReader();
    reader.onloadend = () => setFaceImage(reader.result as string);
    reader.readAsDataURL(file);
  };

  /* ═══════════ DB-руу хадгалах ═══════════ */
  /* ═══════════ DB-руу хадгалах ═══════════ */
  const handleSave = async () => {
    if (!aiModelImage) {
      setSaveError('Эхлээд AI-аар model үүсгэнэ үү');
      return;
    }

    // Backend stream URL → DB-д аль хэдийн байгаа → POST хэрэггүй
    // Бусад (Data URI, http URL) → шинэ → POST явуулна
    const isBackendStream = aiModelImage.startsWith('/api/avatar/image');

    if (isBackendStream) {
      // Хуучин saved avatar — өөрчлөлт алга, шууд dashboard-руу
      navigate('/dashboard');
      return;
    }

    setIsSaving(true);
    setSaveError(null);

    try {
      const response = await fetch('/api/avatar/save', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          bodyType: currentBodyType?.label ?? '',
          bodyTypeEn: currentBodyType?.en ?? '',
          height: currentHeight?.label ?? '',
          weight: currentWeight?.label ?? '',
          skinTone: currentSkinTone?.label ?? '',
          hairShape: currentHairShape?.label ?? '',
          hairLength: currentHairLength?.label ?? '',
          hairColor: currentHairColor?.label ?? '',
          imageUrl: aiModelImage,    // Data URI эсвэл http URL
        }),
      });

      if (response.status === 401) {
        navigate('/login');
        return;
      }

      const data = await response.json();

      if (response.ok && data.success) {
        navigate('/dashboard?avatar_saved=true');
      } else {
        setSaveError(data.error || 'Хадгалахад алдаа гарлаа');
      }
    } catch (err) {
      console.error('Save error:', err);
      setSaveError('Серверт холбогдох боломжгүй байна');
    } finally {
      setIsSaving(false);
    }
  };

  /* ═══════════ AI MODEL GENERATE ═══════════ */
  const handleGenerateModel = async () => {
    if (!faceImage) {
      setGenerateError('Эхлээд царайны зургаа оруулна уу');
      return;
    }

    setIsGenerating(true);
    setGenerateError(null);

    try {
      const response = await fetch('/api/avatar/generate', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          bodyType: currentBodyType?.label ?? '',
          bodyTypeEn: currentBodyType?.en ?? '',
          height: currentHeight?.label ?? '',
          weight: currentWeight?.label ?? '',
          skinTone: currentSkinTone?.label ?? '',
          skinColor: currentSkinTone?.color ?? '',
          hairShape: currentHairShape?.label ?? '',
          hairLength: currentHairLength?.label ?? '',
          hairColor: currentHairColor?.label ?? '',
          hairColorHex: currentHairColor?.color ?? '',
        }),
      });

      if (response.status === 401) {
        navigate('/login');
        return;
      }

      const data = await response.json();

      if (response.ok && data.success) {
        setAiModelImage(data.imageUrl);
      } else {
        setGenerateError(data.error || 'Model үүсгэхэд алдаа гарлаа');
      }
    } catch (err) {
      console.error('AI generate error:', err);
      setGenerateError('Серверт холбогдох боломжгүй байна');
    } finally {
      setIsGenerating(false);
    }
  };

  /* ═══════════ НУУЦ ҮГ СОЛИХ ═══════════ */
  const handleChangePassword = async () => {
    setPwMsg(null);
    if (!pwCurrent || !pwNew) {
      setPwMsg({ type: 'err', text: 'Одоогийн болон шинэ нууц үгээ оруулна уу' });
      return;
    }
    if (pwNew.length < 6) {
      setPwMsg({ type: 'err', text: 'Шинэ нууц үг хамгийн багадаа 6 тэмдэгт' });
      return;
    }
    if (pwNew !== pwConfirm) {
      setPwMsg({ type: 'err', text: 'Шинэ нууц үг таарахгүй байна' });
      return;
    }

    setPwSaving(true);
    try {
      const response = await fetch('/api/password', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ oldPassword: pwCurrent, newPassword: pwNew }),
      });

      if (response.status === 401) {
        navigate('/login');
        return;
      }

      const data = await response.json();
      if (response.ok && data.success) {
        setPwMsg({ type: 'ok', text: 'Нууц үг амжилттай солигдлоо' });
        setPwCurrent('');
        setPwNew('');
        setPwConfirm('');
      } else {
        setPwMsg({ type: 'err', text: data.error || 'Нууц үг солиход алдаа гарлаа' });
      }
    } catch (err) {
      console.error('Change password error:', err);
      setPwMsg({ type: 'err', text: 'Серверт холбогдох боломжгүй байна' });
    } finally {
      setPwSaving(false);
    }
  };

  /* ─────────── Reusable section header ─────────── */
  const SectionHeader = ({
    step,
    required,
    title,
    rightHint,
  }: {
    step: string;
    required?: boolean;
    title: string;
    rightHint?: string;
  }) => (
    <div className="mb-5">
      <div className="flex items-center justify-between mb-3">
        <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em]">
          {step}
          {required && <span className="ml-2 text-[#3d2e1e]">· Заавал →</span>}
        </p>
        {rightHint && (
          <p className="text-[10px] text-gray-400 uppercase tracking-[0.18em]">
            {rightHint}
          </p>
        )}
      </div>
      <h2 className="text-2xl font-serif text-[#1a1a1a]">{title}</h2>
    </div>
  );

  /* ─────────── Reusable pill button ─────────── */
  const PillButton = ({
    isActive,
    onClick,
    children,
  }: {
    isActive: boolean;
    onClick: () => void;
    children: React.ReactNode;
  }) => (
    <button
      onClick={onClick}
      className={`px-4 py-2 rounded-full text-sm transition border ${isActive
        ? 'bg-[#d9c4a8] border-[#3d2e1e] text-[#1a1a1a]'
        : 'bg-white border-gray-200 text-gray-700 hover:border-gray-400'
        }`}
    >
      {children}
    </button>
  );

  return (
    <Layout onLogout={onLogout}>
      <div className="space-y-8">
        {/* ─────────── Page heading ─────────── */}
        <div>
          <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em] mb-3">
            Профайл → Хувцас өмсөх model
          </p>
          <h1 className="text-[52px] leading-[1.05] font-serif text-[#1a1a1a]">
            {hasExistingAvatar ? (
              <>Өөрийн model-оо <em className="italic font-serif">өөрчлөх</em></>
            ) : (
              <>Өөрийн model-оо <em className="italic font-serif">тохируулах</em></>
            )}
          </h1>
        </div>

        <div className="grid grid-cols-[1fr_400px] gap-8 items-start">
          {/* ═════════════ LEFT COLUMN ═════════════ */}
          <div className="space-y-5">
            {/* 1/6 Царайны зураг */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader
                step="1 / 6"
                required
                title="Царайны зураг"
                rightHint="JPG / PNG · 5Мб хүртэл"
              />
              <p className="text-xs text-gray-500 mb-4 -mt-3">
                Өөрийн 1 ширхэг зургаа ор — model-ийн царай үүгээр зурагдана.
              </p>

              <input
                ref={fileInputRef}
                type="file"
                accept="image/jpeg,image/png"
                className="hidden"
                onChange={handleFaceUpload}
              />

              {!faceImage ? (
                <button
                  onClick={() => fileInputRef.current?.click()}
                  className="w-full aspect-[16/9] rounded-2xl bg-[#ebe2d2] flex flex-col items-center justify-center gap-3 hover:bg-[#e0d4c0] transition group"
                  style={stripePattern}
                >
                  <div className="w-14 h-14 rounded-full bg-white/80 flex items-center justify-center group-hover:scale-105 transition">
                    <Plus className="w-6 h-6 text-[#3d2e1e]" strokeWidth={1.5} />
                  </div>
                  <p className="text-sm text-gray-600">Зургаа чирж тавих эсвэл сонгох</p>
                  <p className="text-[10px] text-gray-400 uppercase tracking-[0.18em]">
                    JPG / PNG · 5МБ хүртэл
                  </p>
                </button>
              ) : (
                <div className="relative w-full aspect-[16/9] rounded-2xl overflow-hidden bg-[#ebe2d2]">
                  <img src={faceImage} alt="Face" className="w-full h-full object-cover" />
                  <button
                    onClick={() => setFaceImage(null)}
                    className="absolute top-3 right-3 w-9 h-9 rounded-full bg-white/90 hover:bg-white flex items-center justify-center shadow-sm transition"
                    title="Устгах"
                  >
                    <Trash2 className="w-4 h-4 text-[#3d2e1e]" />
                  </button>
                  <button
                    onClick={() => fileInputRef.current?.click()}
                    className="absolute bottom-3 right-3 px-3 py-1.5 rounded-full bg-white/90 hover:bg-white text-xs font-medium shadow-sm transition"
                  >
                    Зураг солих
                  </button>
                </div>
              )}
            </Card>

            {/* 2/6 Биеийн галбир */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader
                step="2 / 6"
                required
                title="Биеийн галбир"
                rightHint={`Сонгосон: ${currentBodyType?.label}`}
              />
              <div className="grid grid-cols-5 gap-3">
                {bodyTypes.map((type) => {
                  const isActive = selectedBodyType === type.id;
                  return (
                    <button
                      key={type.id}
                      onClick={() => setSelectedBodyType(type.id)}
                      className="text-center group"
                    >
                      <div
                        className={`relative aspect-[3/4] rounded-xl overflow-hidden flex items-center justify-center mb-2 transition ${isActive
                          ? 'bg-white ring-2 ring-[#3d2e1e] ring-offset-2 ring-offset-white'
                          : 'bg-white group-hover:bg-gray-50'
                          }`}
                        style={!type.image ? stripePattern : undefined}
                      >
                        {type.image ? (
                          <img
                            src={type.image}
                            alt={type.label}
                            className="w-full h-full object-contain p-2"
                            onError={(e) => {
                              const target = e.currentTarget;
                              target.style.display = 'none';
                              const fallback = target.nextElementSibling as HTMLElement | null;
                              if (fallback) fallback.style.display = 'flex';
                            }}
                          />
                        ) : null}
                        <span
                          className={`absolute inset-0 ${type.image ? 'hidden' : 'flex'} items-center justify-center text-[10px] font-medium tracking-wider ${isActive ? 'text-[#3d2e1e]' : 'text-gray-600'
                            }`}
                          style={type.image ? stripePattern : undefined}
                        >
                          {type.short}
                        </span>
                      </div>
                      <p className={`text-xs ${isActive ? 'text-[#1a1a1a] font-medium' : 'text-gray-700'}`}>
                        {type.label}
                      </p>
                      <p className="text-[9px] text-gray-400 uppercase tracking-wider mt-0.5">
                        {type.en}
                      </p>
                    </button>
                  );
                })}
              </div>
            </Card>

            {/* 3/6 Өндөр ба жин */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader step="3 / 6" title="Өндөр ба жин" />
              <p className="text-[10px] text-gray-400 uppercase tracking-[0.22em] mb-2">ӨНДӨР</p>
              <div className="flex flex-wrap gap-2 mb-5">
                {heights.map((h) => (
                  <PillButton
                    key={h.id}
                    isActive={selectedHeight === h.id}
                    onClick={() => setSelectedHeight(h.id)}
                  >
                    {h.label}
                  </PillButton>
                ))}
              </div>

              <p className="text-[10px] text-gray-400 uppercase tracking-[0.22em] mb-2">ЖИН</p>
              <div className="flex flex-wrap gap-2">
                {weights.map((w) => (
                  <PillButton
                    key={w.id}
                    isActive={selectedWeight === w.id}
                    onClick={() => setSelectedWeight(w.id)}
                  >
                    {w.label}
                  </PillButton>
                ))}
              </div>
            </Card>

            {/* 4/6 Арьсны өнгө */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader step="4 / 6" title="Арьсны өнгө" />
              <div className="grid grid-cols-8 gap-2">
                {skinTones.map((tone) => {
                  const isActive = selectedSkinTone === tone.id;
                  return (
                    <button
                      key={tone.id}
                      onClick={() => setSelectedSkinTone(tone.id)}
                      className={`text-center group transition ${isActive ? 'scale-[1.04]' : 'hover:scale-[1.02]'}`}
                    >
                      <div
                        className={`aspect-square rounded-xl mb-1.5 ${isActive ? 'ring-2 ring-[#3d2e1e] ring-offset-2 ring-offset-white' : ''}`}
                        style={{ backgroundColor: tone.color }}
                      />
                      <p className={`text-[10px] ${isActive ? 'text-[#1a1a1a] font-medium' : 'text-gray-600'}`}>
                        {tone.label}
                      </p>
                    </button>
                  );
                })}
              </div>
            </Card>

            {/* 5/6 Үсний хэлбэр ба урт */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader step="5 / 6" title="Үсний хэлбэр ба урт" />
              <p className="text-[10px] text-gray-400 uppercase tracking-[0.22em] mb-2">ХЭЛБЭР</p>
              <div className="flex flex-wrap gap-2 mb-5">
                {hairShapes.map((s) => (
                  <PillButton key={s.id} isActive={selectedHairShape === s.id} onClick={() => setSelectedHairShape(s.id)}>
                    {s.label}
                  </PillButton>
                ))}
              </div>

              <p className="text-[10px] text-gray-400 uppercase tracking-[0.22em] mb-2">УРТ</p>
              <div className="flex flex-wrap gap-2">
                {hairLengths.map((l) => (
                  <PillButton key={l.id} isActive={selectedHairLength === l.id} onClick={() => setSelectedHairLength(l.id)}>
                    {l.label}
                  </PillButton>
                ))}
              </div>
            </Card>

            {/* 6/6 Үсний өнгө */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader step="6 / 6" title="Үсний өнгө" />
              <div className="grid grid-cols-8 gap-2">
                {hairColors.map((c) => {
                  const isActive = selectedHairColor === c.id;
                  const isLight = ['white', 'silver', 'platinum', 'ash-blonde'].includes(c.id);
                  return (
                    <button
                      key={c.id}
                      onClick={() => setSelectedHairColor(c.id)}
                      className={`text-center group transition ${isActive ? 'scale-[1.04]' : 'hover:scale-[1.02]'}`}
                      title={c.label}
                    >
                      <div
                        className={`aspect-square rounded-xl mb-1 ${isActive
                          ? 'ring-2 ring-[#3d2e1e] ring-offset-2 ring-offset-white'
                          : isLight ? 'ring-1 ring-gray-200' : ''
                          }`}
                        style={{ backgroundColor: c.color }}
                      />
                      <p className={`text-[9px] truncate ${isActive ? 'text-[#1a1a1a] font-medium' : 'text-gray-600'}`}>
                        {c.label}
                      </p>
                    </button>
                  );
                })}
              </div>
              <p className="text-xs text-gray-500 mt-4">
                Сонгосон: <span className="font-medium text-[#1a1a1a]">{currentHairColor?.label}</span>
              </p>
            </Card>

            {/* AI generate banner */}
            <div className="rounded-2xl bg-gradient-to-br from-[#1f1810] to-[#2d2419] p-6 text-white shadow-sm relative overflow-hidden">
              <div className="absolute inset-0 opacity-[0.04] pointer-events-none" style={stripePattern} />
              <div className="relative flex items-center justify-between gap-6">
                <div>
                  <div className="inline-flex items-center gap-1.5 bg-white/10 rounded-full px-2.5 py-1 mb-3">
                    <Sparkles className="w-3 h-3" />
                    <span className="text-[10px] uppercase tracking-[0.22em]">AI Generate</span>
                  </div>
                  <h3 className="text-xl font-serif mb-1.5">
                    {hasExistingAvatar ? 'Model-оо дахин үүсгэх' : 'AI-аар өөрийн model-оо үүсгэх'}
                  </h3>
                  <p className="text-xs text-white/70 leading-relaxed max-w-md">
                    Дээр сонгосон өгөгдөл болон зургийг ашиглан AI таны 3D model-ийг автоматаар үүсгэнэ.
                  </p>
                </div>
                <Button
                  onClick={handleGenerateModel}
                  disabled={!faceImage || isGenerating}
                  className="rounded-full bg-[#5a3e25] hover:bg-[#4a2e15] text-white shrink-0 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <Sparkles className="w-4 h-4 mr-2" />
                  {isGenerating ? 'Үүсгэж байна...' : (hasExistingAvatar ? 'Дахин үүсгэх' : 'Model үүсгэх')}
                </Button>
              </div>
              {!faceImage && (
                <p className="relative text-[10px] text-amber-300/80 mt-3 uppercase tracking-wider">
                  ⚠ Эхлээд царайны зургаа оруулна уу
                </p>
              )}
              {generateError && (
                <p className="relative text-[10px] text-red-300 mt-3 uppercase tracking-wider">
                  ⚠ {generateError}
                </p>
              )}
            </div>

            {/* Нууц үг солих */}
            <Card className="bg-white rounded-2xl p-6 border-none shadow-sm">
              <SectionHeader step="Аккаунт" title="Нууц үг солих" />
              <div className="space-y-3 max-w-md">
                <input
                  type="password"
                  placeholder="Одоогийн нууц үг"
                  value={pwCurrent}
                  onChange={(e) => setPwCurrent(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl border border-gray-200 text-sm focus:outline-none focus:border-[#3d2e1e]"
                />
                <input
                  type="password"
                  placeholder="Шинэ нууц үг (6+ тэмдэгт)"
                  value={pwNew}
                  onChange={(e) => setPwNew(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl border border-gray-200 text-sm focus:outline-none focus:border-[#3d2e1e]"
                />
                <input
                  type="password"
                  placeholder="Шинэ нууц үг давтах"
                  value={pwConfirm}
                  onChange={(e) => setPwConfirm(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl border border-gray-200 text-sm focus:outline-none focus:border-[#3d2e1e]"
                />
                {pwMsg && (
                  <p className={`text-xs ${pwMsg.type === 'ok' ? 'text-green-600' : 'text-red-600'}`}>
                    {pwMsg.type === 'ok' ? '✓' : '⚠'} {pwMsg.text}
                  </p>
                )}
                <Button
                  onClick={handleChangePassword}
                  disabled={pwSaving}
                  className="rounded-full bg-[#5a3e25] hover:bg-[#4a2e15] text-white disabled:opacity-50"
                >
                  {pwSaving ? 'Солиж байна...' : 'Нууц үг солих'}
                </Button>
              </div>
            </Card>
          </div>

          {/* ═════════════ RIGHT COLUMN — STICKY ═════════════ */}
          <aside className="sticky top-6 self-start space-y-4">
            <Card className="rounded-3xl border-none shadow-sm overflow-hidden" style={{ backgroundColor: '#ebe2d2' }}>
              <div className="p-5">
                <div className="flex items-center justify-between mb-4">
                  <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em]">Урьдчилан харах</p>
                  {aiModelImage && (
                    <span className="inline-flex items-center gap-1 bg-[#3d2e1e] text-white rounded-full px-2 py-0.5">
                      <Sparkles className="w-2.8 h-2.8" />
                      <span className="text-[9px] uppercase tracking-wider">AI</span>
                    </span>
                  )}
                </div>

                <div
                  className="aspect-[2/3] rounded-2xl flex items-center justify-center relative overflow-hidden"
                  style={{ backgroundColor: '#d9c4a8', ...stripePattern }}
                >
                  {aiModelImage ? (
                    <img src={aiModelImage} alt="AI model" className="w-full h-full object-contain" />
                  ) : isGenerating ? (
                    <div className="flex flex-col items-center gap-3">
                      <div className="w-10 h-10 rounded-full border-2 border-[#3d2e1e]/30 border-t-[#3d2e1e] animate-spin" />
                      <p className="text-xs text-gray-600">Үүсгэж байна...</p>
                    </div>
                  ) : (
                    <div className="flex flex-col items-center text-center px-6">
                      <div
                        className="w-16 h-16 rounded-full flex items-center justify-center mb-3"
                        style={{ backgroundColor: currentSkinTone?.color }}
                      >
                        <UserIcon className="w-7 h-7 text-[#3d2e1e]/40" strokeWidth={1.5} />
                      </div>
                      <p className="text-xs text-gray-600 leading-relaxed">
                        Өгөгдлөө бөглөж <br />
                        <span className="font-medium text-[#3d2e1e]">AI-аар үүсгэх</span> товчийг дараарай
                      </p>
                    </div>
                  )}
                </div>
              </div>
            </Card>

            <Card className="bg-white rounded-2xl p-5 border-none shadow-sm">
              <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em] mb-4">Хадгалсан төрөв</p>
              <div className="space-y-2.5">
                {[
                  { label: 'AI MODEL', value: aiModelImage ? 'Үүсгэсэн ✓' : '—' },
                  { label: 'БИЕ', value: currentBodyType?.label ?? '—' },
                  { label: 'ӨНДӨР', value: currentHeight?.label ?? '—' },
                  { label: 'ЖИН', value: currentWeight?.label ?? '—' },
                  { label: 'АРЬС', value: currentSkinTone?.label ?? '—' },
                  { label: 'ҮС', value: `${currentHairShape?.label ?? '—'} · ${currentHairLength?.label ?? '—'}` },
                  { label: 'ӨНГӨ', value: currentHairColor?.label ?? '—' },
                ].map((row, i, arr) => (
                  <div
                    key={row.label}
                    className={`flex justify-between items-center text-xs ${i < arr.length - 1 ? 'pb-2.5 border-b border-gray-100' : ''}`}
                  >
                    <span className="text-gray-400 uppercase tracking-wider text-[9px]">{row.label}</span>
                    <span className="text-[#1a1a1a] font-medium text-right">{row.value}</span>
                  </div>
                ))}
              </div>
            </Card>

            {/* Save error */}
            {saveError && (
              <div className="bg-red-50 border border-red-200 rounded-xl p-3 text-xs text-red-700">
                ⚠ {saveError}
              </div>
            )}

            <div className="flex gap-2">
              <Button
                variant="outline"
                className="rounded-full bg-white border-gray-200 px-5 flex-1"
                onClick={() => navigate('/dashboard')}
                disabled={isSaving}
              >
                <X className="w-4 h-4 mr-1.5" />
                Цуцлах
              </Button>
              <Button
                className="rounded-full bg-[#5a3e25] hover:bg-[#4a2e15] text-white px-5 flex-1 disabled:opacity-50"
                onClick={handleSave}
                disabled={isSaving || !aiModelImage}
              >
                <Check className="w-4 h-4 mr-1.5" strokeWidth={3} />
                {isSaving ? 'Хадгалж байна...' : 'Model хадгалах'}
              </Button>
            </div>

            <div className="rounded-2xl border border-dashed border-gray-300 p-4 flex gap-3">
              <Lightbulb className="w-4 h-4 text-[#3d2e1e] shrink-0 mt-0.5" />
              <div>
                <p className="text-[10px] text-gray-500 uppercase tracking-[0.22em] mb-1">Зөвлөгөө</p>
                <p className="text-xs text-gray-600 leading-relaxed">
                  Хамгийн доор байгаа{' '}
                  <span className="font-medium text-[#1a1a1a]">"Model үүсгэх"</span> товчийг дарвал AI таны өгөгдлөөр 3D model автоматаар үүснэ.
                </p>
              </div>
            </div>
          </aside>
        </div>
      </div>
    </Layout>
  );
}