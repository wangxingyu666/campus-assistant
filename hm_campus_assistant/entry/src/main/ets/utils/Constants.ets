/**
 * 常量定义
 */
export class Constants {
  // API 基础地址
  static readonly BASE_URL: string = 'http://localhost:8080';
  
  // API 路径
  static readonly API_AUTH_LOGIN: string = '/api/auth/login';
  static readonly API_AUTH_REGISTER: string = '/api/auth/register';
  static readonly API_USER_INFO: string = '/api/auth/user/info';
  
  // Storage Keys
  static readonly STORAGE_TOKEN_KEY: string = 'auth_token';
  static readonly STORAGE_USER_INFO_KEY: string = 'user_info';
}

