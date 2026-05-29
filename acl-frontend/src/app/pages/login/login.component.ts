import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  username = signal('');
  password = signal('');
  error = signal('');

  constructor(private router: Router) {}

  onSubmit(): void {
    if (!this.username() || !this.password()) {
      this.error.set('Please enter both username and password');
      return;
    }
    this.error.set('');
    this.router.navigate(['/auth/otp'], {
      state: {
        username: this.username(),
        password: this.password()
      }
    });
  }
}
