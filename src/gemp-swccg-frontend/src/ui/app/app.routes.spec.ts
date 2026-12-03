import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideGempHttp } from '../../core/api/gemp-interceptors';
import { PAGE_QUERY_STRING } from '../../core/platform/page-location';
import { FormatsPageComponent } from '../formats/formats-page.component';
import { APP_ROUTES } from './app.routes';

describe('app routes', () => {
  let harness: RouterTestingHarness;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(APP_ROUTES),
        provideGempHttp(),
        provideHttpClientTesting(),
        { provide: PAGE_QUERY_STRING, useValue: '' },
      ],
    });
    harness = await RouterTestingHarness.create();
  });

  it('loads the formats page at formats', async () => {
    expect(await harness.navigateByUrl('/formats')).toBeInstanceOf(FormatsPageComponent);
  });

  it('sends the app root and unknown addresses to the formats page, keeping the query string', async () => {
    await harness.navigateByUrl('/');
    expect(TestBed.inject(Router).url).toBe('/formats');
    await harness.navigateByUrl('/no/such/page?participantId=bob');
    expect(TestBed.inject(Router).url).toBe('/formats?participantId=bob');
  });
});
