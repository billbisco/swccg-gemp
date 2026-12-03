import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideGempHttp } from '../../core/api/gemp-interceptors';
import { PAGE_QUERY_STRING } from '../../core/platform/page-location';
import { FormatsPageComponent } from './formats-page.component';

const FORMATS_HTML =
  '<div class="format-name"><span class="format-name-label">Premiere - Hoth</span></div>' +
  '<div class="format-details"><span class="format-deck-size">60</span></div>' +
  '<div class="format-name"><span class="format-name-label">Open</span></div>' +
  '<div class="format-details"><span class="format-deck-size">60</span></div>';

describe('FormatsPageComponent', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideGempHttp(), provideHttpClientTesting(), { provide: PAGE_QUERY_STRING, useValue: '' }],
    });
  });

  async function render(answer: (http: HttpTestingController) => void) {
    const fixture = TestBed.createComponent(FormatsPageComponent);
    fixture.detectChanges();
    answer(TestBed.inject(HttpTestingController));
    await fixture.whenStable();
    fixture.detectChanges();
    return { fixture, page: fixture.nativeElement as HTMLElement };
  }

  const formatsRequest = (http: HttpTestingController) =>
    http.expectOne((request) => request.url === '/gemp-swccg-server/hall/formats/html');

  it('lists the formats grouped by name prefix, with their deck size', async () => {
    const { page } = await render((http) => formatsRequest(http).flush(FORMATS_HTML));
    expect(Array.from(page.querySelectorAll('h2')).map((h) => h.textContent)).toEqual(['Premiere', 'Other']);
    expect(page.textContent).toContain('Premiere - Hoth');
    expect(page.textContent).toContain('60 cards');
    expect(page.querySelector('.gemp-count')?.textContent).toContain('2 of 2 formats');
  });

  it('filters the list as the player types', async () => {
    const { fixture, page } = await render((http) => formatsRequest(http).flush(FORMATS_HTML));
    const input = page.querySelector('input')!;
    input.value = 'hoth';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(Array.from(page.querySelectorAll('h2')).map((h) => h.textContent)).toEqual(['Premiere']);
    expect(page.querySelector('.gemp-count')?.textContent).toContain('1 of 2 formats');
  });

  it('tells a signed-out visitor to sign in on the hall', async () => {
    const { page } = await render((http) =>
      formatsRequest(http).flush('', { status: 401, statusText: 'Unauthorized' }),
    );
    expect(page.querySelector('[role=alert]')?.textContent).toContain('not signed in');
    expect(page.querySelector('[role=alert] a')?.getAttribute('href')).toBe('/gemp-swccg/');
  });

  it('says so when the server fails', async () => {
    const { page } = await render((http) => formatsRequest(http).flush('', { status: 500, statusText: 'Error' }));
    expect(page.querySelector('[role=alert]')?.textContent).toContain('could not list');
  });
});
