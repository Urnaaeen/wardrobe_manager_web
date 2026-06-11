import { useState, useEffect, useRef } from 'react';
import { useNavigate, useParams } from 'react-router';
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
import { Upload, X, Pipette, Trash2, RefreshCw, Save } from 'lucide-react';

interface ClothingDetailPageProps {
  onLogout: () => void;
}

interface PickedColor {
  hex: string;
  x: number;
  y: number;
}

/* HSL → RGB */
function hslToRgb(h: number, s: number, l: number): [number, number, number] {
  s /= 100;
  l /= 100;
  const k = (n: number) => (n + h / 30) % 12;
  const a = s * Math.min(l, 1 - l);
  const f = (n: number) =>
    l - a * Math.max(-1, Math.min(k(n) - 3, Math.min(9 - k(n), 1)));
  return [Math.round(255 * f(0)), Math.round(255 * f(8)), Math.round(255 * f(4))];
}

const MAX_FILE_SIZE = 5 * 1024 * 1024;
const ACCEPTED_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];

export default function ClothingDetailPage({ onLogout }: ClothingDetailPageProps) {
  const navigate = useNavigate();
  const { id } = useParams();

  const [name, setName] = useState('');
  const [category, setCategory] = useState('');
  const [season, setSeason] = useState('');
  const [status, setStatus] = useState('AVAILABLE');
  const [colorHex, setColorHex] = useState('');

  const [originalName, setOriginalName] = useState('');
  const [hasImage, setHasImage] = useState(false);
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [imagePreview, setImagePreview] = useState<string | null>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [uploadError, setUploadError] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const [pickedColor, setPickedColor] = useState<PickedColor | null>(null);
  const [hoverColor, setHoverColor] = useState<string | null>(null);
  const [hoverPos, setHoverPos] = useState<{ x: number; y: number } | null>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState('');
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

  /* ─────────── Backend-ээс хувцас унших ─────────── */
  useEffect(() => {
    const fetchClothing = async () => {
      try {
        const response = await fetch(`/api/clothing?id=${id}`, {
          credentials: 'include',
        });

        if (response.status === 401) {
          navigate('/login');
          return;
        }

        const data = await response.json();
        if (response.ok && data.success) {
          const c = data.clothing;
          setName(c.name);
          setOriginalName(c.name);
          setCategory(c.category);
          setSeason(c.season);
          setStatus(c.status);
          setColorHex(c.color);
          setHasImage(c.hasImage);
        } else {
          setError(data.error || 'Хувцас уншихад алдаа');
        }
      } catch (err) {
        console.error('Network error:', err);
        setError('Серверт холбогдох боломжгүй байна');
      } finally {
        setLoading(false);
      }
    };
    fetchClothing();
  }, [id, navigate]);

  /* ─────────── Color spectrum draw ─────────── */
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
  }, [loading]);

  /* ─────────── Image upload handlers ─────────── */
  const processFile = (file: File) => {
    setUploadError(null);
    if (!ACCEPTED_TYPES.includes(file.type)) {
      setUploadError('Зөвхөн JPG, PNG, WEBP файл оруулна уу');
      return;
    }
    if (file.size > MAX_FILE_SIZE) {
      setUploadError(`Файлын хэмжээ 5MB-аас хэтэрсэн`);
      return;
    }
    const reader = new FileReader();
    reader.onloadend = () => {
      setImagePreview(reader.result as string);
      setImageFile(file);
    };
    reader.readAsDataURL(file);
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) processFile(file);
    e.target.value = '';
  };

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(true);
  };
  const handleDragLeave = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
  };
  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
    const file = e.dataTransfer.files?.[0];
    if (file) processFile(file);
  };

  /* ─────────── Color picker handlers ─────────── */
  const getColorAtEvent = (e: React.MouseEvent<HTMLCanvasElement>) => {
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
    const hex = '#' + [r, g, b].map((c) => c.toString(16).padStart(2, '0')).join('').toUpperCase();
    return { hex, xPct, yPct };
  };

  const handleClick = (e: React.MouseEvent<HTMLCanvasElement>) => {
    const result = getColorAtEvent(e);
    if (!result) return;
    setPickedColor({ hex: result.hex, x: result.xPct, y: result.yPct });
    setColorHex(result.hex);
  };

  const handleMove = (e: React.MouseEvent<HTMLCanvasElement>) => {
    const result = getColorAtEvent(e);
    if (result) {
      setHoverColor(result.hex);
      setHoverPos({ x: result.xPct, y: result.yPct });
    }
  };

  /* ─────────── Save (UPDATE) ─────────── */
  const handleSave = async () => {
    setError('');
    if (!name || !category || !season || !status || !colorHex) {
      setError('Бүх талбарыг бөглөнө үү');
      return;
    }

    setSaving(true);
    try {
      const formData = new FormData();
      formData.append('_method', 'PUT');
      formData.append('id', id || '');
      formData.append('name', name);
      formData.append('color', colorHex);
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
      });

      const data = await response.json();
      if (response.ok && data.success) {
        navigate('/clothing?updated=true');
      } else {
        setError(data.error || 'Засахад алдаа гарлаа');
      }
    } catch (err) {
      console.error(err);
      setError('Серверт холбогдох боломжгүй байна');
    } finally {
      setSaving(false);
    }
  };

  /* ─────────── Delete ─────────── */
  const handleDelete = async () => {
    setDeleting(true);
    try {
      const response = await fetch(`/api/clothing?id=${id}`, {
        method: 'DELETE',
        credentials: 'include',
      });
      const data = await response.json();
      if (response.ok && data.success) {
        navigate('/clothing?deleted=true');
      } else {
        setError(data.error || 'Устгахад алдаа гарлаа');
      }
    } catch (err) {
      console.error(err);
      setError('Серверт холбогдох боломжгүй байна');
    } finally {
      setDeleting(false);
    }
  };

  /* ─────────── Loading ─────────── */
  if (loading) {
    return (
      <Layout onLogout={onLogout}>
        <div className="flex items-center justify-center py-32">
          <p className="text-gray-500">Уншиж байна...</p>
        </div>
      </Layout>
    );
  }

  return (
    <Layout onLogout={onLogout}>
      <div className="max-w-5xl">
        <div className="mb-8">
          <p className="text-xs text-gray-500 uppercase tracking-wide mb-2">
            Хувцасны жагсаалт → {originalName}
          </p>
          <h1 className="text-5xl font-serif">Хувцас засах</h1>
        </div>

        {/* Error banner */}
        {error && (
          <div className="bg-red-50 border-l-4 border-red-500 p-3 text-sm text-red-700 mb-6 rounded">
            ⚠️ {error}
          </div>
        )}

        <div className="grid grid-cols-2 gap-8">
          {/* ═══════════ Зүүн тал — Зураг ═══════════ */}
          <div className="space-y-6">
            <input
              ref={fileInputRef}
              type="file"
              accept="image/jpeg,image/jpg,image/png,image/webp"
              className="hidden"
              onChange={handleFileChange}
            />

            <div
              onClick={() => fileInputRef.current?.click()}
              onDragOver={handleDragOver}
              onDragLeave={handleDragLeave}
              onDrop={handleDrop}
              className={`relative aspect-[3/4] rounded-3xl overflow-hidden cursor-pointer transition-all border-2 ${
                isDragging
                  ? 'border-[#3d2e1e] scale-[1.01]'
                  : 'border-transparent hover:border-gray-300'
              }`}
              style={{ backgroundColor: colorHex || '#e8dfd5' }}
            >
              {imagePreview ? (
                <img src={imagePreview} alt="Preview" className="w-full h-full object-cover" />
              ) : hasImage ? (
                <img
                  src={`/api/clothing/image?id=${id}`}
                  alt={name}
                  className="w-full h-full object-cover"
                />
              ) : (
                <div
                  className="w-full h-full flex flex-col items-center justify-center"
                  style={{
                    backgroundImage:
                      'repeating-linear-gradient(45deg, transparent, transparent 10px, rgba(0,0,0,0.05) 10px, rgba(0,0,0,0.05) 20px)',
                  }}
                >
                  <Upload className="w-12 h-12 text-gray-400 mb-2" />
                  <p className="text-sm text-gray-500">Зураг оруулах</p>
                </div>
              )}

              {/* Hover overlay */}
              <div className="absolute inset-0 bg-black/0 hover:bg-black/30 transition flex items-center justify-center opacity-0 hover:opacity-100">
                <div className="bg-white/95 px-4 py-2 rounded-full text-sm font-medium flex items-center gap-2">
                  <RefreshCw className="w-4 h-4" />
                  Зураг солих
                </div>
              </div>
            </div>

            {uploadError && (
              <div className="rounded-xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700">
                {uploadError}
              </div>
            )}

            <div className="bg-[#f9f7f4] rounded-2xl p-4">
              <p className="text-xs text-gray-600 mb-2">Зөвлөмж:</p>
              <ul className="text-xs text-gray-600 space-y-1">
                <li>• Зураг дээр дарж шинэчлэх боломжтой</li>
                <li>• Гэрэлтэй орчинд зурган авах</li>
              </ul>
            </div>
          </div>

          {/* ═══════════ Баруун тал — Form ═══════════ */}
          <div className="space-y-6">
            <div>
              <Label className="text-xs text-gray-600 uppercase tracking-wide mb-2 block">
                Хувцасны нэр
              </Label>
              <Input
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="h-12 bg-white rounded-lg"
                disabled={saving || deleting}
                maxLength={100}
              />
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <Label className="text-xs text-gray-600 uppercase tracking-wide mb-2 block">
                  Төрөл
                </Label>
                <Select value={category} onValueChange={setCategory} disabled={saving || deleting}>
                  <SelectTrigger className="h-12 bg-white rounded-lg">
                    <SelectValue />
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
                <Label className="text-xs text-gray-600 uppercase tracking-wide mb-2 block">
                  Улирал
                </Label>
                <Select value={season} onValueChange={setSeason} disabled={saving || deleting}>
                  <SelectTrigger className="h-12 bg-white rounded-lg">
                    <SelectValue />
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

            {/* Color picker */}
            <div>
              <div className="flex items-center justify-between mb-3">
                <Label className="text-xs text-gray-600 uppercase tracking-wide">Өнгө</Label>
                <span className="text-[10px] text-gray-400 uppercase tracking-wider flex items-center gap-1">
                  <Pipette className="w-3 h-3" />
                  Шинэ өнгө сонгох
                </span>
              </div>

              <div className="relative w-full rounded-xl overflow-hidden shadow-sm border border-gray-200">
                <canvas
                  ref={canvasRef}
                  onClick={handleClick}
                  onMouseMove={handleMove}
                  onMouseLeave={() => { setHoverColor(null); setHoverPos(null); }}
                  className="block w-full cursor-crosshair"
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
              </div>

              <div className="mt-4 flex items-center gap-3 p-3 bg-white border border-gray-200 rounded-xl">
                <div
                  className="w-12 h-12 rounded-lg border border-gray-200 shrink-0"
                  style={{ backgroundColor: colorHex }}
                />
                <div className="flex-1 min-w-0">
                  <p className="text-[10px] text-gray-400 uppercase tracking-wider">Одоогийн өнгө</p>
                  <p className="font-mono text-sm text-[#1a1a1a] mt-0.5">{colorHex}</p>
                </div>
              </div>
            </div>

            <div>
              <Label className="text-xs text-gray-600 uppercase tracking-wide mb-2 block">
                Төлөв
              </Label>
              <Select value={status} onValueChange={setStatus} disabled={saving || deleting}>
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

            {/* Action buttons */}
            <div className="flex gap-3 pt-4">
              <Button
                variant="outline"
                className="h-12 px-6 rounded-full border-red-300 text-red-600 hover:bg-red-50"
                onClick={() => setShowDeleteConfirm(true)}
                disabled={saving || deleting}
              >
                <Trash2 className="w-4 h-4 mr-2" />
                Устгах
              </Button>
              <Button
                onClick={handleSave}
                disabled={saving || deleting}
                className="flex-1 h-12 rounded-full bg-[#3d2e1e] hover:bg-[#2d1e0e] text-white"
              >
                <Save className="w-4 h-4 mr-2" />
                {saving ? 'Хадгалж байна...' : 'Засах'}
              </Button>
            </div>
          </div>
        </div>

        {/* Delete confirmation modal */}
        {showDeleteConfirm && (
          <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
            <div className="bg-white rounded-2xl p-6 max-w-md w-full">
              <h3 className="text-lg font-medium mb-2">Хувцас устгах уу?</h3>
              <p className="text-sm text-gray-600 mb-6">
                "{originalName}" хувцасыг устгасны дараа сэргээх боломжгүй.
              </p>
              <div className="flex gap-3 justify-end">
                <Button
                  variant="outline"
                  onClick={() => setShowDeleteConfirm(false)}
                  disabled={deleting}
                  className="rounded-full"
                >
                  Цуцлах
                </Button>
                <Button
                  onClick={handleDelete}
                  disabled={deleting}
                  className="rounded-full bg-red-600 hover:bg-red-700 text-white"
                >
                  {deleting ? 'Устгаж байна...' : 'Тийм, устгах'}
                </Button>
              </div>
            </div>
          </div>
        )}
      </div>
    </Layout>
  );
}