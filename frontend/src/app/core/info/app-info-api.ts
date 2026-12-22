import { httpResource, HttpResourceRef } from '@angular/common/http';
import { Service } from '@angular/core';
import { AppInfo } from './app-info';

@Service()
export class AppInfoApi {
  getInfo(): HttpResourceRef<AppInfo | undefined> {
    return httpResource<AppInfo>(() => '/api/info');
  }
}
