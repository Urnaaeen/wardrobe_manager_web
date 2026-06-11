import React, { createContext, useContext, useState, useCallback, ReactNode } from 'react';

type Clothing = {
  id: number;
  name: string;
  color: string;
  category: string;
  season: string;
  status: string;
  hasImage: boolean;
};

type ClothingContextType = {
  clothing: Clothing[];
  loading: boolean;
  fetched: boolean;
  refresh: () => Promise<void>;
  invalidate: () => void;
};

const ClothingContext = createContext<ClothingContextType>({
  clothing: [],
  loading: false,
  fetched: false,
  refresh: async () => {},
  invalidate: () => {},
});

export function ClothingProvider({ children }: { children: ReactNode }) {
  const [clothing, setClothing] = useState<Clothing[]>([]);
  const [loading, setLoading] = useState(false);
  const [fetched, setFetched] = useState(false);

  const refresh = useCallback(async () => {
    setLoading(true);
    try {
      const res = await fetch('/api/clothing', { credentials: 'include' });
      const data = await res.json();
      if (data.success) {
        setClothing(data.clothing);
        setFetched(true);
      }
    } catch (e) {
      console.error('[ClothingContext] refresh error:', e);
    } finally {
      setLoading(false);
    }
  }, []);

  // Дата устгах — нэмэх/устгах үед дуудна (дараа дахин fetch хийнэ)
  const invalidate = useCallback(() => {
    setFetched(false);
    setClothing([]);
  }, []);

  return (
    <ClothingContext.Provider value={{ clothing, loading, fetched, refresh, invalidate }}>
      {children}
    </ClothingContext.Provider>
  );
}

export const useClothing = () => useContext(ClothingContext);