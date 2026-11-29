import { TestBed } from '@angular/core/testing';
import { Reco } from './reco';

describe('Reco', () => {
  let service: Reco;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Reco);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
