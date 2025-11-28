import preferences from '@ohos.data.preferences';
import common from '@ohos.app.ability.common';
import { Constants } from './Constants';

/**
 * 本地存储工具类
 */
export class StorageUtil {
  private static context: common.UIAbilityContext | null = null;
  private static dataPreferences: preferences.Preferences | null = null;
  private static readonly PREF_NAME: string = 'campus_assistant_prefs';

  /**
   * 初始化存储上下文
   */
  static async init(context: common.UIAbilityContext): Promise<void> {
    this.context = context;
    try {
      this.dataPreferences = await preferences.getPreferences(context, this.PREF_NAME);
    } catch (err) {
      console.error(`Failed to get preferences: ${JSON.stringify(err)}`);
    }
  }

  /**
   * 保存 Token
   */
  static async saveToken(token: string): Promise<void> {
    if (!this.dataPreferences) {
      console.error('Preferences not initialized');
      return;
    }
    try {
      await this.dataPreferences.put(Constants.STORAGE_TOKEN_KEY, token);
      await this.dataPreferences.flush();
    } catch (err) {
      console.error(`Failed to save token: ${JSON.stringify(err)}`);
    }
  }

  /**
   * 获取 Token
   */
  static async getToken(): Promise<string> {
    if (!this.dataPreferences) {
      console.error('Preferences not initialized');
      return '';
    }
    try {
      const token = await this.dataPreferences.get(Constants.STORAGE_TOKEN_KEY, '');
      return token as string;
    } catch (err) {
      console.error(`Failed to get token: ${JSON.stringify(err)}`);
      return '';
    }
  }

  /**
   * 清除 Token
   */
  static async removeToken(): Promise<void> {
    if (!this.dataPreferences) {
      console.error('Preferences not initialized');
      return;
    }
    try {
      await this.dataPreferences.delete(Constants.STORAGE_TOKEN_KEY);
      await this.dataPreferences.flush();
    } catch (err) {
      console.error(`Failed to remove token: ${JSON.stringify(err)}`);
    }
  }

  /**
   * 保存用户信息
   */
  static async saveUserInfo(userInfo: string): Promise<void> {
    if (!this.dataPreferences) {
      console.error('Preferences not initialized');
      return;
    }
    try {
      await this.dataPreferences.put(Constants.STORAGE_USER_INFO_KEY, userInfo);
      await this.dataPreferences.flush();
    } catch (err) {
      console.error(`Failed to save user info: ${JSON.stringify(err)}`);
    }
  }

  /**
   * 获取用户信息
   */
  static async getUserInfo(): Promise<string> {
    if (!this.dataPreferences) {
      console.error('Preferences not initialized');
      return '';
    }
    try {
      const userInfo = await this.dataPreferences.get(Constants.STORAGE_USER_INFO_KEY, '');
      return userInfo as string;
    } catch (err) {
      console.error(`Failed to get user info: ${JSON.stringify(err)}`);
      return '';
    }
  }
}

