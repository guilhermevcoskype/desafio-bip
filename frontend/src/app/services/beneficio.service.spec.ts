import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BeneficioService } from './beneficio.service';
import { Beneficio } from '../models/beneficio.model';
import { environment } from '../environment/environment.prod';

describe('BeneficioService', () => {
  let service: BeneficioService;
  let httpMock: HttpTestingController;
  const apiUrl = environment.apiUrl;

  // Dados mockados para os testes
  const mockBeneficio: Beneficio = {
    id: 1,
    nome: 'Vale Refeição',
    descricao: 'Auxílio refeição diário',
    valor: 500,
    ativo: true,
    version: 0
  };
  const mockLista: Beneficio[] = [mockBeneficio];

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [BeneficioService]
    });
    service = TestBed.inject(BeneficioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    // Garante que não fiquem requisições abertas entre um teste e outro
    httpMock.verify();
  });

  it('deve ser criado', () => {
    expect(service).toBeTruthy();
  });

  it('deve buscar todos os benefícios (findAll)', () => {
    service.findAll().subscribe(res => {
      expect(res.length).toBe(1);
      expect(res).toEqual(mockLista);
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('GET');
    req.flush(mockLista); // Simula o retorno do Backend
  });

  it('deve salvar um novo benefício (save)', () => {
    service.save(mockBeneficio).subscribe(res => {
      expect(res).toEqual(mockBeneficio);
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(mockBeneficio);
    req.flush(mockBeneficio);
  });

  it('deve realizar uma transferência com parâmetros de URL (transferir)', () => {
    const deId = 1;
    const paraId = 2;
    const valor = 100;

    service.transferir(deId, paraId, valor).subscribe();

    // Verifica se os parâmetros foram passados corretamente na URL
    const req = httpMock.expectOne(req =>
      req.url === `${apiUrl}/transferir` &&
      req.params.get('deId') === '1' &&
      req.params.get('paraId') === '2' &&
      req.params.get('valor') === '100'
    );

    expect(req.request.method).toBe('POST');
    req.flush(null); // Retorno void
  });

  it('deve deletar um benefício por ID (delete)', () => {
    service.delete(1).subscribe();

    const req = httpMock.expectOne(`${apiUrl}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});