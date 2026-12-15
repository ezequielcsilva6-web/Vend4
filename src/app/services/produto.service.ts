import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Product } from '../models/product';
import { mensagemErroApi } from './cliente.service';

const API_URL = 'http://localhost:8080';

export interface Produto {
  id: number;
  produto: string;
  quantidade: number;
  preco: number;
  categoria: string;
}

export interface ProdutoRequest {
  produto: string;
  quantidade: number;
  preco: number;
  categoriaId: number;
}

export interface Categoria {
  id: number;
  nome: string;
  descricao: string;
}

export interface CategoriaRequest {
  nome: string;
  descricao: string;
}

@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Produto[]> {
    return this.http.get<Produto[]>(`${API_URL}/produtos`);
  }

  buscarPorId(id: number): Observable<Produto> {
    return this.http.get<Produto>(`${API_URL}/produtos/${id}`);
  }

  criar(produto: ProdutoRequest): Observable<Produto> {
    return this.http.post<Produto>(`${API_URL}/produtos`, produto);
  }

  atualizar(id: number, produto: ProdutoRequest): Observable<Produto> {
    return this.http.put<Produto>(`${API_URL}/produtos/${id}`, produto);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/produtos/${id}`);
  }

  listarCategorias(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(`${API_URL}/categorias`);
  }

  criarCategoria(categoria: CategoriaRequest): Observable<Categoria> {
    return this.http.post<Categoria>(`${API_URL}/categorias`, categoria);
  }
}

export function converterProdutoDaApi(produto: Produto): Product {
  return {
    id: `api-${produto.id}`,
    name: produto.produto,
    brand: 'Finshop',
    category: produto.categoria,
    price: produto.preco,
    rating: 0,
    reviewsCount: 0,
    image: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80',
    variants: ['Padrão'],
    description: `Produto disponível em estoque: ${produto.quantidade} unidade(s).`
  };
}

export { mensagemErroApi };
