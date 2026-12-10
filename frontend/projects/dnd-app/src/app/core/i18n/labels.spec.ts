import { CharacterClass, Race } from '../../api';
import * as labels from './labels';

const MAPS = Object.entries(labels).filter(
  (entry): entry is [string, Record<string, string>] => typeof entry[1] === 'object',
);

describe('labels', () => {
  it.each(MAPS)('%s has a different, non-empty label for each code', (_name, map) => {
    const values = Object.values(map);

    expect(values.every((label) => label.trim().length > 0)).toBe(true);
    expect(new Set(values).size).toBe(values.length);
  });

  it('covers every code of the API (the Record type checks it at build time too)', () => {
    expect(Object.keys(labels.RACE_LABELS).sort()).toEqual(Object.values(Race).sort());
    expect(Object.keys(labels.CLASS_LABELS).sort()).toEqual(Object.values(CharacterClass).sort());
  });

  it('builds the options of a select in the order of the API', () => {
    expect(labels.optionsOf(labels.ARMOR_CATEGORY_LABELS)).toEqual([
      { value: 'NONE', label: 'Nessuna' },
      { value: 'LIGHT', label: 'Leggera' },
      { value: 'MEDIUM', label: 'Media' },
      { value: 'HEAVY', label: 'Pesante' },
    ]);
  });
});
