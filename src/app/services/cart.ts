import { Injectable, signal, computed } from '@angular/core';
import { Product, CartItem } from '../models/product';

@Injectable({ providedIn: 'root' })
export class CartService {
  // Catálogo e filtros
  readonly products = signal<Product[]>([]);
  readonly searchQuery = signal<string>('');
  readonly selectedCategory = signal<string>('Todos');
  readonly showFavoritesOnly = signal<boolean>(false);
  readonly favorites = signal<Set<string>>(new Set(['fs-02']));

  // Estados de UI (Modais e Gavetas)
  readonly isCartOpen = signal<boolean>(false);
  readonly activeProductModal = signal<Product | null>(null);

  // Carrinho e Cupom
  readonly cartItems = signal<CartItem[]>([]);
  readonly couponCode = signal<string>('');
  readonly discountApplied = signal<boolean>(false);
  readonly freeShippingThreshold = 299;

  // Lista filtrada computada automaticamente
  readonly filteredProducts = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const category = this.selectedCategory();
    const onlyFavs = this.showFavoritesOnly();
    const favSet = this.favorites();

    return this.products().filter(p => {
      const matchesQuery = !query ||
        p.name.toLowerCase().includes(query) ||
        p.brand.toLowerCase().includes(query) ||
        p.category.toLowerCase().includes(query);
      const matchesCategory = category === 'Todos' || p.category === category;
      const matchesFav = !onlyFavs || favSet.has(p.id);
      return matchesQuery && matchesCategory && matchesFav;
    });
  });

  // Totais do Carrinho
  readonly totalItems = computed(() =>
    this.cartItems().reduce((acc, item) => acc + item.quantity, 0)
  );

  readonly subtotal = computed(() =>
    this.cartItems().reduce((acc, item) => acc + (item.product.price * item.quantity), 0)
  );

  readonly discountAmount = computed(() =>
    this.discountApplied() ? this.subtotal() * 0.10 : 0
  );

  readonly total = computed(() =>
    Math.max(0, this.subtotal() - this.discountAmount())
  );

  readonly freeShippingProgress = computed(() =>
    Math.min(100, (this.subtotal() / this.freeShippingThreshold) * 100)
  );

  readonly remainingForFreeShipping = computed(() =>
    Math.max(0, this.freeShippingThreshold - this.subtotal())
  );

  // Métodos de Ação
  toggleFavorite(productId: string) {
    this.favorites.update(set => {
      const next = new Set(set);
      next.has(productId) ? next.delete(productId) : next.add(productId);
      return next;
    });
  }

  addToCart(product: Product, variant?: string, quantity = 1) {
    const chosenVariant = variant || product.variants[0];
    this.cartItems.update(items => {
      const index = items.findIndex(
        i => i.product.id === product.id && i.variant === chosenVariant
      );
      if (index > -1) {
        const updated = [...items];
        updated[index] = { ...updated[index], quantity: updated[index].quantity + quantity };
        return updated;
      }
      return [...items, { product, variant: chosenVariant, quantity }];
    });
    this.isCartOpen.set(true);
  }

  updateQuantity(productId: string, variant: string, delta: number) {
    this.cartItems.update(items =>
      items
        .map(item =>
          item.product.id === productId && item.variant === variant
            ? { ...item, quantity: item.quantity + delta }
            : item
        )
        .filter(item => item.quantity > 0)
    );
  }

  applyCoupon(code: string): boolean {
    if (code.trim().toUpperCase() === 'FINSHOP10') {
      this.discountApplied.set(true);
      this.couponCode.set('FINSHOP10');
      return true;
    }
    return false;
  }

  clearCart() {
    this.cartItems.set([]);
    this.discountApplied.set(false);
    this.couponCode.set('');
  }
}