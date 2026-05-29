import { Component, signal, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-otp',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './otp.component.html',
  styleUrl: './otp.component.scss'
})
export class OtpComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  otp = signal('');
  error = signal('');
  loading = signal(false);

  private username = '';
  private password = '';

  ngOnInit(): void {
    const navigation = this.router.getCurrentNavigation();
    const state = navigation?.extras.state || history.state;

    if (!state?.username || !state?.password) {
      this.router.navigate(['/auth/login']);
      return;
    }

    this.username = state.username;
    this.password = state.password;
  }

  onSubmit(): void {
    if (!this.otp() || this.otp().length < 6) {
      this.error.set('Please enter a valid 6-digit OTP');
      return;
    }

    this.error.set('');
    this.loading.set(true);

    this.authService.login({
      username: this.username,
      password: this.password,
      otp: this.otp()
    }).subscribe({
      next: (response) => {
        this.authService.saveToken(response.access_token);
        this.router.navigate(['/auth']);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err.error?.message || 'Login failed. Please try again.');
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/auth/login']);
  }
}
