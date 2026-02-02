import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-header',
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  constructor(private router: Router) {}
  onHome() {
    this.router.navigate(['/home']);
    console.log('Home link clicked');
  }
  onAbout() {
    this.router.navigate(['/about']);
    console.log('About link clicked');
  }

  onLogin() {
    this.router.navigate(['/login']);
    console.log('Login button clicked');
  }

  onSignUp() {
    this.router.navigate(['/register']);
    console.log('Sign-up button clicked');
  }
}
