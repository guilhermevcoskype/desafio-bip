import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficio } from '../models/beneficio.model';
import { environment } from '../environment/environment.prod';

@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) { }

  // Mapeia para findByAtivoTrue()
  findAll(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.apiUrl);
  }

  // Mapeia para findByIdAndAtivoTrue(id)
  findById(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.apiUrl}/${id}`);
  }

  // Mapeia para save(beneficioDTO)
  save(beneficio: Beneficio): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.apiUrl, beneficio);
  }

  // Mapeia para update(id, beneficioDTO)
  update(id: number, beneficio: Beneficio): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, beneficio);
  }

  // Mapeia para deleteById(id)
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Mapeia para transfer(deId, paraId, valor)
  transferir(deId: number, paraId: number, valor: number): Observable<void> {
    const params = new HttpParams()
      .set('deId', deId.toString())
      .set('paraId', paraId.toString())
      .set('valor', valor.toString());
    
    return this.http.post<void>(`${this.apiUrl}/transferir`, null, { params });
  }
}