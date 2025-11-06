/**
 * Modelo de dados para Benefício
 */
export interface Beneficio {
  id?: number;
  nome: string;
  descricao?: string;
  valor: number;
  ativo?: boolean;
  version?: number;
}

/**
 * DTO para transferência
 */
export interface TransferenciaDTO {
  origemId: number;
  destinoId: number;
  valor: number;
}
