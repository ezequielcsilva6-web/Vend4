import { Routes } from '@angular/router';
import { HomePageComponent } from './pages/home/home';
import { ClientesPageComponent } from './pages/clientes/clientes';
import { CadastroClientePageComponent } from './pages/cadastrar/cadastrar';
import { ProdutosPageComponent } from './pages/produtos/produtos';
import { ProdutoFormPageComponent } from './pages/produtos/produto-form';

export const routes: Routes = [
  { path: '', component: HomePageComponent, title: 'Finshop | Início' },
  { path: 'clientes', component: ClientesPageComponent, title: 'Clientes | Finshop' },
  { path: 'cadastrar', component: CadastroClientePageComponent, title: 'Novo cliente | Finshop' },
  { path: 'clientes/editar/:id', component: CadastroClientePageComponent, title: 'Editar cliente | Finshop' },
  { path: 'produtos', component: ProdutosPageComponent, title: 'Produtos | Finshop' },
  { path: 'produtos/novo', component: ProdutoFormPageComponent, title: 'Cadastrar produto | Finshop' },
  { path: 'produtos/editar/:id', component: ProdutoFormPageComponent, title: 'Editar produto | Finshop' },
  { path: '**', redirectTo: '' }
];
