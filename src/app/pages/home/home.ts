import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { CartService } from '../../services/cart';
import { HeaderComponent } from '../../components/header/header';
import { ProductCardComponent } from '../../components/product-card/product-card';
import { ProductModalComponent } from '../../components/product-modal/product-modal';
import { CartDrawerComponent } from '../../components/cart-drawer/cart-drawer';
import { RodapeComponent } from '../../components/rodape/rodape';
import { ProdutoService, converterProdutoDaApi, mensagemErroApi } from '../../services/produto.service';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [
    HeaderComponent,
    ProductCardComponent,
    ProductModalComponent,
    CartDrawerComponent,
    RodapeComponent
  ],
  templateUrl: './home.html'
})
export class HomePageComponent implements OnInit {
  readonly cartService = inject(CartService);
  private readonly produtoService = inject(ProdutoService);
  readonly erroCatalogo = signal('');
  readonly carregandoCatalogo = signal(true);
  readonly categories = computed(() => [
    'Todos',
    ...new Set(this.cartService.products().map(product => product.category))
  ]);

  ngOnInit(): void {
    this.carregarProdutos();
  }

  carregarProdutos(): void {
    this.erroCatalogo.set('');
    this.carregandoCatalogo.set(true);
    this.produtoService.listar().subscribe({
      next: produtos => {
        this.cartService.products.set(produtos.map(converterProdutoDaApi));
        this.carregandoCatalogo.set(false);
      },
      error: error => {
        this.erroCatalogo.set(
          mensagemErroApi(error, 'Não foi possível atualizar o catálogo da loja.')
        );
        this.carregandoCatalogo.set(false);
      }
    });
  }
}
