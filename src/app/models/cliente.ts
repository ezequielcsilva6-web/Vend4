export interface Cliente {
  id: number;
  nome: string;
  email: string;
  telefone: string;
}

export type ClienteRequest = Omit<Cliente, 'id'>;
