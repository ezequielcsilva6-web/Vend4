import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CabecalhoComponent } from '../../components/cabecalho/cabecalho';
import { RodapeComponent } from '../../components/rodape/rodape';
import { Produto, ProdutoService, mensagemErroApi } from '../../services/produto.service';

@Component({
  selector: 'app-produtos-page',
  standalone: true,
  imports: [CurrencyPipe, RouterLink, CabecalhoComponent, RodapeComponent],
  templateUrl: './produtos.html'
})
export class ProdutosPageComponent implements OnInit {
  private readonly produtoService = inject(ProdutoService);

  readonly produtos = signal<Produto[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal('');

  ngOnInit(): void {
    this.carregarProdutos();
  }

  carregarProdutos(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.produtoService.listar().subscribe({
      next: produtos => {
        this.produtos.set(produtos);
        this.carregando.set(false);
      },
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível carregar os produtos.'));
        this.carregando.set(false);
      }
    });
  }

  excluir(produto: Produto): void {
    if (!confirm(`Deseja excluir o produto ${produto.produto}?`)) {
      return;
    }

    this.produtoService.excluir(produto.id).subscribe({
      next: () => this.carregarProdutos(),
      error: error => this.erro.set(mensagemErroApi(error, 'Não foi possível excluir o produto.'))
    });
  }
}
