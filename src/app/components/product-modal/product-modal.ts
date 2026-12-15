import { Component, inject, signal, effect } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { CartService } from '../../services/cart';

@Component({
  selector: 'app-product-modal',
  standalone: true,
  imports: [CurrencyPipe],
  templateUrl: './product-modal.html'
})
export class ProductModalComponent {
  readonly cartService = inject(CartService);
  readonly selectedVariant = signal<string>('');

  constructor() {
    effect(() => {
      const product = this.cartService.activeProductModal();
      if (product && product.variants.length > 0) {
        this.selectedVariant.set(product.variants[0]);
      }
    });
  }

  addAndClose() {
    const product = this.cartService.activeProductModal();
    if (!product) return;
    this.cartService.addToCart(product, this.selectedVariant());
    this.cartService.activeProductModal.set(null);
  }
}