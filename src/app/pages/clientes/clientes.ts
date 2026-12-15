import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Cliente } from '../../models/cliente';
import { CabecalhoComponent } from '../../components/cabecalho/cabecalho';
import { RodapeComponent } from '../../components/rodape/rodape';
import { ClienteService, mensagemErroApi } from '../../services/cliente.service';

@Component({
  selector: 'app-clientes-page',
  standalone: true,
  imports: [RouterLink, CabecalhoComponent, RodapeComponent],
  templateUrl: './clientes.html'
})
export class ClientesPageComponent implements OnInit {
  private readonly clienteService = inject(ClienteService);

  readonly clientes = signal<Cliente[]>([]);
  readonly busca = signal('');
  readonly carregando = signal(true);
  readonly erro = signal('');
  readonly clientesFiltrados = computed(() => {
    const termo = this.busca().trim().toLocaleLowerCase('pt-BR');
    return this.clientes().filter(cliente =>
      cliente.nome.toLocaleLowerCase('pt-BR').includes(termo)
      || cliente.email.toLocaleLowerCase('pt-BR').includes(termo)
      || cliente.telefone.includes(termo)
    );
  });

  ngOnInit(): void {
    this.carregarClientes();
  }

  carregarClientes(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.clienteService.listar().subscribe({
      next: clientes => {
        this.clientes.set(clientes);
        this.carregando.set(false);
      },
      error: error => {
        this.erro.set(mensagemErroApi(error, 'Não foi possível carregar os clientes.'));
        this.carregando.set(false);
      }
    });
  }

  excluir(cliente: Cliente): void {
    if (!confirm(`Deseja excluir o cadastro de ${cliente.nome}?`)) {
      return;
    }

    this.erro.set('');
    this.clienteService.excluir(cliente.id).subscribe({
      next: () => this.carregarClientes(),
      error: error => this.erro.set(mensagemErroApi(error, 'Não foi possível excluir o cliente.'))
    });
  }
}
