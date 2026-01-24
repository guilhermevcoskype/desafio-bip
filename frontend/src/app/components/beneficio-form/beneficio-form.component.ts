import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { BeneficioService } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './beneficio-form.component.html'
})
export class BeneficioFormComponent implements OnInit {
  form: FormGroup;
  isEdicao = false;

  constructor(
    private fb: FormBuilder,
    private service: BeneficioService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.form = this.fb.group({
      id: [null],
      nome: ['', [Validators.required, Validators.minLength(3)]],
      descricao: ['', Validators.required],
      valor: [0, [Validators.required, Validators.min(0)]],
      ativo: [true],
      version: [0] // Campo crucial para o Locking Otimista
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.params['id'];
    if (id) {
      this.isEdicao = true;
      this.service.findById(id).subscribe(beneficio => {
        this.form.patchValue(beneficio);
      });
    }
  }

  salvar() {
    if (this.form.invalid) return;

    const dados = this.form.value;
    const operacao = this.isEdicao 
      ? this.service.update(dados.id, dados) 
      : this.service.save(dados);

    operacao.subscribe({
      next: () => {
        alert('Salvo com sucesso!');
        this.router.navigate(['/beneficios']);
      },
      error: (err) => {
        // O tratamento do erro 409 (Concorrência) já está no seu Service!
        console.error('Erro na operação', err);
      }
    });
  }

  cancelar() {
    this.router.navigate(['/beneficios']);
  }

  // Formata o valor como moeda enquanto digita
  onValorInput(event: any): void {
    let valor = event.target.value;
    
    // Remove tudo que não é número
    let apenasNumeros = valor.replace(/\D/g, '');
    
    // Se vazio, define como 0
    if (!apenasNumeros) {
      this.form.get('valor')?.setValue(0, { emitEvent: false });
      event.target.value = '0,00';
      return;
    }
    
    // Converte para número (ex: "123" = 1.23)
    const numeroReal = parseInt(apenasNumeros) / 100;
    
    // Formata como moeda brasileira
    const formatado = new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(numeroReal);
    
    // Atualiza o campo com o número real
    this.form.get('valor')?.setValue(numeroReal, { emitEvent: false });
    
    // Atualiza o input com o formato visual
    event.target.value = formatado;
  }
}