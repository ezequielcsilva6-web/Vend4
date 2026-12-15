import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Cliente, ClienteRequest } from '../models/cliente';

const API_URL = 'http://localhost:8080/clientes';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(API_URL);
  }

  buscarPorId(id: number): Observable<Cliente> {
    return this.http.get<Cliente>(`${API_URL}/${id}`);
  }

  criar(cliente: ClienteRequest): Observable<Cliente> {
    return this.http.post<Cliente>(API_URL, cliente);
  }

  atualizar(id: number, cliente: ClienteRequest): Observable<Cliente> {
    return this.http.put<Cliente>(`${API_URL}/${id}`, cliente);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/${id}`);
  }
}

export function mensagemErroApi(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as { message?: unknown } | null;
    if (typeof body?.message === 'string') {
      return body.message;
    }

    if (error.status === 0) {
      return 'Não foi possível conectar à API. Verifique se o backend está ativo e se o CORS permite http://localhost:4200.';
    }
  }

  return fallback;
}
