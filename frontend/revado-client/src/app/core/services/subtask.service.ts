import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../../models/api-response.model';
import { Subtask, SubtaskRequest } from '../../models/subtask.model';

@Injectable({ providedIn: 'root' })
export class SubtaskService {
  private http = inject(HttpClient);
  private baseUrl = environment.apiUrl;

  private url(todoId: number): string {
    return `${this.baseUrl}/api/todos/${todoId}/subtasks`;
  }

  getAll(todoId: number): Observable<ApiResponse<Subtask[]>> {
    return this.http.get<ApiResponse<Subtask[]>>(this.url(todoId));
  }

  create(todoId: number, request: SubtaskRequest): Observable<ApiResponse<Subtask>> {
    return this.http.post<ApiResponse<Subtask>>(this.url(todoId), request);
  }

  update(todoId: number, subtaskId: number, request: SubtaskRequest): Observable<ApiResponse<Subtask>> {
    return this.http.put<ApiResponse<Subtask>>(`${this.url(todoId)}/${subtaskId}`, request);
  }

  toggleComplete(todoId: number, subtaskId: number): Observable<ApiResponse<Subtask>> {
    return this.http.patch<ApiResponse<Subtask>>(`${this.url(todoId)}/${subtaskId}/toggle`, {});
  }

  delete(todoId: number, subtaskId: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.url(todoId)}/${subtaskId}`);
  }
}
