export interface ApiResponse<T> {
  success: boolean;
  data: T;
  metadata?: {
    requestId?: string;
  };
}

export interface ApiError {
  code: string;
  message: string;
}

export interface ApiErrorResponse {
  success: boolean;
  error?: ApiError;
  metadata?: {
    requestId?: string;
  };
}

export interface PageMetadata {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface PageResponse<T> {
  data: T[];
  metadata: PageMetadata;
}
