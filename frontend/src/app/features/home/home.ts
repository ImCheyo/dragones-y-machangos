import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { map, timer } from 'rxjs';
import { AppInfoApi } from '../../core/info/app-info-api';

const SLOW_RESPONSE_MS = 3000;

@Component({
  selector: 'dym-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {
  protected readonly info = inject(AppInfoApi).getInfo();
  protected readonly isSlow = toSignal(timer(SLOW_RESPONSE_MS).pipe(map(() => true)), {
    initialValue: false,
  });
}
