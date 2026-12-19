import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideGempHttp } from '../../core/api/gemp-interceptors';
import { APP_ROUTES } from './app.routes';

/** The app's providers, shared by every page. A page's own providers go in its route (app.routes.ts). */
export const appConfig: ApplicationConfig = {
  providers: [provideBrowserGlobalErrorListeners(), provideGempHttp(), provideRouter(APP_ROUTES)],
};
