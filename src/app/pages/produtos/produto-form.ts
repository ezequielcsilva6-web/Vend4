import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CabecalhoComponent } from '../../components/cabecalho/cabecalho';
import { RodapeComponent } from '../../components/rodape/rodape';
import { Categoria, Produto, ProdutoService, mensagemErroApi } from '../../services/produto.service';

@Component({
  selector: 'app-produto-form-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CabecalhoComponent, RodapeComponent],
  templateUrl: './produto-form.html'
})
export class ProdutoFormPageComponent implements OnInit {
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly produtoService = inject(ProdutoService);

  readonly form = this.formBuilder.group({
    produto: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    quantidade: [1, [Validators.required, Validators.min(1)]],
    preco: [0, [Validators.required, Validators.min(0)]],
    categoriaId: [0, [Validators.required, Validators.min(1)]]
  });
  readonly categoriaForm = this.formBuilder.group({
    nome: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    descricao: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(500)]]
  });
  readonly categorias = signal<Categoria[]>([]);
  readonly carregandoCategorias = signal(true);
  readonly salvando = signal(false);
  readonly criandoCategoria = signal(false);
  readonly erro = signal('');
  readonly erroCategoria = signal('');
  readonly sucessoCategoria = signal('');
  readonly produtoId = signal<number | null>(null);
  readonly carregandoProduto = signal(false);
  readonly formularioDisponivel = signal(true);
  private readonly produtoCarregado = signal<Produto | null>(null);

  ngOnInit(): void {
    this.carregarCategorias();

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam === null) {
      return;
    }

    const id = Number(idParam);
    if (!Number.isInteger(id) || id < 1) {
      this.erro.set('O identificador do produto é inválido.');
      this.formularioDisponivel.set(false);
      return;
    }

    this.produtoId.set(id);
    this.carregandoProduto.set(true);
    this.formularioDisponivel.set(false);
    this.produtoService.buscarPorId(id).subscribe({
      next: produto => {
        this.produtoCarregado.set(produto);
        this.carregandoProduto.set(false);
        this.preencherProdutoDoFormulario();
      },
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível carregar o produto.'));
        this.carregandoProduto.set(false);
      }
    });
  }

  private preencherProdutoDoFormulario(): void {
    const produto = this.produtoCarregado();
    if (produto === null || this.carregandoCategorias()) {
      return;
    }

    this.preencherCategoriaDoProduto();
  }

  private preencherCategoriaDoProduto(): void {
    const produto = this.produtoCarregado();
    if (produto === null) {
      return;
    }

    const categoria = this.categorias().find(item => item.nome === produto.categoria);
    this.form.setValue({
      produto: produto.produto,
      quantidade: produto.quantidade,
      preco: produto.preco,
      categoriaId: categoria?.id ?? 0
    });
    this.formularioDisponivel.set(true);
  }

  carregarCategorias(): void {
    this.carregandoCategorias.set(true);
    this.erro.set('');
    this.produtoService.listarCategorias().subscribe({
      next: categorias => {
        this.categorias.set(categorias);
        this.carregandoCategorias.set(false);
        this.preencherCategoriaDoProduto();
      },
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível carregar as categorias.'));
        this.carregandoCategorias.set(false);
      }
    });
  }

  criarCategoria(): void {
    if (this.categoriaForm.invalid) {
      this.categoriaForm.markAllAsTouched();
      return;
    }

    this.criandoCategoria.set(true);
    this.erroCategoria.set('');
    this.sucessoCategoria.set('');
    this.produtoService.criarCategoria(this.categoriaForm.getRawValue()).subscribe({
      next: categoria => {
        this.categorias.update(categorias => [...categorias, categoria]);
        this.form.controls.categoriaId.setValue(categoria.id);
        this.categoriaForm.reset();
        this.sucessoCategoria.set(`Categoria “${categoria.nome}” criada e selecionada.`);
        this.criandoCategoria.set(false);
      },
      error: error => {
        this.erroCategoria.set(mensagemErroApi(error, 'Não foi possível criar a categoria.'));
        this.criandoCategoria.set(false);
      }
    });
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.salvando.set(true);
    this.erro.set('');
    const id = this.produtoId();
    const request = id === null
      ? this.produtoService.criar(this.form.getRawValue())
      : this.produtoService.atualizar(id, this.form.getRawValue());

    request.subscribe({
      next: () => {
        this.router.navigateByUrl('/produtos');
      },
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível cadastrar o produto.'));
        this.salvando.set(false);
      }
    });
  }
}
