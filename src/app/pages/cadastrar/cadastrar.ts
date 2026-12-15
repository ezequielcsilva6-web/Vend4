import { Component, inject, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CabecalhoComponent } from '../../components/cabecalho/cabecalho';
import { RodapeComponent } from '../../components/rodape/rodape';
import { ClienteService, mensagemErroApi } from '../../services/cliente.service';

@Component({
  selector: 'app-cadastrar-cliente-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CabecalhoComponent, RodapeComponent],
  templateUrl: './cadastrar.html'
})
export class CadastroClientePageComponent implements OnInit {
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly clienteService = inject(ClienteService);

  readonly form = this.formBuilder.group({
    nome: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    telefone: ['', [Validators.required, Validators.minLength(11), Validators.maxLength(21)]]
  });
  readonly clienteId = signal<number | null>(null);
  readonly carregando = signal(false);
  readonly formularioDisponivel = signal(true);
  readonly salvando = signal(false);
  readonly erro = signal('');

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam === null) {
      return;
    }

    this.formularioDisponivel.set(false);
    const id = Number(idParam);
    if (!Number.isInteger(id) || id < 1) {
      this.erro.set('O identificador do cliente é inválido.');
      return;
    }

    this.clienteId.set(id);
    this.carregando.set(true);
    this.clienteService.buscarPorId(id).subscribe({
      next: cliente => {
        this.form.setValue({
          nome: cliente.nome,
          email: cliente.email,
          telefone: cliente.telefone
        });
        this.formularioDisponivel.set(true);
        this.carregando.set(false);
      },
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível carregar o cliente.'));
        this.carregando.set(false);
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
    const id = this.clienteId();
    const request = id === null
      ? this.clienteService.criar(this.form.getRawValue())
      : this.clienteService.atualizar(id, this.form.getRawValue());

    request.subscribe({
      next: () => this.router.navigateByUrl('/clientes'),
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível salvar o cliente.'));
        this.salvando.set(false);
      }
    });
  }
}
