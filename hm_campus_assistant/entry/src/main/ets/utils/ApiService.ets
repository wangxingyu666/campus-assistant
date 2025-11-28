import http from '@ohos.net.http';
import { Constants } from './Constants';
import { StorageUtil } from './StorageUtil';

/**
 * API 响应接口
 */
export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

/**
 * 登录请求接口
 */
export interface LoginRequest {
  username: string;
  password: string;
}

/**
 * 注册请求接口
 */
export interface RegisterRequest {
  username: string;
  password: string;
  phone: string;
}

/**
 * 用户信息接口
 */
export interface UserInfo {
  id: number;
  username: string;
  email?: string;
  phone?: string;
  avatar?: string;
  dept?: string;
  createdAt?: string;
}

/**
 * 登录响应接口
 */
export interface LoginResponse {
  token: string;
  userInfo: UserInfo;
}

/**
 * API 服务类
 */
export class ApiService {
  /**
   * 发送 HTTP 请求
   */
  private static async request<T>(
    url: string,
    method: http.RequestMethod = http.RequestMethod.GET,
    data?: object,
    needAuth: boolean = true
  ): Promise<ApiResponse<T>> {
    return new Promise((resolve, reject) => {
      const httpRequest = http.createHttp();
      const requestUrl = Constants.BASE_URL + url;

      let requestData: string = '';
      if (data) {
        requestData = JSON.stringify(data);
      }

      const header: Record<string, string> = {
        'Content-Type': 'application/json'
      };

      // 添加 Token
      if (needAuth) {
        StorageUtil.getToken().then((token) => {
          if (token) {
            header['Authorization'] = `Bearer ${token}`;
          }
          this.sendRequest(httpRequest, requestUrl, method, header, requestData, resolve, reject);
        });
      } else {
        this.sendRequest(httpRequest, requestUrl, method, header, requestData, resolve, reject);
      }
    });
  }

  /**
   * 发送请求（内部方法）
   */
  private static sendRequest<T>(
    httpRequest: http.HttpRequest,
    url: string,
    method: http.RequestMethod,
    header: Record<string, string>,
    data: string,
    resolve: (value: ApiResponse<T>) => void,
    reject: (reason?: any) => void
  ): void {
    httpRequest.request(url, {
      method: method,
      header: header,
      extraData: data,
      connectTimeout: 10000,
      readTimeout: 10000
    }).then((data: http.HttpResponse) => {
      httpRequest.destroy();
      if (data.responseCode === 200) {
        try {
          const result = JSON.parse(data.result.toString()) as ApiResponse<T>;
          if (result.code === 200) {
            resolve(result);
          } else {
            reject(new Error(result.message || '请求失败'));
          }
        } catch (err) {
          reject(new Error('响应解析失败'));
        }
      } else {
        reject(new Error(`HTTP错误: ${data.responseCode}`));
      }
    }).catch((err: Error) => {
      httpRequest.destroy();
      reject(err);
    });
  }

  /**
   * 用户登录
   */
  static async login(request: LoginRequest): Promise<LoginResponse> {
    const response = await this.request<LoginResponse>(
      Constants.API_AUTH_LOGIN,
      http.RequestMethod.POST,
      request,
      false
    );
    return response.data;
  }

  /**
   * 用户注册
   */
  static async register(request: RegisterRequest): Promise<LoginResponse> {
    const response = await this.request<LoginResponse>(
      Constants.API_AUTH_REGISTER,
      http.RequestMethod.POST,
      request,
      false
    );
    return response.data;
  }

  /**
   * 获取用户信息
   */
  static async getUserInfo(): Promise<UserInfo> {
    const response = await this.request<UserInfo>(
      Constants.API_USER_INFO,
      http.RequestMethod.GET,
      undefined,
      true
    );
    return response.data;
  }
}

