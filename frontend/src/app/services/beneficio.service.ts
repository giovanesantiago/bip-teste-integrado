import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficio, TransferenciaDTO } from '../models/beneficio.model';

/**
 * Serviço para comunicação com a API de Benefícios
 */
@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private apiUrl = 'http://localhost:8080/api/v1/beneficios';

  constructor(private http: HttpClient) { }

  /**
   * Lista todos os benefícios
   */
  listarTodos(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.apiUrl);
  }

  /**
   * Busca benefício por ID
   */
  buscarPorId(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.apiUrl}/${id}`);
  }

  /**
   * Cria novo benefício
   */
  criar(beneficio: Beneficio): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.apiUrl, beneficio);
  }

  /**
   * Atualiza benefício
   */
  atualizar(id: number, beneficio: Beneficio): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, beneficio);
  }

  /**
   * Deleta benefício
   */
  deletar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  /**
   * Realiza transferência entre benefícios
   */
  transferir(transferencia: TransferenciaDTO): Observable<string> {
    return this.http.post(`${this.apiUrl}/transferir`, transferencia, {
      responseType: 'text'
    });
  }
}
