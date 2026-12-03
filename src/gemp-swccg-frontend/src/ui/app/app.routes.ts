import { Routes } from '@angular/router';

/**
 * The app's pages, each loaded on first use, under the app's base href (/gemp-swccg/ng/): /gemp-swccg/ng/<path>. The
 * server answers every such address with the app's index.html (WebRequestHandler), so a page can be reloaded or
 * linked to directly. Pages are added here one at a time as they are rebuilt (swccg-guild/work#1458).
 */
export const APP_ROUTES: Routes = [
  {
    path: 'formats',
    title: 'GEMP: Star Wars CCG - Formats',
    loadComponent: () => import('../formats/formats-page.component').then((m) => m.FormatsPageComponent),
  },
  { path: '', pathMatch: 'full', redirectTo: 'formats' },
  { path: '**', redirectTo: 'formats' },
];
