import { Component, inject } from '@angular/core';
import { AppInfoApi } from '../../core/info/app-info-api';

@Component({
  selector: 'dym-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {
  protected readonly info = inject(AppInfoApi).getInfo();
}
