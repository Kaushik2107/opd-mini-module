import 'zone.js';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { provideZoneChangeDetection } from '@angular/core';
import { AppComponent } from './app/app.component';

// Starts Angular with HTTP and normal change detection.
bootstrapApplication(AppComponent, { providers: [provideHttpClient(), provideZoneChangeDetection()] })
  .catch(error => console.error(error));
