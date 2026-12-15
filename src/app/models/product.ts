export interface Product {
  id: string;
  name: string;
  brand: string;
  category: string;
  price: number;
  originalPrice?: number;
  rating: number;
  reviewsCount: number;
  image: string;
  badge?: 'Novo' | 'Oferta' | 'Exclusivo';
  variants: string[];
  description: string;
}

export interface CartItem {
  product: Product;
  variant: string;
  quantity: number;
}
