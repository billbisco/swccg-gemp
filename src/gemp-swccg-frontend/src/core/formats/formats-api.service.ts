import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { GempHttp } from '../api/gemp-http.service';
import { HallFormat, parseFormatsHtml } from './format-list';

/** The hall's formats (GET /hall/formats/html; needs a signed-in player, else 401). */
@Injectable({ providedIn: 'root' })
export class FormatsApi {
  private readonly http = inject(GempHttp);

  formats(): Observable<HallFormat[]> {
    return this.http.getText('/hall/formats/html').pipe(map(parseFormatsHtml));
  }
}
