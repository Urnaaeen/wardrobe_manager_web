import { useState, useRef, useEffect } from 'react';
import { useNavigate } from 'react-router';
import Layout from '../components/Layout';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '../components/ui/select';
import { Upload, X, Pipette, Trash2, RefreshCw } from 'lucide-react';

interface AddClothingPageProps {
  onLogout: () => void;
}

interface PickedColor {
  hex: string;
  x: number;
  y: number;
}

/* ─────────── HSL → RGB хувиргалт ─────────── */
function hslToRgb(h: number, s: number, l: number): [number, number, number] {
  s /= 100;
  l /= 100;
  const k = (n: number) => (n + h / 30) % 12;
  const a = s * Math.min(l, 1 - l);
  const f = (n: number) =>
    l - a * Math.max(-1, Math.min(k(n) - 3, Math.min(9 - k(n), 1)));
  return [
    Math.round(255 * f(0)),
    Math.round(255 * f(8)),
    Math.round(255 * f(4)),
  ];
}

const MAX_FILE_SIZE = 5 * 1024 * 1024;
const ACCEPTED_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];

export default function AddClothingPage({ onLogout }: AddClothingPageProps) {
  const navigate = useNavigate();
  const [name, setName] = useState('');
  const [category, setCategory] = useState('');
  const [season, setSeason] = useState('');
  const [status, setStatus] = useState('AVAILABLE');           // ← UPPERCASE
  const [error, setError] = useState('');                       // ← НЭМЭГДСЭН
  const [loading, setLoading] = useState(false);                // ← НЭМЭГДСЭН

  // ─────────── Image upload ───────────
  const [clothingImage, setClothingImage] = useState<string | null>(null);
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [uploadError, setUploadError] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  // ─────────── Color picker ───────────
  const [pickedColor, setPickedColor] = useState<PickedColor | null>(null);
  const [hoverColor, setHoverColor] = useState<string | null>(null);
  const [hoverPos, setHoverPos] = useState<{ x: number; y: number } | null>(null);

  const canvasRef = useRef<HTMLCanvasElement>(null);

  /* ─────────── Spectrum-ийг canvas дээр зурах ─────────── */
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const W = 1200;
    const H = 400;
    canvas.width = W;
    canvas.height = H;

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const grayHeight = 50;
    const colorH = H - grayHeight;

    const imageData = ctx.createImageData(W, H);
    const data = imageData.data;

    for (let y = 0; y < H; y++) {
      for (let x = 0; x < W; x++) {
        const idx = (y * W + x) * 4;
        let r: number, g: number, b: number;

        if (y < colorH) {
          const hue = (x / W) * 360;
          const t = y / colorH;
          const lightness = 92 - t * 80;
          [r, g, b] = hslToRgb(hue, 100, lightness);
        } else {
          const lightness = (x / W) * 100;
          [r, g, b] = hslToRgb(0, 0, lightness);
        }

        data[idx] = r;
        data[idx + 1] = g;
        data[idx + 2] = b;
        data[idx + 3] = 255;
      }
    }

    ctx.putImageData(imageData, 0, 0);
  }, []);

  /* ─────────── Image upload handlers ─────────── */
  const processFile = (file: File) => {
    setUploadError(null);

    if (!ACCEPTED_TYPES.includes(file.type)) {
      setUploadError('Зөвхөн JPG, PNG, WEBP файл оруулна уу');
      return;
    }

    if (file.size > MAX_FILE_SIZE) {
      setUploadError(
        `Файлын хэмжээ 5MB-аас хэтэрсэн (${(file.size / 1024 / 1024).toFixed(1)}MB)`,
      );
      return;
    }

    const reader = new FileReader();
    reader.onloadend = () => {
      setClothingImage(reader.result as string);
      setImageFile(file);
    };
    reader.onerror = () => {
      setUploadError('Файл унших алдаа гарлаа');
    };
    reader.readAsDataURL(file);
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) processFile(file);
    e.target.value = '';
  };

  const handleDragOver = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(true);
  };

  const handleDragLeave = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
  };

  const handleDrop = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
    const file = e.dataTransfer.files?.[0];
    if (file) processFile(file);
  };

  const handleRemoveImage = () => {
    setClothingImage(null);
    setImageFile(null);
    setUploadError(null);
  };

  /* ─────────── Color picker handlers ─────────── */
  const getColorAtEvent = (
    e: React.MouseEvent<HTMLCanvasElement>,
  ): { hex: string; xPct: number; yPct: number } | null => {
    const canvas = canvasRef.current;
    if (!canvas) return null;

    const rect = canvas.getBoundingClientRect();
    const xPct = ((e.clientX - rect.left) / rect.width) * 100;
    const yPct = ((e.clientY - rect.top) / rect.height) * 100;

    if (xPct < 0 || xPct > 100 || yPct < 0 || yPct > 100) return null;

    const x = Math.floor((xPct / 100) * canvas.width);
    const y = Math.floor((yPct / 100) * canvas.height);

    const ctx = canvas.getContext('2d');
    if (!ctx) return null;

    const [r, g, b] = ctx.getImageData(x, y, 1, 1).data;
    const hex =
      '#' +
      [r, g, b]
        .map((c) => c.toString(16).padStart(2, '0'))
        .join('')
        .toUpperCase();

    return { hex, xPct, yPct };
  };

  const handleClick = (e: React.MouseEvent<HTMLCanvasElement>) => {
    const result = getColorAtEvent(e);
    if (!result) return;
    setPickedColor({ hex: result.hex, x: result.xPct, y: result.yPct });
  };

  const handleMove = (e: React.MouseEvent<HTMLCanvasElement>) => {
    const result = getColorAtEvent(e);
    if (result) {
      setHoverColor(result.hex);
      setHoverPos({ x: result.xPct, y: result.yPct });
    }
  };

  const handleLeave = () => {
    setHoverColor(null);
    setHoverPos(null);
  };

  /* ─────────── Submit ─────────── */
  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    // Client-side validation
    if (!name || !category || !season || !status) {
      setError('Бүх талбарыг бөглөнө үү');
      return;
    }
    if (!pickedColor) {
      setError('Өнгө сонгоно уу');
      return;
    }

    setLoading(true);

    try {
      // FormData ашиглах (image upload-д заавал)
      const formData = new FormData();
      formData.append('name', name);
      formData.append('color', pickedColor.hex);  // ← HEX код шууд
      formData.append('category', category);
      formData.append('season', season);
      formData.append('status', status);
      if (imageFile) {
        formData.append('image', imageFile);
      }

      const response = await fetch('/api/clothing', {
        method: 'POST',
        credentials: 'include',
        body: formData,
        // ⚠️ Content-Type БИЧИХГҮЙ! Browser автоматаар тавьдаг
      });

      const data = await response.json();

      if (response.ok && data.success) {
        navigate('/clothing?success=true');
      } else {
        setError(data.error || 'Хувцас нэмэхэд алдаа гарлаа');
      }
    } catch (err) {
      console.error('Network error:', err);
      setError('Серверт холбогдох боломжгүй байна');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Layout onLogout={onLogout}>
      <div className="max-w-5xl">
        <div className="mb-8">
          <p className="text-xs text-gray-500 uppercase tracking-wide mb-2">
            Хувцасны жагсаалт → Шинэ хувцас
          </p>
          <h1 className="text-5xl font-serif">Шинэ хувцас</h1>
        </div>

        {/* ═══════════ ERROR BANNER ═══════════ */}
        {error && (
          <div className="bg-red-50 border-l-4 border-red-500 p-3 text-sm text-red-700 mb-6 rounded">
            ⚠️ {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-8">
          <div className="space-y-6">
            {/* ═══════════ ЗУРАГ ОРУУЛАХ ═══════════ */}
            <input
              ref={fileInputRef}
              type="file"
              accept="image/jpeg,image/jpg,image/png,image/webp"
              className="hidden"
              onChange={handleFileChange}
            />

            {!clothingImage ? (
              <div
                onClick={() => fileInputRef.current?.click()}
                onDragOver={handleDragOver}
                onDragLeave={handleDragLeave}
                onDrop={handleDrop}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    fileInputRef.current?.click();
                  }
                }}
                className={`aspect-[3/4] rounded-3xl flex flex-col items-center justify-center border-2 border-dashed cursor-pointer transition-all ${isDragging
                    ? 'border-[#3d2e1e] bg-[#d9c4a8] scale-[1.01]'
                    : 'border-gray-300 bg-[#e8dfd5] hover:border-gray-400 hover:bg-[#dfd5c8]'
                  }`}
                style={{
                  backgroundImage: isDragging
                    ? undefined
                    : 'repeating-linear-gradient(45deg, transparent, transparent 10px, rgba(0,0,0,0.02) 10px, rgba(0,0,0,0.02) 20px)',
                }}
              >
                <div
                  className={`w-20 h-20 rounded-full bg-white/70 flex items-center justify-center mb-4 transition ${isDragging ? 'scale-110' : ''
                    }`}
                >
                  <Upload
                    className={`w-9 h-9 transition ${isDragging ? 'text-[#3d2e1e]' : 'text-gray-400'
                      }`}
                    strokeWidth={1.5}
                  />
                </div>
                <p className="text-base text-gray-700 mb-1">
                  {isDragging ? 'Эндээ тавиарай' : 'Зураг оруулах'}
                </p>
                <p className="text-xs text-gray-500 mb-3">
                  Файлаа чирж тавих эсвэл дарж сонгох
                </p>
                <p className="text-[10px] text-gray-400 uppercase tracking-[0.18em]">
                  JPG · PNG · WEBP · 5MB хүртэл
                </p>
              </div>
            ) : (
              <div className="relative aspect-[3/4] rounded-3xl overflow-hidden bg-[#e8dfd5] group">
                <img
                  src={clothingImage}
                  alt="Хувцасны зураг"
                  className="w-full h-full object-cover"
                />

                <div className="absolute inset-0 bg-black/0 group-hover:bg-black/20 transition flex items-center justify-center opacity-0 group-hover:opacity-100">
                  <div className="flex gap-2">
                    <button
                      type="button"
                      onClick={() => fileInputRef.current?.click()}
                      className="px-4 py-2 rounded-full bg-white/95 hover:bg-white text-sm font-medium shadow-md transition flex items-center gap-2"
                    >
                      <RefreshCw className="w-4 h-4" />
                      Солих
                    </button>
                    <button
                      type="button"
                      onClick={handleRemoveImage}
                      className="px-4 py-2 rounded-full bg-white/95 hover:bg-red-50 hover:text-red-600 text-sm font-medium shadow-md transition flex items-center gap-2"
                    >
                      <Trash2 className="w-4 h-4" />
                      Устгах
                    </button>
                  </div>
                </div>

                {imageFile && (
                  <div className="absolute bottom-3 left-3 right-3 bg-white/90 backdrop-blur-sm rounded-xl px-3 py-2 flex items-center justify-between">
                    <div className="min-w-0 flex-1">
                      <p className="text-xs font-medium text-[#1a1a1a] truncate">
                        {imageFile.name}
                      </p>
                      <p className="text-[10px] text-gray-500 mt-0.5">
                        {(imageFile.size / 1024 / 1024).toFixed(2)} MB
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={handleRemoveImage}
                      className="ml-2 w-7 h-7 rounded-full hover:bg-gray-100 flex items-center justify-center text-gray-400 hover:text-red-500 transition shrink-0"
                      title="Устгах"
                    >
                      <X className="w-3.5 h-3.5" />
                    </button>
                  </div>
                )}
              </div>
            )}

            {uploadError && (
              <div className="rounded-xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700 flex items-start gap-2">
                <X className="w-4 h-4 mt-0.5 shrink-0" />
                <span>{uploadError}</span>
              </div>
            )}

            <div className="bg-[#f9f7f4] rounded-2xl p-4">
              <p className="text-xs text-gray-600 mb-2">Зөвлөмж:</p>
              <ul className="text-xs text-gray-600 space-y-1">
                <li>• Цэвэр далбаг дээр тавьж зурган авах</li>
                <li>• Гэрэлтэй орчинд зурган авах</li>
                <li>• Хувцасыг бүхэлд нь харагдуулах</li>
              </ul>
            </div>
          </div>

          <div className="space-y-6">
            <div>
              <Label
                htmlFor="name"
                className="text-xs text-gray-600 uppercase tracking-wide mb-2 block"
              >
                Хувцасны нэр
              </Label>
              <Input
                id="name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="Linen Oversized Shirt"
                className="h-12 bg-white rounded-lg"
                required
                disabled={loading}
                maxLength={100}
              />
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <Label
                  htmlFor="category"
                  className="text-xs text-gray-600 uppercase tracking-wide mb-2 block"
                >
                  Төрөл
                </Label>
                <Select value={category} onValueChange={setCategory} disabled={loading}>
                  <SelectTrigger className="h-12 bg-white rounded-lg">
                    <SelectValue placeholder="Сонгох" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="TOP">Tops</SelectItem>
                    <SelectItem value="BOTTOM">Bottoms</SelectItem>
                    <SelectItem value="SHOES">Shoes</SelectItem>
                    <SelectItem value="DRESSES">Dresses</SelectItem>
                    <SelectItem value="OUTERWEAR">Outerwear</SelectItem>
                    <SelectItem value="ACCESSORIES">Accessories</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div>
                <Label
                  htmlFor="season"
                  className="text-xs text-gray-600 uppercase tracking-wide mb-2 block"
                >
                  Улирал
                </Label>
                <Select value={season} onValueChange={setSeason} disabled={loading}>
                  <SelectTrigger className="h-12 bg-white rounded-lg">
                    <SelectValue placeholder="Сонгох" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="SPRING">Spring</SelectItem>
                    <SelectItem value="SUMMER">Summer</SelectItem>
                    <SelectItem value="AUTUMN">Autumn</SelectItem>
                    <SelectItem value="WINTER">Winter</SelectItem>
                    <SelectItem value="SPRING_AUTUMN">Spring & Autumn</SelectItem>
                    <SelectItem value="ALL">All</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>

            {/* ═══════════ ӨНГИЙН СОНГОЛТ ═══════════ */}
            <div>
              <div className="flex items-center justify-between mb-3">
                <Label className="text-xs text-gray-600 uppercase tracking-wide">
                  Өнгө
                </Label>
                <span className="text-[10px] text-gray-400 uppercase tracking-wider flex items-center gap-1">
                  <Pipette className="w-3 h-3" />
                  Өнгө дээр дарж сонгоно уу
                </span>
              </div>

              <div className="relative w-full rounded-xl overflow-hidden shadow-sm border border-gray-200">
                <canvas
                  ref={canvasRef}
                  onClick={handleClick}
                  onMouseMove={handleMove}
                  onMouseLeave={handleLeave}
                  className="block w-full cursor-crosshair"
                  style={{ height: 'auto' }}
                />

                {pickedColor && (
                  <div
                    className="absolute w-6 h-6 rounded-full border-[3px] border-white shadow-lg pointer-events-none -translate-x-1/2 -translate-y-1/2 ring-2 ring-black/40"
                    style={{
                      left: `${pickedColor.x}%`,
                      top: `${pickedColor.y}%`,
                      backgroundColor: pickedColor.hex,
                    }}
                  />
                )}

                {hoverColor && hoverPos && (
                  <div
                    className="absolute w-10 h-10 rounded-full border-2 border-white shadow-lg pointer-events-none -translate-x-1/2 -translate-y-1/2 ring-1 ring-black/30"
                    style={{
                      left: `${hoverPos.x}%`,
                      top: `${hoverPos.y}%`,
                      backgroundColor: hoverColor,
                    }}
                  />
                )}
              </div>

              {hoverColor && (
                <div className="mt-2 flex items-center gap-2 text-xs text-gray-500">
                  <div
                    className="w-4 h-4 rounded border border-gray-200"
                    style={{ backgroundColor: hoverColor }}
                  />
                  <span className="font-mono">{hoverColor}</span>
                </div>
              )}

              {pickedColor ? (
                <div className="mt-4 flex items-center gap-3 p-3 bg-white border border-gray-200 rounded-xl">
                  <div
                    className="w-12 h-12 rounded-lg border border-gray-200 shrink-0"
                    style={{ backgroundColor: pickedColor.hex }}
                  />
                  <div className="flex-1 min-w-0">
                    <p className="text-[10px] text-gray-400 uppercase tracking-wider">
                      Сонгосон өнгө
                    </p>
                    <p className="font-mono text-sm text-[#1a1a1a] mt-0.5">
                      {pickedColor.hex}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => setPickedColor(null)}
                    className="w-8 h-8 rounded-full hover:bg-gray-100 flex items-center justify-center text-gray-400 hover:text-red-500 transition"
                    title="Цэвэрлэх"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>
              ) : (
                <p className="text-xs text-gray-400 mt-3 italic">
                  Хувцасны өнгөнд тохирох цэг дээр дарж сонгоно уу
                </p>
              )}
            </div>

            <div>
              <Label
                htmlFor="status"
                className="text-xs text-gray-600 uppercase tracking-wide mb-2 block"
              >
                Төлөв
              </Label>
              <Select value={status} onValueChange={setStatus} disabled={loading}>
                <SelectTrigger className="h-12 bg-white rounded-lg">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="AVAILABLE">Available</SelectItem>
                  <SelectItem value="DIRTY">Dirty</SelectItem>
                  <SelectItem value="NOT_AVAILABLE">Not Available</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="flex gap-3 pt-4">
              <Button
                type="button"
                variant="outline"
                className="flex-1 h-12 rounded-full"
                onClick={() => navigate('/clothing')}
                disabled={loading}
              >
                Цуцлах
              </Button>
              <Button
                type="submit"
                disabled={loading}
                className="flex-1 h-12 rounded-full bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white"
              >
                {loading ? 'Хадгалж байна...' : 'Хадгалах'}
              </Button>
            </div>
          </div>
        </form>
      </div>
    </Layout>
  );
}