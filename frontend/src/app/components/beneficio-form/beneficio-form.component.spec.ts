import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BeneficioFormComponent } from './beneficio-form.component';
import { BeneficioService } from '../../services/beneficio.service';
import { of } from 'rxjs';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, provideRouter } from '@angular/router';

describe('BeneficioFormComponent', () => {
  let component: BeneficioFormComponent;
  let fixture: ComponentFixture<BeneficioFormComponent>;
  let serviceSpy: jasmine.SpyObj<BeneficioService>;

  beforeEach(async () => {
    const spy = jasmine.createSpyObj('BeneficioService', ['save', 'findById']);

    // Espia o alert e impede que ele abra na tela
    spyOn(window, 'alert');

    // Se você usar o confirm() em algum lugar, faça o mesmo:
    spyOn(window, 'confirm').and.returnValue(true);

    await TestBed.configureTestingModule({
      imports: [BeneficioFormComponent, ReactiveFormsModule],
      providers: [
        { provide: BeneficioService, useValue: spy },
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        // No providers do BeneficioFormComponent spec:
        {
          provide: ActivatedRoute,
          useValue: {
            // Adiciona o objeto 'params' e o 'snapshot.params'
            params: of({}),
            snapshot: {
              params: {},
              paramMap: { get: () => null }
            }
          }
        }
      ]
    }).compileComponents();

    serviceSpy = TestBed.inject(BeneficioService) as jasmine.SpyObj<BeneficioService>;
    fixture = TestBed.createComponent(BeneficioFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('deve marcar o formulário como inválido se estiver vazio', () => {
    // Se o seu formulário usa validações (required), ele deve começar inválido
    expect(component.form.valid).toBeFalsy();
  });

  it('deve chamar o service.save() ao submeter um formulário válido', () => {
    // Certifique-se que o mockData tem as mesmas chaves do seu fb.group
    const mockData = {
      id: null,
      nome: 'Novo Benefício',
      descricao: 'Teste',
      valor: 100,
      ativo: true,
      version: 0
    };

    component.form.setValue(mockData);
    serviceSpy.save.and.returnValue(of({ ...mockData, id: 99 }));

    component.salvar();

    expect(serviceSpy.save).toHaveBeenCalled();
  });
});