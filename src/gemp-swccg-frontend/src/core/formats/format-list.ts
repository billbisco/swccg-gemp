/** One game format as the hall lists it. */
export interface HallFormat {
  readonly name: string;
  /** "60", or a range such as "40-60"; null if the server didn't say. */
  readonly deckSize: string | null;
}

/** Formats under one heading: the part of the name before " - " (e.g. "Premiere"), or "Other". */
export interface FormatGroup {
  readonly heading: string;
  readonly formats: readonly HallFormat[];
}

/**
 * Reads the formats out of GET /hall/formats/html (HallRequestHandler.getFormats): one `.format-name-label` per format,
 * followed by its details, of which we keep the deck size.
 */
export function parseFormatsHtml(html: string): HallFormat[] {
  const doc = new DOMParser().parseFromString(html, 'text/html');
  return Array.from(doc.querySelectorAll('.format-name'))
    .map((nameBlock) => {
      const name = nameBlock.querySelector('.format-name-label')?.textContent.trim() ?? '';
      const details = nameBlock.nextElementSibling;
      const deckSize = details?.querySelector('.format-deck-size')?.textContent.trim() ?? null;
      return { name, deckSize };
    })
    .filter((format) => format.name !== '');
}

const SEPARATOR = ' - ';

/**
 * The formats whose name contains every word of the query (case-insensitive), grouped by name prefix. Groups keep the
 * order their first format had; a name with no " - " goes under its own name if other formats share it as a prefix,
 * else under "Other".
 */
export function groupFormats(formats: readonly HallFormat[], query = ''): FormatGroup[] {
  const words = query
    .toLowerCase()
    .split(/\s+/)
    .filter((word) => word !== '');
  const matching = formats.filter((format) => words.every((word) => format.name.toLowerCase().includes(word)));
  const prefixes = new Set(
    formats.filter((format) => format.name.includes(SEPARATOR)).map((format) => format.name.split(SEPARATOR)[0]),
  );
  const groups = new Map<string, HallFormat[]>();
  for (const format of matching) {
    const prefix = format.name.includes(SEPARATOR) ? format.name.split(SEPARATOR)[0] : format.name;
    const heading = prefix !== undefined && prefixes.has(prefix) ? prefix : 'Other';
    const group = groups.get(heading) ?? [];
    group.push(format);
    groups.set(heading, group);
  }
  return Array.from(groups, ([heading, list]) => ({ heading, formats: list }));
}
