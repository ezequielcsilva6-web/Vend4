import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { CartService } from '../../services/cart';

@Component({
  selector: 'app-cart-drawer',
  standalone: true,
  imports: [CurrencyPipe],
  templateUrl: './cart-drawer.html'
})
export class CartDrawerComponent {
  readonly cartService = inject(CartService);
  readonly couponInput = signal('');
  readonly couponError = signal(false);
  readonly orderSuccess = signal(false);

  tryApplyCoupon() {
    const ok = this.cartService.applyCoupon(this.couponInput());
    this.couponError.set(!ok);
  }

  checkout() {
    this.orderSuccess.set(true);
    setTimeout(() => {
      this.cartService.clearCart();
      this.orderSuccess.set(false);
      this.cartService.isCartOpen.set(false);
    }, 2500);
  }
}