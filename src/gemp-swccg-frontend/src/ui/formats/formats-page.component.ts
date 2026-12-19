import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, map, of, startWith } from 'rxjs';
import { ApiError } from '../../core/api/api-error';
import { FormatsApi } from '../../core/formats/formats-api.service';
import { groupFormats, HallFormat } from '../../core/formats/format-list';
import { CLASSIC_PAGES_URL, LOGIN_PAGE_URL } from '../../core/platform/app-paths';

type Load =
  | { readonly state: 'loading' }
  | { readonly state: 'ready'; readonly formats: readonly HallFormat[] }
  | { readonly state: 'signed-out' }
  | { readonly state: 'error' };

/**
 * The first page of the new front end (swccg-guild/work#1460): the hall's formats, searchable and grouped. It proves
 * the pipeline end to end (Maven build, served beside the classic pages, same-origin sign-in cookie, server call) and
 * is the seed of the format picker in #1478.
 */
@Component({
  selector: 'gemp-formats-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'gemp-page' },
  template: `
    <header class="gemp-header">
      <h1>Formats</h1>
      <a [href]="classicHall">Back to the classic hall</a>
    </header>
    @switch (load().state) {
      @case ('loading') {
        <p role="status">Loading formats…</p>
      }
      @case ('signed-out') {
        <p role="alert">You are not signed in. <a [href]="loginPage">Sign in on the hall</a>, then come back.</p>
      }
      @case ('error') {
        <p role="alert">The server could not list the formats. Try again later.</p>
      }
      @case ('ready') {
        <label class="gemp-search">
          Search formats
          <input type="search" [value]="query()" (input)="onSearch($event)" />
        </label>
        <p class="gemp-count" aria-live="polite">{{ shownCount() }} of {{ total() }} formats</p>
        @for (group of groups(); track group.heading) {
          <section class="gemp-group">
            <h2>{{ group.heading }}</h2>
            <ul>
              @for (format of group.formats; track format.name) {
                <li>
                  <span class="gemp-format-name">{{ format.name }}</span>
                  @if (format.deckSize) {
                    <span class="gemp-deck-size">{{ format.deckSize }} cards</span>
                  }
                </li>
              }
            </ul>
          </section>
        } @empty {
          <p>No format matches “{{ query() }}”.</p>
        }
      }
    }
  `,
})
export class FormatsPageComponent {
  protected readonly classicHall = CLASSIC_PAGES_URL + 'hall.html';
  protected readonly loginPage = LOGIN_PAGE_URL;
  protected readonly query = signal('');

  protected readonly load = toSignal(
    inject(FormatsApi)
      .formats()
      .pipe(
        map((formats): Load => ({ state: 'ready', formats })),
        catchError((error: unknown) =>
          of<Load>(ApiError.from(error).is(401) ? { state: 'signed-out' } : { state: 'error' }),
        ),
        startWith<Load>({ state: 'loading' }),
      ),
    { requireSync: true },
  );

  private readonly formats = computed(() => {
    const load = this.load();
    return load.state === 'ready' ? load.formats : [];
  });
  protected readonly total = computed(() => this.formats().length);
  protected readonly groups = computed(() => groupFormats(this.formats(), this.query()));
  protected readonly shownCount = computed(() => this.groups().reduce((sum, group) => sum + group.formats.length, 0));

  protected onSearch(event: Event): void {
    if (event.target instanceof HTMLInputElement) this.query.set(event.target.value);
  }
}
