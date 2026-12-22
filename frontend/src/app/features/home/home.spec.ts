import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Home } from './home';

describe('Home', () => {
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Home],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('shows the welcome message from the API', async () => {
    const fixture = TestBed.createComponent(Home);
    TestBed.tick();

    httpTesting.expectOne('/api/info').flush({ message: '¡Bienvenidos!' });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('¡Bienvenidos!');
  });

  it('shows an error when the API fails', async () => {
    const fixture = TestBed.createComponent(Home);
    TestBed.tick();

    httpTesting
      .expectOne('/api/info')
      .flush('Server error', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();

    const alert = fixture.nativeElement.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('No se ha podido conectar');
  });
});
