import { groupFormats, parseFormatsHtml } from './format-list';

const html =
  '<div id="Premiere---Hoth" class="format-name"onclick="showFormat(this);"><span class="format-name-label">Premiere - Hoth</span></div>' +
  '<div class="format-details"><ul><li><span class="format-deck-size">60</span></li></ul></div>' +
  '<div id="Premiere---Cloud-City" class="format-name"><span class="format-name-label">Premiere - Cloud City</span></div>' +
  '<div class="format-details"><ul><li><span class="format-deck-size">60</span></li></ul></div>' +
  '<div id="Open" class="format-name"><span class="format-name-label">Open</span></div>' +
  '<div class="format-details"><ul><li><span class="format-deck-size">40-60</span></li></ul></div>';

describe('format list', () => {
  it('reads each format name and deck size from the hall formats page', () => {
    expect(parseFormatsHtml(html)).toEqual([
      { name: 'Premiere - Hoth', deckSize: '60' },
      { name: 'Premiere - Cloud City', deckSize: '60' },
      { name: 'Open', deckSize: '40-60' },
    ]);
  });

  it('reads nothing from an empty answer', () => {
    expect(parseFormatsHtml('')).toEqual([]);
  });

  it('groups formats by the part of their name before " - "', () => {
    expect(groupFormats(parseFormatsHtml(html)).map((group) => [group.heading, group.formats.length])).toEqual([
      ['Premiere', 2],
      ['Other', 1],
    ]);
  });

  it('keeps only formats whose name has every word of the query, in any case', () => {
    const groups = groupFormats(parseFormatsHtml(html), 'premiere CLOUD');
    expect(groups).toEqual([{ heading: 'Premiere', formats: [{ name: 'Premiere - Cloud City', deckSize: '60' }] }]);
  });

  it('shows no groups when nothing matches', () => {
    expect(groupFormats(parseFormatsHtml(html), 'tatooine')).toEqual([]);
  });
});
