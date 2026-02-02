import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Register } from './register/register';
import { Home } from './home/home';
import { About } from './about/about';

export const routes: Routes = [
    { path: 'home', component: Home},
    { path: 'login', component: Login },
    { path: 'register', component: Register },
    { path: 'about', component: About }
];
    