import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { AppComponent } from './app/app.component';

/**
 * Inicializa a aplicação Angular
 */
bootstrapApplication(AppComponent, {
  providers: [
    provideHttpClient() // Habilita HttpClient para chamadas HTTP
  ]
}).catch(err => console.error(err));
