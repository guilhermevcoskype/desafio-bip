import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { BeneficioListComponent } from './beneficio-list.component';
import { BeneficioService } from '../../services/beneficio.service';
import { of } from 'rxjs';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { Beneficio } from '../../models/beneficio.model';

describe('BeneficioListComponent', () => {
  let component: BeneficioListComponent;
  let fixture: ComponentFixture<BeneficioListComponent>;
  let beneficioServiceSpy: jasmine.SpyObj<BeneficioService>;

  // Criamos um dado fake seguindo o seu Model
  const mockBeneficios: Beneficio[] = [
    { id: 1, nome: 'Vale Refeição', descricao: 'VR', valor: 500, ativo: true, version: 0 },
    { id: 2, nome: 'Vale Transporte', descricao: 'VT', valor: 200, ativo: true, version: 0 }
  ];

  beforeEach(async () => {
    // Criamos um "Spy" (espião) para o Service. 
    // Ele finge que é o service real, mas responde o que mandarmos.
    const spy = jasmine.createSpyObj('BeneficioService', ['findAll', 'delete']);

    await TestBed.configureTestingModule({
      imports: [BeneficioListComponent], // Seu componente Standalone
      providers: [
        { provide: BeneficioService, useValue: spy }, // Injetamos o dublê no lugar do real
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    beneficioServiceSpy = TestBed.inject(BeneficioService) as jasmine.SpyObj<BeneficioService>;

    // Configuramos o Spy para retornar nossos dados mockados quando o findAll for chamado
    beneficioServiceSpy.findAll.and.returnValue(of(mockBeneficios));

    fixture = TestBed.createComponent(BeneficioListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges(); // Gatilha o ngOnInit
  });

  it('deve criar o componente', () => {
    expect(component).toBeTruthy();
  });

  it('deve carregar a lista de benefícios ao iniciar (ngOnInit)', fakeAsync(() => {
    // 1. Configuramos o spy
    beneficioServiceSpy.findAll.and.returnValue(of(mockBeneficios));

    // 2. Chamamos o ngOnInit manualmente ou via detectChanges
    component.ngOnInit();

    // 3. Simulamos a passagem do tempo para o Observable "of" resolver
    tick();

    // 4. Forçamos o Angular a processar o sinal setado
    fixture.detectChanges();

    // Agora o Signal deve estar preenchido
    expect(component.beneficios().length).toBe(2);
    expect(component.beneficios()[0].nome).toBe('Vale Refeição');
  }));

  it('deve renderizar os benefícios na tabela do HTML', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    const rows = compiled.querySelectorAll('tbody tr');

    // Verifica se o HTML realmente criou as linhas da tabela
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Vale Refeição');
    expect(rows[1].textContent).toContain('Vale Transporte');
  });
});